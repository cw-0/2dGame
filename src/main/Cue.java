package main;

import java.awt.*;

public class Cue {
    public int offsetY = 0;
    public boolean animating = false;
    private int animationPhase = 0;
    private final int strikeDistance = 65;
    private final int animationSpeed = 4;

    public void startAnimation() {
        if (!animating) {
            animating = true;
            animationPhase = 1;
        }
    }

    public boolean update() {
        if (!animating) {
            return false;
        }

        if (animationPhase == 1) {
            offsetY -= animationSpeed;
            if (offsetY <= -strikeDistance) {
                offsetY = -strikeDistance;
                animationPhase = 2;
                return true;
            }
        } else if (animationPhase == 2) {
            offsetY += animationSpeed;
            if (offsetY >= 0) {
                offsetY = 0;
                animating = false;
                animationPhase = 0;
            }
        }

        return false;
    }

    public void draw(Graphics2D g2, int centerX, int screenHeight) {
        int cueWidth = 18;
        int cueHeight = 190;
        int x = centerX;
        int y = screenHeight - cueHeight + 95 + offsetY;

        g2.setColor(new Color(65, 35, 18));
        g2.fillRect(
                x - 9,
                y + 125,
                cueWidth,
                65);

        // shaft
        Polygon shaft = new Polygon();
        shaft.addPoint(x - 3, y);
        shaft.addPoint(x + 3, y);
        shaft.addPoint(x + 7, y + 130);
        shaft.addPoint(x - 7, y + 130);

        g2.setColor(new Color(205, 170, 110));
        g2.fillPolygon(shaft);

        g2.setColor(new Color(245, 215, 160));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(
                x - 1,
                y + 5,
                x + 2,
                y + 120);

        // tip
        g2.setColor(new Color(60, 130, 175));
        g2.fillRect(
                x - 3,
                y - 2,
                6,
                7);

        g2.setColor(new Color(180, 145, 90));
        g2.fillRect(
                x - 9,
                y + 125,
                cueWidth,
                5);
    }
} // END CLASS CUE
