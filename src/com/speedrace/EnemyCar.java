package com.speedrace;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class EnemyCar {

    Road road;
    int laneOffset;   // posicion relativa al centro de la carretera
    double y;
    int ownSpeed;
    int width = 36;
    int height = 64;
    Color bodyColor;
    Color accentColor;
    boolean passed = false;

    public EnemyCar(Road road, int laneOffset, double startY, int ownSpeed, Color bodyColor, Color accentColor) {
        this.road = road;
        this.laneOffset = laneOffset;
        this.y = startY;
        this.ownSpeed = ownSpeed;
        this.bodyColor = bodyColor;
        this.accentColor = accentColor;
    }

    public void update(int playerSpeed) {
        y += (playerSpeed - ownSpeed);
    }

    public boolean isOffScreen(int screenHeight) {
        return y > screenHeight + 100 || y < -200;
    }

    public int getScreenX() {
        return road.getCenterAtY((int) y) + laneOffset;
    }

    public Rectangle getCollisionRect() {
        int sx = getScreenX();
        return new Rectangle(sx - width / 2, (int) y, width, height);
    }

    public void draw(Graphics2D g2) {
        int sx = getScreenX();
        Player.drawCarSprite(g2, sx, (int) y, bodyColor, accentColor);
    }
}