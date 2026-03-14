package com.fastvideo.system;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * SystemManager se encarga de localizar y validar los ejecutables ffmpeg y ffprobe.
 */
public class SystemManager {

    private String ffmpegPath;
    private String ffprobePath;

    public SystemManager() {
        this.ffmpegPath = "ffmpeg"; // Por defecto intenta usar el PATH
        this.ffprobePath = "ffprobe";
    }

    /**
     * Valida si ffmpeg y ffprobe están disponibles.
     * @param guiMode Si es true, muestra diálogos en caso de error.
     * @return true si ambos son válidos.
     */
    public boolean validateDependencies(boolean guiMode) {
        boolean ffmpegFound = checkExecutable(ffmpegPath);
        boolean ffprobeFound = checkExecutable(ffprobePath);

        if (ffmpegFound && ffprobeFound) {
            return true;
        }

        System.out.println("FFmpeg o FFprobe no encontrados en el PATH. Iniciando búsqueda recursiva...");
        
        // Intentar búsqueda recursiva básica en directorios comunes o raíz
        if (!ffmpegFound) ffmpegPath = findInSystem("ffmpeg.exe");
        if (!ffprobeFound) ffprobePath = findInSystem("ffprobe.exe");

        if (checkExecutable(ffmpegPath) && checkExecutable(ffprobePath)) {
            return true;
        }

        if (guiMode) {
            return showFallbackOptions();
        } else {
            System.err.println("Error: No se localizaron las dependencias y no hay entorno gráfico.");
            return false;
        }
    }

    private boolean checkExecutable(String path) {
        try {
            ProcessBuilder pb = new ProcessBuilder(path, "-version");
            Process p = pb.start();
            return p.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private String findInSystem(String filename) {
        // En un entorno Windows real, buscar en C:\ o directorios clave. 
        // Para esta implementación buscamos en el directorio actual y subdirectorios.
        File root = new File(".");
        return searchFile(root, filename);
    }

    private String searchFile(File dir, String filename) {
        File[] list = dir.listFiles();
        if (list == null) return null;
        for (File f : list) {
            if (f.isDirectory()) {
                String res = searchFile(f, filename);
                if (res != null) return res;
            } else if (f.getName().equalsIgnoreCase(filename)) {
                return f.getAbsolutePath();
            }
        }
        return null;
    }

    private boolean showFallbackOptions() {
        String[] options = {"Localizar manualmente", "Descargar", "Salir"};
        int selection = JOptionPane.showOptionDialog(null,
                "FFmpeg/FFprobe no se encuentran en su sistema.",
                "Error de Dependencias",
                JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE, null, options, options[0]);

        switch (selection) {
            case 0: // Manual
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Seleccione el ejecutable de ffmpeg");
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    ffmpegPath = chooser.getSelectedFile().getAbsolutePath();
                    // Intentar buscar ffprobe en la misma carpeta
                    File ffprobeFile = new File(chooser.getSelectedFile().getParent(), "ffprobe.exe");
                    if (ffprobeFile.exists()) {
                        ffprobePath = ffprobeFile.getAbsolutePath();
                    }
                    return checkExecutable(ffmpegPath);
                }
                break;
            case 1: // Descargar
                try {
                    Desktop.getDesktop().browse(new URI("https://ffmpeg.org/download.html"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            default:
                System.exit(0);
        }
        return false;
    }

    public String getFfmpegPath() { return ffmpegPath; }
    public String getFfprobePath() { return ffprobePath; }
}
