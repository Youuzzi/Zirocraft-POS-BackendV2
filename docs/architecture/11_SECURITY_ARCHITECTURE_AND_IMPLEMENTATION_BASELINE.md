# ZiroPOS — Security Architecture & Implementation Baseline

**Document ID:** ZP-ARCH-011  
**Version:** 0.3  
**Status:** PROPOSED — Owner review required; implementation baseline candidate  
**Applies to:** Backend, frontend integration, database, POS terminals, background workers, integrations, and operational tooling  
**Related documents:** Architecture Documents 00–10, AI Implementation Authority, canonical ADR/OAD registers.

> **Authority notice:** This document translates approved ZiroPOS security principles into an implementation-oriented baseline. It does not approve unresolved business policies, close OADs, declare current implementation compliant, or establish PCI DSS compliance. It remains PROPOSED until reviewed and accepted by the Owner.

---

## 1. Purpose and security objectives

ZiroPOS is a multi-tenant POS SaaS for retail, F&B, cafes, restaurants, UMKM, and larger multi-branch businesses. Security must protect tenant/store data, identities and credentials, orders and payments, refunds, cash, inventory, configuration, audit evidence, integrations, and personal data.

Security is a cross-cutting property of every domain and delivery phase. It is not a final hardening task that can be postponed until Phase 21.

### 1.1 Principles

1. Backend enforcement: authorization and business invariants are enforced server-side.
2. Fail closed: missing, invalid, ambiguous, or stale security context never grants access.
3. Least privilege: each actor, service, integration, and background task receives only the access required for its purpose and scope.
4. Explicit scope: tenant/store/resource ownership is verified for every protected operation.
5. Separation: Role ≠ Permission ≠ Capability ≠ Business Policy ≠ User Assignment.
6. Defense in depth: transport, identity, authorization, domain validation, persistence, monitoring, and operations reinforce one another.
7. Secure by default: deny by default; expose only intentional operations and fields.
8. Accountability: sensitive actions are attributable to the initiating actor and, where applicable, the effective/delegating actor.
9. Data minimization: collect, expose, log, and retain only what is necessary.
10. Evidence over claims: design statements and static inspection do not prove runtime security.

## 2. Authority and unresolved decisions

This document is subordinate to explicit Owner-approved decisions, the active roadmap v1.2, canonical ADR/OAD registers, and the approved Architecture Constitution. It must be interpreted alongside AI_IMPLEMENTATION_AUTHORITY.md.

Approved constraints include:
- Backend is authoritative for identity, authorization, tenant/store scope, business rules, financial values, inventory, lifecycle transitions, and audit history.
- Tenant/store isolation is server-side and fail-closed.
- Client-supplied actor, role, permission, tenant/store ID, amount, price, stock, or protected status is untrusted until validated.
- Role, permission, capability, and user assignment are distinct.
- Money- and stock-impacting actions require attributable auditability.
- Critical audit evidence must not silently be skipped; risk-based degraded/restricted behavior is the accepted direction.
- High-risk actions require risk-based authorization and separation-of-duties consideration.
- ZiroPOS starts as a Modular Monolith; no security vendor or microservice architecture is mandated.

### 2.1 Decision boundaries

| Topic | Governance reference | Boundary |
|---|---|---|
| Tenant/store membership and scope | OAD-001 | Preserve fail-closed isolation; do not invent membership cardinality or context selection |
| Business type and capability scope | OAD-002, OAD-003 | Do not infer entitlement inheritance or override behavior |
| Role assignment scope | OAD-004 | Do not finalize global/tenant/store/terminal assignment rules |
| Identity and token design | OAD-033 and Phase 3 | Detailed token/session model belongs to Phase 3 design |
| Terminal and POS session security | OAD-007 | Do not finalize terminal binding, device trust, or POS session security lifecycle |
| Realtime channel security | OAD-023 | WebSocket/STOMP authentication, destination authorization, and subscription scope require explicit decisions |
| Authorization model | OAD-024 | Do not finalize role catalogue or permission taxonomy |
| Supervisor PIN and approvals | OAD-025 | Exact thresholds, retries, lockout, and approval policy require decision |
| Audit contract | OAD-019, OAD-027 | Minimum principles apply; event taxonomy, payload, storage, retention, and failure policy require acceptance |
| API errors and compatibility | OAD-018, OAD-028 | Do not claim final status mapping or breaking-change policy |
| Payment and card data | OAD-011, OAD-031 | Scope depends on actual payment flow and provider/acquirer decisions |
| Financial finalization | OAD-035 | Follow ADR-0011 limited coordination baseline; do not infer detailed financial-close policy |

