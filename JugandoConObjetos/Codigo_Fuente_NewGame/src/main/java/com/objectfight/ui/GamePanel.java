package com.objectfight.ui;

import com.objectfight.game.GameManager;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel de juego donde se renderiza todo el contenido visual.
 * Extiende JPanel y sobreescribe paintComponent para el renderizado.
 * También muestra el HUD (puntuación, vidas, nivel) y las pantallas
 * de nivel completado / game over / victoria.
 *
 * @author Mejorado por el alumno
 */
public class GamePanel extends javax.swing.JPanel {

    private GameManager manager;

    // Fuentes
    private static final Font FUENTE_HUD = new Font("Monospaced", Font.BOLD, 16);
    private static final Font FUENTE_TITULO = new Font("Monospaced", Font.BOLD, 48);
    private static final Font FUENTE_SUBTITULO = new Font("Monospaced", Font.BOLD, 22);
    private static final Font FUENTE_INFO = new Font("Monospaced", Font.PLAIN, 16);

    // Colores del fondo
    private static final Color FONDO_ARRIBA = new Color(15, 20, 40);
    private static final Color FONDO_ABAJO = new Color(5, 10, 25);

    /**
     * Constructor del panel de juego.
     */
    public GamePanel() {
        setDoubleBuffered(true); // Doble buffer para evitar parpadeo
        setBackground(FONDO_ABAJO);
        setFocusable(true);
    }

