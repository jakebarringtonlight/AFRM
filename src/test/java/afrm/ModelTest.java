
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
    void getScenarioReturnsMatchingScenario() {
        FlightScenario scenario = FlightSimData.getScenario("tight");
        assertNotNull(scenario);
        assertEquals("tight", scenario.scenarioID());
        assertEquals("MCO", scenario.flightPlan().getDestinationAirport());
        assertEquals(15900.0, scenario.initialFuelKg());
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

        assertEquals(2, FlightSimData.getScenario("leak").events().size());
        
        FlightSimData.Event leak1 = FlightSimData.getScenario("leak").events().get(0);
        assertEquals(EventType.EXTRA_BURN_KG_PER_HOUR, leak1.type());
        assertEquals(1.5, leak1.startHour());
        assertEquals(1900.0, leak1.value());

        FlightSimData.Event leak2 = FlightSimData.getScenario("leak").events().get(1);
        assertEquals(EventType.EXTRA_BURN_KG_PER_HOUR, leak2.type());
        assertEquals(3.0, leak2.startHour());
        assertEquals(1000.0, leak2.value());
    }

    @Test
    void preFlightCheckPassesTightScenario() {
        FlightScenario scenario = FlightSimData.getScenario("tight");
        FuelStatus fuelStatus = new FuelStatus(scenario.initialFuelKg());
        assertTrue(fuelStatus.isFuelSufficient(scenario.aircraftModel(), scenario.flightPlan()));
    }
}