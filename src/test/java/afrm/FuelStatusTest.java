
package afrm;

import afrm.model.AircraftModel;
import afrm.model.FlightPlan;
import afrm.model.FuelStatus;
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
    void zeroRemainingDistanceReturnsNormalWithSufficientFuel() {
        FuelStatus fuelStatus = new FuelStatus(15000);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(0, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void lowFuelReturnsLow() {
        FuelStatus fuelStatus = new FuelStatus(1500);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(100, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void criticalFuelReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(200);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(100, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void lowCapacityPercentageNearDestinationReturnsNormal() {
        FuelStatus fuelStatus = new FuelStatus(1800);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(100, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void lowCapacityPercentageWithHeadwindNearDestinationReturnsNormal() {
        FuelStatus fuelStatus = new FuelStatus(3700);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(100, 633.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void justBelowRequiredFuelReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(4999);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void exactlyRequiredFuelReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(5000);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void justBelowArrivalMarginReturnsLow() {
        FuelStatus fuelStatus = new FuelStatus(5499);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void exactlyAtArrivalMarginReturnsNormal() {
        FuelStatus fuelStatus = new FuelStatus(5500);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void justAboveOldReserveThresholdIsStillLowInsideArrivalMargin() {
        FuelStatus fuelStatus = new FuelStatus(5251);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, MAX_FUEL_CAPACITY));
    }

    @Test
    void justBelowArrivalMarginAtDestinationReturnsLow() {
        FuelStatus fuelStatus = new FuelStatus(1249);
        assertEquals(FuelState.LOW,
                fuelStatus.checkFuelStatus(0, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void zeroFuelAtDestinationReturnsCritical() {
        FuelStatus fuelStatus = new FuelStatus(0);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(0, 833.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void arrivalMarginScalesWithBurnRate() {
        assertEquals(FuelState.LOW,
                new FuelStatus(10999).checkFuelStatus(5000, 1000, 2000, MAX_FUEL_CAPACITY));
        assertEquals(FuelState.NORMAL,
                new FuelStatus(11001).checkFuelStatus(5000, 1000, 2000, MAX_FUEL_CAPACITY));
    }

    @Test
    void increasedBurnRateRaisesAdvisoryForSameFuelAndDistance() {
        FuelStatus fuelStatus = new FuelStatus(13250);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(2129.75, 833.5, 2500, MAX_FUEL_CAPACITY));
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(2129.75, 833.5, 4900, MAX_FUEL_CAPACITY));
    }

    @Test
    void headwindIncreasesRequiredFuelAndRaisesAdvisory() {
        FuelStatus fuelStatus = new FuelStatus(4500);
        assertEquals(FuelState.NORMAL,
                fuelStatus.checkFuelStatus(1000, 833.5, 2500, MAX_FUEL_CAPACITY));
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(1000, 633.5, 2500, MAX_FUEL_CAPACITY));
    }

    @Test
    void headwindCanMakeDestinationUnreachable() {
        FuelStatus fuelStatus = new FuelStatus(3900);
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(1000, 633.5, 2500, MAX_FUEL_CAPACITY));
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
        assertEquals(FuelState.CRITICAL,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, 5000));
    }

    @Test
    void insufficientCapacityTakesPriorityOverCritical() {
        FuelStatus fuelStatus = new FuelStatus(0);
        assertEquals(FuelState.INSUFFICIENT_CAPACITY,
                fuelStatus.checkFuelStatus(5000, 1000, 1000, 4999));
    }

    @Test
    void getCurrentFuelLevelReturnsConstructorValue() {
        FuelStatus fuelStatus = new FuelStatus(1234.5);
        assertEquals(1234.5, fuelStatus.getCurrentFuelLevel());
    }

    @Test
    void isFuelSufficientReturnsTrueWithRouteFuelAndReserve() {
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
    void isFuelSufficientIsFalseJustBelowRouteFuelPlusReserve() {
        assertFalse(new FuelStatus(10644).isFuelSufficient(AircraftModel.defaultModel(),
                new FlightPlan("BRS", "JFK", 3380.0)));
    }

    @Test
    void isFuelSufficientIsTrueJustAboveRouteFuelPlusReserve() {
        assertTrue(new FuelStatus(10646).isFuelSufficient(AircraftModel.defaultModel(),
                new FlightPlan("BRS", "JFK", 3380.0)));
    }

    @Test
    void isFuelSufficientReturnsFalseForInfeasibleRoute() {
        FuelStatus fuelStatus = new FuelStatus(19000);
        assertFalse(fuelStatus.isFuelSufficient(AircraftModel.defaultModel(),
                new FlightPlan("BRS", "SNG", 10600.0)));
    }
}