    public void setManager(GameManager manager) {
        this.manager = manager;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Fondo con degradado oscuro
        GradientPaint fondo = new GradientPaint(0, 0, FONDO_ARRIBA, 0, h, FONDO_ABAJO);
        g2d.setPaint(fondo);
        g2d.fillRect(0, 0, w, h);

        // Línea separadora inferior (zona donde el jugador perderá si la pelota cae)
        g2d.setColor(new Color(255, 80, 80, 80));
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8, 6}, 0));
        g2d.drawLine(0, h - 55, w, h - 55);
        g2d.setStroke(new BasicStroke(1));

        if (manager == null) return;

        // Pintar todos los objetos del juego
        manager.update(g2d);

        // Pintar el HUD (puntuación, vidas, nivel)
        pintarHUD(g2d, w, h);

        // Pantallas de estado
        switch (manager.getEstado()) {
            case MENU_PRINCIPAL:
                pintarMenuPrincipal(g2d, w, h);
                break;
            case PAUSA:
                pintarPantallaEstado(g2d, w, h,
                        "JUEGO PAUSADO",
                        "Pulsa ESPACIO para continuar",
                        "Pulsa ESC para volver al Menú",
                        new Color(0, 0, 0, 180));
                break;
            case NIVEL_COMPLETADO:
                pintarPantallaEstado(g2d, w, h,
                        "¡NIVEL COMPLETADO!",
                        "Nivel " + manager.getNivelActual() + " superado   •   Puntos: " + manager.getPuntos(),
                        "Pulsa ENTER para continuar",
                        new Color(39, 174, 96, 200));
                break;
            case GAME_OVER:
                pintarPantallaEstado(g2d, w, h,
                        "GAME OVER",
                        "Puntuación final: " + manager.getPuntos(),
                        "Pulsa R para reiniciar",
                        new Color(192, 57, 43, 200));
                break;
            case GANADO:
                pintarPantallaEstado(g2d, w, h,
                        "¡¡HAS GANADO!!",
                        "¡Todos los niveles superados!   •   Puntos: " + manager.getPuntos(),
                        "Pulsa R para jugar de nuevo",
                        new Color(155, 89, 182, 200));
                break;
            default:
                break;
        }
    }

    /**
     * Pinta el HUD con la puntuación, vidas y nivel actual.
     */
    private void pintarHUD(Graphics2D g2d, int w, int h) {
        // Fondo semitransparente del HUD
        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.fillRect(0, h - 50, w, 50);

        g2d.setFont(FUENTE_HUD);

        // Puntos (izquierda)
        g2d.setColor(new Color(241, 196, 15));
        g2d.drawString("PUNTOS: " + manager.getPuntos(), 20, h - 20);

        // Nivel (centro)
        String textoNivel = "NIVEL " + manager.getNivelActual() + "/" + GameManager.MAX_NIVELES;
        FontMetrics fm = g2d.getFontMetrics();
        int anchoTexto = fm.stringWidth(textoNivel);
        g2d.setColor(new Color(52, 152, 219));
        g2d.drawString(textoNivel, w / 2 - anchoTexto / 2, h - 20);

        // Vidas (derecha) - dibuja corazones
        int vidas = manager.getVidasJugador();
        g2d.setColor(new Color(231, 76, 60));
        String textoVidas = "VIDAS: ";
        int xVidas = w - 180;
        g2d.drawString(textoVidas, xVidas, h - 20);
        xVidas += fm.stringWidth(textoVidas) + 5;
        for (int i = 0; i < vidas; i++) {
            dibujarCorazon(g2d, xVidas + i * 22, h - 34, 16);
        }

        // Bloques restantes (pequeño, arriba a la derecha)
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g2d.setColor(new Color(150, 150, 150));
        g2d.drawString("Bloques: " + manager.getContadorBloques(), w - 120, 20);
        
        // Controles de pausa/skip (pequeño, arriba a la izquierda)
        g2d.drawString("Pausa: ESPACIO | Saltar Nivel: N", 20, 20);
    }

    /**
     * Dibuja un corazón simple en la posición dada.
     */
    private void dibujarCorazon(Graphics2D g2d, int x, int y, int size) {
        int[] puntosX = {
            x + size / 2, x + size, x + size,
            x + size / 2, x, x
        };
        int[] puntosY = {
            y + size, y + size * 3 / 4, y + size / 3,
            y + size * 2 / 3, y + size / 3, y + size * 3 / 4
        };
        g2d.setColor(new Color(231, 76, 60));
        g2d.fillOval(x, y + size / 3, size / 2, size / 2);
        g2d.fillOval(x + size / 2, y + size / 3, size / 2, size / 2);
        int[] triX = {x, x + size, x + size / 2};
        int[] triY = {y + size * 2 / 3, y + size * 2 / 3, y + size + size / 4};
        g2d.fillPolygon(triX, triY, 3);
    }

    /**
     * Pinta el menú principal con opciones seleccionables.
     */
    private void pintarMenuPrincipal(Graphics2D g2d, int w, int h) {
        g2d.setColor(new Color(15, 20, 40, 220));
        g2d.fillRect(0, 0, w, h);

        g2d.setFont(new Font("Monospaced", Font.BOLD, 48));
        g2d.setColor(Color.WHITE);
        String titulo = "TRALALERO BALL";
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(titulo, (w - fm.stringWidth(titulo)) / 2, h / 2 - 80);

        int opcionSeleccionada = manager.getOpcionMenu();
        String estadoMusica = manager.getAudioManager().isAudioActivo() ? "Música: SÍ" : "Música: NO";
        String[] opciones = {"Empezar Juego", estadoMusica};
        
        g2d.setFont(new Font("Monospaced", Font.BOLD, 20));
        fm = g2d.getFontMetrics();
        
        for (int i = 0; i < opciones.length; i++) {
            int rectW = 350;
            int rectH = 50;
            int rectX = (w - rectW) / 2;
            int rectY = h / 2 - 20 + i * 70;
            
            if (i == opcionSeleccionada) {
                g2d.setColor(new Color(52, 152, 219, 200)); // Seleccionado
            } else {
                g2d.setColor(new Color(255, 255, 255, 50)); // No seleccionado
            }
            g2d.fillRoundRect(rectX, rectY, rectW, rectH, 15, 15);
            g2d.setColor(Color.WHITE);
            g2d.drawRoundRect(rectX, rectY, rectW, rectH, 15, 15);
            
            g2d.drawString(opciones[i], (w - fm.stringWidth(opciones[i])) / 2, rectY + 32);
        }
    }

    /**
     * Pinta una pantalla semitransparente con un mensaje central.
     * Útil para game over, nivel completado, etc.
     */
    private void pintarPantallaEstado(Graphics2D g2d, int w, int h,
            String titulo, String subtitulo, String instruccion, Color colorFondo) {

        // Fondo semitransparente
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
        g2d.setColor(colorFondo);
        g2d.fillRect(0, 0, w, h);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        // Panel central
        int panelW = Math.min(780, w - 60);
        int panelH = 220;
        int panelX = (w - panelW) / 2;
        int panelY = (h - panelH) / 2;

        g2d.setColor(new Color(10, 10, 30, 230));
        g2d.fill(new RoundRectangle2D.Double(panelX, panelY, panelW, panelH, 20, 20));
        g2d.setColor(new Color(255, 255, 255, 80));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(new RoundRectangle2D.Double(panelX, panelY, panelW, panelH, 20, 20));

        // Título
        g2d.setFont(FUENTE_TITULO);
        g2d.setColor(Color.WHITE);
        FontMetrics fm = g2d.getFontMetrics();
        int tx = (w - fm.stringWidth(titulo)) / 2;
        g2d.drawString(titulo, tx, panelY + 75);

        // Subtítulo
        g2d.setFont(FUENTE_SUBTITULO);
        g2d.setColor(new Color(220, 220, 220));
        fm = g2d.getFontMetrics();
        tx = (w - fm.stringWidth(subtitulo)) / 2;
        g2d.drawString(subtitulo, tx, panelY + 130);

        // Instrucción
        g2d.setFont(FUENTE_INFO);
        g2d.setColor(new Color(180, 180, 180));
        fm = g2d.getFontMetrics();
        tx = (w - fm.stringWidth(instruccion)) / 2;
        g2d.drawString(instruccion, tx, panelY + 175);
    }
}
