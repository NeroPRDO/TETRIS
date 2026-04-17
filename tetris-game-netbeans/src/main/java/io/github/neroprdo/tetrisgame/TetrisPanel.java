package io.github.neroprdo.tetrisgame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

public class TetrisPanel extends JPanel implements ActionListener {

    private static final int BOARD_COLS = 10;
    private static final int BOARD_ROWS = 22;
    private static final int HIDDEN_ROWS = 2;
    private static final int VISIBLE_ROWS = BOARD_ROWS - HIDDEN_ROWS;
    private static final int TILE_SIZE = 30;
    private static final int BOARD_X = 20;
    private static final int BOARD_Y = 20;
    private static final int SIDEBAR_X = BOARD_X + (BOARD_COLS * TILE_SIZE) + 24;
    private static final int PANEL_WIDTH = 580;
    private static final int PANEL_HEIGHT = BOARD_Y + (VISIBLE_ROWS * TILE_SIZE) + 20;
    private static final int INITIAL_DELAY_MS = 700;
    private static final int MIN_DELAY_MS = 120;

    private final Color[][] board;
    private final ArrayDeque<TetrominoType> bag;
    private final Timer timer;

    private Piece currentPiece;
    private TetrominoType nextPieceType;
    private boolean paused;
    private boolean gameOver;
    private int score;
    private int linesCleared;
    private int level;

