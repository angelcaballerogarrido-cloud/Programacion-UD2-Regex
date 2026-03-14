package com.fastvideo;

import com.fastvideo.engine.FFmpegEngine;
import com.fastvideo.system.SystemManager;
import com.fastvideo.ui.UIController;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Clase principal que gestiona el arranque del programa en modo CLI o GUI.
 * Implementación final del modo CLI con soporte interactivo.
 */
public class Main {

    public static void main(String[] args) {
        boolean cliMode = false;
        for (String arg : args) {
            if ("-x".equalsIgnoreCase(arg)) {
                cliMode = true;
                break;
            }
        }

        SystemManager systemManager = new SystemManager();
        boolean depsOk = systemManager.validateDependencies(!cliMode);

        if (!depsOk) {
            System.err.println("Error: No se pudieron satisfacer las dependencias de FFmpeg (ffmpeg.exe/ffprobe.exe).");
            System.exit(1);
        }

        if (cliMode) {
            startCliMode(systemManager);
        } else {
            startGuiMode(systemManager);
        }
    }

    private static void startCliMode(SystemManager system) {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n==========================================");
        System.out.println("   FAST VIDEO CONVERTER - MODO CONSOLA");
        System.out.println("==========================================");
        System.out.println("FFmpeg: " + system.getFfmpegPath());

        try {
            System.out.print("\nDeje en blanco para usar valores por defecto entre [].\n");

            System.out.print("Ruta del archivo de video: ");
            String inputPath = sc.nextLine();
            File input = new File(inputPath);
            if (!input.exists()) {
                System.err.println("Error: El archivo no existe.");
                return;
            }

            Map<String, String> params = new HashMap<>();

            System.out.print("Formato de salida (mp4, mkv, webm) [mp4]: ");
            String ext = sc.nextLine();
            if (ext.isEmpty())
                ext = "mp4";

            System.out.print("Códec Video (libx264, libx265) [libx264]: ");
            String vcodec = sc.nextLine();
            params.put("vcodec", vcodec.isEmpty() ? "libx264" : vcodec);

            System.out.print("CRF (0-51) [23]: ");
            String crf = sc.nextLine();
            params.put("crf", crf.isEmpty() ? "23" : crf);

            System.out.print("Resolución (1280x720, 1920x1080) [1280x720]: ");
            String res = sc.nextLine();
            params.put("resolution", res.isEmpty() ? "1280x720" : res);

            System.out.print("Códec Audio (aac, mp3) [aac]: ");
            String acodec = sc.nextLine();
            params.put("acodec", acodec.isEmpty() ? "aac" : acodec);

            File output = new File(input.getParent(), "cli_converted_" + System.currentTimeMillis() + "." + ext);

            System.out.println("\n--- Iniciando Conversión ---");
            FFmpegEngine engine = new FFmpegEngine(system.getFfmpegPath());

            engine.convert(input, output, params, line -> {
                // Filtramos un poco la salida para no saturar la consola pero mostrar actividad
                if (line.contains("time=") || line.contains("Error")) {
                    System.out.print("\rProgreso: " + line.substring(0, Math.min(line.length(), 70)));
                }
            });

            System.out.println("\n\nProceso finalizado. Archivo en: " + output.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("\nError durante el procesamiento CLI: " + e.getMessage());
        } finally {
            System.out.println("Cerrando aplicación...");
        }
    }

    private static void startGuiMode(SystemManager system) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            UIController controller = new UIController(system);
            controller.showMainFrame();
        });
    }
}
