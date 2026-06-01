package com.objectfight.game.gameobject;

import com.objectfight.game.colliders.Collider;
import com.objectfight.game.colliders.RectangleCollider;
import java.awt.Graphics;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase base abstracta para todos los objetos del juego.
 * Contiene el colisionador y los métodos comunes de posición y pintura.
 * Refactorizada respecto al original para mayor claridad y corrección de bugs.
 *
 * @author Mejorado por el alumno
 */
public abstract class GameObject {

    /** Colisionador rectangular del objeto */
    protected Collider col;

    /**
     * Constructor que inicializa el colisionador con la posición y tamaño dados.
     * @param x Posición X inicial
     * @param y Posición Y inicial
     * @param width Ancho del objeto
     * @param height Alto del objeto
     */
    public GameObject(double x, double y, double width, double height) {
        this.col = new RectangleCollider(x, y, width, height);
    }

    /**
     * Detecta colisiones entre un objeto y una lista de objetos.
     * @param actual El objeto a comprobar
     * @param gameObjects Lista de todos los objetos del juego
     * @return Lista de objetos con los que colisiona 'actual'
     */
    public static List<GameObject> collision(GameObject actual, List<GameObject> gameObjects) {
        List<GameObject> resultado = new ArrayList<>();
        for (GameObject gameObject : gameObjects) {
            if (actual != gameObject && actual.colisiona(gameObject)) {
                resultado.add(gameObject);
            }
        }
        return resultado;
    }

    /**
     * Pinta el objeto en el Graphics proporcionado.
     * @param g El contexto gráfico
     * @return true si el objeto sigue vivo
     */
    public boolean paint(Graphics g) {
        col.paintDebug(g);
        return true;
    }

    /**
     * Comportamiento del objeto en cada tick del juego.
     * @return true si el objeto sigue vivo
     */
    public boolean behaviour() {
        return isAlive();
    }

    /**
     * Indica si el objeto está vivo (debe seguir renderizándose y actualizándose).
     * @return true si está vivo
     */
    public abstract boolean isAlive();

    /**
     * Comprueba si este objeto colisiona con otro.
     * @param otro El otro objeto
     * @return true si hay colisión
     */
    public boolean colisiona(GameObject otro) {
        return this.col.collide(otro.getCollider());
    }

    public Collider getCollider() { return col; }

    public double getX() { return col.getX(); }
    public double getY() { return col.getY(); }
    public double getWidth() { return col.getWidth(); }
    public double getHeight() { return col.getHeight(); }

    public void setX(double x) { col.setX(x); }
    public void setY(double y) { col.setY(y); }
    public void setWidth(double width) { col.setWidth(width); }
    public void setHeight(double height) { col.setHeight(height); }

    public void actualizarPosicion(double x, double y) {
        setX(x);
        setY(y);
    }

    public Point2D getLeft() {
        return new Point2D.Double(getX(), getY() + getHeight() / 2);
    }

    public Point2D getRight() {
        return new Point2D.Double(getX() + getWidth(), getY() + getHeight() / 2);
    }

    public Point2D getBottom() {
        return new Point2D.Double(getX() + getWidth() / 2, getY() + getHeight());
    }

    public Point2D getTop() {
        return new Point2D.Double(getX() + getWidth() / 2, getY());
    }
}
