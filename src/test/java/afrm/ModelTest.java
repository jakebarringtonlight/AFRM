
package afrm;

import afrm.config.Data;
import afrm.model.AircraftModel;
import afrm.model.FlightPlan;
import afrm.model.FlightSnapshot;
import afrm.model.FuelState;
import afrm.model.FuelStatus;
import afrm.sim.FlightSimData;
import afrm.sim.FlightSimData.EventType;
import afrm.sim.FlightSimData.FlightScenario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelTest {

    @Test
    void defaultModelUsesConfiguredData() {
        AircraftModel model = AircraftModel.defaultModel();
        assertEquals(Data.MODEL_NAME, model.modelName());
        assertEquals(19000.0, model.maxFuelCapacityKg());
        assertEquals(42000.0, model.emptyWeightKg());
        assertEquals(78000.0, model.maxTakeoffWeightKg());
        assertEquals(2500.0, model.fuelConsumptionRateKgPerHour());
        assertEquals(833.5, model.cruiseSpeedKmh());
        assertEquals(6000.0, model.maxRangeKm());
    }

    @Test
    void flightPlanReturnsConstructorValues() {
        FlightPlan plan = new FlightPlan("BRS", "JFK", 3380.0);
        assertEquals("BRS", plan.getDepartureAirport());
        assertEquals("JFK", plan.getDestinationAirport());
        assertEquals(3380.0, plan.getTotalDistanceKm());
    }

    @Test
    void flightSnapshotReturnsConstructorValues() {
        FlightSnapshot snapshot = new FlightSnapshot("s1", 1.5, 100.0, 200.0, 2500.0, "JFK", FuelState.LOW);
        assertEquals("s1", snapshot.scenarioID());
        assertEquals(1.5, snapshot.elapsedTime());
        assertEquals(100.0, snapshot.distanceToDestination());
        assertEquals(200.0, snapshot.fuelRemaining());
        assertEquals(2500.0, snapshot.averageFuelConsumptionPerHour());
        assertEquals("JFK", snapshot.destination());
        assertEquals(FuelState.LOW, snapshot.fuelState());
    }

    @Test
    void getScenarioReturnsMatchingScenario() {
        FlightScenario scenario = FlightSimData.getScenario("tight");
        assertNotNull(scenario);
        assertEquals("tight", scenario.scenarioID());
        assertEquals("MCO", scenario.flightPlan().getDestinationAirport());
        assertEquals(18500.0, scenario.initialFuelKg());
    }

    @Test
    void getScenarioReturnsNullForUnknownId() {
        assertNull(FlightSimData.getScenario("does-not-exist"));
    }

    @Test
    void scenarioListContainsFiveScenarios() {
        assertEquals(5, FlightSimData.SCENARIOS.size());
    }

    @Test
    void scenarioEventsMatchReadme() {
        assertTrue(FlightSimData.getScenario("normal").events().isEmpty());

        FlightSimData.Event headwind = FlightSimData.getScenario("headwind").events().get(0);
        assertEquals(EventType.HEADWIND_KMH, headwind.type());
        assertEquals(200.0, headwind.value());

        FlightSimData.Event leak = FlightSimData.getScenario("leak").events().get(0);
        assertEquals(EventType.EXTRA_BURN_KG_PER_HOUR, leak.type());
        assertEquals(1.5, leak.startHour());
        assertEquals(2400.0, leak.value());
    }

    @Test
    void preFlightCheckPassesTightScenarioBecauseItIgnoresHeadwind() {
        // Recorded as a limitation: the pre-flight check does not include scenario events.
        FlightScenario scenario = FlightSimData.getScenario("tight");
        FuelStatus fuelStatus = new FuelStatus(scenario.initialFuelKg());
        assertTrue(fuelStatus.isFuelSufficient(scenario.aircraftModel(), scenario.flightPlan()));
    }
}