If a feature depends on an unresolved decision, stop only that affected work and present options. Do not block unrelated work that can preserve approved constraints.

## 3. Threat model and protected assets

### 3.1 Actors and trust boundaries

Consider anonymous users, authenticated merchant owners/managers/staff, tenant/store administrators, POS terminals and browser/mobile clients, background workers, payment providers, webhook senders, partner integrations, support operators, and compromised tenant users.

A logged-in user is not automatically trusted for every tenant, store, record, property, or business action.

### 3.2 Threat scenarios

Threat analysis must include:
- Cross-tenant and cross-store IDOR/BOLA.
- Function-level and property-level authorization bypass.
- Mass assignment and client-controlled ownership, status, or amount.
- Account takeover, credential stuffing, session theft, replay, and token misuse.
- Privilege escalation, insider misuse, approval collusion, and supervisor-PIN abuse.
- Duplicate payment/refund/order/stock commands and race conditions.
- Forged, replayed, delayed, duplicated, or out-of-order webhooks.
- WebSocket subscription/message authorization bypass.
- Sensitive data leakage through responses, logs, exports, files, and errors.
- Resource exhaustion, abusive business flows, denial of service, and unsafe integrations.
- Audit tampering, omission, unauthorized export, and retention failure.

Use OWASP API Security Top 10 as a threat checklist, not as a substitute for ZiroPOS-specific threat modeling.

## 4. Identity, authentication, credentials, and sessions

Identity, account status, credentials, user membership, authorization assignments, terminal identity, and authentication sessions are separate concerns.

REQUIRED:
- Verify account eligibility/status during authentication and at required authorization/session checkpoints.
- Inactive, suspended, or revoked accounts must not continue obtaining new access merely because a token was previously issued.
- Account creation must not disclose or assign a permanent password chosen by an administrator for another user.
- Invitation, activation, password setup, and recovery credentials must be purpose-bound, expiring, single-use, and stored safely.
- Password and supervisor/POS PIN are distinct credential types.
- Password reset, recovery, credential changes, and privileged account actions must be attributable and audited.
- Never log passwords, PINs, recovery codes, access/refresh tokens, or secrets.

PROPOSED implementation controls:
- Use a modern adaptive password hash (Argon2id preferred where supported; otherwise a maintained, appropriately configured alternative such as bcrypt). Never store plaintext or reversibly encrypted passwords.
- Apply online-guessing protection, throttling, and risk-based lockout/recovery controls without creating trivial denial of service.
- Require re-authentication or step-up verification for sensitive changes where approved policy requires it.
- Define password, PIN, retry, lockout, and MFA requirements through explicit product/security policy; do not invent thresholds.

### 4.1 Access tokens and refresh sessions

Detailed design must define issuer, audience, subject, token type, expiry, signing/verification algorithm, key rotation, revocation, session identity, and account-status behavior.

Minimum requirements:
- Validate signature, allowed algorithm, issuer, audience, expiry, not-before, token type, and required claims.
- Reject missing, malformed, expired, revoked, wrong-purpose, or wrong-audience tokens.
- Do not accept access tokens as refresh tokens or vice versa.
- Refresh credentials must be protected and revocable, and bound to a server-tracked session or equivalent control.
- Refresh rotation and reuse detection are recommended for long-lived refresh credentials; define replay response and session-family revocation.
- Define logout/revocation effect on existing tokens and sessions.
- Keep token lifetime bounded and configurable by environment/policy.
- Never put bearer tokens in URLs, logs, analytics, or support tickets.

JWT-only, opaque sessions, or hybrid session design remains a detailed identity decision. Do not select one merely because current code uses it.

### 4.2 POS terminal and idle lock

Terminal identity, POS session, employee shift, cash session, and authentication session are distinct lifecycles.
- Terminal registration and store binding must be verified server-side.
- A terminal ID supplied by a client is not proof of trust.
- Idle Lock is not Logout. A client lock screen is UX only; protected operations require server-verifiable session and re-authentication conditions.
- User switch, terminal disablement, session revocation, and store reassignment require explicit behavior.
- Shared-terminal commands must preserve actor attribution.

