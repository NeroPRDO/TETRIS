package io.github.neroprdo.tetrisgame;

import javax.swing.SwingUtilities;

public class TetrisApplication {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TetrisFrame frame = new TetrisFrame();
            frame.setVisible(true);
        });
    }
}
