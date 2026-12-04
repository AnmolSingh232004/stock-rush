\# StockRush progress



\## Current step

Step 0 done. Next: Step 1.



\## Done

\- Step 0: app connects to Postgres 18 and Redis 8 via Docker Compose



\## Decisions

\- Compose runs Postgres and Redis only; app runs from IntelliJ

\- Password from env var DB\_PASSWORD (IntelliJ run config); .env is gitignored

\- Postgres 18 volume mount is /var/lib/postgresql

