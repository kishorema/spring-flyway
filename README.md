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

### JMeter test plan

Start the application with `.\mvnw.cmd spring-boot:run` (Java 17 required), then run Apache JMeter 5.6.3 or later:

```powershell
jmeter -n -t jmeter\demo-controller.jmx -l results.jtl
```

The plan follows the controller order: list, get by ID, and create users, then repeat for products. The ID requests use the first item returned by each list; both lists must be nonempty (the default Flyway migration seeds them). Each request expects HTTP 200 and a failure stops that thread. Each iteration creates a user and product in the database; use a test database and clean up records as appropriate.

Override defaults with JMeter properties, for example `-Jhost=localhost -Jport=8080 -Jprotocol=http -Jthreads=2 -Jloops=3 -Jramp_up=1`. Defaults are one thread, one loop, and a one-second ramp-up. Use a new results filename for each run.



