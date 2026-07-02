# Local run without Docker

The development profile is configured to run without Docker/PostgreSQL.

## Start

```bash
./mvnw
```

The app starts on http://localhost:8080 and uses a local H2 file database under `target/h2db`.

## AI analysis

Set an OpenRouter key before launching if you want AI analysis to run:

```bash
export OPENROUTER_API_KEY=your_key
export OPENROUTER_MODEL=openrouter/free
./mvnw
```

If the key is not set, RSS collection still saves news items, and analysis results are marked as failed with a clear error message.

## Access model

- Admin can manage competitors, RSS sources, entities, users, and launch collection.
- Regular users can access only `/dashboard` and `/api/dashboard`.
