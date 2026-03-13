

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TelemetryData {

    private final double speed;
    private final double engineTemp;
    private final double fuelFlow;
    private final String timestamp;
    private final String source;
    private final String status;
    private final String ersMode;
    private final double fuelFlowPercent;

    public TelemetryData(double speed, double engineTemp, double fuelFlow, String source) {
        this.speed        = Math.round(speed       * 10.0) / 10.0;
        this.engineTemp   = Math.round(engineTemp  * 10.0) / 10.0;
        this.fuelFlow     = Math.round(fuelFlow    * 100.0) / 100.0;
        this.source       = source;
        this.timestamp    = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        this.status       = computeStatus();
        this.ersMode      = computeErsMode();
        this.fuelFlowPercent = (fuelFlow / 2.5) * 100.0;
    }

    private String computeStatus() {
        if (engineTemp > 112) return "CRITICAL";
        if (engineTemp > 107) return "WARNING";
        if (speed > 320)      return "FULL POWER";
        if (speed < 110)      return "BRAKING";
        return "NOMINAL";
    }

    private String computeErsMode() {
        if (speed > 310)      return "DEPLOY";
        if (speed < 130)      return "HARVEST";
        return "NEUTRAL";
    }

    public double getSpeed()           { return speed; }
    public double getEngineTemp()      { return engineTemp; }
    public double getFuelFlow()        { return fuelFlow; }
    public String getTimestamp()       { return timestamp; }
    public String getSource()          { return source; }
    public String getStatus()          { return status; }
    public String getErsMode()         { return ersMode; }
    public double getFuelFlowPercent() { return fuelFlowPercent; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Speed: %.1f km/h | Temp: %.1f°C | Fuel: %.2f kg/s | ERS: %s | Status: %s",
                timestamp, source, speed, engineTemp, fuelFlow, ersMode, status);
    }
}
