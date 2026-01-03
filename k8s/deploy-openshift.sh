#!/bin/bash

# Deploy to OpenShift script
# Usage: ./deploy-openshift.sh [namespace]

NAMESPACE=${1:-password-manager}

echo "🚀 Deploying Password Manager to OpenShift"
echo "Namespace: $NAMESPACE"

# Login check
if ! oc whoami &> /dev/null; then
    echo "❌ Not logged in to OpenShift. Please run 'oc login' first."
    exit 1
fi

# Create namespace
echo "📦 Creating namespace..."
oc apply -f k8s/namespace.yaml

# Create resource limits
echo "📏 Setting resource limits..."
oc apply -f k8s/resource-limits.yaml

# Deploy PostgreSQL
echo "🐘 Deploying PostgreSQL..."
oc apply -f k8s/postgres.yaml

# Deploy Redis
echo "🔴 Deploying Redis..."
oc apply -f k8s/redis.yaml

# Wait for databases
echo "⏳ Waiting for databases to be ready..."
oc wait --for=condition=available --timeout=300s deployment/postgres -n $NAMESPACE
oc wait --for=condition=available --timeout=300s deployment/redis -n $NAMESPACE

# Deploy backend
echo "🔧 Deploying backend..."
oc apply -f k8s/backend.yaml

# Wait for backend
echo "⏳ Waiting for backend to be ready..."
oc wait --for=condition=available --timeout=300s deployment/password-manager-backend -n $NAMESPACE

# Deploy frontend
echo "🎨 Deploying frontend..."
oc apply -f k8s/frontend.yaml

# Wait for frontend
echo "⏳ Waiting for frontend to be ready..."
oc wait --for=condition=available --timeout=300s deployment/password-manager-frontend -n $NAMESPACE

# Get routes
echo ""
echo "✅ Deployment complete!"
echo ""
echo "Access your application at:"
echo "Frontend: https://$(oc get route password-manager-frontend -n $NAMESPACE -o jsonpath='{.spec.host}')"
echo "Backend:  https://$(oc get route password-manager-backend -n $NAMESPACE -o jsonpath='{.spec.host}')"
echo ""
echo "To view logs:"
echo "  Backend:  oc logs -f deployment/password-manager-backend -n $NAMESPACE"
echo "  Frontend: oc logs -f deployment/password-manager-frontend -n $NAMESPACE"
