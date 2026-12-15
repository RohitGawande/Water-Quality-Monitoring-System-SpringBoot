# V3-to-V4 audit

Baseline: uploaded `WaterQualityMonitoringSystem-v3.0-LocalDemo(1).zip` (49 files). No earlier version was consulted. Source, tests, JSP, CSS, SQL, POM, configuration, tools and documentation were inspected. Historical login/404 problems cannot be uniquely diagnosed without the previous running instance/database and stack trace.

| Finding | Severity | V4 response |
|---|---|---|
| Plain-text registration, password change and seed storage | High | Salted Java PBKDF2 hashing; no framework or fallback. |
| Rerunning V3 schema resets the two demo passwords | Medium | Idempotent seed; explicit separate reset SQL; verify actual stored hashes with Java. |
| Old database / stale launch config can cause invalid credentials | High operational risk | New database and Maven identity; explicit startup and diagnostic steps; no destructive migration. |
| No explicit MVC error endpoint for unmapped requests or sendError | Medium | PortalErrorController and improved shared JSP with actual HTTP status. |
| Root `.jsp` paths can bypass MVC because Tomcat maps the JSP servlet | Medium | Allowlisted redirect filter, context and query preserved; method-preserving 307 for non-GET. Canonical form URLs retained. |
| Required registration address/city/location/PIN not fully enforced in controller | Medium | Validate these fields before persistence and align HTML limits. |
| Form date default based on UTC, risking incorrect local date | Low | Local date string and max attribute; existing server validation retained. |
| UI labels and input limits inconsistent with backend | Low | Shared visual refinement, length limits and active-citizen label correction. |
| Full V3 build never verified in supplied test report | High verification gap | Repeat available checks; standalone executable hashing verification, extra JUnit tests and optional real HTTP smoke test. |
| Boot 3.5.16 is published but no longer in OSS support | Medium | Keep baseline compatibility for local-only demonstration; document upgrade before real use. |

The baseline already contains every statically referenced JSP, including the shared error JSP, so no duplicate views were fabricated. Original MVC routes, repository methods, model fields, complaint states, image checks and session/CSRF logic were preserved. No confirmed dependency-aware compilation failure was identified because Maven/dependency downloads were unavailable. SQL scripts and runtime behavior require local verification. No advanced security framework or unrelated feature was added.
