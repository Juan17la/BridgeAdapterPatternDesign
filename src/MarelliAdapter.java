

public class MarelliAdapter implements SpeedSensor {

    private final MarelliRawSensor marelli;

    public MarelliAdapter() {
        this.marelli = new MarelliRawSensor();
    }

    @Override
    public double getSpeed() {
        return marelli.readVelocity();
    }

    @Override
    public double getEngineTemp() {
        return marelli.readTemperature();
    }

    @Override
    public double getFuelFlow() {
        return marelli.fuelFlowRate();
    }

    public double getTotalFuelConsumed() {
        return marelli.getTotalFuelConsumed();
    }

    public String getProviderName() {
        return "Marelli";
    }
}
