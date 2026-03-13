

import java.util.ArrayList;
import java.util.List;

public class TelemetryRecorder extends TelemetrySystem {

    private final List<TelemetryData> history;
    private int lapCount;
    private double prevSpeed;
    private boolean wasOnStraight;
    private double totalFuelFlow;
    private double maxSpeedEver;
    private long lapStartTime;

    private static final int MAX_HISTORY = 500;

    public TelemetryRecorder(SpeedSensor sensor) {
        super(sensor);
        history       = new ArrayList<>();
        lapCount      = 0;
        prevSpeed     = 0.0;
        wasOnStraight = false;
        totalFuelFlow = 0.0;
        maxSpeedEver  = 0.0;
        lapStartTime  = System.currentTimeMillis();
    }

    @Override
    public TelemetryData read() {
        double speed = sensor.getSpeed();
        double temp  = sensor.getEngineTemp();
        double fuel  = sensor.getFuelFlow();

        TelemetryData data = new TelemetryData(speed, temp, fuel, "Recorder");

        if (history.size() >= MAX_HISTORY) {
            history.remove(0);
        }
        history.add(data);

        totalFuelFlow += fuel;
        maxSpeedEver   = Math.max(maxSpeedEver, speed);

        detectLapCrossing(speed);
        prevSpeed = speed;

        return data;
    }

    private void detectLapCrossing(double speed) {
        boolean onStraight = speed > 310;
        if (!wasOnStraight && onStraight && prevSpeed < 150) {
            lapCount++;
            long lapTime = System.currentTimeMillis() - lapStartTime;
            lapStartTime = System.currentTimeMillis();
            System.out.printf("[Recorder] Lap %d completed in %.1f s%n", lapCount, lapTime / 1000.0);
        }
        wasOnStraight = onStraight;
    }

    public double getAverageSpeed() {
        return history.stream()
                .mapToDouble(TelemetryData::getSpeed)
                .average().orElse(0);
    }

    public double getAverageTemp() {
        return history.stream()
                .mapToDouble(TelemetryData::getEngineTemp)
                .average().orElse(0);
    }

    public double getAverageFuelFlow() {
        return history.isEmpty() ? 0 : totalFuelFlow / history.size();
    }

    public List<TelemetryData> getHistory() {
        return new ArrayList<>(history);
    }

    public int getLapCount()        { return lapCount; }
    public double getMaxSpeedEver() { return maxSpeedEver; }
    public int getRecordCount()     { return history.size(); }

    @Override
    public String getModeName() {
        return "Telemetry Recorder";
    }

    @Override
    public String getSummary() {
        return String.format("Records: %d | Laps: %d | Avg Speed: %.1f km/h | Max Speed: %.1f km/h | Avg Fuel: %.2f kg/s",
                history.size(), lapCount, getAverageSpeed(), maxSpeedEver, getAverageFuelFlow());
    }
}
