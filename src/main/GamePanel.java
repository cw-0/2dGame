package main;

import entity.Ball;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;

public class GamePanel extends JPanel implements Runnable, KeyListener {
    final int originalTileSize = 16;
    final int scale = 3;
    public final int tileSize = originalTileSize * scale;
    final int maxScreenCol = 16;
    final int maxScreenRow = 12;
    final int screenWidth = tileSize * maxScreenCol;
    final int screenHeight = tileSize * maxScreenRow;
    final int FPS = 60;
    final int centerX = screenWidth / 2;
    final int centerY = screenHeight / 2 - 28;
    final int orbitRadius = 145;
    final int holeRadius = 27;
    final double hitTolerance = Math.toRadians(7); // ball within x degrees of cue to register hit

    ArrayList<Ball> balls = new ArrayList<>();
    Cue cue = new Cue();

    SoundManager sound = new SoundManager();
    ScoreManager scoreManager = new ScoreManager();

    Thread gameThread;

    int round = 1;
    int hits = 0;
    int misses = 0;

    double orbitSpeed = 0.035;
    double originalOrbitSpeed = orbitSpeed;

    boolean spaceDown = false;
    boolean gameOver = false;

    int messageTimer = 0; // how many frames itll show for. (val = seconds * 60)
    String message = "PRESS SPACE TO SHOOT";

    public GamePanel() {
        setPreferredSize(
                new Dimension(screenWidth, screenHeight));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
        addKeyListener(this);
        spawnBalls();
    }

    public void spawnBalls() {
        balls.clear();
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2
                    + (i * (2 * Math.PI / 10))
                    + 0.15; // start slightly rotated

            Ball ball = new Ball(
                    i + 1,
                    angle,
                    orbitSpeed);

            ball.x = centerX + (Math.cos(angle) * orbitRadius);
            ball.y = centerY + (Math.sin(angle) * orbitRadius);

            balls.add(ball);
        }
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000.0 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();

        while (gameThread != null) {
            long currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void update() {
        if (gameOver) {
            return;
        }

        if (messageTimer > 0) {
            messageTimer--;
        }

        if (cue.update()) {
            tryHitBall();
        }

        Iterator<Ball> iterator = balls.iterator();
        while (iterator.hasNext()) {
            Ball ball = iterator.next();

            if (ball.orbiting) {
                ball.updateOrbit(
                        centerX,
                        centerY,
                        orbitRadius);
            } else {
                ball.updateShot();
                double dx = ball.x - centerX;
                double dy = ball.y - centerY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance <= holeRadius - 3) {
                    int sunkBall = ball.number;
                    iterator.remove();
                    sound.playSink();

                    if (sunkBall == 8 && !balls.isEmpty()) {
                        endGame("8 BALL SUNK TOO EARLY");
                        return;
                    }

                    hits++;
                    message = "BALL " + sunkBall + " SUNK!";
                    messageTimer = 90;
                }
            }
        }

        if (balls.isEmpty()) {
            round++;
            misses = 0;
            orbitSpeed += 0.009;
            spawnBalls();

            message = "ROUND " + round;
            messageTimer = 120;
        }
    }

    public void tryHitBall() {
        if (gameOver) {
            return;
        }

        Ball closestBall = null;
        double closestAngle = Double.MAX_VALUE; // make first ball closest ball

        // get closest ball
        for (Ball ball : balls) {
            if (!ball.orbiting) {
                continue;
            }

            // dist of current ball from cue
            double difference = Math.atan2(
                    Math.sin(ball.angle - Math.PI / 2),
                    Math.cos(ball.angle - Math.PI / 2));

            double angleDistance = Math.abs(difference);

            if (angleDistance < closestAngle) {
                closestAngle = angleDistance;
                closestBall = ball;
            }
        }

        if (closestAngle > hitTolerance || closestBall == null) {
            misses++;
            sound.playMiss();
            message = "MISS!";
            messageTimer = 60;

            if (misses >= 3) {
                endGame("THREE MISSES!");
            }

            return;
        }

        closestBall.shoot(centerX, centerY);
        sound.playHit();
        message = "NICE HIT!";
        messageTimer = 60;
    }

