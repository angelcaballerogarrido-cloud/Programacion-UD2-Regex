package com.objectfight.game.gameobject;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import javax.imageio.ImageIO;

/**
 * La pelota del juego que rebota por el escenario y destruye bloques.
 * Se ha mejorado el sistema de rebote para evitar bugs de velocidad,
 * y se dibuja como un sprite circular con efecto de iluminación.
 *
 * @author Mejorado por el alumno
 */
public class Ball extends GameObject {

    private double speedX;
    private double speedY;
    private Color color;

    private static Image spriteImage;

    static {
        try {
            spriteImage = ImageIO.read(Ball.class.getResource("/sprites/pelota.png"));
        } catch (Exception e) {
            System.err.println("No se pudo cargar sprite de pelota: " + e.getMessage());
        }
    }

    // Velocidad máxima para evitar que la pelota se acelere sin control
    private static final double MAX_SPEED = 15.0;

    /**
     * Constructor de la pelota.
     * @param x Posición X inicial
     * @param y Posición Y inicial
     * @param size Tamaño (diámetro) de la pelota
     * @param speedX Velocidad horizontal inicial
     * @param speedY Velocidad vertical inicial
     * @param color Color de la pelota
     */
    public Ball(double x, double y, double size, double speedX, double speedY, Color color) {
        super(x, y, size, size);
        this.color = color;

        // Limitar la magnitud de la velocidad en el rango [3.5, 4.5] px/frame
        double magnitud = Math.sqrt(speedX * speedX + speedY * speedY);
        if (magnitud == 0) {
            this.speedX = 2.5;
            this.speedY = -2.5;
            magnitud = Math.sqrt(this.speedX * this.speedX + this.speedY * this.speedY);
        }

        double targetMag = magnitud;
        if (magnitud < 3.5) {
            targetMag = 3.5;
        } else if (magnitud > 4.5) {
            targetMag = 4.5;
        }

        this.speedX = (speedX / magnitud) * targetMag;
        this.speedY = (speedY / magnitud) * targetMag;
    }

    @Override
    public boolean paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int px = (int) getX();
        int py = (int) getY();
        int size = (int) getWidth();

        if (spriteImage != null) {
            g2d.drawImage(spriteImage, px, py, size, size, null);
        } else {
            // Sombra de la pelota
            g2d.setColor(new Color(0, 0, 0, 60));
            g2d.fillOval(px + 3, py + 3, size, size);

            // Degradado radial para efecto de esfera 3D
            float[] fracciones = {0.0f, 0.5f, 1.0f};
            Color[] colores = {
                color.brighter().brighter(),
                color,
                color.darker().darker()
            };
            try {
                RadialGradientPaint degradado = new RadialGradientPaint(
                        px + size * 0.35f, py + size * 0.35f,
                        size * 0.65f, fracciones, colores);
                g2d.setPaint(degradado);
            } catch (Exception e) {
                g2d.setColor(color);
            }
            g2d.fillOval(px, py, size, size);

            // Brillo superior izquierdo
            g2d.setColor(new Color(255, 255, 255, 120));
            g2d.fillOval(px + size / 5, py + size / 6, size / 4, size / 5);
        }

        super.paint(g);
        return isAlive();
    }

    @Override
    public boolean behaviour() {
        // Mueve la pelota en cada tick del juego
        setX(getX() + speedX);
        setY(getY() + speedY);
        return isAlive();
    }

    @Override
    public boolean isAlive() {
        // La pelota siempre está viva; el GameManager decide cuándo quitarla
        return true;
    }

    /**
     * Hace que la pelota rebote al colisionar con otro objeto.
     * Determina la dirección de rebote según el lado de impacto.
     * @param otro El objeto con el que colisiona
     * @return true si el rebote fue vertical (para ajustar velocidad con el jugador)
     */
    public boolean goAway(GameObject otro) {
        double ballCentroX = getX() + getWidth() / 2;
        double ballCentroY = getY() + getHeight() / 2;

        double otroCentroX = otro.getX() + otro.getWidth() / 2;
        double otroCentroY = otro.getY() + otro.getHeight() / 2;

        double dx = ballCentroX - otroCentroX;
        double dy = ballCentroY - otroCentroY;

        // FIX BUG: Determinar si el golpe es más horizontal o vertical
        // comparando la distancia relativa con las dimensiones del objeto
        double ancho = (getWidth() + otro.getWidth()) / 2.0;
        double alto = (getHeight() + otro.getHeight()) / 2.0;

        if (Math.abs(dx / ancho) > Math.abs(dy / alto)) {
            // Colisión lateral
            speedX = (dx > 0) ? Math.abs(speedX) : -Math.abs(speedX);
            return false;
        } else {
            // Colisión arriba/abajo
            speedY = (dy > 0) ? Math.abs(speedY) : -Math.abs(speedY);
            return true;
        }
    }

    /**
     * Limita la velocidad máxima de la pelota para evitar bugs.
     */
    public void limitarVelocidad() {
        if (speedX > MAX_SPEED) speedX = MAX_SPEED;
        if (speedX < -MAX_SPEED) speedX = -MAX_SPEED;
        if (speedY > MAX_SPEED) speedY = MAX_SPEED;
        if (speedY < -MAX_SPEED) speedY = -MAX_SPEED;
    }

    public double getSpeedX() { return speedX; }
    public double getSpeedY() { return speedY; }
    public void setSpeedX(double speedX) { this.speedX = speedX; }
    public void setSpeedY(double speedY) { this.speedY = speedY; }

    @Override
    public String toString() {
        return "Ball [" + (int) getX() + ", " + (int) getY()
                + ", vX=" + String.format("%.1f", speedX)
                + ", vY=" + String.format("%.1f", speedY) + "]";
    }
}
