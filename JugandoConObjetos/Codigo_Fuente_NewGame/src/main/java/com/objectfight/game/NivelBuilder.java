package com.objectfight.game;

import com.objectfight.game.gameobject.Ball;
import com.objectfight.game.gameobject.Player;
import com.objectfight.game.gameobject.Wall;
import java.awt.Color;
import java.awt.Rectangle;

/**
 * Constructor de niveles del juego.
 * Cada nivel tiene una disposición diferente de bloques,
 * más velocidad de pelota y más vidas en los bloques.
 *
 * @author Mejorado por el alumno
 */
public class NivelBuilder {

    // Paleta de colores por fila de bloques
    private static final Color[] COLORES_FILAS = {
        new Color(231, 76, 60),   // Rojo (fila superior)
        new Color(230, 126, 34),  // Naranja
        new Color(241, 196, 15),  // Amarillo
        new Color(39, 174, 96),   // Verde
        new Color(52, 152, 219),  // Azul
        new Color(155, 89, 182),  // Morado
    };

    /**
     * Construye los objetos según el nivel indicado.
     */
    public void construirNivel(int nivel, GameManager manager, Rectangle zona) {
        int offsetX = 0;
        int anchoZona = (int) zona.getWidth();
        int altoZona = (int) zona.getHeight();

        switch (nivel) {
            case 1: construirNivel1(manager, zona, offsetX, anchoZona, altoZona); break;
            case 2: construirNivel2(manager, zona, offsetX, anchoZona, altoZona); break;
            case 3: construirNivel3(manager, zona, offsetX, anchoZona, altoZona); break;
            case 4: construirNivel4(manager, zona, offsetX, anchoZona, altoZona); break;
            case 5: construirNivel5(manager, zona, offsetX, anchoZona, altoZona); break;
            default: construirNivel1(manager, zona, offsetX, anchoZona, altoZona); break;
        }
    }

    private void construirNivel1(GameManager manager, Rectangle zona, int offsetX, int anchoZona, int altoZona) {
        int anchoPaleta = 120;
        int altoPaleta = 100;
        Player jugador = new Player(
                (anchoZona - anchoPaleta) / 2.0,
                altoZona - altoPaleta - 20,
                anchoPaleta, altoPaleta,
                3,
                new Color(52, 152, 219)
        );
        manager.addGameObject(jugador);

        Ball pelota = new Ball(
                anchoZona / 2.0 - 24,
                altoZona / 2.0,
                48, 2.25, -3.0,
                new Color(231, 76, 60)
        );
        manager.addGameObject(pelota);

        construirBloques(manager, zona, 3, 8, 1, 1, 0);
    }

    private void construirNivel2(GameManager manager, Rectangle zona, int offsetX, int anchoZona, int altoZona) {
        int anchoPaleta = 100;
        int altoPaleta = 84;
        Player jugador = new Player(
                (anchoZona - anchoPaleta) / 2.0,
                altoZona - altoPaleta - 20,
                anchoPaleta, altoPaleta,
                3,
                new Color(155, 89, 182)
        );
        manager.addGameObject(jugador);

        Ball pelota1 = new Ball(anchoZona / 2.0 - 30, altoZona / 2.0, 44, 3.0, -3.75, new Color(231, 76, 60));
        Ball pelota2 = new Ball(anchoZona / 2.0 + 30, altoZona / 2.0, 44, -2.625, -4.125, new Color(241, 196, 15));
        manager.addGameObject(pelota1);
        manager.addGameObject(pelota2);

        construirBloques(manager, zona, 4, 9, 2, 1, 0);
    }

