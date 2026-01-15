package com.speedrace;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class GamePanel extends JPanel implements Runnable {

    final int SCREEN_WIDTH = 500;
    final int SCREEN_HEIGHT = 600;
    final int FPS = 60;

    Thread gameThread;
    KeyHandler keyH = new KeyHandler(); 
    
    Road road = new Road(this); 
    Player player = new Player(this, keyH, road); 

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        
        this.addKeyListener(keyH);
        this.setFocusable(true); 
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    public void update() {
        road.update(player.speed);
        player.update();
    }

    @Override
    public void paintComponent(Graphics g) {
    	super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        road.draw(g2);
        player.draw(g2);
        
        g2.setColor(Color.WHITE);
        g2.drawString("Velocidad: " + player.speed, 10, 20);

        g2.dispose();
    }
}