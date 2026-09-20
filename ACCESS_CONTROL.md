# MonitorX access control

Public registration always assigns USER. The optional roles field is accepted for compatibility but ignored. Existing database role assignments are not changed; review previously self-registered privileged accounts separately.

Ticket endpoints require `Authorization: Bearer <token>` on both port 8080 and port 8082. The ticket service verifies the signature, expiration and required identity/role claims itself. X-User-* headers do not determine identity or permissions. A valid token can still call port 8082 directly, subject to exactly the same authorization checks.

| Operation | USER | SUPPORT / ADMIN |
| --- | --- | --- |
| List / filter tickets | Own non-deleted tickets only | All non-deleted tickets |
| Read ticket, comments, history | Own tickets only | Any ticket |
| Add comment | Own non-deleted tickets only | Any non-deleted ticket |

Staff privileges take precedence for accounts carrying both USER and a staff role. Existing assignment, status-change, description-edit, delete and restore rules still apply. Role comparisons use exact role names.

## Local startup

Restart auth (8081), gateway (8080), and ticket service (8082), then log in again. Tokens issued with the old hardcoded key are invalid.

A generated `.monitorx-local.properties` file in the workspace root supplies the shared `MONITORX_JWT_SECRET`. It is excluded from Git and is not copied into application JARs. Start each application with its working directory set to either its module directory or the MonitorX workspace root; the application configuration imports the file from those locations.

For other environments, supply the same strong `MONITORX_JWT_SECRET` environment variable to all three services. No hardcoded fallback is provided. Do not commit, publish or share the local secret file.

The public API documentation and basic health endpoint remain accessible; ticket operations require bearer authentication. Use Swagger Authorize with a fresh token when invoking protected endpoints.

## Regression checks

From ticketService: `mvn -Dtest=TicketAccessControlTests,TicketOwnershipCacheTests,RedisCacheConfigTests test`

From MonitorX: `mvn -Dtest=RegistrationAccessTests,JwtServiceTests test`

From MonitorX-Gateway: `mvn -Dtest=JwtServiceTests test`

These tests use signed tokens, Spring Security's HTTP filter chain, real ticket authorization logic and mocked persistence. They do not mutate the live database or call Kafka/AI. Cache round-trip and ownership regression tests remain included.

On this laptop, the gateway tests can also use the cached runner: `mvn -o -Djunit-jupiter.version=5.12.2 -Dtest=JwtServiceTests test-compile org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test`. This changes test tooling for the command only, not the gateway runtime dependencies.
