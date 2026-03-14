package com.fastvideo.ui;

import com.fastvideo.system.SystemManager;

/**
 * Controlador de la interfaz gráfica.
 */
public class UIController {

    private final SystemManager system;
    private MainFrame mainFrame;

    public UIController(SystemManager system) {
        this.system = system;
    }

    public void showMainFrame() {
        mainFrame = new MainFrame("Fast Video Converter - v1.0", system);
        mainFrame.setVisible(true);
    }
}
