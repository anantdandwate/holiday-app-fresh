# Holiday API - Docker Deployment Guide

## Quick Start

### Using docker-compose (Recommended)

```bash
# Build and start the application
docker-compose up -d

# View logs
docker-compose logs -f holiday-api

# Stop the application
docker-compose down
```

The API will be available at: http://localhost:8080

### Using Dockerfile only

```bash
# Build the image
docker build -t holiday-api:latest .

# Run the container
docker run -d \
  --name holiday-api \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  holiday-api:latest

# View logs
docker logs -f holiday-api

# Stop the container
docker stop holiday-api
docker rm holiday-api
```

## Configuration

### Environment Variables

You can customize the application by setting environment variables in `docker-compose.yml` or passing them with `-e`:

| Variable                           | Default                             | Description             |
| ---------------------------------- | ----------------------------------- | ----------------------- |
| `SERVER_PORT`                      | 8080                                | Application port        |
| `NAGER_API_BASE_URL`               | https://date.nager.at/api/v3        | External API URL        |
| `REST_TEMPLATE_CONNECTION_TIMEOUT` | 5000                                | Connection timeout (ms) |
| `REST_TEMPLATE_READ_TIMEOUT`       | 10000                               | Read timeout (ms)       |
| `SPRING_CACHE_CAFFEINE_SPEC`       | maximumSize=500,expireAfterWrite=1h | Cache configuration     |
| `LOGGING_LEVEL_COM_ACN_HOLIDAYAPI` | DEBUG                               | Application log level   |

### Example: Custom Configuration

```bash
docker run -d \
  --name holiday-api \
  -p 9000:9000 \
  -e SERVER_PORT=9000 \
  -e REST_TEMPLATE_CONNECTION_TIMEOUT=10000 \
  -e LOGGING_LEVEL_ROOT=WARN \
  holiday-api:latest
```

## Health Check

The container includes a health check that runs every 30 seconds:

```bash
# Check container health
docker ps

# Manual health check
curl http://localhost:8080/actuator/health
```

## Monitoring (Optional)

To enable Prometheus and Grafana monitoring:

1. Uncomment the monitoring services in `docker-compose.yml`
2. Create `prometheus.yml` configuration:

```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: "holiday-api"
    metrics_path: "/actuator/prometheus"
    static_configs:
      - targets: ["holiday-api:8080"]
```

3. Start with monitoring:

```bash
docker-compose up -d
```

Access:

- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000 (admin/admin)

## Production Deployment

### Build optimized image

```bash
# Multi-stage build creates small, secure image
docker build -t holiday-api:1.0.0 .

# Check image size
docker images holiday-api
```

### Push to registry

```bash
# Tag for your registry
docker tag holiday-api:1.0.0 your-registry/holiday-api:1.0.0

# Push
docker push your-registry/holiday-api:1.0.0
```

### Resource Limits

The docker-compose.yml includes resource limits:

- Memory: 256MB-512MB
- CPU: 0.5-1 core

Adjust based on your load:

```yaml
deploy:
  resources:
    limits:
      memory: 1G
      cpus: "2"
```

## Troubleshooting

### Container won't start

```bash
# Check logs
docker logs holiday-api

# Check if port is already in use
netstat -ano | findstr :8080  # Windows
lsof -i :8080                  # Linux/Mac
```

### SSL certificate issues (corporate proxy)

If behind a corporate proxy with SSL interception:

1. Export corporate CA certificate
2. Mount it in docker-compose.yml:

```yaml
volumes:
  - ./certs/company-ca.crt:/usr/local/share/ca-certificates/company-ca.crt:ro
```

3. Update the Dockerfile to import it (add before ENTRYPOINT):

```dockerfile
USER root
RUN update-ca-certificates
USER spring:spring
```

### Memory issues

Increase memory limits:

```yaml
environment:
  - JAVA_OPTS=-Xmx512m -Xms256m
```

## Security Best Practices

✅ **Already implemented:**

- Non-root user (spring:spring)
- Multi-stage build (smaller attack surface)
- JRE-only runtime (no build tools)
- Health checks
- Resource limits

🔒 **Additional recommendations:**

- Use specific image tags (not `latest`)
- Scan images: `docker scan holiday-api:latest`
- Use secrets management for sensitive data
- Enable read-only filesystem if possible

## API Endpoints

Once running, access:

- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs
- Health: http://localhost:8080/actuator/health
- Metrics: http://localhost:8080/actuator/metrics
- Prometheus: http://localhost:8080/actuator/prometheus