    public void endGame(String reason) {
        gameOver = true;
        scoreManager.saveScores(hits);
        message = reason;
        sound.playGameOver();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawTable(g2);
        drawHole(g2);
        drawCue(g2);
        drawBalls(g2);
        drawUI(g2);

        if (gameOver) {
            drawGameOver(g2);
        }

        g2.dispose();
    }

    public void drawTable(Graphics2D g2) {
        g2.setColor(new Color(15, 85, 50));
        g2.fillRect(
                0, 0,
                screenWidth,
                screenHeight);

        g2.setColor(new Color(80, 45, 20));
        g2.setStroke(new BasicStroke(12));
        g2.drawRect(
                8, 8,
                screenWidth - 16,
                screenHeight - 16);
    }

    public void drawHole(Graphics2D g2) {
        g2.setColor(new Color(220, 190, 35));
        g2.fillOval(
                centerX - holeRadius - 7,
                centerY - holeRadius - 7,
                (holeRadius + 7) * 2,
                (holeRadius + 7) * 2);

        g2.setColor(Color.BLACK);
        g2.fillOval(
                centerX - holeRadius,
                centerY - holeRadius,
                holeRadius * 2,
                holeRadius * 2);
    }

    public void drawCue(Graphics2D g2) {
        cue.draw(g2, centerX, screenHeight);
    }

    public void drawBalls(Graphics2D g2) {
        for (Ball ball : balls) {
            ball.draw(g2);
        }
    }

    public void drawUI(Graphics2D g2) {
        g2.setFont(new Font("Arial", Font.BOLD, 24));
        g2.setColor(Color.YELLOW);
        g2.drawString("ROUND: " + round, 35, 48);

        String lastScore = "LAST SCORE: " + scoreManager.getLastScore();
        String highScore = "BEST SCORE: " + scoreManager.getHighScore();

        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        g2.drawString("HITS: " + hits, 35, screenHeight - 30);
        g2.drawString(
                "MISSES: " + misses + "/3",
                screenWidth - 155,
                screenHeight - 30);

        String remaining = "BALLS: " + balls.size();

        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(
                lastScore,
                screenWidth - fm.stringWidth(lastScore) - 35,
                48);
        g2.drawString(
                highScore,
                screenWidth - fm.stringWidth(highScore) - 35,
                75);
        g2.drawString(
                remaining,
                centerX - fm.stringWidth(remaining) / 2,
                48);

        if (messageTimer > 0 || gameOver) {
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            FontMetrics messageFM = g2.getFontMetrics();
            g2.setColor(Color.YELLOW);
            g2.drawString(
                    message,
                    centerX - messageFM.stringWidth(message) / 2,
                    screenHeight - 75);
        }
    }

    public void drawGameOver(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(
                0, 0,
                screenWidth,
                screenHeight);

        g2.setFont(new Font("Arial", Font.BOLD, 36));
        g2.setColor(Color.RED);
        String title = "GAME OVER";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(
                title,
                centerX - fm.stringWidth(title) / 2,
                centerY - 25);

        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        String reason = message;
        fm = g2.getFontMetrics();
        g2.drawString(
                reason,
                centerX - fm.stringWidth(reason) / 2,
                centerY + 15);

        String restart = "PRESS R TO RESTART";
        fm = g2.getFontMetrics();
        g2.drawString(
                restart,
                centerX - fm.stringWidth(restart) / 2,
                centerY + 65);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE && !spaceDown) {
            spaceDown = true;

            if (!gameOver) {
                cue.startAnimation();
            }
        }

        if (e.getKeyCode() == KeyEvent.VK_R && gameOver) {
            restartGame();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            spaceDown = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public void restartGame() {
        round = 1;
        hits = 0;
        misses = 0;
        orbitSpeed = originalOrbitSpeed;
        gameOver = false;
        cue.offsetY = 0;
        cue.animating = false;
        spaceDown = false;
        message = "PRESS SPACE TO SHOOT";
        messageTimer = 90;
        spawnBalls();
    }
} // END GAME PANEL
