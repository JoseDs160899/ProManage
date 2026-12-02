#!/usr/bin/env bash
# Despliegue en el servidor: espera artefactos en /opt/promanage/incoming/
set -euo pipefail
APP_DIR=/opt/promanage
WEB_DIR=/var/www/promanage
INCOMING=/opt/promanage/incoming

echo "[deploy] Instalando frontend..."
mkdir -p "$WEB_DIR"
rm -rf "${WEB_DIR:?}/"*
cp -a "$INCOMING/frontend/." "$WEB_DIR/"
chown -R www-data:www-data "$WEB_DIR" 2>/dev/null || true

echo "[deploy] Instalando backend JAR..."
install -m 644 "$INCOMING/promanage.jar" "$APP_DIR/promanage.jar"
chown promanage:promanage "$APP_DIR/promanage.jar"

echo "[deploy] Reiniciando servicio..."
systemctl restart promanage
systemctl reload nginx || systemctl restart nginx

sleep 3
systemctl --no-pager --full status promanage | head -20
curl -sf "http://127.0.0.1:8081/api/publico/estado" && echo || echo "(API aún arrancando)"
echo "[deploy] Listo → http://$(hostname -I | awk '{print $1}')/promanage/"
