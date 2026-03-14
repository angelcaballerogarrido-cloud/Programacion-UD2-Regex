package com.fastvideo.engine;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * FFmpegEngine gestiona la ejecución de comandos nativos de FFmpeg.
 */
public class FFmpegEngine {

    private final String ffmpegPath;

    public FFmpegEngine(String ffmpegPath) {
        this.ffmpegPath = ffmpegPath;
    }

    /**
     * Ejecuta una conversión de video.
     * 
     * @param input      Archivo de entrada.
     * @param output     Archivo de salida.
     * @param params     Mapa de parámetros (resolución, códec, bitrate, etc.)
     * @param onProgress Callback para informar del progreso (salida de consola).
     */
    public void convert(File input, File output, Map<String, String> params, Consumer<String> onProgress) {
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-i");
        command.add(input.getAbsolutePath());

        // Aplicar parámetros
        if (params.containsKey("resolution")) {
            command.add("-s");
            command.add(params.get("resolution"));
        }
        if (params.containsKey("vcodec")) {
            command.add("-c:v");
            command.add(params.get("vcodec"));
        }
        if (params.containsKey("acodec")) {
            command.add("-c:a");
            command.add(params.get("acodec"));
        }
        if (params.containsKey("crf")) {
            command.add("-crf");
            command.add(params.get("crf"));
        }
        if (params.containsKey("preset")) {
            command.add("-preset");
            command.add(params.get("preset"));
        }
        if (params.containsKey("vbitrate")) {
            command.add("-b:v");
            command.add(params.get("vbitrate"));
        }
        if (params.containsKey("abitrate")) {
            command.add("-b:a");
            command.add(params.get("abitrate"));
        }
        if (params.containsKey("arate")) {
            command.add("-ar");
            command.add(params.get("arate"));
        }

        command.add("-y"); // Sobrescribir si existe
        command.add(output.getAbsolutePath());

        executeCommand(command, onProgress);
    }

    private void executeCommand(List<String> command, Consumer<String> onProgress) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (onProgress != null) {
                        onProgress.accept(line);
                    }
                }
            }
            process.waitFor();
        } catch (Exception e) {
            if (onProgress != null) {
                onProgress.accept("Error en la ejecución: " + e.getMessage());
            }
        }
    }
}
