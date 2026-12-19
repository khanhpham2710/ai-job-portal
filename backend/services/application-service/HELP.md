## 1. Chuẩn bị (làm một lần cho mỗi terminal)

### Mật khẩu DB

```powershell
# PowerShell
$env:DB_PASSWORD = "mat_khau_db"
```

```cmd
:: cmd
set DB_PASSWORD=mat_khau_db
```

```bash
# macOS / Linux
export DB_PASSWORD=mat_khau_db
```

### Lưu ý khi gõ lệnh trên PowerShell

Đặt mọi tham số `-D...` trong dấu nháy kép, ví dụ `"-DmigrationName=add_phone"`. PowerShell cắt tham số tại dấu chấm, nên `-Dincludes=org.flywaydb` sẽ bị hiểu sai. Dấu nháy vẫn dùng được trên cmd, macOS và Linux.

## 2. Flyway (application-service)

### 2.1 Quy trình mỗi lần đổi entity

1. DB phải đã áp dụng hết migration hiện có (`flyway:info` không còn dòng `Pending`). Nếu không, diff sẽ sai.
2. Sửa entity.
3. Sinh file migration (mục 2.2).
4. Mở file mới, đọc và chỉnh sửa. Xóa file nếu rỗng.
5. Xem trước: `flyway:info`. Áp dụng: `flyway:migrate`.
6. Chạy app (profile `dev`). Với `ddl-auto: validate`, app báo lỗi ngay nếu entity và schema vẫn lệch nhau.

Không sinh file thứ hai khi chưa áp dụng file đầu, vì hai file sẽ trùng nội dung.

### 2.2 Sinh file migration

```powershell
mvn -pl services/application-service -am clean compile spring-boot:start spring-boot:stop -Pgen-migration  "-Dspotless.check.skip=true" "-DmigrationName=add_phone"
```

Kết quả: `services/application-service/src/main/resources/db/migration/V<timestamp>__add_phone.sql`.

| Phần của lệnh | Ý nghĩa |
|---|---|
| `-pl services/application-service -am` | Build service cùng `common-lib` và parent từ source, nên không cần `install` lại khi sửa `common-lib` |
| `clean compile` | Tránh dùng bytecode cũ (lỗi `NoClassDefFoundError`) |
| `spring-boot:start spring-boot:stop` | Chạy app, chờ khởi động xong, rồi tự tắt |
| `-Pgen-migration` | Bật profile sinh file (định nghĩa trong pom của `application-service`) |
| `-DmigrationName=...` | Phần mô tả trong tên file, chỉ dùng chữ, số và dấu gạch dưới |
| `-Dspotless.check.skip=true` | Bỏ qua kiểm tra format để không chặn lệnh |


Nội dung file sinh ra:

| Trạng thái DB | File sinh ra |
|---|---|
| Trống, chưa có migration nào | Toàn bộ schema (dùng làm V đầu tiên) |
| Đã áp dụng đủ migration | Chỉ phần chênh lệch giữa entity và DB |
| Entity không đổi | File rỗng hoặc gần rỗng, hãy xóa |

### 2.3 Chạy migration (flyway-maven-plugin)

Chạy từ thư mục `backend` sau khi đã đặt `DB_PASSWORD`:

| Mục đích | Lệnh |
|---|---|
| Xem migration nào đã chạy, cái nào đang chờ | `mvn -pl services/application-service flyway:info` |
| Chạy các migration đang chờ | `mvn -pl services/application-service flyway:migrate` |
| Kiểm tra checksum của file đã áp dụng | `mvn -pl services/application-service flyway:validate` |
| Sửa lịch sử sau khi migration lỗi hoặc xóa file | `mvn -pl services/application-service flyway:repair` |

### 2.4 Hoàn tác và sửa lỗi

- Flyway bản community **không có undo**. Muốn quay lại, tạo migration mới đảo ngược thay đổi.
- Migration lỗi: PostgreSQL thường rollback cả file. Sửa file rồi chạy lại `flyway:migrate`. Nếu lịch sử có dòng `success = false`, chạy `flyway:repair` trước.
- Reset DB **dev** (xóa toàn bộ dữ liệu), sau đó chạy lại `flyway:migrate`:

```sql
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
```

`flyway:clean` chỉ chạy được khi thêm `"-Dflyway.cleanDisabled=false"`. Không bao giờ dùng trên production.