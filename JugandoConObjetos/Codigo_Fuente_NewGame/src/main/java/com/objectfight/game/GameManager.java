package com.objectfight.game;

import com.objectfight.audio.AudioManager;
import com.objectfight.game.gameobject.Ball;
import com.objectfight.game.gameobject.GameObject;
import com.objectfight.game.gameobject.Player;
import com.objectfight.game.gameobject.Wall;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor principal del juego.
 * Controla todos los GameObjects, la física, las colisiones,
 * el sistema de puntuación, vidas y niveles.
 *
 * Usa sincronización (synchronized) para evitar errores async
 * entre el hilo del game loop y el hilo del Swing EDT.
 *
 * @author Mejorado por el alumno
 */
public class GameManager {

    // ===================================================
    // ESTADO DEL JUEGO
    // ===================================================
    public enum EstadoJuego { MENU_PRINCIPAL, JUGANDO, PAUSA, NIVEL_COMPLETADO, GAME_OVER, GANADO }

    /** Lista de objetos del juego. Acceso sincronizado para evitar ConcurrentModificationException */
    private final List<GameObject> gameObjects;

    /** Área total del juego (ancho y alto de la ventana) */
    private Rectangle gameZone;

    /** Puntuación del jugador */
    private int puntos = 0;

    /** Nivel actual */
    private int nivelActual = 1;

    /** Número máximo de niveles */
    public static final int MAX_NIVELES = 5;

    /** Estado actual del juego */
    private EstadoJuego estado = EstadoJuego.MENU_PRINCIPAL;

    // ===================================================
    // CONTROLES
    // ===================================================
    private volatile boolean derechaPulsada = false;
    private volatile boolean izquierdaPulsada = false;

    // ===================================================
    // CONTADORES (calculados en fixedUpdate, leídos desde la UI)
    // ===================================================
    private int contadorJugadores = 0;
    private int contadorBloques = 0;
    private int contadorPelotas = 0;

    // ===================================================
    // SPAWNER
    // ===================================================
    private final List<Long> tiemposMuertePelotas = new ArrayList<>();

    // ===================================================
    // AUDIO
    // ===================================================
    private final AudioManager audioManager;

    /** Opción seleccionada en el menú principal */
    private int opcionMenu = 0; // 0 = Empezar, 1 = Activar/Desactivar Música

    /**
     * Constructor del GameManager.
     * @param audioManager El gestor de audio compartido
     */
    public GameManager(AudioManager audioManager) {
        this.gameObjects = new ArrayList<>();
        this.audioManager = audioManager;
    }

    // ===================================================
    // ACTUALIZACIÓN: PINTADO (llamado desde Swing EDT)
    // ===================================================

    /**
     * Pinta todos los objetos del juego.
     * Sincronizado para evitar que el hilo del juego modifique la lista
     * mientras se está pintando.
     * @param g El contexto gráfico
     */
    public synchronized void update(Graphics g) {
        for (GameObject obj : gameObjects) {
            obj.paint(g);
        }
    }

    // ===================================================
    // ACTUALIZACIÓN: LÓGICA (llamado desde el game loop en hilo separado)
    // ===================================================

