# Super Speed Race V — Prototipo en Java/Swing

Prototipo educativo del clásico arcade **Super Speed Race V** de Taito (1978), escrito en Java puro con Swing — sin librerías externas, sin sistema de build, sin motor de juego.

El objetivo del proyecto fue aprender los **conceptos centrales del desarrollo de juegos desde el lado del programador** (game loop, fixed timestep, update/draw de entidades, polling de input, colisiones AABB, movimiento relativo a la cámara, física sub-frame, máquina de estados, polimorfismo) sin que un motor los abstraiga.

## Estado: cerrado

El prototipo está **funcionalmente completo y ya no se desarrolla activamente**. La versión "real" se va a hacer en [Godot](https://godotengine.org/), que ya se encarga de las partes que acá se omitieron deliberadamente: pipelines de assets, jerarquía de escenas, señales, sistemas de animación y una capa de física propiamente dicha. Mantener todo eso fuera del código fue una decisión consciente — la idea era *ver* los mecanismos por debajo, no construir un juego pulido en Swing.

## Alcance

Lo que está implementado:

- Game loop a 60 FPS con acumulador de delta-time
- Máquina de estados: título / partida / game-over
- Física sub-frame con aceleración, frenado y coast suaves
- Caja de cambios de dos marchas (corta / larga)
- Choque + recuperación: el auto queda chocado ~2 s en el lugar, después reaparece fuera de la pista a la derecha; el control vuelve de inmediato
- Salir o entrar de la pista dispara un choque; el puntaje y los bonus por adelantar se congelan mientras el auto está fuera de pista
- Extends de tiempo cada 3.000 puntos
- **Zonas heladas**: ciclo fijo 25 s normal / 15 s hielo, dirección lateral con momentum sobre el hielo
- Spawn de enemigos consciente de la velocidad relativa: aparecen adelante si el jugador va más rápido, atrás si va más lento
- Demo de polimorfismo: `SwervingEnemy extends EnemyCar` con `update()` overridden que cambia de carril suavemente

Lo que **no** está implementado a propósito (irá en la versión Godot):

- Sprites / assets de imagen — todo se renderiza con figuras primitivas de `Graphics2D`
- Efectos de sonido / música
- Partículas, animación de wreck, efecto "en llamas"
- Save/load, persistencia de high-scores
- Pistas con bifurcaciones / modo grand-prix

## Cómo correrlo

### Requisitos

- **Java 17 o superior.** Desarrollado y probado con OpenJDK 25 LTS (distribución Temurin, instalada vía [SDKMAN](https://sdkman.io/)).
- Linux, macOS o Windows. En Linux, el pipeline OpenGL de Java2D se activa automáticamente en `Main.main` para evitar el stuttering típico de Swing.

### Desde VS Code (recomendado)

Es como se desarrolló el proyecto de principio a fin.

1. Instalar el **Extension Pack for Java**.
2. Abrir esta carpeta.
3. Abrir `src/com/speedrace/Main.java`.
4. Click en el code-lens **Run** sobre `public static void main(...)`, o <kbd>F5</kbd>.

### Desde la línea de comandos

```bash
# Compilar
javac -d bin src/com/speedrace/*.java

# Ejecutar
java -cp bin com.speedrace.Main
```

## Controles

| Tecla                       | Acción                  |
| --------------------------- | ----------------------- |
| <kbd>W</kbd> / <kbd>↑</kbd> | Acelerar                |
| <kbd>S</kbd> / <kbd>↓</kbd> | Frenar                  |
| <kbd>A</kbd> / <kbd>←</kbd> | Girar a la izquierda    |
| <kbd>D</kbd> / <kbd>→</kbd> | Girar a la derecha      |
| <kbd>Space</kbd>            | Cambio de marcha        |
| <kbd>Enter</kbd>            | Empezar / reiniciar     |