## 5. Authorization and tenant/store isolation

### 5.1 Effective authorization

The approved conceptual condition is:

~~~text
Authenticated Actor
AND Valid Tenant / Store Scope
AND Capability Enabled
AND Permission Granted
AND Business Policy Allows
→ Execute Action
~~~

- Role groups responsibilities or assignments; it is not a product entitlement.
- Permission authorizes an action on a resource within a scope.
- Capability indicates an enabled product feature/entitlement.
- Business policy constrains whether an otherwise authorized action is valid.
- Assignment binds an actor to a role/permission scope.

Backend evaluates every applicable condition at the protected operation boundary. Frontend menu visibility and route guards are not security controls.

### 5.2 Scope enforcement

For every read, write, export, download, command, subscription, and background operation:
1. Resolve authenticated actor or explicitly authorized system principal.
2. Resolve tenant/store scope from trusted server context and verified membership/assignment.
3. Validate target resource ownership/access within that scope.
4. Evaluate permission, capability, and business policy.
5. Execute using scoped queries and persistence constraints.
6. Attribute and audit the result where required.

REQUIRED:
- Missing, invalid, ambiguous, or unauthorized scope fails closed.
- No implicit default tenant/store.
- Client IDs may select a requested context or target but never prove ownership.
- Every object ID from a request receives object-level authorization.
- Every mutable property receives property-level authorization and server-side derivation/validation.
- Reads and writes both enforce scope.
- Background jobs declare tenant/store or narrowly authorized system scope, actor/source attribution, and audit behavior.
- ORM filters are defense in depth, not the sole authorization control.
- Repository methods and service operations must not accidentally permit unscoped access.

Cross-store access within one tenant is not automatically allowed; it follows approved membership and business policy.

### 5.3 Mass assignment and property authorization

Use explicit request DTO allow-lists. Do not bind request bodies directly to persistence entities for ownership-bearing or privileged resources.

Never accept client authority over actor identity, tenant/store ownership, role/permission, approval result, financial totals, stock outcome, protected state, server timestamps, or audit metadata.

## 6. High-risk actions and separation of duties

Candidate high-risk actions include refunds, voids, large discounts, price overrides, cash adjustments/handovers, inventory adjustments/write-offs, user/role/permission changes, credential resets, audit exports, and financial finalization. Final classification belongs to the owning domain.

For each operation document:
- initiating permission and scope;
- capability and business-policy conditions;
- whether step-up authentication or supervisor approval is required;
- whether initiator and approver must differ;
- approver identity, reason, timestamp, target, and outcome;
- expiry, cancellation, replay, and reuse behavior;
- atomic relationship between approval and protected command;
- audit evidence and failure handling.

Approval must be bound to a specific action, resource, scope, payload/version, and validity window. Do not implement generic approval that authorizes unrelated domains.

Exact thresholds, role separation, PIN retry policy, and emergency override rules remain Owner/domain policy decisions. If no approved rule exists, do not invent a threshold or broad fallback access.

## 7. API, transport, and application security

- Use HTTPS/TLS for production client and service communication.
- Validate content type, request size, encoding, schema, ranges, precision, and allowed values.
- Authenticate and authorize every non-public endpoint and every WebSocket handshake, subscription, and message path.
- Configure CORS with explicit trusted origins; never use wildcard origins with credentials.
- Apply CSRF protection when browser credentials are automatically attached (for example cookie sessions); do not disable it without reviewed justification.
- Use parameterized persistence operations and safe output encoding.
- Restrict file uploads by size, content inspection, storage isolation, generated names, and safe retrieval. Do not trust filename or client MIME type.
- Bound pagination, filters, date ranges, query complexity, and execution time.
- Apply rate/abuse controls to authentication, recovery, PIN verification, expensive queries, exports, and sensitive business flows.
- Return safe errors; never expose stack traces, SQL, secrets, internal paths, or sensitive object existence where concealment policy applies.
- Set appropriate security headers and cookie attributes where applicable.
- Never put credentials or personal/payment data in URLs.
- Maintain an inventory of routes, methods, authentication, scopes, and deprecated endpoints.

