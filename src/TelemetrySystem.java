

public abstract class TelemetrySystem {

    protected SpeedSensor sensor;

    public TelemetrySystem(SpeedSensor sensor) {
        this.sensor = sensor;
    }

    public void setSensor(SpeedSensor sensor) {
        this.sensor = sensor;
    }

    public abstract TelemetryData read();

    public abstract String getModeName();

    public abstract String getSummary();
}
