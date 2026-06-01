package com.objectfight.ui;

import com.objectfight.audio.AudioManager;
import com.objectfight.game.GameManager;
import com.objectfight.game.NivelBuilder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Ventana principal del juego ObjectFight Mejorado.
 *
 * Implementa el game loop en un hilo separado (Thread) que actualiza
 * la lógica a 60 FPS de forma constante, y delega el pintado al EDT
 * de Swing mediante SwingUtilities.invokeLater() para evitar errores async.
 *
 * Controles:
 *   ← → Flechas: mover la paleta
 *   ENTER: continuar al siguiente nivel
 *   R: reiniciar el juego
 *   M: activar/desactivar música
 *   ESC: salir
 *
 * @author Mejorado por el alumno
 */
public class JFrameFight extends JFrame {

    // ===================================================
    // CONSTANTES DEL GAME LOOP
    // ===================================================
    /** Frames por segundo objetivo */
    private static final int FPS_OBJETIVO = 60;
    /** Tiempo en nanosegundos entre cada frame */
    private static final long NANOS_POR_FRAME = 1_000_000_000L / FPS_OBJETIVO;

    // ===================================================
    // COMPONENTES
    // ===================================================
    private final GamePanel panelJuego;
    private final GameManager manager;
    private final AudioManager audioManager;

    /** Hilo del game loop */
    private Thread hiloJuego;
    /** Controla si el game loop está activo */
    private volatile boolean juegoActivo = true;

    /** Indica si el panel ya ha sido inicializado con el gameZone correcto */
    private volatile boolean inicializado = false;

    private static final Logger LOGGER = Logger.getLogger(JFrameFight.class.getName());

    /**
     * Constructor principal del JFrame del juego.
     */
    public JFrameFight() {
        // Inicializar los componentes principales
        this.audioManager = new AudioManager();
        this.manager = new GameManager(audioManager);
        this.panelJuego = new GamePanel();

        panelJuego.setManager(manager);

        configurarVentana();
        configurarControles();
        iniciarGameLoop();
    }

    /**
     * Configura la ventana: título, tamaño, fondo, cierre.
     */
    private void configurarVentana() {
        setTitle("ObjectFight Mejorado - Juego de Bloques");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(Color.BLACK);
        add(panelJuego);

        // Ventana de tamaño fijo, siempre encima
        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        setAlwaysOnTop(true);   // asegura que aparece visible
        setVisible(true);
        toFront();              // trae la ventana al frente
        requestFocus();

        // Dar el foco al panel para que escuche el teclado
        panelJuego.requestFocusInWindow();
    }

    /**
     * Configura los listeners de teclado.
     * Las teclas de movimiento se delegan al GameManager.
     * Las de acción (ENTER, R) modifican el estado del juego.
     */
    private void configurarControles() {
        panelJuego.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}

