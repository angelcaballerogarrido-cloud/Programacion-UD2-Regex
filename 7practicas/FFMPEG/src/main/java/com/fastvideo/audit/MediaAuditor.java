package com.fastvideo.audit;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * MediaAuditor implementa funciones avanzadas de análisis y procesamiento.
 */
public class MediaAuditor {

    private final String ffmpegPath;
    private final String ffprobePath;

    public MediaAuditor(String ffmpegPath, String ffprobePath) {
        this.ffmpegPath = ffmpegPath;
        this.ffprobePath = ffprobePath;
    }

    /**
     * Generador de Portadas: Extrae un frame en un tiempo específico.
     */
    public void generateThumbnail(File video, String timestamp, String res, String format, File output) {
        List<String> cmd = new ArrayList<>();
        cmd.add(ffmpegPath);
        cmd.add("-ss");
        cmd.add(timestamp);
        cmd.add("-i");
        cmd.add(video.getAbsolutePath());
        cmd.add("-vframes");
        cmd.add("1");
        cmd.add("-s");
        cmd.add(res);
        cmd.add("-f");
        cmd.add("image2");
        cmd.add("-y");
        cmd.add(output.getAbsolutePath());

        runProcess(cmd);
    }

    /**
     * Comparador de Calidad: Usa el filtro PSNR/SSIM para comparar original vs
     * convertido.
     */
    public String compareQuality(File original, File converted) {
        List<String> cmd = new ArrayList<>();
        cmd.add(ffmpegPath);
        cmd.add("-i");
        cmd.add(original.getAbsolutePath());
        cmd.add("-i");
        cmd.add(converted.getAbsolutePath());
        cmd.add("-filter_complex");
        cmd.add("psnr"); // o "ssim"
        cmd.add("-f");
        cmd.add("null");
        cmd.add("-");

        return runProcessAndCaptureError(cmd); // FFmpeg suele sacar PSNR por stderr
    }

    /**
     * Auditor de Espacio: Obtiene peso/duración y analiza eficiencia.
     */
    public boolean checkEfficiency(File video, double limitX) {
        long bytes = video.length();
        double duration = getDuration(video);

        if (duration <= 0)
            return false;

        double ratio = bytes / duration;
        return ratio > limitX;
    }

    private double getDuration(File video) {
        List<String> cmd = new ArrayList<>();
        cmd.add(ffprobePath);
        cmd.add("-v");
        cmd.add("error");
        cmd.add("-show_entries");
        cmd.add("format=duration");
        cmd.add("-of");
        cmd.add("default=noprint_wrappers=1:nokey=1");
        cmd.add(video.getAbsolutePath());

        String res = runProcessAndCaptureOutput(cmd).trim();
        try {
            return Double.parseDouble(res);
        } catch (Exception e) {
            return -1;
        }
    }

    private void runProcess(List<String> cmd) {
        try {
            new ProcessBuilder(cmd).start().waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String runProcessAndCaptureOutput(List<String> cmd) {
        StringBuilder sb = new StringBuilder();
        try {
            Process p = new ProcessBuilder(cmd).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null)
                    sb.append(line).append("\n");
            }
            p.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    private String runProcessAndCaptureError(List<String> cmd) {
        StringBuilder sb = new StringBuilder();
        try {
            Process p = new ProcessBuilder(cmd).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getErrorStream()))) {
                String line;
                while ((line = r.readLine()) != null)
                    sb.append(line).append("\n");
            }
            p.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }
}
