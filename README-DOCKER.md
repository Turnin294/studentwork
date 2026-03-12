# Docker 部署指南

## 快速启动

### 1. 确保已安装 Docker 和 Docker Compose

```bash
docker --version
docker-compose --version
```

### 2. 启动服务

在项目根目录执行：

```bash
# 构建并启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 查看运行状态
docker-compose ps
```

### 3. 访问应用

- 后端 API: http://localhost:8080
- Swagger 文档: http://localhost:8080/doc.html

### 4. 停止服务

```bash
# 停止服务
docker-compose stop

# 停止并删除容器
docker-compose down

# 停止并删除容器和数据卷（会清空数据库）
docker-compose down -v
```

## 配置说明

### 数据库配置

- 数据库名: `studentwork`
- 用户名: `studentwork`
- 密码: `studentwork123`
- Root 密码: `root123456`

### 端口映射

- MySQL: 3306
- Spring Boot: 8080

### 数据持久化

数据库数据存储在 Docker 卷 `mysql-data` 中，即使删除容器也不会丢失数据。

## 初始化数据库

将 SQL 脚本放在 `db/` 目录下，容器启动时会自动执行：

- `db/schema.sql` - 数据库表结构
- `db/create_sys_config.sql` - 系统配置表
- `db/add_company_location.sql` - 企业位置字段
- `db/mock_data.sql` - 测试数据（可选）

## 故障排查

### 查看日志

```bash
# 查看应用日志
docker-compose logs app

# 查看数据库日志
docker-compose logs mysql
```

### 重新构建

```bash
# 重新构建应用镜像
docker-compose build --no-cache app

# 重启服务
docker-compose up -d
```

### 进入容器

```bash
# 进入应用容器
docker exec -it studentwork-app bash

# 进入数据库容器
docker exec -it studentwork-mysql mysql -u studentwork -p
```

## 生产环境建议

1. 修改 `docker-compose.yml` 中的数据库密码
2. 配置环境变量文件 `.env`
3. 使用外部数据库或配置数据库备份
4. 配置反向代理（Nginx）
5. 启用 HTTPS