            @Override
            public void keyPressed(KeyEvent e) {
                int tecla = e.getKeyCode();

                switch (tecla) {
                    case KeyEvent.VK_RIGHT:
                        manager.derechaPulsada(true);
                        break;
                    case KeyEvent.VK_LEFT:
                        manager.izquierdaPulsada(true);
                        break;
                    case KeyEvent.VK_UP:
                        if (manager.getEstado() == GameManager.EstadoJuego.MENU_PRINCIPAL) {
                            manager.moverMenu(-1);
                            panelJuego.repaint();
                        }
                        break;
                    case KeyEvent.VK_DOWN:
                        if (manager.getEstado() == GameManager.EstadoJuego.MENU_PRINCIPAL) {
                            manager.moverMenu(1);
                            panelJuego.repaint();
                        }
                        break;
                    case KeyEvent.VK_ENTER:
                        // Empezar juego desde el menú principal
                        if (manager.getEstado() == GameManager.EstadoJuego.MENU_PRINCIPAL) {
                            int opcion = manager.getOpcionMenu();
                            if (opcion == 0) {
                                manager.empezarJuego();
                                inicializarNivel();
                                audioManager.iniciarMusica();
                            } else if (opcion == 1) {
                                boolean nuevoEstado = !audioManager.isAudioActivo();
                                audioManager.setAudioActivo(nuevoEstado);
                                panelJuego.repaint();
                            }
                        }
                        // Avanzar al siguiente nivel si está completado
                        else if (manager.getEstado() == GameManager.EstadoJuego.NIVEL_COMPLETADO) {
                            manager.siguienteNivel();
                            inicializarNivel();
                            audioManager.iniciarMusica();
                        }
                        break;
                    case KeyEvent.VK_SPACE:
                        // Pausar o despausar el juego
                        manager.alternarPausa();
                        panelJuego.repaint(); // Forzar repintado inmediato para mostrar el menú
                        break;
                    case KeyEvent.VK_N:
                        // Saltar nivel (truco)
                        if (manager.getEstado() == GameManager.EstadoJuego.JUGANDO) {
                            manager.saltarNivel();
                        }
                        break;
                    case KeyEvent.VK_R:
                        // Reiniciar el juego
                        if (manager.getEstado() == GameManager.EstadoJuego.GAME_OVER
                                || manager.getEstado() == GameManager.EstadoJuego.GANADO) {
                            manager.reiniciar();
                            inicializarNivel();
                            audioManager.iniciarMusica();
                        }
                        break;
                    case KeyEvent.VK_M:
                        // Activar/desactivar audio
                        boolean nuevoEstado = !audioManager.isAudioActivo();
                        audioManager.setAudioActivo(nuevoEstado);
                        if (nuevoEstado) {
                            audioManager.iniciarMusica();
                        }
                        break;
                    case KeyEvent.VK_ESCAPE:
                        if (manager.getEstado() == GameManager.EstadoJuego.PAUSA) {
                            // Salir al menú principal desde la pausa
                            manager.volverAlMenu();
                            audioManager.detenerMusica();
                            panelJuego.repaint();
                        } else if (manager.getEstado() == GameManager.EstadoJuego.MENU_PRINCIPAL) {
                            // Cerrar el juego solo desde el menú principal
                            cerrarJuego();
                        } else {
                            // Si está jugando u en otro estado, pausamos (o no hace nada)
                            if (manager.getEstado() == GameManager.EstadoJuego.JUGANDO) {
                                manager.alternarPausa();
                                panelJuego.repaint();
                            }
                        }
                        break;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int tecla = e.getKeyCode();
                if (tecla == KeyEvent.VK_RIGHT) {
                    manager.derechaPulsada(false);
                } else if (tecla == KeyEvent.VK_LEFT) {
                    manager.izquierdaPulsada(false);
                }
            }
        });
    }

    /**
     * Inicializa los objetos del nivel actual.
     * Se llama después de que el panel tenga un tamaño válido.
     */
    private void inicializarNivel() {
        int nivel = manager.getNivelActual();
        Rectangle zona = new Rectangle(0, 0, panelJuego.getWidth(), panelJuego.getHeight());
        manager.setGameZone(zona);

        NivelBuilder builder = new NivelBuilder();
        builder.construirNivel(nivel, manager, zona);
        inicializado = true;
    }

    /**
     * Inicia el game loop en un hilo daemon separado.
     *
     * El game loop:
     *  1. Actualiza la lógica (fixedUpdate) en el hilo del juego.
     *  2. Solicita el repintado al EDT de Swing con invokeLater().
     *  3. Duerme el tiempo necesario para mantener los FPS constantes.
     *
     * El uso de invokeLater() garantiza que el pintado siempre ocurre
     * en el EDT de Swing, evitando errores de concurrencia visuales.
     */
    private void iniciarGameLoop() {
        hiloJuego = new Thread(() -> {
            // Esperar a que el panel tenga un tamaño válido
            while (panelJuego.getWidth() == 0 || panelJuego.getHeight() == 0) {
                dormir(50);
            }

            // Inicializar el primer nivel una sola vez (pero sin música en el menú)
            if (!inicializado) {
                inicializarNivel();
            }

            long tiempoAnterior = System.nanoTime();

            // GAME LOOP PRINCIPAL
            while (juegoActivo && !Thread.currentThread().isInterrupted()) {
                long tiempoActual = System.nanoTime();

                // 1. Actualizar la lógica del juego (hilo del juego)
                manager.fixedUpdate();

                // 2. Solicitar repintado al EDT de Swing (thread-safe)
                SwingUtilities.invokeLater(panelJuego::repaint);

                // 3. Controlar el tiempo para mantener FPS constantes
                long tiempoTranscurrido = System.nanoTime() - tiempoActual;
                long tiempoADormir = (NANOS_POR_FRAME - tiempoTranscurrido) / 1_000_000;

                if (tiempoADormir > 1) {
                    dormir(tiempoADormir);
                }

                tiempoAnterior = tiempoActual;
            }
        });

        hiloJuego.setDaemon(true);
        hiloJuego.setName("Hilo-GameLoop");
        hiloJuego.start();
    }

    /**
     * Cierra el juego correctamente, liberando todos los recursos.
     */
    private void cerrarJuego() {
        juegoActivo = false;
        audioManager.cerrar();
        if (hiloJuego != null) {
            hiloJuego.interrupt();
        }
        dispose();
        System.exit(0);
    }

    /**
     * Duerme el hilo actual el tiempo indicado.
     * @param ms Milisegundos a dormir
     */
    private void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
