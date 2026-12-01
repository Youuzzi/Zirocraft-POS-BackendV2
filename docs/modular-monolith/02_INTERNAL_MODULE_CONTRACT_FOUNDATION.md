# Modular Monolith — Internal Module Contract Foundation

**Document ID:** ZP-REBUILD-011  
**Version:** 1.1  
**Status:** PROPOSED — engineering contract; module ownership and OADs remain authoritative  
**Java root:** `com.zirocraft.pos`

## 1. Purpose and scope

This specification defines the default rules for collaboration between modules inside the POS Modular Monolith. It does not create microservices, prescribe HTTP calls between in-process modules, or authorize unresolved domain behavior.

The goal is to keep module ownership explicit while allowing use cases to collaborate without reaching into another module's persistence or implementation details.

## 2. Contract vocabulary

- **Published module API:** the deliberately supported entry point a consuming module may call.
- **Command:** a request to perform a business action that may change state.
- **Query:** a request for information that must not change business state.
- **Domain event:** a fact that has occurred inside an owning module.
- **Application event:** an in-process notification used for coordination; it is not automatically a durable integration event.
- **Port:** an interface owned by the module that needs an external capability.
- **Adapter:** an infrastructure implementation of a port.

These terms describe boundaries, not permission to implement every pattern immediately.

## 3. Default module layout

A module may expose a deliberately small `contract` or `api` package. Internal implementation stays private by convention and architecture tests.

```text
<module>/
  contract/       # stable cross-module types and operations, only when needed
  application/    # use cases and orchestration
    port/         # outbound interfaces owned by this module
  domain/         # business model and invariants
  api/            # inbound transport adapters, only for external transport
```

Do not create empty layers or duplicate interfaces merely to satisfy a template. A module may begin with only the packages it needs.

## 4. Dependency and visibility rules

1. A consumer calls a provider through its published contract, never its repository, JPA entity, aggregate internals, implementation service, or infrastructure adapter.
2. A module owns its domain model, persistence mapping, transaction boundary, and invariants.
3. A module must not write another module's tables or manipulate another module's managed entities.
4. Cross-module contracts use stable business language and value types; they must not expose Spring, JPA, Hibernate, HTTP, SQL, or provider-specific types.
5. A module's outbound port is owned by the requesting module. Infrastructure implements it; the provider module is not forced to depend on the consumer.
6. Dependency direction must be acyclic. If two modules need each other's behavior, extract a genuinely shared contract or redesign the use-case ownership; do not create a circular dependency.
7. Core must not depend on vertical modules. Vertical modules may consume approved Core contracts. Platform and Infrastructure follow the package-boundary blueprint.
8. Bootstrap is the composition root. Modules must not locate or instantiate each other through global service locators or static application contexts.
9. New code must never depend on `com.zirocraft.billingsoftware`.

## 5. Commands and queries

Use explicit intent-oriented operations. Commands may return a small result needed by the caller (for example, an identifier or accepted outcome), but must not return persistence entities. Queries return immutable read models or contract DTOs.

A command contract should document:
- owning module and use-case purpose;
- authorized caller and required scope;
- input constraints and server-derived values;
- transaction and consistency expectations;
- idempotency/concurrency behavior where relevant;
- possible business outcomes and failure categories;
- emitted facts/events and audit requirements.

A query contract should document:
- data ownership and visibility rules;
- required tenant/store scope;
- consistency/freshness expectations;
- pagination or bounded-result behavior where relevant.

A cross-module call is not an authorization boundary. The owning module must enforce its own invariants and any required caller/scope checks; transport authorization alone is insufficient.

## 6. Events and transaction boundaries

1. Publish a domain event only after the owning domain fact has been established.
2. Consumers treat events as notifications of facts, not instructions to mutate the producer's aggregate.
3. Do not rely on an in-memory event for durable delivery, replay, or cross-process integration.
4. If durable delivery is required, use an explicitly designed outbox/inbox or equivalent mechanism with idempotent consumers; persistence and schema decisions remain subject to the database strategy and relevant OADs.
5. Do not perform irreversible external side effects inside a database transaction and assume rollback can undo them.
6. Event names and payloads must not expose persistence structures or secrets. Include stable identifiers and only the minimum data required.
7. Ordering, delivery guarantees, retries, retention, and versioning must be specified before a durable event contract is implemented.

## 7. Failure semantics

Contracts must distinguish at least:
- invalid input;
- unauthenticated or unauthorized caller;
- resource absent or outside caller scope;
- business rule/state conflict;
- concurrency conflict;
- dependency unavailable;
- outcome unknown after timeout or interrupted response.

Do not convert dependency failures into successful empty results. Do not expose internal exception messages. Preserve correlation information across module calls where operationally useful.

## 8. Testing requirements

- Unit-test domain invariants inside the owning module.
- Test application use cases with module ports replaced by deterministic fakes or mocks.
- Add contract tests for published module APIs and event payloads.
- Add integration tests for infrastructure adapters and persistence behavior.
- Add ArchUnit rules that prevent consumers from importing provider internals, repositories, entities, and infrastructure packages.
- Test acyclic module dependencies and prohibit new-to-legacy dependencies.
- Add tests for tenant/store scope and authorization whenever a contract carries scoped data or invokes a protected operation.

A test that proves a Spring context starts does not prove module isolation or business correctness.

## 9. OAD gates and non-decisions

This document does not resolve tenant/store cardinality, membership, role assignment, authorization policy, business type, subscription entitlement, order/payment/cash/shift lifecycle, audit/event governance, WebSocket security, database schema, or financial finalization.

Before implementing a contract that depends on one of these topics, consult the current Open Architecture Decision register and document the exact dependency. Keep unrelated work moving without guessing the unresolved behavior.

## 10. Adoption sequence

1. Apply the rules to new modules as they are created.
2. Add architecture tests for package visibility and dependency direction.
3. Define contracts only when a real consumer/provider collaboration exists.
4. Review contracts alongside use-case and domain ownership.
5. Version externally observable durable contracts deliberately; internal Java interfaces may evolve with coordinated source changes.
6. Update this document when an approved ADR/OAD changes a rule.

**Verification status:** specification only. No complete module API, event bus, outbox, or cross-module workflow is claimed as implemented.


## 11. Official framework alignment

Spring Modulith's module model distinguishes a module's exposed API from its internal implementation and models collaboration through Spring bean dependencies and application events. Its module testing support can verify module behavior in isolation or with selected dependencies.

POS-specific contract rules:
- A consumer may use only a provider's deliberately published API; repositories, entities, and internal services remain private.
- An event describes a fact that occurred; it is not a hidden command and does not by itself guarantee durable delivery.
- Transaction ownership, after-commit timing, retry, idempotency, and failure handling must be specified for each event-driven workflow.
- Use module-level integration tests when module collaboration exists. Avoid adding abstractions or event infrastructure before a real workflow requires them.
- Evaluate Spring Modulith's test and verification facilities only after confirming dependency compatibility; this document does not mandate its adoption.

Official references:
- https://docs.spring.io/spring-modulith/reference/fundamentals.html
- https://docs.spring.io/spring-modulith/reference/events.html
- https://docs.spring.io/spring-modulith/reference/testing.html

