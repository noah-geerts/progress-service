# Welcome to progress-analytics
This is a configuration of [cube](https://cube.dev/) for progress. Cube provides an out-of-the-box analytics layer on the application database that supports cross-table queries with filtering, pagination, sorting, aggregations, derived fields, and advanced grouping.
## Getting started locally
This cube configuration is intended to connect to the **same** database as the service once the schema has been initialized.
- Set up your env file (see [Environment variables](#environment-variables))
- Build with `docker build -t cube:latest .`
- Run with `docker run --env-file .env.local -p 8055:8055 --name cube cube:latest`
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
