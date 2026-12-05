
package afrm;

import afrm.calc.FuelCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FuelCalculatorTest {

    @Test
    void calculateFlightTimeReturnsCorrectValue() {
        double result = FuelCalculator.calculateFlightTime(1000, 500);
        assertEquals(2.0, result);
    }

    @Test
    void calculateRequiredReserveFuelReturnsFivePercent() {
        double result = FuelCalculator.calculateRequiredReserveFuel(10000);
        assertEquals(500, result);
    }

    @Test
    void calculateRemainingRangeReturnsCorrectValue() {
        double result = FuelCalculator.calculateRemainingRange(5000, 2500, 500);
        assertEquals(1000, result);
    }

    @Test
    void calculateFlightTimeReturnsZeroForInvalidInputs() {
        assertEquals(0, FuelCalculator.calculateFlightTime(0, 500));
        assertEquals(0, FuelCalculator.calculateFlightTime(1000, 0));
        assertEquals(0, FuelCalculator.calculateFlightTime(-1000, 500));
    }

    @Test
    void calculateRequiredFuelReturnsCorrectValue() {
        double result = FuelCalculator.calculateRequiredFuel(1000, 500, 1000);
        assertEquals(2000, result);
    }

    @Test
    void calculateRemainingRangeReturnsZeroWithNoFuel() {
        double result = FuelCalculator.calculateRemainingRange(0, 2500, 500);
        assertEquals(0, result);
    }

    @Test
    void calculateRemainingPossibleFlightTimeReturnsZeroWithNoFuel() {
        double result = FuelCalculator.calculateRemainingPossibleFlightTime(0, 2500);
        assertEquals(0, result);
    }

    @Test
    void calculateFlightTimeReturnsZeroForNegativeSpeed() {
        assertEquals(0, FuelCalculator.calculateFlightTime(1000, -500));
    }

    @Test
    void calculateRequiredFuelReturnsZeroForInvalidInputs() {
        assertEquals(0, FuelCalculator.calculateRequiredFuel(0, 500, 1000));
        assertEquals(0, FuelCalculator.calculateRequiredFuel(1000, 0, 1000));
        assertEquals(0, FuelCalculator.calculateRequiredFuel(1000, 500, 0));
    }

    @Test
    void calculateRequiredReserveFuelReturnsZeroForZeroOrNegativeFuel() {
        assertEquals(0, FuelCalculator.calculateRequiredReserveFuel(0));
        assertEquals(0, FuelCalculator.calculateRequiredReserveFuel(-100));
    }

    @Test
    void calculateEstimatedFuelConsumptionReturnsCorrectValue() {
        double result = FuelCalculator.calculateEstimatedFuelConsumption(2.0, 2500);
        assertEquals(5000, result);
    }

    @Test
    void calculateEstimatedFuelConsumptionReturnsZeroForInvalidInputs() {
        assertEquals(0, FuelCalculator.calculateEstimatedFuelConsumption(0, 2500));
        assertEquals(0, FuelCalculator.calculateEstimatedFuelConsumption(2, 0));
    }

    @Test
    void calculateRemainingPossibleFlightTimeReturnsCorrectValue() {
        double result = FuelCalculator.calculateRemainingPossibleFlightTime(5000, 2500);
        assertEquals(2.0, result);
    }

    @Test
    void calculateRemainingPossibleFlightTimeReturnsZeroForZeroConsumption() {
        assertEquals(0, FuelCalculator.calculateRemainingPossibleFlightTime(5000, 0));
    }

    @Test
    void calculateRemainingRangeReturnsZeroForInvalidInputs() {
        assertEquals(0, FuelCalculator.calculateRemainingRange(5000, 0, 500));
        assertEquals(0, FuelCalculator.calculateRemainingRange(5000, 2500, 0));
    }
    @Test
    void calculatePredictedArrivalFuelReturnsSurplusOrShortfall() {
        assertEquals(1000, FuelCalculator.calculatePredictedFuelOnArrival(6000, 5000, 1000, 1000));
        assertEquals(-1000, FuelCalculator.calculatePredictedFuelOnArrival(4000, 5000, 1000, 1000));
    }

    @Test
    void calculatePredictedArrivalFuelIgnoresInvalidDistance() {
        assertEquals(6000, FuelCalculator.calculatePredictedFuelOnArrival(6000, 0, 1000, 1000));
    }
}
