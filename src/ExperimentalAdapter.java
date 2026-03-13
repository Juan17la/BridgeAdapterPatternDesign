

import java.util.Map;

public class ExperimentalAdapter implements SpeedSensor {

    private final ExperimentalRawSensor experimental;
    private Map<String, Double> lastPacket;

    public ExperimentalAdapter() {
        this.experimental = new ExperimentalRawSensor();
        this.lastPacket   = experimental.sensorPacket();
    }

    private void refreshPacket() {
        lastPacket = experimental.sensorPacket();
    }

    @Override
    public double getSpeed() {
        refreshPacket();
        return lastPacket.getOrDefault("vel", 0.0);
    }

    @Override
    public double getEngineTemp() {
        return lastPacket.getOrDefault("temp", 0.0);
    }

    @Override
    public double getFuelFlow() {
        return lastPacket.getOrDefault("fuel", 0.0);
    }

    public double getBatteryMj() {
        return lastPacket.getOrDefault("battery_mj", 0.0);
    }

    public double getTyreFrontTemp() {
        return lastPacket.getOrDefault("tyre_front_c", 0.0);
    }

    public double getTyreRearTemp() {
        return lastPacket.getOrDefault("tyre_rear_c", 0.0);
    }

    public boolean isDrsActive() {
        return lastPacket.getOrDefault("drs_active", 0.0) > 0.5;
    }

    public double getEngineLoadPercent() {
        return lastPacket.getOrDefault("engine_load", 0.0);
    }

    public String getProviderName() {
        return "Experimental";
    }
}
