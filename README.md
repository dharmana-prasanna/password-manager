# Zero-Knowledge Password Manager

A production-ready, zero-knowledge password manager built with **Spring Boot** (backend) and **React + TypeScript** (frontend), designed for deployment on **OpenShift/Kubernetes** on AWS.

## 🔐 Security Features

- **Zero-Knowledge Architecture**: Server never has access to plaintext passwords
- **Secure Remote Password (SRP)**: Authentication without transmitting passwords
- **Two-Secret Key Derivation (2SKD)**: Multi-factor key generation
- **Multi-Layer Encryption**: 
  - MUK (Master Unlock Key)
  - MP Key (Master Private Key)
  - RSA-4096 for asymmetric encryption
  - AES-256-GCM for symmetric encryption
- **Client-Side Cryptography**: All encryption/decryption happens in the browser
- **Device-Bound Secret Keys**: Stored encrypted in IndexedDB

## 📋 Architecture Overview

```
┌─────────────────┐         HTTPS/TLS        ┌──────────────────┐
│  React Browser  │◄──────────────────────────►│  Spring Boot API │
│                 │                            │                  │
│ - Web Crypto API│                            │  - SRP Auth      │
│ - IndexedDB     │                            │  - JWT Tokens    │
│ - Zero-Knowledge│                            │  - Encrypted DB  │
└─────────────────┘                            └──────────────────┘
                                                         │
                                                         ▼
                                               ┌──────────────────┐
                                               │   PostgreSQL     │
                                               │   + Redis Cache  │
                                               └──────────────────┘
```

## 🚀 Quick Start

### Prerequisites

- **Java 17+**
- **Maven 3.9+**
- **Node.js 20+**
- **Docker & Docker Compose**
- **PostgreSQL 16** (or use Docker)
- **Redis 7** (or use Docker)

### Local Development with Docker Compose

1. **Clone and navigate to the project:**
   ```bash
   cd /path/to/temp
   ```

2. **Build and run all services:**
   ```bash
   docker-compose up --build
   ```

3. **Access the application:**
   - Frontend: http://localhost
   - Backend API: http://localhost:8080
   - PostgreSQL: localhost:5432
   - Redis: localhost:6379

### Local Development (Native)

#### Backend Setup

```bash
cd password-manager-backend

# Configure database (application.yml or environment variables)
export DATABASE_URL=jdbc:postgresql://localhost:5432/passwordmanager
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres
export REDIS_HOST=localhost
export REDIS_PORT=6379
export JWT_SECRET=your-very-long-secure-secret-key-here

# Run the application
./mvnw spring-boot:run
```

Backend will start on http://localhost:8080

#### Frontend Setup

```bash
cd password-manager-frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

Frontend will start on http://localhost:3000

## 🏗️ Production Deployment

### Building Docker Images

```bash
# Backend
cd password-manager-backend
docker build -t your-registry/password-manager-backend:latest .
docker push your-registry/password-manager-backend:latest

# Frontend
cd password-manager-frontend
docker build -t your-registry/password-manager-frontend:latest .
docker push your-registry/password-manager-frontend:latest
```

### Deploy to OpenShift on AWS

#### Prerequisites

1. **OpenShift Cluster** on AWS (ROSA, OSD, or self-managed)
2. **oc CLI** installed and configured
3. **Docker images** pushed to accessible registry

#### Deployment Steps

1. **Login to OpenShift:**
   ```bash
   oc login --token=<your-token> --server=https://api.your-cluster.com:6443
   ```

2. **Update image references in k8s manifests:**
   ```bash
   # Edit k8s/backend.yaml and k8s/frontend.yaml
   # Replace 'your-registry' with your actual registry
   ```

3. **Update secrets:**
   ```bash
   # Edit k8s/postgres.yaml - change POSTGRES_PASSWORD
   # Edit k8s/backend.yaml - change JWT_SECRET and DATABASE_PASSWORD
   # Edit k8s/backend.yaml - update CORS_ORIGINS with your route
   ```

4. **Deploy using the script:**
   ```bash
   cd k8s
   ./deploy-openshift.sh password-manager
   ```

5. **Or deploy manually:**
   ```bash
   oc apply -f k8s/namespace.yaml
   oc apply -f k8s/resource-limits.yaml
   oc apply -f k8s/postgres.yaml
   oc apply -f k8s/redis.yaml
   oc apply -f k8s/backend.yaml
   oc apply -f k8s/frontend.yaml
   ```

6. **Get your application URLs:**
   ```bash
   oc get routes -n password-manager
   ```

### AWS-Specific Considerations

#### Using AWS RDS for PostgreSQL

Replace the PostgreSQL deployment with RDS:

```yaml
# In k8s/backend.yaml, update environment variables:
DATABASE_URL: jdbc:postgresql://your-rds-endpoint.region.rds.amazonaws.com:5432/passwordmanager
DATABASE_USERNAME: admin
DATABASE_PASSWORD: <from-secret>
```

#### Using AWS ElastiCache for Redis

Replace the Redis deployment with ElastiCache:

```yaml
# In k8s/backend.yaml, update environment variables:
REDIS_HOST: your-elasticache-endpoint.region.cache.amazonaws.com
REDIS_PORT: "6379"
```

#### Using AWS Secrets Manager

Create secrets in AWS Secrets Manager and use External Secrets Operator:

```yaml
apiVersion: external-secrets.io/v1beta1
kind: ExternalSecret
metadata:
  name: backend-secret
  namespace: password-manager
