package com.objectfight.game.colliders;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.geom.Point2D;

/**
 * Implementación rectangular del Collider.
 * Usa un Rectangle de Java AWT para las comprobaciones de intersección.
 * Se ha corregido el bug original donde la posición del collider
 * no coincidía con la posición real del objeto.
 *
 * @author Mejorado por el alumno
 */
public class RectangleCollider implements Collider {

    private double x, y, width, height;
    private Rectangle collisionRect;
    private Color debugColor = Color.RED;

    /**
     * Constructor del colisionador rectangular.
     * @param x Posición X (esquina superior izquierda)
     * @param y Posición Y (esquina superior izquierda)
     * @param width Ancho del colisionador
     * @param height Alto del colisionador
     */
    public RectangleCollider(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        // FIX BUG: Se inicializa el Rectangle con la posición correcta
        this.collisionRect = new Rectangle((int) x, (int) y, (int) width, (int) height);
    }

    @Override
    public void updatePosition(double x, double y) {
        this.x = x;
        this.y = y;
        collisionRect.setLocation((int) x, (int) y);
    }

    @Override
    public boolean collide(Collider collider) {
        // FIX BUG: Se usa intersects con la posición real del otro collider
        boolean intersect = collisionRect.intersects(
                collider.getX(), collider.getY(),
                collider.getWidth(), collider.getHeight());
        debugColor = intersect ? Color.GREEN : Color.MAGENTA;
        return intersect;
    }

    @Override
    public boolean collide(Point2D point) {
        return collisionRect.contains(point);
    }

    @Override
    public double getX() { return x; }

    @Override
    public double getY() { return y; }

    @Override
    public double getWidth() { return width; }

    @Override
    public double getHeight() { return height; }

    @Override
    public void setX(double x) {
        this.x = x;
        collisionRect.setLocation((int) x, (int) y);
    }

    @Override
    public void setY(double y) {
        this.y = y;
        collisionRect.setLocation((int) x, (int) y);
    }

    @Override
    public void setWidth(double width) {
        this.width = width;
        collisionRect.setSize((int) width, (int) height);
    }

    @Override
    public void setHeight(double height) {
        this.height = height;
        collisionRect.setSize((int) width, (int) height);
    }

    @Override
    public void paintDebug(Graphics g) {
        // Descomentar para depurar colisiones:
        /*
        g.setColor(debugColor);
        g.drawRect((int) x, (int) y, (int) width, (int) height);
        */
    }

    @Override
    public void setDebugColor(Color c) {
        this.debugColor = c;
    }

    @Override
    public Point2D getLeft() {
        return new Point2D.Double(x, y + height / 2);
    }

    @Override
    public Point2D getRight() {
        return new Point2D.Double(x + width, y + height / 2);
    }

    @Override
    public Point2D getBottom() {
        return new Point2D.Double(x + width / 2, y + height);
    }

    @Override
    public Point2D getTop() {
        return new Point2D.Double(x + width / 2, y);
    }

    @Override
    public Rectangle getRectangle() {
        return collisionRect;
    }
}
