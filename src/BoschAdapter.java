

public class BoschAdapter implements SpeedSensor {

    private final BoschRawSensor bosch;

    public BoschAdapter() {
        this.bosch = new BoschRawSensor();
    }

    @Override
    public double getSpeed() {
        return bosch.getSpeed();
    }

    @Override
    public double getEngineTemp() {
        return bosch.getEngineTemp();
    }

    @Override
    public double getFuelFlow() {
        return bosch.getFuelUsage();
    }

    public double getRemainingFuel() {
        return bosch.getRemainingFuelKg();
    }

    public String getProviderName() {
        return "Bosch";
    }
}
