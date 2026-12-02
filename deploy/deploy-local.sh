#!/usr/bin/env bash
# Despliegue manual desde tu PC (requiere clave en .deploy-secrets/deploy_ed25519)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
KEY="$ROOT/.deploy-secrets/deploy_ed25519"
HOST="${DEPLOY_HOST:-167.148.33.105}"
USER="${DEPLOY_USER:-root}"

cd "$ROOT/backend" && mvn -DskipTests package
cd "$ROOT/frontend" && npm run build -- --configuration=production

ssh -i "$KEY" -o IdentitiesOnly=yes "$USER@$HOST" "mkdir -p /opt/promanage/incoming/frontend"
scp -i "$KEY" -o IdentitiesOnly=yes "$ROOT/backend/target/promanage-"*.jar "$USER@$HOST:/opt/promanage/incoming/promanage.jar"
rsync -az -e "ssh -i $KEY -o IdentitiesOnly=yes" --delete \
  "$ROOT/frontend/dist/frontend/browser/" "$USER@$HOST:/opt/promanage/incoming/frontend/"
ssh -i "$KEY" -o IdentitiesOnly=yes "$USER@$HOST" "bash /opt/promanage/deploy.sh"
echo "→ http://$HOST/promanage/"
