package com.speedrace;

import java.awt.Color;
import java.awt.Graphics2D;

public class Player {

    GamePanel gp;
    KeyHandler keyH;
    Road road;

    int x;
    int y; 
    int speed = 0;
    int maxSpeed = 20;

    public Player(GamePanel gp, KeyHandler keyH, Road road) {
        this.gp = gp;
        this.keyH = keyH;
        this.road = road;

        setDefaultValues();
    }

    public void setDefaultValues() {
        x = 0; //centramos el auto
        y = gp.SCREEN_HEIGHT - 150;
    }

    public void update() {
    	
    	//aceleracion y frenado
        if (keyH.upPressed) {
            if (speed < maxSpeed) speed++;
        } else if (keyH.downPressed) {
            if (speed > 0) speed--;
        } else {
            if (speed > 0) speed--;
        }

        //movimiento lateral
        if (speed > 0) {
            if (keyH.leftPressed) x -= 5;
            if (keyH.rightPressed) x += 5;
        }

        if (x > 140) x = 140;
        if (x < -140) x = -140;
    }

    public void draw(Graphics2D g2) {
        g2.setColor(Color.RED);
        int screenX = road.getCurrentCenter() + x;
        
        g2.fillRect(screenX - 20, y, 40, 70); 
    }
}