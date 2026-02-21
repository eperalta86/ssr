package com.speedrace;

import javax.swing.JFrame;

public class GameWindow extends JFrame {

    public GameWindow() {
    	
        setTitle("Super Speed Race V Clone");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        GamePanel gamePanel = new GamePanel();
        add(gamePanel);
        pack();
        
        setLocationRelativeTo(null);
        setVisible(true);
        
        gamePanel.startGameThread();
    }
}
