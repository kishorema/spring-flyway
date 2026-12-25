# 🛫 Flyway With Spring Boot: Database Migrations Done Right - From Scratch to Legacy DB Onboarding

[![Flyway With Spring Boot: Database Migrations Done Right - From Scratch to Legacy DB Onboarding](https://miro.medium.com/v2/resize:fit:720/format:webp/1*mRrmFpN-hSRgHDMtxi2mTg.png)](https://medium.com/@sachinverma_78701/mastering-flyway-with-spring-boot-the-ultimate-guide-to-database-migrations-legacy-db-onboarding-f8981888d5b7)

> A complete, well-commented Spring Boot project that explains **how Flyway works**,
> covering both "starting from scratch" and "adding Flyway to an existing database",
> plus the recommended **rollback (fix-forward) strategy**.
---

## ✅ What this project covers

- [x] `What is Flyway?`
- [x] `Project Structure`
- [x] `How to Run`
- [x] `Scenario 1 – Starting from Scratch`
- [x] `Scenario 2 – Adding Flyway to an Existing Database`
- [x] `Migration Naming Convention`
- [x] `flyway_schema_history Table`
- [x] `REST Endpoints`
- [x] `Rollback Strategy – Go Fix Forward`
- [x] `Key Flyway Properties`
- [x] `Common Mistakes to Avoid`

---

👉 **Full technical walkthrough:**  
https://medium.com/@sachinverma_78701/mastering-flyway-with-spring-boot-the-ultimate-guide-to-database-migrations-legacy-db-onboarding-f8981888d5b7

*Happy migrating! 🚀*

---

### Live database metrics

The app exposes HikariCP connection-pool and Hibernate statistics at
`http://localhost:8080/actuator/prometheus`. Prometheus scrapes these metrics every
5 seconds, and Grafana provisions a live database dashboard automatically.

1. Start the Spring Boot app with `mvn spring-boot:run`.
2. In a second PowerShell window, set a Grafana admin password and start the
   monitoring stack:

   ```powershell
   $env:GRAFANA_ADMIN_PASSWORD = "choose-a-password"
   docker compose up -d
   ```

3. Sign in at `http://localhost:3000` with username `admin` and the password you
   set above. Open **Dashboards → Spring Flyway → Spring Flyway Database Metrics**.
4. Use the app endpoints (for example, `http://localhost:8080/api/products`) to
   generate database activity and see it appear on the dashboard.

Prometheus is available at `http://localhost:9090`. Stop the monitoring services
with `docker compose down`; add `--volumes` to also remove their stored metrics.
The Actuator exposure is intended for local development; protect the metrics
endpoint before deploying the app to an untrusted network.

---

### JMeter test plan

Start the application with `.\mvnw.cmd spring-boot:run` (Java 17 required), then run Apache JMeter 5.6.3 or later:

```powershell
jmeter -n -t jmeter\demo-controller.jmx -l results.jtl
```

The plan follows the controller order: list, get by ID, and create users, then repeat for products. The ID requests use the first item returned by each list; both lists must be nonempty (the default Flyway migration seeds them). Each request expects HTTP 200 and a failure stops that thread. Each iteration creates a user and product in the database; use a test database and clean up records as appropriate.

Override defaults with JMeter properties, for example `-Jhost=localhost -Jport=8080 -Jprotocol=http -Jthreads=2 -Jloops=3 -Jramp_up=1`. Defaults are one thread, one loop, and a one-second ramp-up. Use a new results filename for each run.