    /**
     * Actualiza la lógica del juego: movimiento, colisiones, bounds.
     * Sincronizado para proteger la lista de gameObjects frente a
     * accesos concurrentes desde el hilo de pintado.
     */
    public synchronized void fixedUpdate() {
        if (estado != EstadoJuego.JUGANDO) return;

        List<Player> jugadores = new ArrayList<>();
        contadorJugadores = 0;
        contadorBloques = 0;
        contadorPelotas = 0;
        
        List<Ball> pelotasNuevas = new ArrayList<>();

        // Iterar en reversa para poder eliminar elementos sin problemas de índice
        for (int i = gameObjects.size() - 1; i >= 0; i--) {
            GameObject actual = gameObjects.get(i);

            // Ejecutar el comportamiento del objeto (movimiento)
            actual.behaviour();

            // Detectar colisiones con otros objetos
            List<GameObject> colisiones = GameObject.collision(actual, gameObjects);
            boolean dentroLimites = resolverColision(actual, colisiones);

            if (!dentroLimites && actual instanceof Ball) {
                gameObjects.remove(i);
                if (nivelActual >= 2) {
                    tiemposMuertePelotas.add(System.currentTimeMillis());
                }
                continue; // La pelota ha caído, no la contamos y pasamos al siguiente
            }

            // Mantener al jugador dentro de los límites
            if (actual instanceof Player && gameZone != null) {
                Player jugador = (Player) actual;
                jugador.updateSpeed(derechaPulsada, izquierdaPulsada);
                jugador.mantenerEnLimites(0, gameZone.getWidth());
                jugadores.add(jugador);
                contadorJugadores++;
            }

            // Eliminar objetos muertos
            if (!actual.isAlive()) {
                if (actual instanceof Wall) {
                    Wall muro = (Wall) actual;
                    Color colorMuro = muro.getColorBase();
                    if (colorMuro.equals(new Color(231, 76, 60)) || colorMuro.equals(Color.RED)) {
                        // Soltar patapines correspondientes al nivel
                        for (int k = 0; k < nivelActual; k++) {
                            double velBase = 2.25 + (nivelActual - 1) * 0.75;
                            double offsetX = (k - (nivelActual - 1) / 2.0) * 15;
                            double dirX = (Math.random() > 0.5) ? 1 : -1;
                            
                            Ball nuevaPelota = new Ball(
                                    muro.getX() + muro.getWidth() / 2.0 - 24 + offsetX,
                                    muro.getY() + muro.getHeight() / 2.0,
                                    48,
                                    velBase * dirX * 0.8,
                                    (velBase + 0.75) * 0.8,
                                    new Color(231, 76, 60)
                            );
                            pelotasNuevas.add(nuevaPelota);
                        }
                    }
                }
                gameObjects.remove(i);
            } else if (actual instanceof Wall) {
                contadorBloques++;
            } else if (actual instanceof Ball) {
                contadorPelotas++;
            }
        }
        
        // Añadir pelotas soltadas por los bloques rojos
        if (!pelotasNuevas.isEmpty()) {
            gameObjects.addAll(pelotasNuevas);
            contadorPelotas += pelotasNuevas.size();
        }

        // Respawn de pelotas individuales muertas en nv 2 y 3 (esperan 2.5 segundos)
        if (nivelActual >= 2 && estado == EstadoJuego.JUGANDO) {
            long tiempoActual = System.currentTimeMillis();
            for (int i = tiemposMuertePelotas.size() - 1; i >= 0; i--) {
                if (tiempoActual - tiemposMuertePelotas.get(i) >= 2500) {
                    if (contadorPelotas < nivelActual) {
                        spawnUnaPelota(); // Llama al método que spawnea 1 pelota central
                    }
                    tiemposMuertePelotas.remove(i);
                }
            }
        }

        // Si NO quedan pelotas en el nivel, el jugador pierde una vida
        if (contadorPelotas == 0 && !jugadores.isEmpty() && contadorBloques > 0) {
            for (Player jugador : jugadores) {
                jugador.touched();
                audioManager.reproducirPerdidaVida();
            }
            tiemposMuertePelotas.clear(); // Limpiar respawns pendientes para no solapar

            // Añadir las pelotas correspondientes al nivel si aún quedan vidas
            if (jugadores.get(0).isAlive()) {
                reposicionarPelotasNivel();
            }
        }

        // Comprobar condiciones de fin de juego o nivel completado
        actualizarEstado();
    }

    /**
     * Resuelve las colisiones de un objeto con otros objetos.
     * @param actual El objeto actual
     * @param colisiones Lista de objetos con los que colisiona
     * @return true si la pelota sigue dentro del área de juego
     */
    private boolean resolverColision(GameObject actual, List<GameObject> colisiones) {
        boolean dentro = true;

        if (actual instanceof Ball) {
            Ball pelota = (Ball) actual;

            for (GameObject otro : colisiones) {
                if (otro instanceof Wall) {
                    Wall bloque = (Wall) otro;
                    bloque.touched();
                    puntos += 10 * nivelActual; // Más puntos en niveles avanzados
                    pelota.goAway(bloque);
                    audioManager.reproducirGolpeBloque();

                } else if (otro instanceof Player) {
                    Player jugador = (Player) otro;
                    boolean rebojoVertical = pelota.goAway(jugador);
                    if (rebojoVertical) {
                        // Calcular el punto de impacto relativo en la paleta (-1.0 a 1.0)
                        double ballCentroX = pelota.getX() + pelota.getWidth() / 2.0;
                        double jugadorCentroX = jugador.getX() + jugador.getWidth() / 2.0;
                        double posicionRelativa = (ballCentroX - jugadorCentroX) / (jugador.getWidth() / 2.0);

                        if (posicionRelativa < -1.0) posicionRelativa = -1.0;
                        if (posicionRelativa > 1.0) posicionRelativa = 1.0;

                        // Obtener la magnitud actual de la velocidad de la pelota
                        double magnitud = Math.sqrt(pelota.getSpeedX() * pelota.getSpeedX() + pelota.getSpeedY() * pelota.getSpeedY());

                        // Definir el nuevo ángulo de rebote en X (maximizando al 80% de la magnitud)
                        double maxAngleFactor = 0.8;
                        double nuevaVelX = posicionRelativa * (magnitud * maxAngleFactor);

                        // Calcular la nueva velocidad en Y para conservar la magnitud de velocidad exacta
                        double nuevaVelY = -Math.sqrt(magnitud * magnitud - nuevaVelX * nuevaVelX);

                        pelota.setSpeedX(nuevaVelX);
                        pelota.setSpeedY(nuevaVelY);
                    }
                    audioManager.reproducirGolpePaleta();
                }
            }

            // Comprobar si la pelota está fuera de los límites del área
            dentro = comprobarPelotaEnLimites(pelota);
        }

        return dentro;
    }

