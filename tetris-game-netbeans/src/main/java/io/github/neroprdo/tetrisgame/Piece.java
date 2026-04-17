package io.github.neroprdo.tetrisgame;

import java.awt.Point;

public class Piece {

    private final TetrominoType type;
    private final int rotation;
    private final int x;
    private final int y;

    public Piece(TetrominoType type, int rotation, int x, int y) {
        this.type = type;
        this.rotation = rotation;
        this.x = x;
        this.y = y;
    }

    public TetrominoType getType() {
        return type;
    }

    public int getRotation() {
        return rotation;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Piece move(int dx, int dy) {
        return new Piece(type, rotation, x + dx, y + dy);
    }

    public Piece rotateClockwise() {
        return new Piece(type, rotation + 1, x, y);
    }

    public Piece rotateCounterClockwise() {
        return new Piece(type, rotation - 1, x, y);
    }

    public Point[] getBlocks() {
        int[][] cells = type.getCells(rotation);
        Point[] points = new Point[cells.length];

        for (int i = 0; i < cells.length; i++) {
            points[i] = new Point(x + cells[i][0], y + cells[i][1]);
        }

        return points;
    }
}
