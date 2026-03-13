

import java.util.HashMap;
import java.util.Map;

public class ExperimentalRawSensor {

    private final CircuitProfile circuit;
    private double batteryCharge;
    private double tyreFrontTemp;
    private double tyreRearTemp;
    private double engineLoad;
    private double totalFuelBurned;

    private static final double BATTERY_MAX     = 4.0;
    private static final double TYRE_BASE_FRONT = 88.0;
    private static final double TYRE_BASE_REAR  = 95.0;

    public ExperimentalRawSensor() {
        circuit        = new CircuitProfile();
        batteryCharge  = BATTERY_MAX;
        tyreFrontTemp  = TYRE_BASE_FRONT;
        tyreRearTemp   = TYRE_BASE_REAR;
        engineLoad     = 0.0;
        totalFuelBurned= 0.0;
    }

    public Map<String, Double> sensorPacket() {
        double speed = circuit.getTargetSpeed();
        engineLoad   = speed / 340.0;

        updateBattery(speed);
        updateTyreTemps(speed);

        double rawFuel = 0.38 + engineLoad * 2.05 + (Math.random() * 0.18) - 0.09;
        totalFuelBurned += rawFuel * 0.0005;

        Map<String, Double> packet = new HashMap<>();
        packet.put("vel",          speed + (Math.random() * 7) - 3.5);
        packet.put("temp",         82.0 + engineLoad * 28.0 + (Math.random() * 4) - 2.0);
        packet.put("fuel",         Math.max(0.1, Math.min(2.5, rawFuel)));
        packet.put("battery_mj",   Math.round(batteryCharge * 100.0) / 100.0);
        packet.put("tyre_front_c", Math.round(tyreFrontTemp * 10.0) / 10.0);
        packet.put("tyre_rear_c",  Math.round(tyreRearTemp  * 10.0) / 10.0);
        packet.put("engine_load",  Math.round(engineLoad    * 1000.0) / 10.0);
        packet.put("drs_active",   speed > 290 ? 1.0 : 0.0);
        packet.put("lap_progress", circuit.getLapProgress());
        packet.put("fuel_burned",  Math.round(totalFuelBurned * 100.0) / 100.0);
        return packet;
    }

    private void updateBattery(double speed) {
        if (speed > 300) {
            batteryCharge = Math.max(0, batteryCharge - 0.005);
        } else if (speed < 140) {
            batteryCharge = Math.min(BATTERY_MAX, batteryCharge + 0.008);
        }
    }

    private void updateTyreTemps(double speed) {
        double load      = speed / 340.0;
        tyreFrontTemp   += (load * 0.12) - (tyreFrontTemp - TYRE_BASE_FRONT) * 0.02;
        tyreRearTemp    += (load * 0.16) - (tyreRearTemp  - TYRE_BASE_REAR)  * 0.02;
        tyreFrontTemp   += (Math.random() * 1.5) - 0.75;
        tyreRearTemp    += (Math.random() * 1.5) - 0.75;
        tyreFrontTemp    = Math.max(65, Math.min(115, tyreFrontTemp));
        tyreRearTemp     = Math.max(70, Math.min(120, tyreRearTemp));
    }
}
