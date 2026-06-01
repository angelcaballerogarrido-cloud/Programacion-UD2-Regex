package com.objectfight;

import com.objectfight.ui.JFrameFight;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada del juego ObjectFight Mejorado.
 *
 * Lanza la ventana del juego en el Event Dispatch Thread (EDT) de Swing,
 * que es el hilo correcto para inicializar interfaces gráficas en Java.
 * La lógica del juego se ejecuta en un hilo separado gestionado por JFrameFight.
 *
 * @author Mejorado por el alumno
 */
public class Main {

    /**
     * Método principal. Arranca el juego en el EDT de Swing.
     * @param args Argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new JFrameFight();
        });
    }
}
