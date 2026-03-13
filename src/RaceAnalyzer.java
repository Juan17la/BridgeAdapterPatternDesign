

import java.util.ArrayDeque;
import java.util.Deque;

public class RaceAnalyzer extends TelemetrySystem {

    private static final int WINDOW = 12;

    private final Deque<Double> speedWindow;
    private final Deque<Double> tempWindow;
    private double overtakeProbability;
    private String lastAlert;
    private int overtakeZones;
    private double maxTempSeen;

    public RaceAnalyzer(SpeedSensor sensor) {
        super(sensor);
        speedWindow        = new ArrayDeque<>();
        tempWindow         = new ArrayDeque<>();
        overtakeProbability= 0.0;
        lastAlert          = "Monitoring...";
        overtakeZones      = 0;
        maxTempSeen        = 0.0;
    }

    @Override
    public TelemetryData read() {
        double speed = sensor.getSpeed();
        double temp  = sensor.getEngineTemp();
        double fuel  = sensor.getFuelFlow();

        updateWindow(speedWindow, speed);
        updateWindow(tempWindow,  temp);

        maxTempSeen        = Math.max(maxTempSeen, temp);
        overtakeProbability= computeOvertakeProbability(speed);
        lastAlert          = generateAlert(speed, temp, fuel);

        if (speed > 310 && overtakeProbability > 70) overtakeZones++;

        return new TelemetryData(speed, temp, fuel, "RaceAnalyzer");
    }

    private void updateWindow(Deque<Double> window, double value) {
        window.addLast(value);
        if (window.size() > WINDOW) window.pollFirst();
    }

    private double rollingAvg(Deque<Double> window) {
        return window.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    private double computeOvertakeProbability(double speed) {
        double avg    = rollingAvg(speedWindow);
        double diff   = speed - avg;
        double base   = 50.0 + diff * 0.8;
        return Math.max(0, Math.min(100, base));
    }

    private String generateAlert(double speed, double temp, double fuel) {
        double avgTemp  = rollingAvg(tempWindow);
        double tempTrend= temp - avgTemp;

        if (temp > 112)           return "⚠ CRITICAL ENGINE TEMP - Reduce power";
        if (tempTrend > 3.5)      return "⚠ Temp rising fast - Check cooling";
        if (temp > 108)           return "! Engine warm - Monitor closely";
        if (fuel > 2.3)           return "! High fuel burn - Lift and coast";
        if (speed > 325)          return "✓ Overtake window OPEN";
        if (speed < 100)          return "↓ Heavy braking zone";
        if (speed > 280)          return "→ Straight sector";
        return "~ Cornering sector";
    }

    @Override
    public String getModeName() {
        return "Race Analyzer";
    }

    @Override
    public String getSummary() {
        return String.format("Avg Speed: %.1f km/h | Avg Temp: %.1f°C | Overtake: %.0f%% | Max Temp: %.1f°C | Zones: %d",
                rollingAvg(speedWindow), rollingAvg(tempWindow),
                overtakeProbability, maxTempSeen, overtakeZones);
    }

    public String getLastAlert()          { return lastAlert; }
    public double getOvertakeProbability(){ return overtakeProbability; }
}
