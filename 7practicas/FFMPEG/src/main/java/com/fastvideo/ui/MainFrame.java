package com.fastvideo.ui;

import com.fastvideo.audit.MediaAuditor;
import com.fastvideo.engine.FFmpegEngine;
import com.fastvideo.system.SystemManager;
import com.fastvideo.util.FileScanner;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.swing.border.TitledBorder;

/**
 * Marco principal actualizado con todos los parámetros de FFmpeg e integración
 * de MediaAuditor.
 */
public class MainFrame extends JFrame {

    private final SystemManager system;
    private final FileScanner scanner;
    private final MediaAuditor auditor;
    private final FFmpegEngine engine;

    private JList<File> fileList;
    private DefaultListModel<File> listModel;
    private JTextField txtRegex;
    private JTextArea logArea;

    // FFmpeg Parameter Fields
    private JTextField txtRes, txtVBitrate, txtABitrate, txtARate;
    private JComboBox<String> cbVCodec, cbACodec, cbExt, cbPreset;
    private JSpinner spinCRF;

    public MainFrame(String title, SystemManager system) {
        super(title);
        this.system = system;
        this.scanner = new FileScanner("(?i).*\\.(mp4|mkv|avi|mov|webm)$");
        this.auditor = new MediaAuditor(system.getFfmpegPath(), system.getFfprobePath());
        this.engine = new FFmpegEngine(system.getFfmpegPath());
        initComponents();
        setupDragAndDrop();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout(10, 10));

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 30, 30));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JLabel lblTitle = new JLabel("Fast Video Converter - Pro Edition");
        lblTitle.setForeground(new Color(0, 120, 215));
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(lblTitle, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // --- CENTER: FILE LIST AND FILTERS ---
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filtro Regex:"));
        txtRegex = new JTextField("(?i).*\\.(mp4|mkv|avi|mov|webm)$", 25);
        filterPanel.add(txtRegex);
        JButton btnApply = new JButton("Actualizar Filtro");
        btnApply.addActionListener(e -> scanner.setRegex(txtRegex.getText()));
        filterPanel.add(btnApply);
        centerPanel.add(filterPanel, BorderLayout.NORTH);

        // List
        listModel = new DefaultListModel<>();
        fileList = new JList<>(listModel);
        fileList.setToolTipText("Arrastra archivos o carpetas aquí");
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(fileList);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // --- PRO AUDITOR BUTTONS PANEL ---
        JPanel auditorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        auditorPanel.setBorder(BorderFactory.createTitledBorder("Funciones MediaAuditor"));

        JButton btnThumb = new JButton("Extraer Portada");
        btnThumb.addActionListener(e -> handleThumbnail());

        JButton btnEfficiency = new JButton("Auditar Eficiencia");
        btnEfficiency.addActionListener(e -> handleEfficiency());

        JButton btnPSNR = new JButton("Comparar PSNR");
        btnPSNR.addActionListener(e -> handlePSNR());

        auditorPanel.add(btnThumb);
        auditorPanel.add(btnPSNR);
        auditorPanel.add(btnEfficiency);
        centerPanel.add(auditorPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // --- RIGHT: FULL CONFIGURATION PANEL ---
        JPanel settingsPanel = new JPanel();
        settingsPanel.setLayout(new GridBagLayout());
        settingsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Configuración de FFmpeg"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        settingsPanel.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 5, 2, 5);
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int row = 0;
        addLabelField(settingsPanel, "Resolución (Ej: 1280x720):", txtRes = new JTextField("1280x720"), gbc, row++);
        addLabelField(settingsPanel, "Códec Video (-c:v):",
                cbVCodec = new JComboBox<>(new String[] { "libx264", "libx265", "copy", "libvpx-vp9" }), gbc, row++);
        addLabelField(settingsPanel, "Códec Audio (-c:a):",
                cbACodec = new JComboBox<>(new String[] { "aac", "mp3", "libvorbis", "copy" }), gbc, row++);
        addLabelField(settingsPanel, "CRF (0-51, 23 default):",
                spinCRF = new JSpinner(new SpinnerNumberModel(23, 0, 51, 1)), gbc, row++);
        addLabelField(settingsPanel, "Preset Speed:", cbPreset = new JComboBox<>(new String[] { "ultrafast",
                "superfast", "veryfast", "faster", "fast", "medium", "slow", "slower", "veryslow" }), gbc, row++);
        cbPreset.setSelectedItem("medium");
        addLabelField(settingsPanel, "Video Bitrate (Ej: 2500k):", txtVBitrate = new JTextField(""), gbc, row++);
        addLabelField(settingsPanel, "Audio Bitrate (Ej: 128k):", txtABitrate = new JTextField("192k"), gbc, row++);
        addLabelField(settingsPanel, "Sample Rate (-ar):", txtARate = new JTextField("44100"), gbc, row++);
        addLabelField(settingsPanel, "Formato Salida:",
                cbExt = new JComboBox<>(new String[] { "mp4", "mkv", "webm", "avi" }), gbc, row++);

        JButton btnConvert = new JButton("INICIAR CONVERSIÓN");
        btnConvert.setBackground(new Color(0, 150, 0));
        btnConvert.setForeground(Color.WHITE);
        btnConvert.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConvert.addActionListener(e -> startConversionSequence());

        gbc.gridy = row * 2;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(20, 5, 5, 5);
        gbc.anchor = GridBagConstraints.SOUTH;
        settingsPanel.add(btnConvert, gbc);

        add(settingsPanel, BorderLayout.EAST);

        // --- BOTTOM: LOG AREA ---
        logArea = new JTextArea(10, 20);
        logArea.setEditable(false);
        logArea.setBackground(Color.BLACK);
        logArea.setForeground(new Color(50, 255, 50));
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        add(logScroll, BorderLayout.SOUTH);
    }

    private void addLabelField(JPanel p, String title, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridy = row * 2;
        p.add(new JLabel(title), gbc);
        gbc.gridy = (row * 2) + 1;
        p.add(field, gbc);
    }

    // --- CONVERSION LOGIC (SwingWorker) ---
    private void startConversionSequence() {
        if (listModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "La cola está vacía.");
            return;
        }

        Map<String, String> settings = new HashMap<String, String>();
        settings.put("resolution", txtRes.getText());
        settings.put("vcodec", (String) cbVCodec.getSelectedItem());
        settings.put("acodec", (String) cbACodec.getSelectedItem());
        settings.put("crf", spinCRF.getValue().toString());
        settings.put("preset", (String) cbPreset.getSelectedItem());
        if (!txtVBitrate.getText().isEmpty())
            settings.put("vbitrate", txtVBitrate.getText());
        settings.put("abitrate", txtABitrate.getText());
        settings.put("arate", txtARate.getText());

        String ext = (String) cbExt.getSelectedItem();

        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i < listModel.size(); i++) {
                    File input = listModel.getElementAt(i);
                    File output = new File(input.getParent(),
                            "converted_" + input.getName().replaceAll("\\.\\w+$", "." + ext));
                    publish("Iniciando: " + input.getName() + " -> " + output.getName());

                    engine.convert(input, output, settings, msg -> publish("  [FFmpeg] " + msg));
                    publish("Completado: " + output.getName());
                }
                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                for (String msg : chunks) {
                    logArea.append(msg + "\n");
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                }
            }

            @Override
            protected void done() {
                logArea.append("=== TODAS LAS TAREAS FINALIZADAS ===\n");
            }
        };
        worker.execute();
    }

    // --- AUDITOR HANDLERS ---
    private void handleThumbnail() {
        File selected = fileList.getSelectedValue();
        if (selected == null)
            return;

        String time = JOptionPane.showInputDialog(this, "Introduce tiempo (HH:MM:SS):", "00:00:05");
        if (time == null)
            return;

        File out = new File(selected.getParent(), selected.getName() + "_thumb.jpg");
        auditor.generateThumbnail(selected, time, txtRes.getText(), "mjpeg", out);
        logArea.append("Portada generada en: " + out.getAbsolutePath() + "\n");
    }

    private void handleEfficiency() {
        if (listModel.isEmpty())
            return;
        String limit = JOptionPane.showInputDialog(this, "Límite bytes/seg (Ej: 500000):", "1000000");
        if (limit == null)
            return;
        double l = Double.parseDouble(limit);

        logArea.append("--- Auditoría de Eficiencia ---\n");
        for (int i = 0; i < listModel.size(); i++) {
            File f = listModel.getElementAt(i);
            if (auditor.checkEfficiency(f, l)) {
                logArea.append("ALERTA: " + f.getName() + " es ineficiente (muy pesado para su duración).\n");
            } else {
                logArea.append("OK: " + f.getName() + "\n");
            }
        }
    }

    private void handlePSNR() {
        JFileChooser chooser = new JFileChooser(".");
        chooser.setDialogTitle("Seleccione primer archivo (Original)");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f1 = chooser.getSelectedFile();
            chooser.setDialogTitle("Seleccione segundo archivo (Convertido)");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f2 = chooser.getSelectedFile();
                logArea.append("Calculando PSNR/SSIM...\n");
                new Thread(() -> {
                    String result = auditor.compareQuality(f1, f2);
                    SwingUtilities.invokeLater(() -> logArea.append("Resultado Auditoría:\n" + result + "\n"));
                }).start();
            }
        }
    }

    private void setupDragAndDrop() {
        this.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support))
                    return false;
                try {
                    java.util.List<File> files = (java.util.List<File>) support.getTransferable()
                            .getTransferData(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
                    java.util.List<File> filtered = scanner.scan(files);
                    for (File f : filtered) {
                        if (!listModel.contains(f))
                            listModel.addElement(f);
                    }
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
        });
    }
}
