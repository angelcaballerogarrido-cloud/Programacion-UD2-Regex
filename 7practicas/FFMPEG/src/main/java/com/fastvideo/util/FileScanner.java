package com.fastvideo.util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * FileScanner se encarga de la búsqueda recursiva de archivos aplicando filtros Regex.
 */
public class FileScanner {

    private Pattern regexPattern;

    public FileScanner(String regex) {
        setRegex(regex);
    }

    public void setRegex(String regex) {
        try {
            this.regexPattern = Pattern.compile(regex);
        } catch (Exception e) {
            // Fallback a un patrón que acepte extensiones de video comunes si el regex es inválido
            this.regexPattern = Pattern.compile("(?i).*\\.(mp4|mkv|avi|mov|webm)$");
        }
    }

    /**
     * Escanea una lista de archivos/carpetas y devuelve solo los archivos que cumplen el regex.
     */
    public List<File> scan(List<File> inputs) {
        List<File> results = new ArrayList<>();
        for (File input : inputs) {
            if (input.isDirectory()) {
                scanRecursive(input, results);
            } else {
                if (matches(input)) {
                    results.add(input);
                }
            }
        }
        return results;
    }

    private void scanRecursive(File dir, List<File> results) {
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (child.isDirectory()) {
                scanRecursive(child, results);
            } else {
                if (matches(child)) {
                    results.add(child);
                }
            }
        }
    }

    private boolean matches(File file) {
        return regexPattern.matcher(file.getName()).matches();
    }
}
