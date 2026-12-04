package main;

import javax.swing.*;

public class Main {
    private static final String GAME_TITLE = "Pool Orbit";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame();
            window.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);
            window.setTitle(GAME_TITLE);

            GamePanel gamePanel = new GamePanel();
            window.add(gamePanel);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            gamePanel.requestFocusInWindow();
            gamePanel.startGameThread();
        });
    }
} // END MAIN
