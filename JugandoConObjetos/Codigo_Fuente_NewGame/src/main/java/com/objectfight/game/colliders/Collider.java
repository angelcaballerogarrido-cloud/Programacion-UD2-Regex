package com.objectfight.game.colliders;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.geom.Point2D;

/**
 * Interfaz que define el comportamiento de un colisionador.
 * Cada GameObject tiene un Collider para detectar colisiones.
 *
 * @author Mejorado por el alumno
 */
public interface Collider {

    /**
     * Comprueba si este collider colisiona con otro.
     * @param collider El otro collider
     * @return true si hay colisión
     */
    boolean collide(Collider collider);

    /**
     * Comprueba si este collider contiene un punto.
     * @param point El punto a comprobar
     * @return true si el punto está dentro
     */
    boolean collide(Point2D point);

    /**
     * Actualiza la posición del collider.
     * @param x Nueva posición X
     * @param y Nueva posición Y
     */
    void updatePosition(double x, double y);

    double getWidth();
    double getHeight();
    double getX();
    double getY();

    void setX(double x);
    void setY(double y);
    void setWidth(double width);
    void setHeight(double height);

    void paintDebug(Graphics g);
    void setDebugColor(Color c);

    Point2D getLeft();
    Point2D getRight();
    Point2D getBottom();
    Point2D getTop();

    Rectangle getRectangle();
}
