# Phase 16.1: Cloud Backend Configuration & Deployment Guide

## 1. Environment Variable Specifications

To deploy `smartresto-cloud-backend` securely in production, set the following environment variables:

```bash
# Server Port
export PORT=8080

# PostgreSQL Datasource
export SPRING_DATASOURCE_URL="jdbc:postgresql://postgres-host:5432/smartresto_cloud_db"
export SPRING_DATASOURCE_USERNAME="smartresto_app_user"
export SPRING_DATASOURCE_PASSWORD="secure_postgres_password"

# JWT Secret & Expiration
export JWT_SECRET_KEY="404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
export JWT_EXPIRATION_MS=900000 # 15 Minutes
export JWT_REFRESH_EXPIRATION_MS=2592000000 # 30 Days
```

---

## 2. Production Docker Deployment

```bash
cd commercial_services/smartresto-cloud-backend
mvn package -DskipTests
docker build -t smartresto/cloud-backend:1.0.0 .
docker run -d -p 8080:8080 --env-file .env smartresto/cloud-backend:1.0.0
```