    /**
     * Comprueba si la pelota está dentro del área de juego y hace rebotar.
     * FIX BUG: Se corrige la lógica de bounds del original.
     * @param pelota La pelota a comprobar
     * @return true si está dentro (no cayó por abajo)
     */
    private boolean comprobarPelotaEnLimites(Ball pelota) {
        if (gameZone == null) return true;

        boolean dentro = true;
        double px = pelota.getX();
        double py = pelota.getY();
        double pw = pelota.getWidth();
        double ph = pelota.getHeight();
        double zw = gameZone.getWidth();
        double zh = gameZone.getHeight();

        // Rebote en borde izquierdo
        if (px < 0) {
            pelota.setX(0);
            if (pelota.getSpeedX() < 0) {
                pelota.setSpeedX(-pelota.getSpeedX());
                audioManager.reproducirRebotePared();
            }
        }

        // Rebote en borde derecho
        if (px + pw > zw) {
            pelota.setX(zw - pw);
            if (pelota.getSpeedX() > 0) {
                pelota.setSpeedX(-pelota.getSpeedX());
                audioManager.reproducirRebotePared();
            }
        }

        // Rebote en borde superior
        if (py < 0) {
            pelota.setY(0);
            if (pelota.getSpeedY() < 0) {
                pelota.setSpeedY(-pelota.getSpeedY());
                audioManager.reproducirRebotePared();
            }
        }

        // Salida por abajo
        if (py + ph > zh) {
            dentro = false;
        }

        return dentro;
    }

    /**
     * Reposiciona las pelotas en el centro al perder una vida.
     */
    /**
     * Spawnea una sola pelota (usado para el respawn de 2.5s).
     */
    private void spawnUnaPelota() {
        if (gameZone == null) return;
        
        // Añadimos una sola pelota de repuesto
        double velBase = 2.25 + (nivelActual - 1) * 0.75;
        Ball nuevaPelota = new Ball(
                gameZone.getWidth() / 2.0 - 24,
                gameZone.getHeight() / 2.0,
                48,
                velBase * (Math.random() > 0.5 ? 1 : -1),
                -(velBase + 0.75),
                new Color(231, 76, 60)
        );
        gameObjects.add(nuevaPelota);
        contadorPelotas++;
    }

    /**
     * Spawnea todas las pelotas correspondientes al nivel actual (usado al perder vida).
     */
    private void reposicionarPelotasNivel() {
        if (gameZone == null) return;
        
        int numPelotas = Math.min(nivelActual, 3); // Nivel 1: 1, Nivel 2: 2, Nivel 3: 3
        for (int i = 0; i < numPelotas; i++) {
            double velBase = 2.25 + (nivelActual - 1) * 0.75;
            double offsetX = (i - (numPelotas - 1) / 2.0) * 50; // Separar las pelotas
            double dirX = (i % 2 == 0) ? 1 : -1;
            
            Ball nuevaPelota = new Ball(
                    gameZone.getWidth() / 2.0 - 24 + offsetX,
                    gameZone.getHeight() / 2.0,
                    48,
                    velBase * dirX,
                    -(velBase + 0.75),
                    new Color(231, 76, 60)
            );
            gameObjects.add(nuevaPelota);
            contadorPelotas++;
        }
    }



    /**
     * Comprueba si el juego ha terminado o si el nivel está completado.
     */
    private void actualizarEstado() {
        if (contadorJugadores == 0) {
            estado = EstadoJuego.GAME_OVER;
            audioManager.reproducirGameOver();
            audioManager.detenerMusica();
            return;
        }

        if (contadorBloques == 0 && estado == EstadoJuego.JUGANDO) {
            if (nivelActual >= MAX_NIVELES) {
                estado = EstadoJuego.GANADO;
                audioManager.reproducirVictoria();
                audioManager.detenerMusica();
            } else {
                estado = EstadoJuego.NIVEL_COMPLETADO;
                audioManager.reproducirVictoria();
            }
        }
    }