Rate limits, CORS origins, token lifetimes, and request-size limits must be reviewed configuration, not arbitrary hard-coded production assumptions.

## 8. Payment and cardholder data

Minimize direct exposure to cardholder data.
- Prefer provider-hosted, provider-managed, or validated terminal/tokenization flows so ZiroPOS does not receive or store PAN/CVV unless an explicitly approved architecture requires it.
- Never store sensitive authentication data such as card verification codes after authorization.
- Do not place card data or provider secrets in logs, audit payloads, analytics, support tickets, or ordinary application tables.
- Store provider references/tokens only according to provider terms and approved data classification.
- Verify webhooks using each provider's documented signature algorithm and raw-body/canonicalization rules; use constant-time comparison where applicable.
- Deduplicate events, protect against replay, and handle delayed/out-of-order notifications.
- Reconcile provider status against provider APIs/settlement records when delivery is incomplete or uncertain.
- Keep provider credentials in secret management and support rotation/revocation.
- A successful redirect or client callback does not prove payment completion; confirm with trusted provider/server evidence.

PCI DSS applicability and scope depend on the actual payment flow. Do not claim ZiroPOS is PCI compliant or out of scope based on this document alone; obtain qualified assessment when required by the acquiring/payment ecosystem.

## 9. Webhooks, integrations, and outbound requests

Inbound:
- Authenticate sender using provider-supported signature/authentication.
- Validate signature against the exact request representation required by the provider.
- Apply replay and duplicate-event controls.
- Persist receipt/deduplication state before acknowledging asynchronous processing when required for reliability.
- Acknowledge promptly after durable acceptance; perform long-running work asynchronously where appropriate.
- Treat payloads as untrusted; validate schema, identifiers, timestamps, and account/store mapping.
- Resolve provider account/location through configured mapping; never trust payload tenant/store fields alone.
- Make event handling idempotent and tolerant of retries and out-of-order delivery.

Outbound:
- Use explicit allow-listed destinations and safe DNS/IP handling to mitigate SSRF.
- Set timeouts, bounded retries, and idempotent retry behavior.
- Do not forward credentials across redirects or untrusted hosts.
- Record provider request IDs and outcomes without logging secrets.

Provider-specific behavior belongs in adapters, not shared domain policy.

## 10. WebSocket and real-time security

Authenticate the connection and authorize every subscription against tenant/store, resource, and permission scope. Revalidate or revoke subscriptions when access, membership, account status, or session validity changes. Never trust client-supplied room/channel names. Authorize inbound messages independently, validate schema/size, rate-limit expensive actions, prevent cross-tenant broadcasts, and test unauthorized subscription/message and revoked-session cases.

## 11. Audit, security events, and observability

Business audit trail, security event log, operational/diagnostic log, and financial/inventory ledger are distinct records. Correlation identifiers may connect them; they must not be conflated.

Where applicable, record event ID/type, actor type and ID, effective/delegating actor, tenant/store, target resource, action, outcome, event and recorded times, source/channel/device/provider, reason/approval, before/after state or meaningful delta, and correlation/causation/idempotency references.

Reliability and integrity:
- **PROPOSED pending OAD-027 acceptance:** a critical business mutation and its mandatory audit fact should not be separated by an unsafe dual-write that can silently lose evidence. The candidate design is a same-transaction audit write for local atomicity, or a durable outbox/explicit consistency mechanism where asynchronous delivery is required. Do not treat this as a finalized universal transaction rule until the audit contract is accepted.
- **Baseline security requirement:** denied/failed security attempts need a reliable logging path even when no business transaction commits; exact delivery guarantees and failure policy remain part of the open audit specification.
- Audit history is append-only by application policy, access-controlled, monitored, and corrected through linked correction records rather than silent edits/deletes.
- Protect audit storage and exports from unauthorized access and tampering.
- Never store passwords, PINs, tokens, webhook secrets, CVV, or unnecessary sensitive personal data in audit/log payloads.
- Define retention, legal hold, deletion, export, and privacy controls by data category.

Exact event taxonomy, payload schema, tamper-evidence mechanism, retention periods, and failure/degraded-mode policy require an accepted audit specification. This document does not close OAD-019 or OAD-027.

