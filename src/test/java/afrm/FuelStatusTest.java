
package afrm;

import afrm.model.FuelStatus;
import afrm.model.AircraftModel;
import afrm.model.FlightPlan;
import afrm.model.FuelState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FuelStatusTest {

    private static final double MAX_FUEL_CAPACITY = 19000.0;

    @Test
    void sufficientFuelReturnsNormal() {
        FuelStatus fuelStatus = new FuelStatus(15000);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(1000, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void lowFuelReturnsLow() {
        FuelStatus fuelStatus = new FuelStatus(4000);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(100, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void criticalFuelReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(1000);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(100, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void insufficientCapacityReturnsInsufficientCapacity() {
        FuelStatus fuelStatus = new FuelStatus(19000);
        assertEquals(FuelState.INSUFFICIENT_CAPACITY,
                fuelStatus.checkFuelStatus(8000, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void zeroFuelReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(0);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(100, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void fuelBelowReserveRequirementReturnsLow() {
        // Enough fuel for the route, but not enough for the 5% reserve.
        FuelStatus fuelStatus = new FuelStatus(6100);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(2000, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void fuelBelowTenPercentReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(1800);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(100, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void fuelAtTwentyFivePercentReturnsNormal() {
        FuelStatus fuelStatus = new FuelStatus(4750);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(1000, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void zeroRemainingDistanceReturnsNormalWithSufficientFuel() {
        FuelStatus fuelStatus = new FuelStatus(15000);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(0, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

        @Test
    void justBelowTenPercentReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(1899.99);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(0, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void atTenPercentReturnsLow() {
        FuelStatus fuelStatus = new FuelStatus(1900);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(0, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void justBelowTwentyFivePercentReturnsLow() {
        FuelStatus fuelStatus = new FuelStatus(4749.99);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(0, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void justBelowRequiredFuelReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(4999);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void exactlyRequiredFuelReturnsLowBecauseReserveNotMet() {
        FuelStatus fuelStatus = new FuelStatus(5000);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void justBelowRequiredPlusReserveReturnsLow() {
        FuelStatus fuelStatus = new FuelStatus(5249);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void justAboveRequiredPlusReserveReturnsNormal() {
        FuelStatus fuelStatus = new FuelStatus(5251);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void capacityJustBelowRequiredFuelReturnsInsufficientCapacity() {
        FuelStatus fuelStatus = new FuelStatus(5000);
        assertEquals(FuelState.INSUFFICIENT_CAPACITY,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, 4999));
    }

    @Test
    void capacityEqualToRequiredFuelIsNotInsufficientCapacity() {
        FuelStatus fuelStatus = new FuelStatus(5000);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, 5000));
    }

    @Test
    void insufficientCapacityTakesPriorityOverCritical() {
        FuelStatus fuelStatus = new FuelStatus(0);
        assertEquals(FuelState.INSUFFICIENT_CAPACITY,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, 4999));
    }

    @Test
    void capacityCheckIgnoresReserveInBaseline() {
        // Capacity 5100 covers the route (5000) but not route + reserve (5250).
        // Baseline does not flag this as INSUFFICIENT_CAPACITY (recorded as a limitation).
        FuelStatus fuelStatus = new FuelStatus(5100);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, 5100));
    }

    @Test
    void negativeRemainingDistanceReturnsNormal() {
        FuelStatus fuelStatus = new FuelStatus(15000);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(-50, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void getCurrentFuelLevelReturnsConstructorValue() {
        FuelStatus fuelStatus = new FuelStatus(1234.5);
        assertEquals(1234.5, fuelStatus.getCurrentFuelLevel());
    }

    @Test
    void isFuelSufficientReturnsTrueWithRouteFuelAndReserve() {
        // BRS-JFK on the default model needs about 10138 kg, or 10645 kg with the 5% reserve.
        FuelStatus fuelStatus = new FuelStatus(10700);
        assertTrue(fuelStatus.isFuelSufficient(AircraftModel.defaultModel(),
                new FlightPlan("BRS", "JFK", 3380.0)));
    }

    @Test
    void isFuelSufficientReturnsFalseWithoutReserve() {
        FuelStatus fuelStatus = new FuelStatus(10300);
        assertFalse(fuelStatus.isFuelSufficient(AircraftModel.defaultModel(),
                new FlightPlan("BRS", "JFK", 3380.0)));
    }

    @Test
    void isFuelSufficientReturnsFalseForInfeasibleRoute() {
        FuelStatus fuelStatus = new FuelStatus(19000);
        assertFalse(fuelStatus.isFuelSufficient(AircraftModel.defaultModel(),
                new FlightPlan("BRS", "SNG", 10600.0)));
    }
}
