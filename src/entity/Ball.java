package entity;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Ball {
    public int number;
    public double x, y;
    public double angle;
    public double vx, vy;
    public double orbitSpeed;
    public int size = 40;
    public boolean orbiting = true;

    private BufferedImage sprite;

    public Ball(int number, double angle, double orbitSpeed) {
        this.number = number;
        this.angle = angle;
        this.orbitSpeed = orbitSpeed;
        loadSprite();
    }

    private void loadSprite() {
        try {
            sprite = ImageIO.read(
                    new File("assets/balls/" + number + ".png"));

        } catch (IOException e) {
            System.out.println(
                    "Error loading ball sprite #" + number + ".png");
        }
    }

    public void updateOrbit(double centerX, double centerY,
            double orbitRadius) {
        angle += orbitSpeed;
        x = centerX + (Math.cos(angle) * orbitRadius);
        y = centerY + (Math.sin(angle) * orbitRadius);
    }

    public void shoot(double targetX, double targetY) {
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance == 0) {
            return;
        }

        double speed = 9;

        vx = (dx / distance) * speed;
        vy = (dy / distance) * speed;

        orbiting = false;
    }

    public void updateShot() {
        x += vx;
        y += vy;
    }

    public void draw(Graphics2D g2) {
        if (sprite != null) {
            g2.drawImage(
                    sprite,
                    (int) x - size / 2,
                    (int) y - size / 2,
                    size,
                    size,
                    null);
        } else {
            g2.setColor(Color.MAGENTA);
            g2.fillOval(
                    (int) x - size / 2,
                    (int) y - size / 2,
                    size,
                    size);
        }
    }
} // END CLASS BALL