## 12. Data protection, secrets, and privacy

Classify data by sensitivity and purpose. Minimize collection and exposure. Encrypt network traffic and protect sensitive stored data/backups with managed key controls appropriate to deployment. Keep secrets outside source control and ordinary application configuration; use secret management. Rotate credentials/keys with documented ownership and recovery. Separate development, test, staging, and production credentials/resources. Restrict database, backup, log, and export access. Mask personal, credential, and payment values in logs/support tools. Define retention and deletion by data category; legal hold overrides routine deletion where required. Backups are not archives.

Exact algorithms, key-management service, residency, retention duration, and legal obligations require environment-specific review. This is not legal advice.

## 13. Availability, resilience, and operations

- Apply bounded timeouts and resource limits to database, API, integration, and background operations.
- Use rate limiting and abuse detection proportionate to endpoint risk.
- Protect authentication and high-risk operations from brute force and automation.
- Make retries bounded and safe; never retry non-idempotent financial operations blindly.
- Define health/readiness behavior without publicly exposing sensitive diagnostics.
- Monitor authentication anomalies, authorization denials, repeated PIN failures, unusual exports, webhook failures, and audit-delivery failures.
- Define backup, restore, incident response, credential revocation, and security patch procedures.
- Failure of a critical audit/security control must not silently permit a high-risk action. Apply approved risk-based degraded/restricted behavior; exact domain rules require acceptance.
- Protect actuator, metrics, debug, administrative, and management endpoints.

## 14. Secure development and supply chain

Review dependency provenance, maintenance, vulnerabilities, license, and transitive dependencies. Scan source, dependencies, secrets, and build artifacts in CI where available. Keep production debug features disabled. Separate runtime identity from migration/deployment identity. Review authorization and tenant scope at service/use-case boundaries, not only controllers. Include security review for identity, authorization, payments, audit, file handling, webhooks, exports, and tenant/store access. Passing a scanner or test suite alone is not certification.

## 15. Security verification

Minimum test families:
- Authentication: missing, malformed, expired, wrong-type, revoked token; inactive/suspended account; refresh rotation/reuse.
- Tenant/store: two tenants and multiple stores; cross-tenant/store reads and writes; missing/invalid context; resource-ID substitution.
- Authorization: role without capability; capability without permission; permission without valid scope; function- and property-level denial.
- Mass assignment: attempts to set actor, tenant/store, amount, status, approval, and audit fields.
- High-risk actions: unauthorized action, missing approval, self-approval where prohibited, expired/replayed approval.
- Concurrency/idempotency: duplicate and simultaneous payment/refund/order/cash/inventory commands.
- Webhooks: invalid signature, altered body, replay, duplicate, delayed, out-of-order, unknown provider account.
- WebSocket: unauthenticated connection, unauthorized subscription/message, revoked access.
- Data leakage: responses, errors, logs, exports, and file retrieval.
- Abuse controls: rate limits, bounded pagination/query behavior.
- Audit: reliability, actor/scope attribution, denied attempts, append-only behavior, restricted reads/exports.

Tests must match the claim. Mocked repository tests do not prove database isolation. Controller tests do not prove the full transaction. HTTP integration tests do not prove browser/UI behavior. State exact layer and limitations.

## 16. Severity and risk response

Maintain a risk register with finding ID, affected asset/domain, preconditions/trust boundary, confidentiality/integrity/availability impact, exploitability/business impact, evidence level, reproduction, affected scope, mitigation, owner, due checkpoint, residual risk, and acceptance authority.

Critical/high findings involving cross-tenant isolation, authentication bypass, unauthorized money movement, payment compromise, or loss/tampering of critical audit evidence block the affected release/operation until mitigated or explicitly risk-accepted by the authorized Owner.

## 17. Roadmap alignment

| Phase | Security concern |
|---|---|
| 2 Tenant / Store Foundation | Trusted scope resolution, fail-closed isolation, cross-scope verification |
| 3 Identity & Account Lifecycle | Credentials, account status, token/session lifecycle, recovery, revocation |
| 4 Authorization & Capability | Role/permission/capability separation and enforcement |
| 5 Business Profile & Configuration | Configuration integrity and entitlement interaction |
| 7 Terminal & POS Session | Terminal binding, idle lock, re-authentication, revocation |
| 8 Employee Shift & Cash Session | Actor attribution, cash accountability, high-risk operations |
| 10–17 Domain phases | Domain authorization, money/stock invariants, idempotency, audit evidence |
| 18 Audit, Events & Observability | Durable audit/event behavior, monitoring, operational evidence |
| 19 API Contract Stabilization | Contract security, error semantics, compatibility, API inventory |
| 21 Test, Security & Production Hardening | Cross-domain security verification and release hardening |

