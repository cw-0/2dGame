package main;

import java.io.*;

public class ScoreManager {
    private final String fileName = "scores.dat";
    private int lastScore = 0;
    private int highScore = 0;

    public ScoreManager() {
        loadScores();
    }

    public void loadScores() {
        try {
            DataInputStream input = new DataInputStream(
                    new FileInputStream(fileName));

            lastScore = input.readInt();
            highScore = input.readInt();

            input.close();
        } catch (IOException e) {
            lastScore = 0;
            highScore = 0;
        }
    }

    public void saveScores(int score) {
        lastScore = score;

        if (score > highScore) {
            highScore = score;
        }

        try {
            DataOutputStream output = new DataOutputStream(
                    new FileOutputStream(fileName));

            output.writeInt(lastScore);
            output.writeInt(highScore);

            output.close();
        } catch (IOException e) {
            System.out.println("Error saving scores: " + e.getMessage());
        }
    }

    public int getLastScore() {
        return lastScore;
    }

    public int getHighScore() {
        return highScore;
    }
} // END SCORE MANAGER
