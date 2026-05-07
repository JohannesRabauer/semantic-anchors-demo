# 002. Use Repository Pattern over Active Record

**Date:** 2026-05-07
**Status:** Accepted

## Context

Quarkus Panache offers two persistence patterns:

- **Active Record** (`PanacheEntity`): domain entities carry their own CRUD methods
  (`entity.persist()`, `Entity.listAll()`). The scaffold (`MyEntity`) uses this pattern.
- **Repository** (`PanacheRepository`): domain entities are plain JPA classes; a
  separate repository class owns all queries for that entity.

The choice affects three things that matter for this project:

1. **DDD alignment** — domain entities in the Active Record pattern have a direct
   dependency on the persistence framework. This violates the Dependency Inversion
   Principle: the domain layer should know nothing about infrastructure.

2. **Testability** — `TimetableService` enforces BR-01–BR-05. Unit-testing these
   rules without hitting a database requires injectable collaborators. Active Record
   entities cannot be easily mocked; repositories can.

3. **Consistency with arc42** — the building block view (section 5.2) already names
   `StationRepository`, `TrainRepository`, and `TimetableRepository` as distinct
   components. Active Record would contradict the documented architecture before the
   first line of domain code is written.

### Pugh Matrix

Quality goals from arc42 section 1.2. Scale: −1 worse, 0 neutral, +1 better than baseline.
Baseline = Active Record.

| Quality Goal | Active Record | Repository | Plain JPA (EntityManager) |
|---|:---:|:---:|:---:|
| API contract stability | 0 | 0 | 0 |
| Functional correctness (testable BRs) | 0 | +1 | 0 |
| Maintainability (separation of concerns) | 0 | +1 | −1 |
| Operability (unit-testable service layer) | 0 | +1 | 0 |
| **Total** | **0** | **+3** | **−1** |

Active Record scores zero — it is the baseline, not a bad choice in general, but
it does not serve the specific quality goals of this project.
Plain JPA scores −1 due to higher boilerplate with no benefit here.

## Decision

We will use the **Repository Pattern** (`PanacheRepository`) for all domain entities.

Concretely:
- `Train`, `Station`, `Timetable`, and `Stop` are plain JPA entity classes with no
  Panache inheritance.
- `TrainRepository`, `StationRepository`, and `TimetableRepository` are CDI beans
  that implement `PanacheRepository<T>` and own all queries.
- `MyEntity` (the scaffold placeholder) is deleted.
- No service class calls persistence methods directly — all DB access goes through
  a repository.

## Consequences

**Positive:**
- `TimetableService` can be unit-tested with mocked repositories — no Quarkus test
  container needed for business rule tests.
- Domain entities contain only domain logic; the infrastructure dependency is
  isolated in the repository layer.
- Consistent with the building block view in arc42, section 5.2.
- Custom queries (e.g., "find overlapping timetables") live in one place and are
  named, not scattered across service classes.

**Negative:**
- More files than Active Record: one entity class + one repository class per
  aggregate root instead of one.
- `MyEntity` must be deleted and its migration example removed — small cleanup
  cost before domain code starts.
