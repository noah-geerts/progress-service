# Welcome to progress-analytics
This is a configuration of [cube](https://cube.dev/) for progress. Cube provides an out-of-the-box analytics layer on the application database that supports cross-table queries with filtering, pagination, sorting, aggregations, derived fields, and advanced grouping.
## Getting started locally
This cube configuration is intended to connect to the **same** database as the service once the schema has been initialized.
- Set up your env file (see [Environment variables](#environment-variables))
- Build with `docker build -t cube:latest .`
- Run with `docker run --env-file .env.local -p 4000:4000 --name cube cube:latest`
### Environment variables
```env
# DB connection. All these defaults are for the local DB spun up by docker compose in the service
CUBEJS_DB_TYPE=postgres
CUBEJS_DB_HOST=host.docker.internal
CUBEJS_DB_PORT=5555
CUBEJS_DB_NAME=myappdb
CUBEJS_DB_USER=myuser
CUBEJS_DB_PASS=mypassword
CUBEJS_DB_SSL=false
CUBEJS_DB_SSL_REJECT_UNAUTHORIZED=false

# Ensure you use the same auth provider as for your local service instance, because the uid's must match for row-level authorization to work correctly
CUBEJS_JWK_URL=
CUBEJS_JWT_ISSUER=
CUBEJS_JWT_AUDIENCE=

# Enables a playground UI and hot reload
CUBEJS_DEV_MODE=true
PORT=8055
```

## Integration tests

With Node.js 24+ and Docker running, from `analytics/` run:

```sh
npm ci
npm test
```

The suite builds the [Cube image](./Dockerfile) from [cubes/](./cubes/), starts
PostgreSQL 16, applies the [service changelogs](../service/src/main/resources/db/changelog/)
with Liquibase 4.31.1, and loads [read-only test data](./tests/seed.sql) once.
It generates temporary signing keys and serves the public key locally. No `.env`
file, running service, development database, or external identity provider is needed.

The tests exercise JWT validation, private dimensions, per-user cache isolation,
and joins across sessions, sets, exercises and optional muscle groups. Cube runs
with development mode disabled. The suite tears down its resources after the run.
