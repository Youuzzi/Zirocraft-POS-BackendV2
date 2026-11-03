# ZiroPOS --- Dependency and Integration Rules

**Document ID:** ZP-ARCH-004\
**Status:** PROPOSED --- Enforce after module boundaries are approved

------------------------------------------------------------------------

## 1. Purpose

This document defines how modules communicate and which dependencies are
allowed. It prevents a modular monolith from becoming a layered monolith
with unrestricted cross-package access.

## 2. Dependency principles

1.  Dependencies point toward stable business abstractions, not
    arbitrary implementation details.
2.  Shared core must not import specialized business modules.
3.  Business modules may depend on approved core contracts.
4.  Platform modules may provide entitlement/configuration services to
    application use cases through explicit contracts.
5.  Infrastructure implements technical interfaces and must not own
    business decisions.
6.  Cross-module repository access is prohibited unless an explicit,
    reviewed contract grants it.
7.  Circular dependencies are prohibited.
8.  Module boundaries must be testable.

## 3. Conceptual dependency map

``` text
                 ┌────────────────────┐
                 │    bootstrap       │
                 │ composition root   │
                 └─────────┬──────────┘
                           │ wires
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
     core/*             business/*         platform/*
        ▲                  │                  │
        │                  └──────┬───────────┘
        │                         │ uses approved contracts
        └─────────────────────────┘

                 infrastructure/*
          implements technical adapters
          and framework integration
```

The diagram is conceptual. The exact dependency graph must be generated
from the repository and validated before migration.

## 4. Allowed dependency rules

  ----------------------------------------------------------------------------
  From                    To                      Rule
  ----------------------- ----------------------- ----------------------------
  `bootstrap`             all approved modules    Allowed for
                                                  composition/wiring only

  `core`                  other core contracts    Allowed when no cycle or
                                                  ownership violation results

  `core`                  `business/*`            Forbidden

  `business/*`            approved `core`         Allowed
                          contracts               

  `business/*`            another business        Forbidden by default;
                          vertical                requires explicit
                                                  cross-vertical use case and
                                                  decision

  `platform`              core/platform contracts Allowed through explicit
                                                  interfaces

  `core`                  platform implementation Forbidden; core must not
                                                  depend on
                                                  subscription/configuration
                                                  implementation

  application/domain      infrastructure          Avoid direct dependency; use
                          implementation          ports/contracts where
                                                  appropriate

  infrastructure          domain/application      Allowed to implement
                          contracts               adapters

  frontend                backend internal        Forbidden; frontend consumes
                          packages                public API contracts only
  ----------------------------------------------------------------------------

## 5. Cross-module communication

Use the simplest mechanism that preserves boundaries:

1.  Direct application contract/interface for synchronous use cases.
2.  Domain/application event for decoupled follow-up work where
    asynchronous behavior is justified.
3.  Public API for external clients.
4.  Explicit integration adapter for third-party systems.

Do not introduce a message broker solely because an event concept
exists. In-process events may be sufficient initially. If asynchronous
delivery is required, define durability, retries, ordering,
deduplication, dead-letter handling, and observability.

## 6. Contract design

A cross-module contract should: - Express business intent rather than
persistence structure. - Avoid exposing JPA entities. - Define
identifiers and scope explicitly. - Define failure semantics. - Define
transaction assumptions. - Be versioned or evolved compatibly when
externally consumed. - Avoid leaking framework-specific types unless
deliberately accepted.

## 7. Transaction ownership

The application use case that coordinates an atomic business operation
should own or explicitly coordinate the transaction.

Before introducing a module call, document: - Which module starts the
transaction. - Which data changes are atomic. - Whether the called
module participates in the same transaction. - Whether an external side
effect occurs before or after commit. - How retries avoid duplicate
effects. - What happens if post-commit work fails.

Do not assume a call across package boundaries creates a separate
transaction.

## 8. Event and side-effect rules

For events that must be reliably published after database commit,
evaluate a transactional outbox or equivalent durable mechanism. Do not
claim reliable delivery from a simple in-memory event.

Events should include: - Event identifier. - Event type/version. -
Occurrence time. - Tenant/store scope where applicable. -
Aggregate/entity reference. - Correlation identifier. - Minimal payload
required by consumers.

Never publish secrets or unnecessary personal data.

## 9. Security context propagation

Every module operation that reads or writes tenant/store data must
receive or resolve an explicit authorized scope.

Background processing must not depend on a request thread-local context
that does not exist in the job execution environment.

System actors must be explicit and distinguishable from human users. A
system actor must not impersonate a real employee or administrator.

## 10. Dependency enforcement

Potential enforcement mechanisms, to be selected after feasibility
audit: - Package visibility and module conventions. - Build modules or
module descriptors if justified. - Architecture tests (for example,
ArchUnit). - Static dependency checks. - Code review checklist. - CI
rules preventing forbidden imports.

Choose enforcement proportional to the current repository and team size.

## 11. Integration readiness checklist

A module integration is ready when: - The consuming use case is known. -
Contract owner is known. - Inputs and outputs are explicit. -
Scope/security requirements are explicit. - Transaction and failure
behavior are explicit. - No circular dependency is introduced. -
Integration tests cover success and failure. - Monitoring/correlation is
adequate for critical flows.


## 9. V9 persistence boundary

The owner-confirmed V9 SQL file is a shared physical persistence
baseline, not permission for every module to query or mutate every
table. Domain ownership and module contracts still govern access.
Composite foreign keys in V9 reinforce selected same-store references;
they do not replace application authorization, tenant/store query
scoping, or transaction-level invariants. Cross-domain reads/writes must
use an approved contract or explicitly documented query boundary.