    private void construirNivel3(GameManager manager, Rectangle zona, int offsetX, int anchoZona, int altoZona) {
        int anchoPaleta = 90;
        int altoPaleta = 75;
        Player jugador = new Player(
                (anchoZona - anchoPaleta) / 2.0,
                altoZona - altoPaleta - 20,
                anchoPaleta, altoPaleta,
                3,
                new Color(39, 174, 96)
        );
        manager.addGameObject(jugador);

        double[] velX = {3.75, -3.375, 2.625};
        double[] velY = {-4.5, -4.125, -5.25};
        Color[] colores = {new Color(231, 76, 60), new Color(241, 196, 15), new Color(52, 152, 219)};
        for (int i = 0; i < 3; i++) {
            Ball pelota = new Ball(anchoZona / 2.0 - 45 + i * 45, altoZona / 2.0, 40, velX[i], velY[i], colores[i]);
            manager.addGameObject(pelota);
        }

        construirBloques(manager, zona, 4, 10, 3, 1, 20);
    }

    private void construirNivel4(GameManager manager, Rectangle zona, int offsetX, int anchoZona, int altoZona) {
        int anchoPaleta = 80;
        int altoPaleta = 67;
        Player jugador = new Player(
                (anchoZona - anchoPaleta) / 2.0,
                altoZona - altoPaleta - 20,
                anchoPaleta, altoPaleta,
                3,
                new Color(230, 126, 34)
        );
        manager.addGameObject(jugador);

        double[] velX = {4.0, -4.0, 3.0, -3.0};
        double[] velY = {-5.0, -5.0, -6.0, -6.0};
        Color[] colores = {Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN};
        for (int i = 0; i < 4; i++) {
            Ball pelota = new Ball(anchoZona / 2.0 - 24 + (i * 20 - 30), altoZona / 2.0, 40, velX[i], velY[i], colores[i]);
            manager.addGameObject(pelota);
        }

        construirBloques(manager, zona, 4, 11, 4, 1, 25);
    }

    private void construirNivel5(GameManager manager, Rectangle zona, int offsetX, int anchoZona, int altoZona) {
        int anchoPaleta = 70;
        int altoPaleta = 58;
        Player jugador = new Player(
                (anchoZona - anchoPaleta) / 2.0,
                altoZona - altoPaleta - 20,
                anchoPaleta, altoPaleta,
                3,
                new Color(192, 57, 43)
        );
        manager.addGameObject(jugador);

        double[] velX = {4.5, -4.5, 3.5, -3.5, 0.0};
        double[] velY = {-5.5, -5.5, -6.5, -6.5, -7.0};
        Color[] colores = {Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.MAGENTA};
        for (int i = 0; i < 5; i++) {
            Ball pelota = new Ball(anchoZona / 2.0 - 24 + (i * 20 - 40), altoZona / 2.0, 40, velX[i], velY[i], colores[i]);
            manager.addGameObject(pelota);
        }

        construirBloques(manager, zona, 5, 12, 4, 2, 30);
    }

    private static void construirBloques(GameManager manager, Rectangle zona,
            int filas, int columnas, int vidasMaximas, int vidasMinimas, int offsetX) {
        int anchoZona = (int) zona.getWidth();
        int margenLateral = 20 + offsetX;
        int margenSuperior = 30;
        int espacioHorizontal = 6;
        int espacioVertical = 6;

        int anchoBloque = (anchoZona - 2 * margenLateral - (columnas - 1) * espacioHorizontal) / columnas;
        int altoBloque = anchoBloque;

        for (int fila = 0; fila < filas; fila++) {
            int vidas = vidasMinimas;
            if (fila < filas / 2) {
                vidas = vidasMaximas;
            }
            for (int col = 0; col < columnas; col++) {
                double x = margenLateral + col * (anchoBloque + espacioHorizontal);
                double y = margenSuperior + fila * (altoBloque + espacioVertical);
                Color colorBloque = COLORES_FILAS[(int) (Math.random() * COLORES_FILAS.length)];
                Wall bloque = new Wall(x, y, anchoBloque, altoBloque, vidas, colorBloque);
                manager.addGameObject(bloque);
            }
        }
    }
}
