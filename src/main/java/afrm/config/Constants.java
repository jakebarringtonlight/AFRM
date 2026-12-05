package afrm.config;

public final class Constants{
    
    private Constants() {}

    // Constants for fuel status messages and reserve fraction

    public static final String INSUFFICIENT_FUEL_CAPACITY_WARNING_MESSAGE = "Warning: Insufficient fuel capacity for the flight plan.";
    public static final String NORMAL_FUEL_STATUS_MESSAGE = "Fuel Status: NORMAL";
    public static final String LOW_FUEL_WARNING_MESSAGE = "Warning: LOW FUEL";
    public static final String CRITICAL_FUEL_WARNING_MESSAGE = "Warning: CRITICAL FUEL LEVEL";
    
    public static final double RESERVE_FRACTION = 0.05;

    public static final double MARGIN_LOW_FUEL_HOURS = 0.5;
    public static final double MARGIN_CRITICAL_FUEL_HOURS = 0.25;
}
