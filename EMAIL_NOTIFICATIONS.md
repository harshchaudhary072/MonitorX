# MonitorX email notifications

The notification service sends email for ticket creation, assignment, and status changes.

| Event | Recipient |
| --- | --- |
| `ticket-created` | Ticket creator |
| `ticket-assigned` | Assigned user |
| `ticket-status-changed` | Ticket creator |

The notification service resolves the current email address from the auth service using a private service token. Email addresses are not copied into Kafka events. Disabled users are recorded as `SKIPPED` and are not emailed.

## Local inbox

Mailpit captures all development email. It does not deliver messages to the internet.

Start it with either:

```powershell
.\start-mailpit.ps1
```

or:

```powershell
docker compose up -d mailpit
```

The SMTP endpoint is `localhost:1025` and the inbox is http://localhost:8025. These are the notification service defaults.

Start auth service, ticket service, Kafka, and notification service. Creating, assigning, or changing the status of a ticket then produces an email in Mailpit. Restart ticket service before testing because the Kafka event contracts now contain event and recipient identifiers.

## Delivery records and retries

Delivery history is stored in `notificationservice/data/notifications.mv.db` when the service is launched from its module directory. Each event ID is unique, so a Kafka redelivery after `SENT` or `SKIPPED` does not send another email.

Failures are recorded as `RETRYING`. Kafka makes three retries one second apart. After the fourth failed delivery, the record becomes `FAILED` and the event is published to `<original-topic>.DLT`.

Old Kafka messages produced before this change do not contain the new event and recipient fields. If replayed, they are intentionally rejected and routed to the DLT rather than risking an email to the wrong person.

## Real SMTP provider

Set these environment variables for the notification service and restart it:

```text
MAIL_HOST=smtp.your-provider.example
MAIL_PORT=587
MAIL_USERNAME=your-smtp-username
MAIL_PASSWORD=your-smtp-password
MAIL_SMTP_AUTH=true
MAIL_STARTTLS=true
MAIL_FROM=verified-sender@your-domain.example
```

Use credentials from a transactional email provider and a sender/domain that the provider has verified. Keep credentials outside source control. The templates, recipient lookup, delivery records, duplicate protection, retries, and DLT behavior remain unchanged when switching providers.

Other supported overrides are `AUTH_SERVICE_URL`, `NOTIFICATION_DB_URL`, `NOTIFICATION_DB_USERNAME`, `NOTIFICATION_DB_PASSWORD`, and `TICKET_WEB_URL`.

The shared local `.monitorx-local.properties` file contains `MONITORX_NOTIFICATION_TOKEN`. Auth and notification services must receive the same value in every environment.
