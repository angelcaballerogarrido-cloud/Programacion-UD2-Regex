package com.objectfight.game.gameobject;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.imageio.ImageIO;

/**
 * El jugador (paleta) que se mueve horizontalmente en la parte inferior de la pantalla.
 * Tiene un sistema de vidas que se reduce al perder la pelota.
 * Se dibuja como un sprite visual con degradado y efecto de brillo.
 *
 * @author Mejorado por el alumno
 */
public class Player extends GameObject {

    private double speedX = 0;
    private final double aceleracion = 6.0;
    private final double velocidadMax = 14.0;
    private int vidas;
    private final int vidasMaximas;
    private Color color;
    private final Color colorBase;

    // Si el jugador se está moviendo a derecha o izquierda
    private boolean moviendoDerecha = false;
    private boolean moviendoIzquierda = false;

    private static Image spriteImage;

    static {
        try {
            spriteImage = ImageIO.read(Player.class.getResource("/sprites/nave.png"));
        } catch (Exception e) {
            System.err.println("No se pudo cargar sprite de jugador: " + e.getMessage());
        }
    }

    /**
     * Constructor del jugador.
     * @param x Posición X inicial
     * @param y Posición Y inicial
     * @param width Ancho de la paleta
     * @param height Alto de la paleta
     * @param vidas Número de vidas iniciales
     * @param color Color de la paleta
     */
    public Player(double x, double y, double width, double height, int vidas, Color color) {
        super(x, y, width, height);
        this.vidas = vidas;
        this.vidasMaximas = vidas;
        this.color = color;
        this.colorBase = color;
    }

    @Override
    public boolean paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int px = (int) getX();
        int py = (int) getY();
        int pw = (int) getWidth();
        int ph = (int) getHeight();

        if (spriteImage != null) {
            g2d.drawImage(spriteImage, px, py, pw, ph, null);
        } else {
            // Sombra
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillRoundRect(px + 4, py + 4, pw, ph, 12, 12);

            // Cuerpo con degradado
            Color colorClaro = new Color(
                    Math.min(255, color.getRed() + 80),
                    Math.min(255, color.getGreen() + 80),
                    Math.min(255, color.getBlue() + 80));
            GradientPaint degradado = new GradientPaint(px, py, colorClaro, px, py + ph, color.darker());
            g2d.setPaint(degradado);
            g2d.fillRoundRect(px, py, pw, ph, 12, 12);

            // Borde exterior
            g2d.setColor(color.darker().darker());
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(px, py, pw, ph, 12, 12);

            // Brillo superior
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.fillRoundRect(px + 4, py + 2, pw - 8, ph / 2, 8, 8);

            // Indicador de dirección (pequeño punto brillante central)
            g2d.setColor(new Color(255, 255, 255, 160));
            g2d.fillOval(px + pw / 2 - 5, py + ph / 2 - 5, 10, 10);
        }

        super.paint(g);
        return isAlive();
    }

    @Override
    public boolean behaviour() {
        // La posición se actualiza mediante updateSpeed desde el GameManager
        setX(getX() + speedX);

        // Fricción para desaceleración suave cuando no se pulsa nada
        if (!moviendoDerecha && !moviendoIzquierda) {
            speedX *= 0.75;
            if (Math.abs(speedX) < 0.5) speedX = 0;
        }
        return isAlive();
    }

    @Override
    public boolean isAlive() {
        return vidas > 0;
    }

    /**
     * Actualiza la velocidad del jugador según las teclas pulsadas.
     * @param derechaPulsada Si se está pulsando la flecha derecha
     * @param izquierdaPulsada Si se está pulsando la flecha izquierda
     */
    public void updateSpeed(boolean derechaPulsada, boolean izquierdaPulsada) {
        this.moviendoDerecha = derechaPulsada;
        this.moviendoIzquierda = izquierdaPulsada;

        if (derechaPulsada) {
            speedX = Math.min(speedX + aceleracion, velocidadMax);
        } else if (izquierdaPulsada) {
            speedX = Math.max(speedX - aceleracion, -velocidadMax);
        }
    }

    /**
     * Mantiene al jugador dentro de los límites del área de juego.
     * @param limiteIzquierdo Borde izquierdo
     * @param limiteDerecho Borde derecho
     */
    public void mantenerEnLimites(double limiteIzquierdo, double limiteDerecho) {
        if (getX() < limiteIzquierdo) {
            setX(limiteIzquierdo);
            speedX = 0;
        }
        if (getX() + getWidth() > limiteDerecho) {
            setX(limiteDerecho - getWidth());
            speedX = 0;
        }
    }

    /**
     * El jugador pierde una vida al caérsele la pelota.
     */
    public void touched() {
        vidas--;
    }

    public int getVidas() { return vidas; }
    public int getVidasMaximas() { return vidasMaximas; }
    public double getSpeedX() { return speedX; }

    @Override
    public String toString() {
        return "Player [" + (int) getX() + ", " + (int) getY()
                + ", vidas=" + vidas + ", vX=" + String.format("%.1f", speedX) + "]";
    }
}
