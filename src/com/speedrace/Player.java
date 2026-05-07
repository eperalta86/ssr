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
    double speedF = 0;        // acumulador sub-frame para suavidad
    boolean highGear = false;
    int maxSpeedLow = 12;
    int maxSpeedHigh = 20;
    double accelRate = 0.3;
    double brakeRate = 0.6;
    double coastRate = 0.2;

    // deslizamiento lateral con momentum para zonas de hielo
    double lateralVelF = 0;
    double slipAccel = 0.3;
    double slipDecay = 0.97;
    double slipMaxVel = 4;

    int width = 36;
    int height = 64;

    // auto chocado
    boolean crashed = false;
    int crashTimer = 0;
    int crashDuration = 120;

    // control de marcha
    boolean gearShiftReady = true;

    // off-road tracking (detención de transición cuando chocamos.)
    boolean wasOnRoad = true;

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
        speedF = 0;
        lateralVelF = 0;
        highGear = false;
        crashed = false;
        crashTimer = 0;
        wasOnRoad = true;
    }

    public void update() {
        if (crashed) {
            crashTimer--;
            if (crashTimer <= 0) {
                crashed = false;
                // recovery: teletransportamos hacia la parte inferior derecha cuando chocamos.
                int roadCenter = road.getCenterAtY(y + height / 2);
                int halfRoad = road.getRoadWidth() / 2;
                x = roadCenter + halfRoad + width / 2 + 8;
                wasOnRoad = false;
            }
            return;
        }

        // cambio de marcha
        if (keyH.shiftGearPressed) {
            if (gearShiftReady) {
                highGear = !highGear;
                gearShiftReady = false;
            }
        } else {
            gearShiftReady = true;
        }

        double maxSpeed = highGear ? maxSpeedHigh : maxSpeedLow;

        // aceleracion / frenado (con acumulador sub-frame para suavidad)
        if (keyH.upPressed) {
            speedF += accelRate;
            if (speedF > maxSpeed) speedF = maxSpeed;
        } else if (keyH.downPressed) {
            speedF -= brakeRate;
            if (speedF < 0) speedF = 0;
        } else {
            speedF -= coastRate;
            if (speedF < 0) speedF = 0;
        }
        speed = (int) speedF;

        // movimiento lateral
        if (speedF > 0) {
            if (gp.inSlipZone) {
                // Hielo: input agrega momentum, decae lentamente
                if (keyH.leftPressed) lateralVelF -= slipAccel;
                else if (keyH.rightPressed) lateralVelF += slipAccel;
                if (lateralVelF > slipMaxVel) lateralVelF = slipMaxVel;
                if (lateralVelF < -slipMaxVel) lateralVelF = -slipMaxVel;
                lateralVelF *= slipDecay;
                x += (int) lateralVelF;
            } else {
                lateralVelF = 0;
                if (keyH.leftPressed) x -= 4;
                if (keyH.rightPressed) x += 4;
            }
        }

        // crash on transition from on-road to off-road
        boolean nowOnRoad = isOnRoad();
        if (wasOnRoad && !nowOnRoad) {
            crash();
        }
        wasOnRoad = isOnRoad();
    }

    public void crash() {
        crashed = true;
        crashTimer = crashDuration;
        speed = 0;
        speedF = 0;
        lateralVelF = 0;
    }

    public boolean isOnRoad() {
        int roadCenter = road.getCenterAtY(y + height / 2);
        int halfRoad = road.getRoadWidth() / 2;
        int leftEdge = roadCenter - halfRoad + width / 2 + 4;
        int rightEdge = roadCenter + halfRoad - width / 2 - 4;
        return x >= leftEdge && x <= rightEdge;
    }

    public Rectangle getCollisionRect() {
        return new Rectangle(x - width / 2, y, width, height);
    }

    public void draw(Graphics2D g2) {
        if (crashed && (crashTimer / 5) % 2 == 0) return; // parpadeo

        drawCarSprite(g2, x, y, Color.RED, Color.YELLOW);
    }

    //Como no estamos usando assets dibujamos el auto a pulso con Graphics2D
    public static void drawCarSprite(Graphics2D g2, int cx, int topY, Color body, Color accent) {
        // ruedas (detras del cuerpo)
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(cx - 19, topY + 8, 6, 16);
        g2.fillRect(cx + 13, topY + 8, 6, 16);
        g2.fillRect(cx - 19, topY + 40, 6, 16);
        g2.fillRect(cx + 13, topY + 40, 6, 16);

        // cuerpo principal
        g2.setColor(body);
        g2.fillRect(cx - 14, topY + 4, 28, 56);
        g2.fillRect(cx - 10, topY, 20, 64);

        // parabrisas
        g2.setColor(new Color(120, 180, 240));
        g2.fillRect(cx - 10, topY + 10, 20, 10);

        // ventana trasera
        g2.fillRect(cx - 8, topY + 46, 16, 8);

        // luces delanteras
        g2.setColor(Color.YELLOW);
        g2.fillRect(cx - 12, topY + 2, 4, 3);
        g2.fillRect(cx + 8, topY + 2, 4, 3);

        // luces traseras
        g2.setColor(Color.RED);
        g2.fillRect(cx - 12, topY + 58, 4, 3);
        g2.fillRect(cx + 8, topY + 58, 4, 3);

        // franja de acento
        g2.setColor(accent);
        g2.fillRect(cx - 4, topY + 22, 8, 4);
    }
}
