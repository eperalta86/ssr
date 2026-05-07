package com.speedrace;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GamePanel extends JPanel implements Runnable {

    final int SCREEN_WIDTH = 500;
    final int SCREEN_HEIGHT = 600;
    final int FPS = 60;

    // estados
    static final int STATE_TITLE = 0;
    static final int STATE_PLAYING = 1;
    static final int STATE_GAME_OVER = 2;
    int gameState = STATE_TITLE;

    Thread gameThread;
    KeyHandler keyH = new KeyHandler();
    Road road = new Road(this);
    Player player = new Player(this, keyH, road);
    Random random = new Random();

    // enemigos
    ArrayList<EnemyCar> enemies = new ArrayList<>();
    int spawnTimer = 0;
    int spawnInterval = 90;

    // Tiempo y puntuacion
    int gameTime = 75 * 60;
    int score = 0;
    int distance = 0;
    int lastExtend = 0;
    int extendDisplay = 0;

    // UI
    int blinkTimer = 0;
    boolean enterPrevious = false;

    // slip zones (zonas de hielo) — ciclo fijo
    boolean inSlipZone = false;
    int slipZoneTimer = 0;
    static final int SLIP_DURATION = 15 * 60;    // 15 segundos de hielo
    static final int NORMAL_DURATION = 25 * 60;  // 25 segundos de carretera normal

    // colores de autos enemigos
    Color[][] carColors = {
        {Color.WHITE, Color.LIGHT_GRAY},
        {Color.CYAN, new Color(0, 100, 180)},
        {new Color(255, 200, 0), new Color(180, 140, 0)},
        {new Color(180, 180, 180), new Color(120, 120, 120)},
        {new Color(255, 120, 255), new Color(180, 60, 180)},
    };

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
        double drawInterval = 1000000000.0 / FPS;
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
            } else {
                try { Thread.sleep(1); } catch (InterruptedException ignored) {}
            }
        }
    }

    public void update() {
        blinkTimer++;
        boolean enterTrigger = keyH.enterPressed && !enterPrevious;
        enterPrevious = keyH.enterPressed;

        if (extendDisplay > 0) extendDisplay--;

        switch (gameState) {
            case STATE_TITLE:
                road.update(5);
                if (enterTrigger) startGame();
                break;
            case STATE_PLAYING:
                updatePlaying();
                break;
            case STATE_GAME_OVER:
                if (enterTrigger) gameState = STATE_TITLE;
                break;
        }
    }

    private void startGame() {
        gameState = STATE_PLAYING;
        road.reset();
        player.road = road;
        player.setDefaultValues();
        enemies.clear();
        score = 0;
        distance = 0;
        gameTime = 75 * 60;
        spawnTimer = 0;
        lastExtend = 0;
        extendDisplay = 0;
        inSlipZone = false;
        slipZoneTimer = NORMAL_DURATION;
    }

    private void updatePlaying() {
        road.update(player.speed);
        player.update();

        // temporizador
        if (!player.crashed) {
            gameTime--;
        }
        if (gameTime <= 0) {
            gameTime = 0;
            gameState = STATE_GAME_OVER;
            return;
        }

        // distancia y puntuacion (solo cuenta cuando esta en la carretera)
        if (player.isOnRoad()) {
            distance += player.speed;
            score = distance / 10;
        }

        // extend time cada 3000 puntos
        if (score / 3000 > lastExtend) {
            lastExtend = score / 3000;
            gameTime += 10 * 60;
            extendDisplay = 90;
        }

        // slip zones (hielo): ciclo fijo (25s normal / 15s hielo)
        slipZoneTimer--;
        if (slipZoneTimer <= 0) {
            inSlipZone = !inSlipZone;
            slipZoneTimer = inSlipZone ? SLIP_DURATION : NORMAL_DURATION;
        }

        // spawn enemigos
        spawnTimer++;
        int currentInterval = Math.max(30, spawnInterval - score / 50);
        if (spawnTimer >= currentInterval) {
            spawnEnemy();
            spawnTimer = 0;
        }

        // update enemigos
        Iterator<EnemyCar> it = enemies.iterator();
        while (it.hasNext()) {
            EnemyCar e = it.next();
            e.update(player.speed);

            if (!e.passed && e.y > player.y + player.height) {
                e.passed = true;
                if (player.isOnRoad()) score += 10;
            }

            if (e.isOffScreen(SCREEN_HEIGHT)) {
                it.remove();
            }
        }

        // Colisiones con enemigos
        if (!player.crashed) {
            java.awt.Rectangle playerRect = player.getCollisionRect();
            for (EnemyCar e : enemies) {
                if (playerRect.intersects(e.getCollisionRect())) {
                    player.crash();
                    break;
                }
            }
        }
    }

    private void spawnEnemy() {
        int laneWidth = road.getRoadWidth() / road.getLaneCount();
        int lane = random.nextInt(road.getLaneCount());
        int laneOffset = (lane - 1) * laneWidth;
        laneOffset += random.nextInt(21) - 10;

        int enemySpeed = 3 + random.nextInt(6);
        Color[] colors = carColors[random.nextInt(carColors.length)];

        // Si el jugador es mas rapido, spawnea arriba (lo alcanza); si no, abajo (lo pasan)
        double startY = (player.speed > enemySpeed) ? -80 : SCREEN_HEIGHT + 80;

        // 50% chance de comportamiento swerving (cambia de carril)
        EnemyCar enemy = random.nextBoolean()
            ? new SwervingEnemy(road, laneOffset, startY, enemySpeed, colors[0], colors[1])
            : new EnemyCar(road, laneOffset, startY, enemySpeed, colors[0], colors[1]);

        // Si nace abajo, ya esta "pasado" - no debe dar puntos cuando se aleja
        if (startY > 0) enemy.passed = true;

        enemies.add(enemy);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        switch (gameState) {
            case STATE_TITLE:
                drawTitle(g2);
                break;
            case STATE_PLAYING:
                drawPlaying(g2);
                break;
            case STATE_GAME_OVER:
                drawPlaying(g2);
                drawGameOver(g2);
                break;
        }

        g2.dispose();
    }

    private void drawTitle(Graphics2D g2) {
        road.draw(g2);

        // overlay oscuro
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // titulo
        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Monospaced", Font.BOLD, 32));
        drawCentered(g2, "SUPER SPEED", 180);
        drawCentered(g2, "RACE V", 220);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        drawCentered(g2, "TAITO 1978 - CLONE", 260);

        // parpadeo ENTER
        if ((blinkTimer / 30) % 2 == 0) {
            g2.setColor(Color.GREEN);
            g2.setFont(new Font("Monospaced", Font.BOLD, 20));
            drawCentered(g2, "PRESS ENTER", 380);
        }

        // controles
        g2.setColor(Color.GRAY);
        g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
        drawCentered(g2, "UP/W - Acelerar", 440);
        drawCentered(g2, "DOWN/S - Frenar", 460);
        drawCentered(g2, "LEFT/RIGHT - Mover", 480);
        drawCentered(g2, "SPACE - Cambiar marcha", 500);
    }

    private void drawPlaying(Graphics2D g2) {
        road.draw(g2);

        for (EnemyCar e : enemies) {
            e.draw(g2);
        }

        player.draw(g2);
        drawHUD(g2);

        // mostrar EXTEND TIME
        if (extendDisplay > 0) {
            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Monospaced", Font.BOLD, 28));
            drawCentered(g2, "EXTEND TIME!", SCREEN_HEIGHT / 2 - 50);
        }
    }

    private void drawHUD(Graphics2D g2) {
        // barra superior
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, SCREEN_WIDTH, 40);

        g2.setFont(new Font("Monospaced", Font.BOLD, 16));

        // score
        g2.setColor(Color.WHITE);
        g2.drawString("SCORE:" + String.format("%06d", score), 10, 26);

        // tiempo
        int seconds = Math.max(0, gameTime / 60);
        g2.setColor(seconds <= 10 ? Color.RED : Color.GREEN);
        g2.drawString("TIME:" + String.format("%02d", seconds), 195, 26);

        // velocidad
        g2.setColor(Color.CYAN);
        g2.drawString("SPD:" + String.format("%02d", player.speed), 310, 26);

        // marcha
        g2.setColor(player.highGear ? Color.YELLOW : Color.WHITE);
        g2.drawString(player.highGear ? "GEAR:HI" : "GEAR:LO", 410, 26);

        // barra de velocidad lateral
        int barX = SCREEN_WIDTH - 25;
        int barH = 200;
        int barY = SCREEN_HEIGHT - barH - 20;

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(barX - 5, barY - 5, 20, barH + 10);

        int maxSpd = player.highGear ? player.maxSpeedHigh : player.maxSpeedLow;
        int filled = maxSpd > 0 ? (int) ((double) player.speed / maxSpd * barH) : 0;

        if (player.speed >= maxSpd) g2.setColor(Color.RED);
        else if (player.speed > maxSpd * 0.8) g2.setColor(Color.YELLOW);
        else g2.setColor(Color.GREEN);

        g2.fillRect(barX - 2, barY + barH - filled, 14, filled);
        g2.setColor(Color.WHITE);
        g2.drawRect(barX - 3, barY - 1, 16, barH + 2);
    }

    private void drawGameOver(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        g2.setColor(Color.RED);
        g2.setFont(new Font("Monospaced", Font.BOLD, 40));
        drawCentered(g2, "GAME OVER", 240);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 24));
        drawCentered(g2, "SCORE: " + String.format("%06d", score), 300);

        if ((blinkTimer / 30) % 2 == 0) {
            g2.setColor(Color.GREEN);
            g2.setFont(new Font("Monospaced", Font.BOLD, 18));
            drawCentered(g2, "PRESS ENTER", 400);
        }
    }

    private void drawCentered(Graphics2D g2, String text, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (SCREEN_WIDTH - fm.stringWidth(text)) / 2, y);
    }
}
