## Check database to update hikari pool connection

### Step 1: Check database

select state, count(*) from pg_stat_activity group by state;

If state == idle , there are transaction is waiting but not commited. Probalby because waiting for a api call in @Transcational

