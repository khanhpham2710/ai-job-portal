## Compile lại common service

mvn install -DskipTests

## Compile lại từ thư mục backend để thêm vào các service khác
mvn -pl common-lib -am install -DskipTests "-Dspotless.check.skip=true"