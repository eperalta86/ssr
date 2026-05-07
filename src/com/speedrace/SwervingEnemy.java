package com.speedrace;

import java.awt.Color;
import java.util.Random;

//Clase enemigo que se mueve todo el tiempo en pantalla independiente que el auto esté en marcha o detenido
public class SwervingEnemy extends EnemyCar {

    int targetOffset;
    int swerveCooldown;
    Random random = new Random();

    public SwervingEnemy(Road road, int laneOffset, double startY, int ownSpeed,
                        Color bodyColor, Color accentColor) {
        super(road, laneOffset, startY, ownSpeed, bodyColor, accentColor);
        targetOffset = laneOffset;
        swerveCooldown = 60 + random.nextInt(120);
    }

    @Override
    public void update(int playerSpeed) {
        super.update(playerSpeed);

        // deriva suave hacia el carril objetivo
        if (laneOffset < targetOffset) laneOffset++;
        else if (laneOffset > targetOffset) laneOffset--;

        // cada cierto tiempo elige un nuevo carril objetivo
        swerveCooldown--;
        if (swerveCooldown <= 0) {
            int laneWidth = road.getRoadWidth() / road.getLaneCount();
            int newLane = random.nextInt(3) - 1; // -1, 0, +1 carril relativo
            targetOffset = newLane * laneWidth;
            swerveCooldown = 90 + random.nextInt(180); // 1.5 - 4.5 s
        }
    }
}
