package afrm.model;
import afrm.config.Constants;
public class FuelStatus {
   
    double currentFuelLevel;

    public FuelStatus(double currentFuelLevel) {
        this.currentFuelLevel = currentFuelLevel;
    }
    
    // Getter for currentFuelLevel value.
    public double getCurrentFuelLevel() {
        return currentFuelLevel;
    }

    // Boolean check to see if initial fuel provided will be enough to reach the destination.
    public boolean isFuelSufficient(AircraftModel aircraftModel, FlightPlan flightPlan) {
        double distance = flightPlan.getTotalDistanceKm();
        double cruiseSpeed = aircraftModel.cruiseSpeedKmh();
        double consumptionRate = aircraftModel.fuelConsumptionRateKgPerHour();
        double requiredFuel = afrm.calc.FuelCalculator.calculateRequiredFuel(distance, cruiseSpeed, consumptionRate);
        double reserveFuel = afrm.calc.FuelCalculator.calculateRequiredReserveFuel(requiredFuel);
        double totalRequiredFuel = requiredFuel + reserveFuel;

        return currentFuelLevel >= totalRequiredFuel;
    }

    // FuelState check to set the FuelState for the UI based on the current fuel levels and remaining flight variables.
    public FuelState checkFuelStatus(double remainingDistance, double cruiseSpeed, double fuelConsumptionRate, double maxFuelCapacity) {

        double remainingRequiredFuel = afrm.calc.FuelCalculator.calculateRequiredFuel(remainingDistance, cruiseSpeed, fuelConsumptionRate);
        
        double predictedArrivalFuel = afrm.calc.FuelCalculator.calculatePredictedFuelOnArrival(currentFuelLevel, remainingDistance, cruiseSpeed, fuelConsumptionRate);

        double minimumArrivalFuel = afrm.calc.FuelCalculator.calculateEstimatedFuelConsumption(Constants.MARGIN_LOW_FUEL_HOURS, fuelConsumptionRate);

        double criticalArrivalFuel = afrm.calc.FuelCalculator.calculateEstimatedFuelConsumption(Constants.MARGIN_CRITICAL_FUEL_HOURS, fuelConsumptionRate);

        if (maxFuelCapacity < remainingRequiredFuel) {
         
            return FuelState.INSUFFICIENT_CAPACITY;
        }

        if (predictedArrivalFuel < criticalArrivalFuel) {
            return FuelState.CRITICAL;
        }

        if (predictedArrivalFuel < minimumArrivalFuel) {
            return FuelState.LOW;
        }

        return FuelState.NORMAL;
    }    

}
