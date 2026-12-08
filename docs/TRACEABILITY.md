# Requirements traceability

Basis: Epics-UserStories_2.pdf; UserStoryMap_Group2-final.pdf (MVP row); Domain-Model__2_.pdf; IA6 assignment and lecture slide 25. Part 1 is create, read and toString(). The MVP map includes subsequent iterations, not only Part 1.

| Story / step task | Feature | Part 1 scope | Scenario definitions |
|---|---|---|---:|
| US-01.1 / O1 | ep01_manage_network | Add and list locations | 3 |
| US-01.2 / O2 | ep01_manage_network | Add points, specify AC/DC, read details | 3 |
| US-03.1 / O6 | ep03_monitor_network | Read stations, points, initial rates and statuses | 2 |
| US-04.1 / O7 | ep04_review_customers | List and search customers | 4 |
| US-05.1 / C1 | ep05_prepare_account | Register with name, email and password | 3 |
| US-06.1 / C4 | ep06_find_charging_point | Read initial energy and parking rates | 3 |
| US-06.2 / C5 | ep06_find_charging_point | List stations/points and read status | 3 |

Every included step task has at least two separate scenario definitions. Tags preserve the original story and step-task identifiers. The business code uses StationManager, Station, ChargingPoint, CustomerManager, Customer, ChargingMode and ChargingPointStatus, with an immutable Tariff value object. Main uses the same business objects without test code.

## Deferred scope
- US-01.3/O3: runtime status updates.
- US-02.1/O4 and US-2.2/O5: owner tariff management, including changes. Initial fixture tariffs are supported for read scenarios only.
- US-04.2/O8 and US-08.1/C9: ledger and billing.
- US-05.2/C2: login/logout (security not required according to slide 24).
- US-05.3/C3: top-ups and payments.
- US-07.1/C6, US-07.2/C7, US-07.3/C8: charging session lifecycle.
- All backlog-only functionality, including updates/removals, filtering, blocking, email confirmation, vehicle details, password resets and exports.

The read scenarios for rates and statuses are retained conservatively because they appear in the story map; the dynamic pricing/network status functionality is assigned to Part 2 in slide 25. The initial customer balance is zero. SessionManager, ChargingSession and ledger classes are deferred. The full domain diagram describes the wider MVP, rather than only the static first iteration.
