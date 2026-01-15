package com.speedrace;

import java.awt.Color;
import java.awt.Graphics2D;

public class Road {

    GamePanel gp;

 // Configuración base
    private final int BASE_WIDTH = 300;
    private int currentWidth;
    private int roadX;
    private int segmentY = 0;

    //sway
    private double swayTime = 0;
    private int swayOffset = 0;
    private double swaySpeed = 0.01; 

    private int swayAmplitude = 40;  

    //breathing
    private double breathTime = 0;
    private double breathSpeed = 0.016; 
    private int breathAmplitude = 20;

    public Road(GamePanel gp) {
        this.gp = gp;
        this.roadX = gp.SCREEN_WIDTH / 2; 
        this.currentWidth = BASE_WIDTH;
    }

    public void update(int playerSpeed) {
        //scroll vertical
        segmentY += playerSpeed;
        if (segmentY >= 100) { 
            segmentY = 0;
        }

        if (playerSpeed > 0) {
            
            swayTime += swaySpeed;
            swayOffset = (int) (swayAmplitude * Math.sin(swayTime)); 

            breathTime += breathSpeed;
            int widthVariation = (int) (breathAmplitude * Math.sin(breathTime));
            currentWidth = BASE_WIDTH + widthVariation;
        }
    }
    public void draw(Graphics2D g2) {
        int currentCenterX = roadX + swayOffset;

        g2.setColor(Color.GRAY);
        g2.fillRect(currentCenterX - currentWidth / 2, 0, currentWidth, gp.SCREEN_HEIGHT);
        g2.setColor(Color.GREEN.darker());
        g2.fillRect(0, 0, currentCenterX - currentWidth / 2, gp.SCREEN_HEIGHT);
        g2.fillRect(currentCenterX + currentWidth / 2, 0, gp.SCREEN_WIDTH, gp.SCREEN_HEIGHT); 
        g2.setColor(Color.WHITE);
        for (int i = -100; i < gp.SCREEN_HEIGHT; i += 100) {
            int lineY = i + segmentY; 
            g2.fillRect(currentCenterX - 5, lineY, 10, 50); 
        }
    }
    
    public int getCurrentCenter() {
        return roadX + swayOffset;
    }
    
    public int getCurrentWidth() {
        return currentWidth;
    }
}