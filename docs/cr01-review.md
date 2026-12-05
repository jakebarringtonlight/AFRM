# Review Record CR-01

Item reviewed: CR-01.

Review method: Code walkthrough against checklist. Tool analyis (JaCoCo 0.8.14). Unit test and scenario simulation analyis.

## Checklist

Check / Result / Evidence

1. Does code implement R1 through R6? / Yes / Traceability in change-log.md
2. No magic numbers, constants are in Constants.java / Yes / Constants.java
3. Consistent unit handling / Yes / Classes use consistent units kg/km/kgh/kmh
4. Invalid inputs handled? / Partially / Invalid inputs set to 0.
5. Are boundaries testsed? / Yes / Boundary unit tests.
6. Is all code reachable? / No - Fixed / See finding F-1.
7. Do scenarios run as expected? / Yes / All scenarios have expected outcome.
8. Do all tests pass? / No - Fixed / See finding F-2.

## Findings

- F-1: the 'predictedArrivalFuel < 0' CRITICAL was unreachable after code changes, JaCoCo identified this. Fixed by reworking the checks so all checks are reachable and necessary.

- F-2: some unit tests failed after code changes, needed updating to be in line with the new expected behaviour. Fixed by updating unit tests to expect the correct outcomes.

## Outcome

F-1 and F-2 closed. Review signed off and code merged under PR #4 and tag v1.2.0.
