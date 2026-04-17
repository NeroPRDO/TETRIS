package io.github.neroprdo.tetrisgame;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class TetrisFrame extends JFrame {

    public TetrisFrame() {
        TetrisPanel panel = new TetrisPanel();

        setTitle("Tetris Game - NeroPRDO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);

        SwingUtilities.invokeLater(panel::requestFocusInWindow);
    }
}
