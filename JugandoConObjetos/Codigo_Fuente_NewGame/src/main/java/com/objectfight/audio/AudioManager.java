package com.objectfight.audio;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.util.Random;

/**
 * Gestor de audio del juego.
 * Genera sonidos procedurales sintéticos usando javax.sound.sampled,
 * sin necesitar archivos de audio externos.
 * Usa un ExecutorService para reproducir sonidos en hilos separados
 * sin bloquear el hilo del juego (sin errores async).
 *
 * @author Mejorado por el alumno
 */
public class AudioManager {

    /** Pool de hilos para reproducción de SFX sin bloquear el juego */
    private final ExecutorService poolHilos;

    /** Si el audio está activado */
    private boolean audioActivo = true;

    /** Volumen general (0.0 - 1.0) */
    private float volumen = 0.7f;

    /** Hilo de música de fondo */
    private Thread hiloMusica;
    private volatile boolean musicaActiva = false;
    private volatile boolean juegoActivo = false;

    public AudioManager() {
        // Pool de 4 hilos para SFX simultáneos
        this.poolHilos = Executors.newFixedThreadPool(4);
    }

    /**
     * Reproduce el sonido de golpe a un bloque.
     */
    public void reproducirGolpeBloque() {
        if (!audioActivo) return;
        poolHilos.submit(() -> reproducirTono(880, 80, 0.4f, TipoOnda.SQUARE));
    }

    /**
     * Reproduce el sonido de golpe a la paleta del jugador.
     */
    public void reproducirGolpePaleta() {
        if (!audioActivo) return;
        poolHilos.submit(() -> reproducirTono(440, 100, 0.5f, TipoOnda.SINE));
    }

    /**
     * Reproduce el sonido de rebote en la pared.
     */
    public void reproducirRebotePared() {
        if (!audioActivo) return;
        poolHilos.submit(() -> reproducirTono(220, 60, 0.3f, TipoOnda.TRIANGLE));
    }

    /**
     * Reproduce el sonido de perder una vida.
     */
    public void reproducirPerdidaVida() {
        if (!audioActivo) return;
        poolHilos.submit(() -> {
            reproducirTono(300, 150, 0.6f, TipoOnda.SINE);
            dormir(100);
            reproducirTono(200, 200, 0.6f, TipoOnda.SINE);
            dormir(100);
            reproducirTono(150, 300, 0.7f, TipoOnda.SINE);
        });
    }

    /**
     * Reproduce la fanfare de victoria al completar un nivel.
     */
    public void reproducirVictoria() {
        if (!audioActivo) return;
        poolHilos.submit(() -> {
            int[] notas = {523, 659, 784, 1047};
            for (int nota : notas) {
                reproducirTono(nota, 150, 0.6f, TipoOnda.SQUARE);
                dormir(120);
            }
        });
    }

    /**
     * Reproduce el sonido de game over.
     */
    public void reproducirGameOver() {
        if (!audioActivo) return;
        poolHilos.submit(() -> {
            int[] notas = {523, 466, 415, 370, 330};
            for (int nota : notas) {
                reproducirTono(nota, 200, 0.7f, TipoOnda.SQUARE);
                dormir(180);
            }
        });
    }

    /**
     * Inicia la música de fondo en un hilo daemon separado.
     * La música es una secuencia de notas generadas proceduralmente.
     */
    public synchronized void iniciarMusica() {
        if (musicaActiva) return;
        musicaActiva = true;
        juegoActivo = true;

        hiloMusica = new Thread(() -> {
            // Melodía de fondo en bucle: notas tipo chiptune
            int[] melodia = {262, 294, 330, 349, 392, 440, 494, 523, 494, 440, 392, 349};
            int indice = 0;
            while (juegoActivo && !Thread.currentThread().isInterrupted()) {
                if (audioActivo) {
                    reproducirTono(melodia[indice % melodia.length], 200, 0.15f, TipoOnda.TRIANGLE);
                    indice++;
                }
                dormir(220);
            }
        });
        hiloMusica.setDaemon(true);
        hiloMusica.setName("Hilo-Musica-Fondo");
        hiloMusica.start();
    }

    /**
     * Detiene la música de fondo.
     */
    public synchronized void detenerMusica() {
        juegoActivo = false;
        musicaActiva = false;
        if (hiloMusica != null) {
            hiloMusica.interrupt();
        }
    }

    /**
     * Libera los recursos del AudioManager (pool de hilos).
     */
    public void cerrar() {
        detenerMusica();
        poolHilos.shutdown();
    }

    public void setAudioActivo(boolean activo) {
        this.audioActivo = activo;
        if (!activo) {
            detenerMusica();
        }
    }

    public boolean isAudioActivo() { return audioActivo; }

    // =========================================================
    // Métodos privados de síntesis de audio
    // =========================================================

    private enum TipoOnda { SINE, SQUARE, TRIANGLE }

    /**
     * Genera y reproduce un tono sintético.
     * @param frecuencia Frecuencia en Hz
     * @param duracionMs Duración en milisegundos
     * @param amplitud Amplitud (0.0 - 1.0)
     * @param tipo Tipo de onda
     */
    private void reproducirTono(int frecuencia, int duracionMs, float amplitud, TipoOnda tipo) {
        try {
            int tasaMuestra = 44100;
            int muestras = (int) (tasaMuestra * duracionMs / 1000.0);
            byte[] datos = new byte[muestras * 2]; // 16-bit

            for (int i = 0; i < muestras; i++) {
                double angulo = 2.0 * Math.PI * i * frecuencia / tasaMuestra;
                double muestra;

                switch (tipo) {
                    case SINE:
                        muestra = Math.sin(angulo);
                        break;
                    case SQUARE:
                        muestra = Math.sin(angulo) > 0 ? 1.0 : -1.0;
                        break;
                    case TRIANGLE:
                        muestra = 2.0 * Math.abs(2.0 * (i * frecuencia / (double) tasaMuestra
                                - Math.floor(i * frecuencia / (double) tasaMuestra + 0.5))) - 1.0;
                        break;
                    default:
                        muestra = Math.sin(angulo);
                }

                // Envolvente fade-out para evitar clic al finalizar
                double fadeOut = 1.0 - (double) i / muestras;
                short valorShort = (short) (muestra * amplitud * fadeOut * Short.MAX_VALUE);
                datos[i * 2] = (byte) (valorShort & 0xFF);
                datos[i * 2 + 1] = (byte) ((valorShort >> 8) & 0xFF);
            }

            AudioFormat formato = new AudioFormat(tasaMuestra, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, formato);

            if (!AudioSystem.isLineSupported(info)) return;

            try (SourceDataLine linea = (SourceDataLine) AudioSystem.getLine(info)) {
                linea.open(formato);
                linea.start();
                linea.write(datos, 0, datos.length);
                linea.drain();
            }
        } catch (Exception e) {
            // El audio falla silenciosamente para no interrumpir el juego
        }
    }

    private void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
