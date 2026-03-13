

public class MarelliRawSensor {

    private final CircuitProfile circuit;
    private double oilTemp;
    private double waterTemp;
    private double fuelConsumed;

    private static final double BASE_OIL_TEMP   = 90.0;
    private static final double BASE_WATER_TEMP = 80.0;
    private static final double OIL_HEAT_COEFF  = 0.19;
    private static final double WATER_HEAT_COEFF= 0.25;
    private static final double OIL_COOL_COEFF  = 0.05;
    private static final double WATER_COOL_COEFF= 0.06;

    public MarelliRawSensor() {
        circuit      = new CircuitProfile();
        oilTemp      = BASE_OIL_TEMP;
        waterTemp    = BASE_WATER_TEMP;
        fuelConsumed = 0.0;
    }

    public double readVelocity() {
        double base  = circuit.getTargetSpeed();
        double jitter = (Math.random() * 6.0) - 3.0;
        double drift  = Math.sin(System.currentTimeMillis() / 3000.0) * 1.5;
        return Math.max(55, base + jitter + drift);
    }

    public double readTemperature() {
        double speed     = circuit.getTargetSpeed();
        double heatLoad  = (speed / 340.0);
        oilTemp   += heatLoad * OIL_HEAT_COEFF   - (oilTemp   - BASE_OIL_TEMP)   * OIL_COOL_COEFF;
        waterTemp += heatLoad * WATER_HEAT_COEFF  - (waterTemp - BASE_WATER_TEMP) * WATER_COOL_COEFF;
        double blended = (oilTemp * 0.45) + (waterTemp * 0.55);
        double noise   = (Math.random() * 3.0) - 1.5;
        return Math.max(70, Math.min(125, blended + noise));
    }

    public double fuelFlowRate() {
        double speed    = circuit.getTargetSpeed();
        double baseFlow = 0.35 + (speed / 340.0) * 2.1;
        double throttle = speed > 280 ? 1.0 : (speed / 280.0);
        double rate     = baseFlow * throttle;
        fuelConsumed   += rate * 0.0005;
        double noise    = (Math.random() * 0.12) - 0.06;
        return Math.max(0.1, Math.min(2.5, rate + noise));
    }

    public double getTotalFuelConsumed() {
        return Math.round(fuelConsumed * 100.0) / 100.0;
    }
}
