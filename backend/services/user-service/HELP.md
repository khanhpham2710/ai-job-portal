# HELP – Liquibase migration (diff, update, rollback, show SQL)

## 1. Chuẩn bị (làm một lần)

### Mật khẩu DB

```powershell
# PowerShell
$env:DB_PASSWORD = "mat_khau_db"
```

```cmd
:: cmd
set DB_PASSWORD=mat_khau_db
```

### Build trước khi diff

`diff` đọc entity đã compile, và `BaseEntity` nằm trong module common, nên cần build trước

## 2. Các lệnh chính

| Mục đích | Lệnh |
|---|---|
| Sinh changelog từ entity | `mvn compile liquibase:diff` |
| Xem changeset nào chưa chạy | `mvn liquibase:status` |
| Xem SQL sẽ chạy (không chạy thật) | `mvn liquibase:updateSQL` |
| Chạy migration | `mvn liquibase:update` |
| Đánh tag trước khi update | `mvn liquibase:tag` |
| Rollback N changeset | `mvn liquibase:rollback "-Dliquibase.rollbackCount=1"` |
| Xem SQL của rollback | `mvn liquibase:rollbackSQL "-Dliquibase.rollbackCount=1"` |
| Xem SQL rollback cho các changeset chưa chạy | `mvn liquibase:futureRollbackSQL` |