# Audit Sentinel

Audit Sentinel is a standalone Spring Boot web application for monitoring Scaleway audit and authentication activity, detecting suspicious behavior, presenting alerts in a dashboard, and triggering IAM remediation from the UI.

## What It Does

- Polls Scaleway on a schedule for audit events and authentication events.
- Normalizes and stores raw events locally.
- Runs custom detection rules and turns matches into alerts.
- Shows recent alerts, metadata, and remediation history in a browser dashboard.
- Lets an analyst confirm `lock user` and `unlock user` actions from the UI.
- Writes application logs to `sentinel.log` for troubleshooting.

## Architecture

The application is split into modular layers:

- `ingestion`
  Fetches Scaleway events and normalizes them into `RawEvent`.
- `detection`
  Runs pluggable rule classes extending `AbstractRule`.
- `service`
  Handles alert queries and remediation workflows.
- `controller`
  Exposes REST APIs used by the dashboard.
- `static`
  Hosts the standalone dashboard at `/`.
- `entity` and `repository`
  Persist alerts, events, and remediation audit records.

## Detection Rules

Current rules implemented:

- `auth.brute_force`
  Fires when a user has 5 or more failed authentication events within 10 minutes.
- `access.sensitive_denied`
  Fires on denied or forbidden access to sensitive resource types such as IAM, secrets, billing, or KMS.
- `auth.new_source_ip`
  Fires on successful authentication from a source IP not seen for that user in the prior 30 days.
- `iam.credential_ops`
  Fires on API key, SSH key, or application credential creation/deletion events.

Each rule emits alert metadata so the dashboard can show who acted, source IP, resource type, timestamps, and rule-specific context.

## Configuration

All important settings are externalized through environment variables.

### Scaleway

- `SCW_ENABLED`
- `SCW_SECRET_KEY`
- `SCW_ORG_ID`
- `SCW_PROJECT_ID`
- `SCW_REGION`
- `SCW_BASE_URL`
- `SCW_AUDIT_EVENTS_PATH`
- `SCW_AUTH_EVENTS_PATH`

### Scheduler

- `POLL_INTERVAL`

### Analyst Header

- `SENTINEL_ANALYST_HEADER`

Default header: `X-Analyst-Id`

### Database

By default the app uses embedded H2 file storage for a standalone experience.

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_DRIVER_CLASS_NAME`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

You can point these at MySQL if you prefer, but no source change is required.

## Running Locally

### Prerequisites

- Java 17
- Maven 3.9+ or the provided Maven wrapper

### Run

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd -Dmaven.repo.local=.m2 spring-boot:run
```

Open:

- Dashboard: `http://localhost:8080/`
- H2 console: `http://localhost:8080/h2-console`

## Running With Docker

Build:

```bash
docker build -t audit-sentinel .
```

Run:

```bash
docker run -p 8080:8080 \
  -e SCW_SECRET_KEY=your_secret \
  -e SCW_ORG_ID=your_org_id \
  -e SCW_PROJECT_ID=your_project_id \
  audit-sentinel
```

## Remediation Flow

When an alert is tied to a user:

1. Open the alert in the dashboard.
2. Enter an analyst identity.
3. Confirm `Lock user` or `Unlock user`.
4. The app records the action, result, actor, and notes in `remediation_actions`.

The API response includes a before/after alert snapshot and the Scaleway action preview for traceability.

## Logging

Application logs are written to:

- `sentinel.log`

The log file includes timestamps, levels, and logger names for easier incident troubleshooting.

## Testing

Included tests cover:

- brute-force rule firing behavior
- remediation workflow state changes and audit persistence
- Spring context startup smoke test

Run tests with:

```powershell
.\mvnw.cmd -Dmaven.repo.local=.m2 test
```

## AI Usage

AI was used as a development assistant to:

- review the existing codebase
- identify gaps against the assignment requirements
- refactor configuration and API contracts
- generate the standalone dashboard structure
- draft documentation and targeted tests

All generated changes were reviewed, adjusted, and integrated into the codebase before finalization.