This mapping does not reorder or replace roadmap v1.2. Security design must be considered in every relevant phase; Phase 21 is cross-domain hardening, not the first introduction of security.

## 18. Feature security acceptance checklist

Before implementation, document actor, scope, capability, permission, business policy, protected data, state transition, and failure behavior.

Before release:
- [ ] Every endpoint/message/job has explicit authentication and authorization posture.
- [ ] Tenant/store/resource scope is derived and checked server-side.
- [ ] Request DTOs prevent unauthorized property assignment.
- [ ] Input, output, error, and file boundaries are reviewed.
- [ ] Sensitive actions have approved authorization/approval policy and attribution.
- [ ] Idempotency/concurrency is tested where side effects can repeat.
- [ ] Audit/security evidence is reliable and contains no prohibited secrets.
- [ ] External callbacks/webhooks are authenticated and replay-safe.
- [ ] Logs, metrics, exports, and diagnostics do not leak protected data.
- [ ] Relevant negative, boundary, and integration tests pass.
- [ ] Residual risks and unverified areas are documented and accepted by proper authority.

## 19. External references

These sources inform engineering practices; they are not ZiroPOS authority and do not automatically create Owner decisions.

1. OWASP API Security Top 10 (2023): https://owasp.org/API-Security/editions/2023/en/0x11-t10/
2. OWASP API Security Project: https://owasp.org/www-project-api-security/
3. PCI SSC PCI DSS: https://www.pcisecuritystandards.org/standards/pci-dss/
4. PCI SSC Document Library: https://www.pcisecuritystandards.org/document_library/
5. Toast Developer Guide — Authentication and restaurant access: https://doc.toasttab.com/doc/devguide/authentication.html
6. Toast API reference: https://doc.toasttab.com/openapi/
7. Square webhook overview: https://developer.squareup.com/docs/webhooks/overview
8. Square webhook signature validation: https://developer.squareup.com/docs/webhooks/step3validate

Adaptation:
- OWASP is a risk taxonomy/checklist, not a product architecture.
- Toast's OAuth scopes and explicit restaurant context are useful integration patterns, not a mandate for ZiroPOS internal authentication.
- Square's signed webhooks and duplicate-delivery handling are provider-specific patterns; follow the exact provider being integrated.
- PCI DSS scope depends on actual cardholder-data flow. This document makes no compliance claim.

## 20. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 0.1 | 2026-11-06 | Initial security architecture and implementation baseline for Owner review | Superseded |
| 0.2 | 2026-11-06 | Added explicit OAD-007 terminal-session and OAD-023 realtime security decision boundaries | PROPOSED |


## 21. Official security standard alignment

This security baseline uses the following official OWASP references:
- OWASP ASVS 5.0.0: https://owasp.org/www-project-application-security-verification-standard/
- OWASP Authorization Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
- OWASP Multi-Tenant Security Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html
- OWASP API Security Top 10: https://owasp.org/www-project-api-security/

These sources are used for threat coverage and test design, not as a blanket compliance claim. The POS-specific requirements are:
1. Verify tenant isolation independently from authentication and role authorization.
2. Bind tenant context to a server-verified identity and active membership; client-supplied tenant/store IDs are selectors only.
3. Enforce object-level, property-level, and function-level authorization at protected application-service boundaries.
4. Deny by default when permission, scope, membership, policy, or resource ownership cannot be established.
5. Apply tenant scope to queries, caches, object storage, background work, WebSocket/STOMP, exports, and audit evidence.
6. Map applicable ASVS requirements to testable controls and retain evidence before release; do not claim compliance or certification without a defined assessment scope and formal assessment.

### Revision history addition

| 0.3 | 2026-11-30 | Added OWASP ASVS, authorization, multi-tenant, and API security alignment; no compliance claim | PROPOSED |

