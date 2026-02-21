package com.speedrace;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Player {

    GamePanel gp;
    KeyHandler keyH;
    Road road;

    int x;      // posicion absoluta en pantalla
    int y;
    int speed = 0;
    boolean highGear = false;
    int maxSpeedLow = 12;
    int maxSpeedHigh = 20;

    int width = 36;
    int height = 64;

    // Crash
    boolean crashed = false;
    int crashTimer = 0;
    int crashDuration = 90;

    // Control de marcha
    boolean gearShiftReady = true;

    public Player(GamePanel gp, KeyHandler keyH, Road road) {
        this.gp = gp;
        this.keyH = keyH;
        this.road = road;
        setDefaultValues();
    }

    public void setDefaultValues() {
        x = gp.SCREEN_WIDTH / 2;
        y = gp.SCREEN_HEIGHT - 120;
        speed = 0;
        highGear = false;
        crashed = false;
        crashTimer = 0;
    }

    public void update() {
        if (crashed) {
            crashTimer--;
            speed = 0;
            if (crashTimer <= 0) crashed = false;
            return;
        }

        // Cambio de marcha
        if (keyH.shiftGearPressed) {
            if (gearShiftReady) {
                highGear = !highGear;
                gearShiftReady = false;
            }
        } else {
            gearShiftReady = true;
        }

        int maxSpeed = highGear ? maxSpeedHigh : maxSpeedLow;

        // Aceleracion / frenado
        if (keyH.upPressed) {
            if (speed < maxSpeed) speed++;
            if (speed > maxSpeed) speed = maxSpeed;
        } else if (keyH.downPressed) {
            if (speed > 0) speed -= 2;
            if (speed < 0) speed = 0;
        } else {
            if (speed > 0) speed--;
        }

        // Movimiento lateral
        if (speed > 0) {
            if (keyH.leftPressed) x -= 4;
            if (keyH.rightPressed) x += 4;
        }

        // Colision con bordes de carretera
        int roadCenter = road.getCenterAtY(y + height / 2);
        int halfRoad = road.getRoadWidth() / 2;
        int leftEdge = roadCenter - halfRoad + width / 2 + 4;
        int rightEdge = roadCenter + halfRoad - width / 2 - 4;

        if (x < leftEdge) {
            x = leftEdge;
            crash();
        } else if (x > rightEdge) {
            x = rightEdge;
            crash();
        }
    }

    public void crash() {
        crashed = true;
        crashTimer = crashDuration;
        speed = 0;
    }

    public Rectangle getCollisionRect() {
        return new Rectangle(x - width / 2, y, width, height);
    }

    public void draw(Graphics2D g2) {
        if (crashed && (crashTimer / 5) % 2 == 0) return; // parpadeo

        drawCarSprite(g2, x, y, Color.RED, Color.YELLOW);
    }

    public static void drawCarSprite(Graphics2D g2, int cx, int topY, Color body, Color accent) {
        // Ruedas (detras del cuerpo)
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(cx - 19, topY + 8, 6, 16);
        g2.fillRect(cx + 13, topY + 8, 6, 16);
        g2.fillRect(cx - 19, topY + 40, 6, 16);
        g2.fillRect(cx + 13, topY + 40, 6, 16);

        // Cuerpo principal
        g2.setColor(body);
        g2.fillRect(cx - 14, topY + 4, 28, 56);
        g2.fillRect(cx - 10, topY, 20, 64);

        // Parabrisas
        g2.setColor(new Color(120, 180, 240));
        g2.fillRect(cx - 10, topY + 10, 20, 10);

        // Ventana trasera
        g2.fillRect(cx - 8, topY + 46, 16, 8);

        // Luces delanteras
        g2.setColor(Color.YELLOW);
        g2.fillRect(cx - 12, topY + 2, 4, 3);
        g2.fillRect(cx + 8, topY + 2, 4, 3);

        // Luces traseras
        g2.setColor(Color.RED);
        g2.fillRect(cx - 12, topY + 58, 4, 3);
        g2.fillRect(cx + 8, topY + 58, 4, 3);

        // Franja de acento
        g2.setColor(accent);
        g2.fillRect(cx - 4, topY + 22, 8, 4);
    }
}
