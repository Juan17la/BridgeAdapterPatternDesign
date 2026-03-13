

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class MainWindow extends JFrame {

    private static final Color BG_DARK    = new Color(10,  10,  20 );
    private static final Color BG_PANEL   = new Color(18,  18,  35 );
    private static final Color BG_CARD    = new Color(24,  24,  45 );
    private static final Color ACCENT_RED = new Color(220, 0,   0  );
    private static final Color ACCENT_GLD = new Color(255, 180, 0  );
    private static final Color TEXT_MAIN  = new Color(230, 230, 255);
    private static final Color TEXT_DIM   = new Color(130, 130, 160);
    private static final Color GREEN_OK   = new Color(0,   200, 100);
    private static final Color ORANGE_WRN = new Color(255, 140, 0  );
    private static final Color RED_CRIT   = new Color(220, 40,  40 );

    private JComboBox<String> providerBox;
    private JComboBox<String> modeBox;
    private GaugePanel speedGauge;
    private GaugePanel tempGauge;
    private GaugePanel fuelGauge;
    private JLabel statusLabel;
    private JLabel alertLabel;
    private JLabel summaryLabel;
    private JLabel ersLabel;
    private JLabel throttleLabel;
    private JTextArea logArea;
    private JButton startStopBtn;
    private JLabel lapLabel;
    private JLabel drsLabel;

    private javax.swing.Timer timer;
    private TelemetrySystem system;
    private boolean running = false;

    public MainWindow() {
        buildWindow();
        buildComponents();
        buildLayout();
        rebuildSystem();
        setVisible(true);
    }

    private void buildWindow() {
        setTitle("F1 Telemetry System — Monza Live");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 720);
        setLocationRelativeTo(null);
        setBackground(BG_DARK);
        getContentPane().setBackground(BG_DARK);
    }

    private void buildComponents() {
        providerBox = new JComboBox<>(new String[]{"Bosch", "Marelli", "Experimental"});
        modeBox     = new JComboBox<>(new String[]{"Live Dashboard", "Race Analyzer", "Telemetry Recorder"});

        styleCombo(providerBox);
        styleCombo(modeBox);

        providerBox.addActionListener(e -> rebuildSystem());
        modeBox.addActionListener(e -> rebuildSystem());

        speedGauge = new GaugePanel("SPEED", "km/h", 0, 360,
                250, 330,
                new Color(0, 200, 100), new Color(255, 200, 0), new Color(220, 60, 60));

        tempGauge = new GaugePanel("ENGINE TEMP", "°C", 60, 130,
                105, 112,
                new Color(0, 160, 255), new Color(255, 180, 0), new Color(220, 40, 40));

        fuelGauge = new GaugePanel("FUEL FLOW", "kg/s", 0, 2.5,
                1.8, 2.3,
                new Color(0, 200, 120), new Color(255, 190, 0), new Color(220, 50, 50));

        statusLabel   = makeLabel("NOMINAL",     14, Font.BOLD,  GREEN_OK);
        alertLabel    = makeLabel("Monitoring...",12, Font.PLAIN, TEXT_MAIN);
        summaryLabel  = makeLabel("",            11, Font.PLAIN, TEXT_DIM);
        ersLabel      = makeLabel("ERS: --",     12, Font.BOLD,  ACCENT_GLD);
        throttleLabel = makeLabel("Throttle: --",12, Font.PLAIN, TEXT_MAIN);
        lapLabel      = makeLabel("Lap: --",     12, Font.BOLD,  TEXT_MAIN);
        drsLabel      = makeLabel("DRS: OFF",    12, Font.BOLD,  TEXT_DIM);

        logArea = new JTextArea(10, 40);
        logArea.setEditable(false);
        logArea.setBackground(new Color(12, 12, 24));
        logArea.setForeground(new Color(160, 220, 160));
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        startStopBtn = new JButton("▶  START");
        startStopBtn.setBackground(GREEN_OK);
        startStopBtn.setForeground(Color.BLACK);
        startStopBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        startStopBtn.setFocusPainted(false);
        startStopBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        startStopBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startStopBtn.addActionListener(e -> toggleRunning());

        timer = new javax.swing.Timer(400, e -> tick());
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 2, 0, ACCENT_RED),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JLabel title = new JLabel("  F1 TELEMETRY");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("AUTODROMO NAZIONALE MONZA");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(TEXT_DIM);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(BG_PANEL);

        JLabel redBar = new JLabel("  ██  ");
        redBar.setForeground(ACCENT_RED);
        redBar.setFont(new Font("SansSerif", Font.BOLD, 22));

        titlePanel.add(redBar,    BorderLayout.WEST);
        titlePanel.add(title,     BorderLayout.CENTER);
        titlePanel.add(subtitle,  BorderLayout.SOUTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setBackground(BG_PANEL);
        controls.add(makeLabel("Provider:", 11, Font.PLAIN, TEXT_DIM));
        controls.add(providerBox);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(makeLabel("Mode:", 11, Font.PLAIN, TEXT_DIM));
        controls.add(modeBox);
        controls.add(Box.createHorizontalStrut(14));
        controls.add(startStopBtn);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(controls,   BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setBackground(BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));

        center.add(buildGaugesRow(), BorderLayout.NORTH);
        center.add(buildInfoAndLog(), BorderLayout.CENTER);

        return center;
    }

    private JPanel buildGaugesRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setBackground(BG_DARK);

        row.add(wrapGauge(speedGauge));
        row.add(wrapGauge(tempGauge));
        row.add(wrapGauge(fuelGauge));

        return row;
    }

    private JPanel wrapGauge(GaugePanel gauge) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70)));
        gauge.setPreferredSize(new Dimension(200, 200));
        card.add(gauge, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildInfoAndLog() {
        JPanel infoAndLog = new JPanel(new BorderLayout(10, 0));
        infoAndLog.setBackground(BG_DARK);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(BG_CARD);
        infoPanel.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 40, 70)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        infoPanel.setPreferredSize(new Dimension(260, 0));

        infoPanel.add(makeLabel("SYSTEM STATUS", 10, Font.BOLD, TEXT_DIM));
        infoPanel.add(Box.createVerticalStrut(6));
        infoPanel.add(statusLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(makeSeparator());
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(makeLabel("ALERT", 10, Font.BOLD, TEXT_DIM));
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(alertLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(makeSeparator());
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(ersLabel);
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(throttleLabel);
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(lapLabel);
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(drsLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(makeSeparator());
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(makeLabel("SUMMARY", 10, Font.BOLD, TEXT_DIM));
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(summaryLabel);

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(BG_CARD);
        logPanel.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70)));

        JLabel logTitle = makeLabel("  DATA LOG", 11, Font.BOLD, TEXT_DIM);
        logTitle.setBorder(new MatteBorder(0, 0, 1, 0, new Color(40, 40, 70)));
        logPanel.add(logTitle, BorderLayout.NORTH);
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        infoAndLog.add(infoPanel, BorderLayout.WEST);
        infoAndLog.add(logPanel,  BorderLayout.CENTER);

        return infoAndLog;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG_PANEL);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, new Color(35, 35, 55)),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        JLabel left  = makeLabel("Bridge + Adapter Pattern  |  F1 Telemetry Simulation", 10, Font.PLAIN, TEXT_DIM);
        JLabel right = makeLabel("© 2025 Pit Wall Systems", 10, Font.PLAIN, TEXT_DIM);
        footer.add(left,  BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    private void rebuildSystem() {
        boolean wasRunning = running;
        if (running) stopSimulation();

        String provider = (String) providerBox.getSelectedItem();
        String mode     = (String) modeBox.getSelectedItem();
        SpeedSensor sensor = buildSensor(provider);
        system = buildMode(mode, sensor);

        logArea.setText("");
        appendLog("System rebuilt: " + provider + " / " + mode);

        if (wasRunning) startSimulation();
    }

    private SpeedSensor buildSensor(String provider) {
        switch (provider) {
            case "Bosch":        return new BoschAdapter();
            case "Marelli":      return new MarelliAdapter();
            case "Experimental": return new ExperimentalAdapter();
            default:             return new BoschAdapter();
        }
    }

    private TelemetrySystem buildMode(String mode, SpeedSensor sensor) {
        switch (mode) {
            case "Live Dashboard":      return new Dashboard(sensor);
            case "Race Analyzer":       return new RaceAnalyzer(sensor);
            case "Telemetry Recorder":  return new TelemetryRecorder(sensor);
            default:                    return new Dashboard(sensor);
        }
    }

    private void toggleRunning() {
        if (running) stopSimulation();
        else         startSimulation();
    }

    private void startSimulation() {
        running = true;
        timer.start();
        startStopBtn.setText("■  STOP");
        startStopBtn.setBackground(ORANGE_WRN);
        appendLog(">>> Telemetry stream started");
    }

    private void stopSimulation() {
        running = false;
        timer.stop();
        startStopBtn.setText("▶  START");
        startStopBtn.setBackground(GREEN_OK);
        appendLog("--- Telemetry stream stopped");
    }

    private void tick() {
        TelemetryData data = system.read();

        speedGauge.setValue(data.getSpeed());
        tempGauge.setValue(data.getEngineTemp());
        fuelGauge.setValue(data.getFuelFlow());

        updateStatusLabel(data.getStatus());
        updateAlertFromSystem(data);
        updateExtras(data);
        summaryLabel.setText("<html>" + system.getSummary().replace("|", "<br>") + "</html>");
        appendLog(data.toString());
    }

    private void updateStatusLabel(String status) {
        statusLabel.setText(status);
        switch (status) {
            case "CRITICAL":   statusLabel.setForeground(RED_CRIT);   break;
            case "WARNING":    statusLabel.setForeground(ORANGE_WRN); break;
            case "FULL POWER": statusLabel.setForeground(ACCENT_GLD); break;
            case "BRAKING":    statusLabel.setForeground(new Color(100, 160, 255)); break;
            default:           statusLabel.setForeground(GREEN_OK);   break;
        }
    }

    private void updateAlertFromSystem(TelemetryData data) {
        if (system instanceof RaceAnalyzer) {
            alertLabel.setText(((RaceAnalyzer) system).getLastAlert());
        } else {
            alertLabel.setText("Status: " + data.getStatus());
        }

        if (system instanceof TelemetryRecorder) {
            TelemetryRecorder rec = (TelemetryRecorder) system;
            lapLabel.setText("Lap: " + rec.getLapCount() + "  |  Records: " + rec.getRecordCount());
        } else {
            lapLabel.setText("Mode: " + system.getModeName());
        }
    }

    private void updateExtras(TelemetryData data) {
        ersLabel.setText("ERS: " + data.getErsMode());
        Color ersColor = switch (data.getErsMode()) {
            case "DEPLOY"  -> ACCENT_GLD;
            case "HARVEST" -> GREEN_OK;
            default        -> TEXT_DIM;
        };
        ersLabel.setForeground(ersColor);

        if (system instanceof Dashboard) {
            throttleLabel.setText("Throttle: " + ((Dashboard) system).getThrottleMap(data.getSpeed()));
        } else if (system instanceof RaceAnalyzer) {
            double prob = ((RaceAnalyzer) system).getOvertakeProbability();
            throttleLabel.setText(String.format("Overtake: %.0f%%", prob));
        } else {
            throttleLabel.setText("Fuel Flow: " + data.getFuelFlow() + " kg/s");
        }

        if (system.sensor instanceof ExperimentalAdapter) {
            ExperimentalAdapter exp = (ExperimentalAdapter) system.sensor;
            boolean drs = exp.isDrsActive();
            drsLabel.setText("DRS: " + (drs ? "OPEN" : "CLOSED"));
            drsLabel.setForeground(drs ? GREEN_OK : TEXT_DIM);
        } else {
            boolean drs = data.getSpeed() > 290;
            drsLabel.setText("DRS: " + (drs ? "OPEN" : "CLOSED"));
            drsLabel.setForeground(drs ? GREEN_OK : TEXT_DIM);
        }
    }

    private void appendLog(String text) {
        logArea.append(text + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
        if (logArea.getLineCount() > 300) {
            try {
                int end = logArea.getLineEndOffset(100);
                logArea.replaceRange("", 0, end);
            } catch (Exception ignored) {}
        }
    }

    private JLabel makeLabel(String text, int size, int style, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", style, size));
        lbl.setForeground(color);
        return lbl;
    }

    private JSeparator makeSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(40, 40, 70));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(BG_CARD);
        combo.setForeground(TEXT_MAIN);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 90)));
        combo.setFocusable(false);
    }
}
