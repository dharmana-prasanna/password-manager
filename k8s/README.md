# Kubernetes/OpenShift Deployment

This directory contains Kubernetes/OpenShift manifests for deploying the password manager.

## Files

- `namespace.yaml` - Creates the password-manager namespace
- `postgres.yaml` - PostgreSQL database deployment
- `redis.yaml` - Redis cache deployment
- `backend.yaml` - Spring Boot backend deployment
- `frontend.yaml` - React frontend deployment
- `resource-limits.yaml` - Resource quotas and limits
- `deploy-openshift.sh` - Automated deployment script

## Quick Deploy

```bash
# Make script executable
chmod +x deploy-openshift.sh

# Deploy to OpenShift
./deploy-openshift.sh password-manager
```

## Manual Deploy

```bash
# Login to OpenShift
oc login --token=<token> --server=https://api.cluster.com:6443

# Create resources in order
oc apply -f namespace.yaml
oc apply -f resource-limits.yaml
oc apply -f postgres.yaml
oc apply -f redis.yaml

# Wait for databases
oc wait --for=condition=available --timeout=300s deployment/postgres -n password-manager
oc wait --for=condition=available --timeout=300s deployment/redis -n password-manager

# Deploy applications
oc apply -f backend.yaml
oc apply -f frontend.yaml

# Get routes
oc get routes -n password-manager
```

## Configuration

### Before Deployment

1. **Update image references** in `backend.yaml` and `frontend.yaml`:
   ```yaml
   image: your-registry/password-manager-backend:latest
   ```

2. **Change secrets** in `postgres.yaml`:
   ```yaml
   stringData:
     POSTGRES_PASSWORD: your-secure-password
   ```

3. **Update JWT secret** in `backend.yaml`:
   ```yaml
   stringData:
     JWT_SECRET: your-very-long-secure-random-string
   ```

4. **Update CORS origins** in `backend.yaml` with your actual route:
   ```yaml
   data:
     CORS_ORIGINS: https://password-manager-frontend-password-manager.apps.your-cluster.com
   ```

## AWS Integration

### RDS for PostgreSQL

Instead of deploying PostgreSQL in the cluster, use AWS RDS:

1. Create RDS PostgreSQL instance in AWS
2. Update `backend.yaml` with RDS endpoint
3. Remove `postgres.yaml` from deployment

### ElastiCache for Redis

Instead of deploying Redis in the cluster, use AWS ElastiCache:

1. Create ElastiCache Redis cluster in AWS
2. Update `backend.yaml` with ElastiCache endpoint
3. Remove `redis.yaml` from deployment

### EBS for Persistent Storage

OpenShift on AWS automatically provisions EBS volumes for PVCs. No additional configuration needed.

## Monitoring

```bash
# Check pod status
oc get pods -n password-manager

# View logs
oc logs -f deployment/password-manager-backend -n password-manager

# Check resource usage
oc top pods -n password-manager

# Describe deployment
oc describe deployment/password-manager-backend -n password-manager
```

## Scaling

```bash
# Scale horizontally
oc scale deployment/password-manager-backend --replicas=3 -n password-manager

# Autoscale based on CPU
oc autoscale deployment/password-manager-backend --min=2 --max=10 --cpu-percent=80 -n password-manager
```

## Troubleshooting

### Pods not starting

```bash
oc describe pod <pod-name> -n password-manager
oc logs <pod-name> -n password-manager
```

### Database connection issues

```bash
# Test database connectivity
oc run -it --rm debug --image=postgres:16-alpine --restart=Never -n password-manager -- \
  psql -h postgres -U postgres -d passwordmanager
```

### Route not accessible

```bash
# Check route
oc get route password-manager-frontend -n password-manager -o yaml

# Test from within cluster
oc run -it --rm debug --image=curlimages/curl --restart=Never -n password-manager -- \
  curl http://password-manager-backend:8080/actuator/health
```

## Cleanup

```bash
# Delete all resources
oc delete namespace password-manager

# Or delete individually
oc delete -f frontend.yaml
oc delete -f backend.yaml
oc delete -f redis.yaml
oc delete -f postgres.yaml
oc delete -f resource-limits.yaml
oc delete -f namespace.yaml
```