    public TetrisPanel() {
        this.board = new Color[BOARD_ROWS][BOARD_COLS];
        this.bag = new ArrayDeque<>();
        this.timer = new Timer(INITIAL_DELAY_MS, this);

        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(new Color(15, 17, 26));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPressed(e);
            }
        });

        startNewGame();
    }

    private void startNewGame() {
        for (int row = 0; row < BOARD_ROWS; row++) {
            for (int col = 0; col < BOARD_COLS; col++) {
                board[row][col] = null;
            }
        }

        bag.clear();
        refillBagIfNeeded();
        score = 0;
        linesCleared = 0;
        level = 1;
        paused = false;
        gameOver = false;
        currentPiece = null;
        nextPieceType = pollFromBag();
        spawnNextPiece();
        updateTimerDelay();
        timer.start();
        repaint();
    }

    private void refillBagIfNeeded() {
        if (bag.size() >= 7) {
            return;
        }

        List<TetrominoType> pieces = new ArrayList<>(List.of(TetrominoType.values()));
        Collections.shuffle(pieces);
        bag.addAll(pieces);
    }

    private TetrominoType pollFromBag() {
        refillBagIfNeeded();
        return bag.removeFirst();
    }

    private void spawnNextPiece() {
        TetrominoType spawnType = nextPieceType == null ? pollFromBag() : nextPieceType;
        nextPieceType = pollFromBag();

        Piece spawned = new Piece(spawnType, 0, 3, 0);
        if (collides(spawned)) {
            currentPiece = spawned;
            finishGame();
            return;
        }

        currentPiece = spawned;
    }

    private void handleKeyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode == KeyEvent.VK_R) {
            startNewGame();
            return;
        }

        if (keyCode == KeyEvent.VK_P) {
            if (!gameOver) {
                paused = !paused;
                repaint();
            }
            return;
        }

        if (gameOver || paused || currentPiece == null) {
            return;
        }

        switch (keyCode) {
            case KeyEvent.VK_LEFT -> tryMove(-1, 0);
            case KeyEvent.VK_RIGHT -> tryMove(1, 0);
            case KeyEvent.VK_DOWN -> {
                if (tryMove(0, 1)) {
                    score += 1;
                }
            }
            case KeyEvent.VK_UP, KeyEvent.VK_X -> tryRotate(true);
            case KeyEvent.VK_Z -> tryRotate(false);
            case KeyEvent.VK_SPACE -> hardDrop();
            default -> {
            }
        }

        repaint();
    }

    private boolean tryMove(int dx, int dy) {
        Piece moved = currentPiece.move(dx, dy);
        if (!collides(moved)) {
            currentPiece = moved;
            return true;
        }
        return false;
    }

    private void tryRotate(boolean clockwise) {
        Piece rotated = clockwise ? currentPiece.rotateClockwise() : currentPiece.rotateCounterClockwise();
        int[][] kicks = {
            {0, 0}, {-1, 0}, {1, 0}, {-2, 0}, {2, 0}, {0, -1}
        };

        for (int[] kick : kicks) {
            Piece candidate = rotated.move(kick[0], kick[1]);
            if (!collides(candidate)) {
                currentPiece = candidate;
                return;
            }
        }
    }

    private void hardDrop() {
        int distance = 0;
        while (tryMove(0, 1)) {
            distance++;
        }
        score += distance * 2;
        lockCurrentPiece();
    }

    private boolean collides(Piece piece) {
        for (Point block : piece.getBlocks()) {
            if (block.x < 0 || block.x >= BOARD_COLS || block.y >= BOARD_ROWS) {
                return true;
            }

            if (block.y >= 0 && board[block.y][block.x] != null) {
                return true;
            }
        }
        return false;
    }

    private void lockCurrentPiece() {
        for (Point block : currentPiece.getBlocks()) {
            if (block.y < 0) {
                finishGame();
                return;
            }
            board[block.y][block.x] = currentPiece.getType().getColor();
        }

        int cleared = clearLines();
        if (cleared > 0) {
            applyLineScore(cleared);
        }

        spawnNextPiece();
    }

    private int clearLines() {
        int cleared = 0;

        for (int row = BOARD_ROWS - 1; row >= 0; row--) {
            boolean full = true;
            for (int col = 0; col < BOARD_COLS; col++) {
                if (board[row][col] == null) {
                    full = false;
                    break;
                }
            }

            if (full) {
                cleared++;
                for (int moveRow = row; moveRow > 0; moveRow--) {
                    System.arraycopy(board[moveRow - 1], 0, board[moveRow], 0, BOARD_COLS);
                }
                for (int col = 0; col < BOARD_COLS; col++) {
                    board[0][col] = null;
                }
                row++;
            }
        }

        linesCleared += cleared;
        int newLevel = Math.max(1, (linesCleared / 10) + 1);
        if (newLevel != level) {
            level = newLevel;
            updateTimerDelay();
        }

        return cleared;
    }

    private void applyLineScore(int cleared) {
        switch (cleared) {
            case 1 -> score += 100 * level;
            case 2 -> score += 300 * level;
            case 3 -> score += 500 * level;
            case 4 -> score += 800 * level;
            default -> {
            }
        }
    }

    private void updateTimerDelay() {
        int delay = Math.max(MIN_DELAY_MS, INITIAL_DELAY_MS - ((level - 1) * 55));
        timer.setDelay(delay);
    }

    private void finishGame() {
        gameOver = true;
        timer.stop();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (paused || gameOver || currentPiece == null) {
            repaint();
            return;
        }

        if (!tryMove(0, 1)) {
            lockCurrentPiece();
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBoardBackground(g2);
        drawSettledBlocks(g2);
        drawGrid(g2);
        drawGhostPiece(g2);
        drawCurrentPiece(g2);
        drawSidebar(g2);

        if (paused) {
            drawOverlay(g2, "Pausado", "Pressione P para continuar");
        } else if (gameOver) {
            drawOverlay(g2, "Game Over", "Pressione R para reiniciar");
        }

        g2.dispose();
    }

    private void drawBoardBackground(Graphics2D g2) {
        g2.setColor(new Color(24, 27, 38));
        g2.fillRoundRect(BOARD_X - 4, BOARD_Y - 4, (BOARD_COLS * TILE_SIZE) + 8, (VISIBLE_ROWS * TILE_SIZE) + 8, 18, 18);

        g2.setColor(new Color(10, 12, 20));
        g2.fillRect(BOARD_X, BOARD_Y, BOARD_COLS * TILE_SIZE, VISIBLE_ROWS * TILE_SIZE);
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(new Color(35, 40, 54));
        for (int row = 0; row <= VISIBLE_ROWS; row++) {
            int y = BOARD_Y + row * TILE_SIZE;
            g2.drawLine(BOARD_X, y, BOARD_X + BOARD_COLS * TILE_SIZE, y);
        }
        for (int col = 0; col <= BOARD_COLS; col++) {
            int x = BOARD_X + col * TILE_SIZE;
            g2.drawLine(x, BOARD_Y, x, BOARD_Y + VISIBLE_ROWS * TILE_SIZE);
        }
    }

    private void drawSettledBlocks(Graphics2D g2) {
        for (int row = HIDDEN_ROWS; row < BOARD_ROWS; row++) {
            for (int col = 0; col < BOARD_COLS; col++) {
                if (board[row][col] != null) {
                    drawTile(g2, col, row - HIDDEN_ROWS, board[row][col], false);
                }
            }
        }
    }

    private void drawCurrentPiece(Graphics2D g2) {
        if (currentPiece == null) {
            return;
        }

        for (Point block : currentPiece.getBlocks()) {
            if (block.y >= HIDDEN_ROWS) {
                drawTile(g2, block.x, block.y - HIDDEN_ROWS, currentPiece.getType().getColor(), false);
            }
        }
    }

    private void drawGhostPiece(Graphics2D g2) {
        if (currentPiece == null || gameOver) {
            return;
        }

        Piece ghost = currentPiece;
        while (!collides(ghost.move(0, 1))) {
            ghost = ghost.move(0, 1);
        }

        Color ghostColor = new Color(255, 255, 255, 70);
        for (Point block : ghost.getBlocks()) {
            if (block.y >= HIDDEN_ROWS) {
                drawTile(g2, block.x, block.y - HIDDEN_ROWS, ghostColor, true);
            }
        }
    }

    private void drawTile(Graphics2D g2, int col, int row, Color color, boolean outlineOnly) {
        int x = BOARD_X + col * TILE_SIZE;
        int y = BOARD_Y + row * TILE_SIZE;

        if (outlineOnly) {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 4, y + 4, TILE_SIZE - 8, TILE_SIZE - 8, 10, 10);
            return;
        }

        g2.setColor(color);
        g2.fillRoundRect(x + 2, y + 2, TILE_SIZE - 4, TILE_SIZE - 4, 10, 10);

        g2.setColor(color.brighter());
        g2.fillRoundRect(x + 4, y + 4, TILE_SIZE - 12, 8, 8, 8);

        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillRoundRect(x + 5, y + TILE_SIZE - 12, TILE_SIZE - 14, 6, 6, 6);
    }

    private void drawSidebar(Graphics2D g2) {
        g2.setColor(new Color(24, 27, 38));
        g2.fillRoundRect(SIDEBAR_X, BOARD_Y - 4, 215, 608, 18, 18);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 28));
        g2.drawString("TETRIS", SIDEBAR_X + 22, 52);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.drawString("Score: " + score, SIDEBAR_X + 22, 95);
        g2.drawString("Linhas: " + linesCleared, SIDEBAR_X + 22, 123);
        g2.drawString("Nível: " + level, SIDEBAR_X + 22, 151);

        drawNextPieceBox(g2);
        drawControls(g2);
    }

    private void drawNextPieceBox(Graphics2D g2) {
        int boxX = SIDEBAR_X + 18;
        int boxY = 180;
        int boxSize = 150;

        g2.setColor(new Color(16, 18, 28));
        g2.fillRoundRect(boxX, boxY, boxSize, boxSize, 16, 16);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Próxima peça", boxX + 16, boxY + 26);

        if (nextPieceType == null) {
            return;
        }

        int[][] cells = nextPieceType.getCells(0);
        int tile = 22;
        int originX = boxX + 26;
        int originY = boxY + 52;

        for (int[] cell : cells) {
            int x = originX + (cell[0] * tile);
            int y = originY + (cell[1] * tile);
            g2.setColor(nextPieceType.getColor());
            g2.fillRoundRect(x + 1, y + 1, tile - 2, tile - 2, 8, 8);
            g2.setColor(nextPieceType.getColor().brighter());
            g2.fillRoundRect(x + 3, y + 3, tile - 8, 6, 6, 6);
        }
    }

    private void drawControls(Graphics2D g2) {
        int textX = SIDEBAR_X + 22;
        int y = 370;

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Controles", textX, y);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        y += 28;
        g2.drawString("← / →  mover", textX, y);
        y += 24;
        g2.drawString("↑ ou X  girar", textX, y);
        y += 24;
        g2.drawString("Z  girar ao contrário", textX, y);
        y += 24;
        g2.drawString("↓  soft drop", textX, y);
        y += 24;
        g2.drawString("Espaço  hard drop", textX, y);
        y += 24;
        g2.drawString("P  pausar", textX, y);
        y += 24;
        g2.drawString("R  reiniciar", textX, y);
    }

    private void drawOverlay(Graphics2D g2, String title, String subtitle) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(BOARD_X + 20, BOARD_Y + 200, 260, 120, 18, 18);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics titleMetrics = g2.getFontMetrics();
        int titleX = BOARD_X + ((300 - titleMetrics.stringWidth(title)) / 2);
        g2.drawString(title, titleX, BOARD_Y + 248);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        FontMetrics subtitleMetrics = g2.getFontMetrics();
        int subtitleX = BOARD_X + ((300 - subtitleMetrics.stringWidth(subtitle)) / 2);
        g2.drawString(subtitle, subtitleX, BOARD_Y + 282);
    }
}
