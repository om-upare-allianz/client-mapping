# Client-Policy Mapping

Link clients to policy types for a date range. Spring Boot REST API with a SQLite file, and a React (Vite) frontend.

## Run it

Needs Java 17+, Maven 3.9+ and Node 20+.

```bash
# terminal 1: API on http://localhost:8080
cd backend && mvn spring-boot:run

# terminal 2: UI on http://localhost:5173 (proxies /api to the backend)
cd frontend && npm install && npm run dev
```

The first start creates `backend/data/client-policy.db` and fills it with 10 dummy clients, 10 policy types and 10 mappings. Data survives restarts. Delete the file to reset.

Tests: `cd backend && mvn test`

## API

| Method | Path | What it does |
| --- | --- | --- |
| GET | `/api/clients` | dummy clients |
| GET | `/api/policy-types` | dummy policy types |
| GET | `/api/mappings?clientId=` | all mappings, or one client's (404 if the client does not exist, empty list if it has none) |
| POST | `/api/mappings` | create `{clientId, policyTypeId, startDate, endDate}`, returns 201 with the new MappingID |
| PUT | `/api/mappings/{id}` | change dates only `{startDate, endDate}` |
| DELETE | `/api/mappings/{id}` | remove (204, or 404 if already gone) |

Errors are always `{status, message, errors}`; `errors` maps a field name to its message.

## Validation rules

- ClientID and PolicyTypeID must exist in the dummy lists (400 otherwise).
- Dates are `YYYY-MM-DD` and real calendar dates.
- EndDate must be after StartDate.
- Same client + same policy type cannot have overlapping periods (409). A renewal starting on the day the previous one ends is allowed. Applies on update too.

## Decisions

- Plain `JdbcTemplate`, no JPA: three tables, so the SQL stays visible.
- The database also enforces foreign keys and `end_date > start_date`, as a second line of defence.
- MappingIDs use `AUTOINCREMENT`, so a removed ID is never reused.
- Delete confirmation is inline in the table row, not a modal.
- The client filter is in the URL (`?client=3`).
