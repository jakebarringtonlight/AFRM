# Change Log

## CR-01 Fuel prediction status logic

Raised:      03.12.2026
Implemented: 04.12.2026
Merged:      05.12.2026

Branch:  CR-01
PR:      #4
Version: 1.1.1 -> 1.2.0  

### Justification

Fuel logic in baseline 1.1.0 and 1.1.1 used set fixed frations of the remaining required fuel plus the reserve fraction. The better approach suggested in CR-01 was to update the logic to use predicted fuel consumption against the remaining fuel to set fuel status, with LOW if margin is tight, and CRITICAL if it is extremely tight.

- OBS-04 identified the reserve fraction was applied throughout the flight scenario.

- OBS-06 identified redundant code in the check fuel status logic.

### Requirements for CR-01

ID / Requirement

- R1 / Status should be determined based on predicted fuel upon arrival.

- R2 / LOW status when predicted fuel on arrival can provide below 0.5h flight time at the current burn rate.

- R3 / CRITICAL status when predicted fuel on arrival can provide below 0.25h flight time at the current burn rate.

- R4 / INSUFFICIENT_CAPACITY when maximum tank capacity is less than the remaining required fuel.

- R5 / The 5% reserve fuel should only apply in pre-flight check.

- R6 / Redundant code identified in OBS-06 should be removed.

### Implementation

- New method 'calculatePredictedFuelOnArrival'.

- 2 new constants: 'MARGIN_LOW_FUEL_HOURS = 0.5' and 'MARGIN_CRITICAL_FUEL_HOURS = 0.25'

- 'checkFuelStatus' reworked to use predicted fuel on arrival.

- FlightSimData update for leak scenario - leak has 2 stages for fuel state to go from LOW to CRITICAL for verification.

### Verification

- Updated unit tests all passing (58/58).

- Coverage 100% of expected unit test coverage as per JaCoCo.

- Scenarios changed and verified:
Headwind - Updated to show NORMAL output.
Leak - Updated to have 2 stages of leak, shows NORMAL then LOW then CRITICAL.
Tight - Updated to show LOW throughout flight rather than nearing the end.

### Impact assessment

- Safety critical: Updated fuel status logic improves safety as warnings are provided sooner based on prediction rather than deteced when fuel level is already low/critical.

- Tests: 7 tests from previous baselines need updating to apply new prediction logic rather than legacy percentage behaviour.

- Unaffected: Normal and Insufficient Capacity scenarios. Simulator, logger and pre-flight check.

### Limitations

- The simulator provides a burn rate rather than modelling burn rate from sensors.

- Pre-flight check ignores scenario events that start at time 0.0.

- 0.5h LOW and 0.25h CRITICAL margins are not based on regulatory values, they are prototype margins.