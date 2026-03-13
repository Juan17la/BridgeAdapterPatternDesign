

public class BoschRawSensor {

    private final CircuitProfile circuit;
    private double coolantTemp;
    private double fuelMass;
    private double prevSpeed;

    private static final double AMBIENT_TEMP    = 28.0;
    private static final double COOLING_FACTOR  = 0.04;
    private static final double HEAT_PER_SPEED  = 0.22;
    private static final double TOTAL_FUEL_KG   = 110.0;

    public BoschRawSensor() {
        circuit     = new CircuitProfile();
        coolantTemp = 82.0;
        fuelMass    = TOTAL_FUEL_KG;
        prevSpeed   = 200.0;
    }

    public double getSpeed() {
        double base  = circuit.getTargetSpeed();
        double noise = (Math.random() * 5.0) - 2.5;
        double accel = base - prevSpeed;
        prevSpeed    = base;
        return Math.max(60, base + noise + accel * 0.1);
    }

    public double getEngineTemp() {
        double speed     = circuit.getTargetSpeed();
        double heatInput = (speed / 340.0) * HEAT_PER_SPEED;
        double cooling   = (coolantTemp - AMBIENT_TEMP) * COOLING_FACTOR;
        coolantTemp      = coolantTemp + heatInput - cooling;
        double noise     = (Math.random() * 2.0) - 1.0;
        return Math.max(75, Math.min(120, coolantTemp + noise));
    }

    public double getFuelUsage() {
        double speed    = circuit.getTargetSpeed();
        double flowRate = 0.4 + (speed / 340.0) * 2.0;
        fuelMass        = Math.max(0, fuelMass - (flowRate * 0.0005));
        double noise    = (Math.random() * 0.15) - 0.07;
        return Math.max(0.1, Math.min(2.5, flowRate + noise));
    }

    public double getRemainingFuelKg() {
        return Math.round(fuelMass * 10.0) / 10.0;
    }
}