spec:
  refreshInterval: 1h
  secretStoreRef:
    name: aws-secrets-manager
    kind: SecretStore
  target:
    name: backend-secret
  data:
    - secretKey: JWT_SECRET
      remoteRef:
        key: password-manager/jwt-secret
    - secretKey: DATABASE_PASSWORD
      remoteRef:
        key: password-manager/db-password
```

## 📊 Monitoring

### View Logs

```bash
# Backend logs
oc logs -f deployment/password-manager-backend -n password-manager

# Frontend logs
oc logs -f deployment/password-manager-frontend -n password-manager

# Database logs
oc logs -f deployment/postgres -n password-manager
```

### Health Checks

- Backend: `https://your-backend-route/actuator/health`
- Frontend: `https://your-frontend-route/`

### Scaling

```bash
# Scale backend
oc scale deployment/password-manager-backend --replicas=3 -n password-manager

# Scale frontend
oc scale deployment/password-manager-frontend --replicas=3 -n password-manager
```

## 🔧 Configuration

### Environment Variables

#### Backend

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `DATABASE_URL` | PostgreSQL JDBC URL | - | ✅ |
| `DATABASE_USERNAME` | Database username | postgres | ✅ |
| `DATABASE_PASSWORD` | Database password | - | ✅ |
| `REDIS_HOST` | Redis host | localhost | ✅ |
| `REDIS_PORT` | Redis port | 6379 | ✅ |
| `JWT_SECRET` | JWT signing key (256+ bits) | - | ✅ |
| `CORS_ORIGINS` | Allowed CORS origins | - | ✅ |
| `PORT` | Server port | 8080 | ❌ |

#### Frontend

| Variable | Description | Default |
|----------|-------------|---------|
| `VITE_API_URL` | Backend API URL | /api |

## 🧪 Testing

### Backend Tests

```bash
cd password-manager-backend
./mvnw test
```

### Frontend Tests

```bash
cd password-manager-frontend
npm test
```

## 🔒 Security Best Practices

1. **Change Default Secrets**: Always change default passwords and JWT secrets
2. **Use HTTPS**: Never deploy without TLS/SSL
3. **Rotate Keys**: Regularly rotate JWT secrets and database passwords
4. **Monitor Audit Logs**: Review security events regularly
5. **Backup Database**: Regular encrypted backups of PostgreSQL
6. **Rate Limiting**: Configure rate limits for login attempts
7. **Keep Updated**: Regularly update dependencies

## 📝 API Documentation

### Authentication Endpoints

#### POST `/api/auth/register`
Register a new user account.

**Request:**
```json
{
  "email": "user@example.com",
  "salt": "hex-encoded-salt",
  "verifier": "hex-encoded-srp-verifier",
  "publicKey": "jwk-formatted-rsa-public-key",
  "encryptedPrivateKey": [/* encrypted bytes */]
}
```

**Response:**
```json
{
  "userId": 1,
  "message": "Registration successful"
}
```

#### POST `/api/auth/login/challenge`
Get SRP login challenge.

**Request:**
```json
{
  "email": "user@example.com"
}
```

**Response:**
```json
{
  "sessionId": "uuid",
  "salt": "hex-encoded-salt",
  "serverPublicEphemeral": "hex-encoded-B-value"
}
```

#### POST `/api/auth/login/verify`
Verify SRP proof and login.

**Request:**
```json
{
  "sessionId": "uuid",
  "email": "user@example.com",
  "clientPublicEphemeral": "hex-encoded-A-value",
  "clientProof": "hex-encoded-M1-value"
}
```

**Response:**
```json
{
  "accessToken": "jwt-token",
  "serverProof": "hex-encoded-M2-value",
  "keysets": [/* user keysets */],
  "vaults": [/* user vaults */],
  "email": "user@example.com"
}
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is provided as-is for educational and demonstration purposes.

## 🆘 Troubleshooting

### Backend won't start

- Check database connectivity: `psql -h localhost -U postgres -d passwordmanager`
- Check Redis connectivity: `redis-cli ping`
- Review logs: `oc logs deployment/password-manager-backend`

### Frontend can't connect to backend

- Verify CORS configuration in backend
- Check network policies in OpenShift
- Verify routes are created: `oc get routes`

### Database connection errors

- Verify PostgreSQL is running: `oc get pods -n password-manager`
- Check credentials in secrets
- Verify network connectivity between pods

### SRP authentication fails

- Ensure secret key is stored properly in IndexedDB
- Clear browser storage and re-register
- Check browser console for crypto errors

## 📚 Additional Resources

- [SRP Protocol RFC 5054](https://datatracker.ietf.org/doc/html/rfc5054)
- [Web Crypto API Documentation](https://developer.mozilla.org/en-US/docs/Web/API/Web_Crypto_API)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [OpenShift Documentation](https://docs.openshift.com/)
- [React Documentation](https://react.dev/)

## 🎯 Next Steps

- [ ] Implement password entry CRUD operations
- [ ] Add vault sharing functionality
- [ ] Implement 2FA with TOTP
- [ ] Add password generation utility
- [ ] Implement password strength checker
- [ ] Add import/export functionality
- [ ] Create browser extension
- [ ] Add mobile applications
- [ ] Implement password history
- [ ] Add breach monitoring

---

**Built with ❤️ using Spring Boot, React, and Zero-Knowledge Cryptography**
