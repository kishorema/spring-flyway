# Flyway with Spring Boot and PostgreSQL

A Spring Boot demo of Flyway migrations, starting with a new schema and onboarding an existing schema, with a fix-forward migration example.

## Requirements

- Java 25
- Docker with Docker Compose

## Run the application with Docker Compose

From the project directory, build the application image and start the application, PostgreSQL, Prometheus, and Grafana:

```powershell
docker compose up --build --watch
```

Compose builds the application from the source in the Dockerfile; Maven does not need to be installed on the host, and there is no need to run `mvn clean install`. With `--watch`, changes under `src` or to `pom.xml` rebuild and recreate the app container. The API is available at `http://localhost:8080/api`; seeded users and products can be listed at `/api/users` and `/api/products`.

Use `docker compose up --build` for a one-time build and start without watching for changes. Plain `docker compose up` does not rebuild the image automatically. Rebuilding updates the `spring-flyway:local` image tag, but Docker may retain unused build layers in its build cache; this setup does not automatically delete images or cache shared with other projects. `docker compose down` stops the services while preserving named volumes.

Compose runs PostgreSQL 17 and waits for its health check before starting the app. PostgreSQL is published only on `127.0.0.1:${POSTGRES_PORT:-5432}:5432` and uses a named `postgres-data` volume, so stopping containers does not remove database data. Defaults are database `flyway_demo`, user `flyway`, and password `flyway`; set `POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD` before starting Compose to override them. Do not use the development credentials outside a trusted local environment.

For host-based application development instead, start only PostgreSQL with `docker compose up -d postgres`, then run `.\mvnw.cmd spring-boot:run`. The app uses `POSTGRES_HOST` and `POSTGRES_PORT` (default `localhost` and `5432`) in that mode. To scrape this host-run app, change the target in `observability/prometheus/prometheus.yml` from `app:8080` to `host.docker.internal:8080` and restart Prometheus.

## Run tests

```powershell
.\mvnw.cmd test
```

The integration tests require Docker. Testcontainers starts an isolated PostgreSQL instance and verifies the migrations, seeded rows, generated IDs through the product API, and database metrics; it does not use or alter the Compose database volume.

## Existing databases and migration history

The application no longer uses H2. Existing `demodb.mv.db` data is not converted or imported automatically; export it and migrate the data separately before using PostgreSQL. The identity-column migrations were updated for PostgreSQL, so do not point this version at a database whose Flyway history contains earlier versions of these scripts without planning a baseline or a data migration. A new Compose database starts with an empty volume and applies all migrations from V1.

The `scenario2` profile enables Flyway baseline version 6. Use it only when onboarding a **non-empty PostgreSQL schema already equivalent to V6** and without a Flyway history table. An empty database does not need this profile; a database that has already run the migrations should use its existing Flyway history instead.

## Live database metrics

The app exposes HikariCP and Hibernate statistics at `http://localhost:8080/actuator/prometheus`. Prometheus and Grafana start with the Compose application:

```powershell
docker compose up -d
```

Grafana is at `http://localhost:3000` (username `admin`, password `admin`); Prometheus is at `http://localhost:9090`. These fixed credentials are for trusted local development only; change them before exposing Grafana beyond your machine. Grafana stores its initialized credentials in the `grafana-data` volume, so changing the Compose setting does not override an existing password. To reset an existing instance to the documented password, run `docker compose exec grafana grafana cli admin reset-admin-password admin`. Open **Dashboards → Spring Flyway → Spring Flyway Database Metrics** and use the API to generate database activity. The Actuator metrics endpoint is intended for local development and should be protected before exposing the app to an untrusted network.

The dashboard includes active, idle, waiting, and maximum pool size; average acquisition, usage, and connection-creation latency; the connection acquisition rate; and connection timeouts over the last five minutes. Latency and rate charts use a five-minute Prometheus window, so they become informative after enough scrapes and database activity.

`docker compose down` stops all services while preserving named volumes. `docker compose down --volumes` also deletes the PostgreSQL data and stored monitoring data.

## JMeter test plan

Start the application, then run Apache JMeter 5.6.3 or later:

```powershell
jmeter -n -t jmeter\demo-controller.jmx -l results.jtl
```

The plan lists, fetches, and creates users, then repeats for products. It uses the first item from each list (provided by the default migrations), expects HTTP 200, and creates records on each iteration. Use a test database and clean up records as appropriate. Defaults are one thread, one loop, and a one-second ramp-up; override them with JMeter properties such as `-Jhost=localhost -Jport=8080 -Jprotocol=http -Jthreads=2 -Jloops=3 -Jramp_up=1`.

For a detailed Flyway walkthrough, see the [technical guide](https://medium.com/@sachinverma_78701/mastering-flyway-with-spring-boot-the-ultimate-guide-to-database-migrations-legacy-db-onboarding-f8981888d5b7).



