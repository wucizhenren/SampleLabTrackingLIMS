# SampleLabTrackingLIMS

面向临床检验的样本全生命周期管理后端。

## 本地运行

需要 JDK 17 或更高版本、Maven 和 MySQL 8。使用有权限的 MySQL 账号创建数据库。

```sql
CREATE DATABASE IF NOT EXISTS specimen_management
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

在项目根目录设置数据库连接并启动。将账号和密码替换为本地值。JPA 默认会在空库中创建实体所需的表。

```bash
export DB_URL='jdbc:mysql://localhost:3306/specimen_management'
export DB_USERNAME='your_mysql_user'
export DB_PASSWORD='your_mysql_password'
mvn clean package
java -jar target/sample-tracking-api-0.0.1-SNAPSHOT.jar
```

启动后访问 [Swagger UI](http://localhost:8080/swagger-ui/index.html) 或 [健康检查](http://localhost:8080/actuator/health)。可用 `PORT` 修改默认端口。

## 告警与处置

- 默认每 60 秒扫描一次，可用 `ALERT_SCAN_INTERVAL_MS` 修改间隔。运输超时默认 30 分钟，可用 `ALERT_TRANSPORT_TIMEOUT_MINUTES` 修改阈值。已有样本缺少进入运输状态的事件时，以采集时间回退计算。
- 生命周期变更通过 `PATCH /api/specimens/updatestatus/{id}` 提交，同步生成轨迹事件。
- 完成处置需求前应指派处理人，然后用 `POST /api/needs/{id}/complete` 提交处理结果。
