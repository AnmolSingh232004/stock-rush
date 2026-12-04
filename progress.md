\# StockRush progress



\## Current step

Step 0 done and pushed. Next: Step 1 (product CRUD + Redis cache).



\## Done

\- Step 0: app connects to Postgres 18 and Redis 8 via Docker Compose. Postgres confirmed in startup log; Redis first real use is Step 1.



\## Decisions

\- Java 21, Spring Boot 4.2.0, Maven, package com.stockrush.stockrush

\- Compose runs Postgres and Redis only; app runs from IntelliJ

\- Password from env var DB\_PASSWORD (IntelliJ run config), no default in application.properties

\- .env feeds Compose and is gitignored; .env.example is committed

\- Postgres 18 volume mount is /var/lib/postgresql

\- Config via env vars (DB\_HOST, DB\_NAME, DB\_USER, REDIS\_HOST, REDIS\_PORT); Docker hosts will be `postgres` and `redis` in Step 9



\## To do later

\- Add spring-boot-starter-validation to pom.xml before Step 8

\- Set spring.jpa.open-in-view=false if not done yet

