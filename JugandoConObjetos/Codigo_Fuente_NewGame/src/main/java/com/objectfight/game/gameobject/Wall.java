package com.objectfight.game.gameobject;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.imageio.ImageIO;

/**
 * Bloque/pared que la pelota debe destruir.
 * Tiene un sistema de vidas que hace que el bloque se vaya
 * volviendo más transparente a medida que es golpeado.
 * Ahora dibuja un sprite visual con degradado y efecto de daño.
 *
 * @author Mejorado por el alumno
 */
public class Wall extends GameObject {

    private int vidas;
    private final int vidasMaximas;
    private Color colorBase;
    private Color colorBorde;

    private static Image spriteImage;

    static {
        try {
            spriteImage = ImageIO.read(Wall.class.getResource("/sprites/bloque.png"));
        } catch (Exception e) {
            System.err.println("No se pudo cargar sprite de bloque: " + e.getMessage());
        }
    }

    /**
     * Constructor del bloque.
     * @param x Posición X
     * @param y Posición Y
     * @param width Ancho del bloque
     * @param height Alto del bloque
     * @param vidas Número de golpes que aguanta
     * @param color Color del bloque
     */
    public Wall(double x, double y, double width, double height, int vidas, Color color) {
        super(x, y, width, height);
        this.vidas = vidas;
        this.vidasMaximas = vidas;
        this.colorBase = color;
        this.colorBorde = color.darker().darker();
    }

    @Override
    public boolean paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int px = (int) getX();
        int py = (int) getY();
        int pw = (int) getWidth();
        int ph = (int) getHeight();

        // Calcular la opacidad según las vidas restantes
        float ratio = (float) vidas / (float) vidasMaximas;
        int alpha = Math.max(0, Math.min(255, (int) (ratio * 255)));

        boolean esBloqueRojo = colorBase.equals(new Color(231, 76, 60)) || colorBase.equals(Color.RED);

        if (spriteImage != null) {
            java.awt.Composite originalComposite = g2d.getComposite();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.0f, Math.min(1.0f, ratio))));
            g2d.drawImage(spriteImage, px, py, pw, ph, null);
            
            // Tinte rojo sobre la imagen original
            if (esBloqueRojo) {
                g2d.setColor(new Color(255, 0, 0, 100)); // Rojo translúcido (brillo)
                g2d.fillRoundRect(px, py, pw, ph, 8, 8);
            }
            
            g2d.setComposite(originalComposite);
        } else {
            Color colorActual = new Color(colorBase.getRed(), colorBase.getGreen(), colorBase.getBlue(), alpha);
            Color colorClaro = new Color(
                    Math.min(255, colorBase.getRed() + 60),
                    Math.min(255, colorBase.getGreen() + 60),
                    Math.min(255, colorBase.getBlue() + 60), alpha);

            // Relleno con degradado para aspecto de sprite
            GradientPaint degradado = new GradientPaint(px, py, colorClaro, px, py + ph, colorActual);
            g2d.setPaint(degradado);
            g2d.fillRoundRect(px, py, pw, ph, 8, 8);

            // Borde del bloque
            Color bordeFinal = new Color(colorBorde.getRed(), colorBorde.getGreen(), colorBorde.getBlue(), alpha);
            g2d.setColor(bordeFinal);
            g2d.drawRoundRect(px, py, pw, ph, 8, 8);

            // Línea de brillo superior para efecto 3D
            if (alpha > 50) {
                Color brillo = new Color(255, 255, 255, Math.min(100, alpha / 2));
                g2d.setColor(brillo);
                g2d.drawLine(px + 3, py + 3, px + pw - 3, py + 3);
            }
        }

        // Mostrar número de vidas si el bloque aguanta más de 1 golpe
        if (vidasMaximas > 1 && alpha > 80) {
            g2d.setColor(new Color(255, 255, 255, Math.min(200, alpha)));
            g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
            String texto = String.valueOf(vidas);
            java.awt.FontMetrics fm = g2d.getFontMetrics();
            int tx = px + (pw - fm.stringWidth(texto)) / 2;
            int ty = py + (ph + fm.getAscent()) / 2 - 2;
            g2d.drawString(texto, tx, ty);
        }

        super.paint(g);
        return isAlive();
    }

    @Override
    public boolean isAlive() {
        return vidas > 0;
    }

    /**
     * El bloque ha sido golpeado por la pelota.
     * Resta una vida.
     */
    public void touched() {
        vidas--;
    }

    public int getVidas() { return vidas; }
    public int getVidasMaximas() { return vidasMaximas; }

    public Color getColorBase() { return colorBase; }

    public Color getColorBorde() { return colorBorde; }
    public void setColorBorde(Color colorBorde) { this.colorBorde = colorBorde; }

    @Override
    public String toString() {
        return "Wall [" + (int) getX() + ", " + (int) getY() + ", "
                + (int) getWidth() + ", " + (int) getHeight() + ", vidas=" + vidas + "]";
    }
}
