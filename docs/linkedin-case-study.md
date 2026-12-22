# LinkedIn case study (draft)

I built a small but real HR leave and approval workflow service—balances, overlap checks, manager and HR steps, JWT roles, Flyway, audit trail—to show how a Spring Boot 2.7 / Java 11 app moves to Boot 3.4 / Java 21 without hand-waving.

The uncomfortable parts are the point: Jakarta renames across JPA and servlet code, ripping out `WebSecurityConfigurerAdapter`, tightening Hibernate 6 JPQL, dropping trailing-slash MVC behavior, and replacing bespoke error JSON with `ProblemDetail`. I kept the git history inspectable (`v1-boot-2.7-java-11` tag, step commits on the upgrade branch) and left tests that prove the workflow still works.

On a Cursor cloud VM (Intel Xeon, 16 GB RAM), same JAR packaging and benchmark script, median startup went from **4.531 s** (Java 11) to **6.587 s** (Java 21 with virtual threads enabled). RSS after warm traffic was **447 MB** vs **496 MB**. List-endpoint latency p50/p95 was **3.26 ms / 4.77 ms** on 2.7, **4.68 ms / 5.88 ms** on 3.4—numbers from one run, reproducible with `scripts/benchmark.sh`, not marketing charts.

If you are planning a similar upgrade, the repo is meant as a field guide: what broke, what we changed, and how we verified behavior before and after.