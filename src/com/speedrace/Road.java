package com.speedrace;

import java.awt.Color;
import java.awt.Graphics2D;

public class Road {

    GamePanel gp;

    private final int BASE_WIDTH = 280;
    private int currentWidth;
    private final int LANE_COUNT = 3;
    private int segmentY = 0;

    // oscilacion
    private double swayTime = 0;
    private int swayOffset = 0;
    private double swaySpeed = 0.01;
    private int swayAmplitude = 60;

    // respiracion
    private double breathTime = 0;
    private double breathSpeed = 0.016;
    private int breathAmplitude = 20;

    // colores
    private final Color ROAD_COLOR = new Color(70, 70, 70);
    private final Color GRASS_COLOR = new Color(0, 90, 0);
    private final Color ICE_ROAD_COLOR = new Color(220, 230, 240);
    private final Color ICE_LINE_COLOR = new Color(150, 170, 190);

    public Road(GamePanel gp) {
        this.gp = gp;
        this.currentWidth = BASE_WIDTH;
    }

    public void reset() {
        segmentY = 0;
        swayTime = 0;
        swayOffset = 0;
        breathTime = 0;
        currentWidth = BASE_WIDTH;
    }

    public void update(int playerSpeed) {
        segmentY += playerSpeed;
        while (segmentY >= 40) segmentY -= 40;

        if (playerSpeed > 0) {
            swayTime += swaySpeed;
            swayOffset = (int) (swayAmplitude * Math.sin(swayTime));

            breathTime += breathSpeed;
            int widthVariation = (int) (breathAmplitude * Math.sin(breathTime));
            currentWidth = BASE_WIDTH + widthVariation;
        }
    }

    public int getCenterAtY(int y) {
        return gp.SCREEN_WIDTH / 2 + swayOffset;
    }

    public int getRoadWidth() {
        return currentWidth;
    }

    public int getLaneCount() {
        return LANE_COUNT;
    }

    public void draw(Graphics2D g2) {
        int cx = getCenterAtY(0);
        int halfW = currentWidth / 2;

        // pasto
        g2.setColor(GRASS_COLOR);
        g2.fillRect(0, 0, cx - halfW, gp.SCREEN_HEIGHT);
        g2.fillRect(cx + halfW, 0, gp.SCREEN_WIDTH - (cx + halfW), gp.SCREEN_HEIGHT);

        // asfalto (cambia a hielo en slip zones)
        g2.setColor(gp.inSlipZone ? ICE_ROAD_COLOR : ROAD_COLOR);
        g2.fillRect(cx - halfW, 0, currentWidth, gp.SCREEN_HEIGHT);

        // bordes y lineas (color tenue en hielo para mantener contraste)
        Color lineColor = gp.inSlipZone ? ICE_LINE_COLOR : Color.WHITE;
        g2.setColor(lineColor);
        g2.fillRect(cx - halfW, 0, 3, gp.SCREEN_HEIGHT);
        g2.fillRect(cx + halfW - 3, 0, 3, gp.SCREEN_HEIGHT);

        // lineas de carril
        int laneWidth = currentWidth / LANE_COUNT;
        for (int lane = 1; lane < LANE_COUNT; lane++) {
            int laneX = cx - currentWidth / 2 + lane * laneWidth;
            for (int baseY = -80; baseY < gp.SCREEN_HEIGHT + 80; baseY += 40) {
                int dashY = baseY + segmentY;
                if (dashY < 0 || dashY >= gp.SCREEN_HEIGHT) continue;
                g2.fillRect(laneX - 2, dashY, 4, 20);
            }
        }
    }
}