    // ===================================================
    // GESTIÓN DEL NIVEL Y MENÚS
    // ===================================================

    /**
     * Devuelve la opción actual seleccionada en el menú.
     */
    public synchronized int getOpcionMenu() {
        return opcionMenu;
    }

    public AudioManager getAudioManager() {
        return audioManager;
    }

    /**
     * Mueve la selección del menú principal.
     */
    public synchronized void moverMenu(int direccion) {
        if (estado == EstadoJuego.MENU_PRINCIPAL) {
            opcionMenu += direccion;
            if (opcionMenu < 0) opcionMenu = 1;
            if (opcionMenu > 1) opcionMenu = 0;
        }
    }

    /**
     * Inicia el juego desde el menú principal.
     */
    public synchronized void empezarJuego() {
        if (estado == EstadoJuego.MENU_PRINCIPAL) {
            reiniciar();
        }
    }

    /**
     * Vuelve al menú principal (abortar partida).
     */
    public synchronized void volverAlMenu() {
        estado = EstadoJuego.MENU_PRINCIPAL;
        opcionMenu = 0;
    }

    /**
     * Alterna la pausa del juego.
     */
    public synchronized void alternarPausa() {
        if (estado == EstadoJuego.JUGANDO) {
            estado = EstadoJuego.PAUSA;
        } else if (estado == EstadoJuego.PAUSA) {
            estado = EstadoJuego.JUGANDO;
            // Actualizar timers para que no spawneen bolas de golpe al volver
            long ahora = System.currentTimeMillis();
            for (int i = 0; i < tiemposMuertePelotas.size(); i++) {
                tiemposMuertePelotas.set(i, ahora);
            }
        }
    }

    /**
     * Salta el nivel actual (botón de trampa / debug exigido).
     */
    public synchronized void saltarNivel() {
        if (estado == EstadoJuego.JUGANDO) {
            if (nivelActual >= MAX_NIVELES) {
                estado = EstadoJuego.GANADO;
                audioManager.reproducirVictoria();
                audioManager.detenerMusica();
            } else {
                estado = EstadoJuego.NIVEL_COMPLETADO;
                audioManager.reproducirVictoria();
            }
        }
    }

    /**
     * Avanza al siguiente nivel, limpia los objetos y los reconstruye.
     */
    public synchronized void siguienteNivel() {
        nivelActual++;
        estado = EstadoJuego.JUGANDO;
        gameObjects.clear();
        tiemposMuertePelotas.clear();
    }

    /**
     * Reinicia el juego desde el nivel 1.
     */
    public synchronized void reiniciar() {
        nivelActual = 1;
        puntos = 0;
        estado = EstadoJuego.JUGANDO;
        gameObjects.clear();
        tiemposMuertePelotas.clear();
    }

    // ===================================================
    // GESTIÓN DE OBJETOS
    // ===================================================

    /**
     * Añade un GameObject a la lista.
     * Sincronizado para evitar problemas con el hilo del juego.
     * @param obj El objeto a añadir
     */
    public synchronized void addGameObject(GameObject obj) {
        this.gameObjects.add(obj);
    }

    // ===================================================
    // CONTROLES
    // ===================================================

    /** Notifica que se pulsó la flecha derecha */
    public void derechaPulsada(boolean pulsada) {
        this.derechaPulsada = pulsada;
    }

    /** Notifica que se pulsó la flecha izquierda */
    public void izquierdaPulsada(boolean pulsada) {
        this.izquierdaPulsada = pulsada;
    }

    // ===================================================
    // GETTERS
    // ===================================================

    public Rectangle getGameZone() { return gameZone; }
    public void setGameZone(Rectangle gameZone) { this.gameZone = gameZone; }

    public int getPuntos() { return puntos; }
    public int getNivelActual() { return nivelActual; }
    public EstadoJuego getEstado() { return estado; }

    public int getContadorJugadores() { return contadorJugadores; }
    public int getContadorBloques() { return contadorBloques; }
    public int getContadorPelotas() { return contadorPelotas; }

    /** @return El número de vidas del primer jugador, o 0 si no hay jugador */
    public int getVidasJugador() {
        synchronized (this) {
            for (GameObject obj : gameObjects) {
                if (obj instanceof Player) {
                    return ((Player) obj).getVidas();
                }
            }
        }
        return 0;
    }
}
