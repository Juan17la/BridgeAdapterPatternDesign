

public class Dashboard extends TelemetrySystem {

    private double peakSpeed;
    private double minSpeed;
    private int readCount;
    private double avgSpeed;

    public Dashboard(SpeedSensor sensor) {
        super(sensor);
        peakSpeed = 0.0;
        minSpeed  = Double.MAX_VALUE;
        readCount = 0;
        avgSpeed  = 0.0;
    }

    @Override
    public TelemetryData read() {
        double speed = sensor.getSpeed();
        double temp  = sensor.getEngineTemp();
        double fuel  = sensor.getFuelFlow();

        peakSpeed = Math.max(peakSpeed, speed);
        minSpeed  = Math.min(minSpeed,  speed);
        avgSpeed  = (avgSpeed * readCount + speed) / (readCount + 1);
        readCount++;

        return new TelemetryData(speed, temp, fuel, "Dashboard");
    }

    @Override
    public String getModeName() {
        return "Live Dashboard";
    }

    @Override
    public String getSummary() {
        if (readCount == 0) return "No data yet.";
        return String.format("Peak: %.1f km/h | Min: %.1f km/h | Avg: %.1f km/h | Reads: %d",
                peakSpeed, minSpeed, avgSpeed, readCount);
    }

    public String getThrottleMap(double speed) {
        if (speed > 320) return "100% - DRS Zone";
        if (speed > 260) return String.format("%.0f%%", 70 + (speed - 260) / 2.0);
        if (speed > 150) return String.format("%.0f%%", 40 + (speed - 150) / 3.7);
        return String.format("%.0f%% - Braking", Math.max(0, (speed - 60) / 1.5));
    }
}
