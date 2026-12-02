# Despliegue de ProManage

Documentación operativa del entorno de producción y del despliegue continuo (CD).

## 1. Resumen

| Ítem | Valor |
|------|--------|
| URL pública | http://167.148.33.105/promanage/ |
| API (mismo origen) | http://167.148.33.105/promanage/api/ |
| Host | `167.148.33.105` (VPS Debian 13) |
| Usuario demo ADMIN | `admin` / `Admin123` |
| Usuario demo OPERADOR | `operador` / `Operador123` |

Flujo público:

```
Navegador
   │  GET /promanage/...
   ▼
Nginx :80
   ├─ /promanage/      → estáticos Angular (/var/www/promanage)
   └─ /promanage/api/  → proxy → Spring Boot 127.0.0.1:8081/api/
                              │
                              ▼
                         MariaDB :3306 (BD promanage)
```

## 2. Stack en el servidor

| Componente | Detalle |
|------------|---------|
| SO | Debian GNU/Linux 13 (trixie), x86_64 |
| Memoria | ~1 GB RAM + swap 2 GB en `/swapfile` |
| Nginx | 1.26.x, puerto **80** (UFW abierto) |
| Java | OpenJDK **21** JRE headless |
| Backend | Spring Boot 3.4.5, perfil `prod`, JAR en `/opt/promanage/promanage.jar` |
| Frontend | Angular 19 build producción, `baseHref=/promanage/` |
| Base de datos | MariaDB 11.x (compatible MySQL), BD `promanage`, usuario `promanage` |
| Proceso | systemd `promanage.service` (habilitado al arranque) |

### Rutas importantes en el servidor

```
/opt/promanage/
  promanage.jar          # API
  promanage.env          # variables de entorno (permiso 600)
  deploy.sh              # script de instalación de artefactos
  incoming/              # zona de recepción CI/CD
    promanage.jar
    frontend/

/var/www/promanage/      # SPA publicada por Nginx

/etc/nginx/sites-available/promanage
/etc/nginx/sites-enabled/promanage
/etc/systemd/system/promanage.service
/etc/mysql/mariadb.conf.d/99-promanage-lowmem.cnf
```

## 3. Configuración Nginx

Archivo de referencia en el repo: `deploy/nginx/promanage.conf`.

- Escucha en el puerto **80**.
- `/promanage/api/` se reenvía a `http://127.0.0.1:8081/api/` (se elimina el prefijo `/promanage` en el backend).
- `/promanage/` sirve la SPA; rutas Angular caen a `index.html` (HTML5 history).
- `/promanage` redirige a `/promanage/`.

El backend **no** expone el puerto 8081 a Internet; solo Nginx lo alcanza en localhost.

## 4. Backend (perfil `prod`)

- Propiedades: `backend/src/main/resources/application-prod.properties`
- Arranque: `java -Xms128m -Xmx384m -jar promanage.jar --spring.profiles.active=prod`
- Variables leídas desde `/opt/promanage/promanage.env` (ver `deploy/promanage.env.example`):

| Variable | Uso |
|----------|-----|
| `DB_URL` | JDBC MariaDB/MySQL |
| `DB_USER` / `DB_PASSWORD` | Credenciales de BD |
| `JWT_SECRET` | Clave Base64 del token |
| `JWT_EXPIRATION` | Vida del JWT en ms (por defecto 1 h) |
| `CORS_ORIGINS` | Orígenes extra (en prod el tráfico es same-origin vía Nginx) |

Hibernate: `ddl-auto=update` (crea/actualiza tablas al arrancar). Seed de usuarios demo: `DataInitializer`.

## 5. Frontend (build de producción)

- `environment.prod.ts` → `apiBaseUrl: '/promanage/api'`
- `angular.json` (production): `baseHref: /promanage/` + `fileReplacements` al environment de prod
- Servicios usan `API_BASE_URL` (`frontend/src/app/services/api-config.ts`)
- Build: `cd frontend && npm run build -- --configuration=production`
- Salida: `frontend/dist/frontend/browser/`

En local de desarrollo se mantiene `http://localhost:8081/api` (`environment.ts`).

## 6. Base de datos

- Motor: MariaDB en `127.0.0.1:3306`
- Base: `promanage` (utf8mb4)
- Usuario de aplicación: `promanage`@`localhost` (contraseña solo en el servidor, archivo `promanage.env`)
- Ajuste low-memory: `innodb_buffer_pool_size=128M`
- Script de referencia del esquema: `database/script_base_datos.sql`

Comprobación rápida en el servidor:

```bash
mysql -u promanage -p -e "USE promanage; SHOW TABLES;"
```

## 7. Servicio systemd

Referencia: `deploy/systemd/promanage.service`.

```bash
systemctl status promanage
systemctl restart promanage
journalctl -u promanage -f
```

Usuario de sistema: `promanage` (sin login).

## 8. Firewall (UFW)

Puertos abiertos relevantes:

- `22` SSH  
- `80` HTTP (ProManage)  
- `443` reservado (HTTPS futuro)  
- `3000` (otro servicio preexistente en el VPS)

El puerto **8081 no** se publica.

## 9. Despliegue continuo (CD)

### 9.1 Flujo

1. Push a `main` / `master` (o ejecución manual del workflow).
2. GitHub Actions:
   - build Maven del JAR
   - build Angular producción
   - SCP de artefactos a `/opt/promanage/incoming`
   - SSH ejecuta `/opt/promanage/deploy.sh`
3. El script copia frontend a `/var/www/promanage`, actualiza el JAR y reinicia `promanage` + recarga Nginx.

Workflow: `.github/workflows/deploy-promanage.yml`

### 9.2 Secrets de GitHub

| Secret | Descripción |
|--------|-------------|
| `DEPLOY_HOST` | `167.148.33.105` |
| `DEPLOY_USER` | `root` (o usuario con sudo/deploy) |
| `DEPLOY_SSH_KEY` | Clave **privada** ed25519 de CD |
| `DEPLOY_PORT` | `22` (opcional) |

La clave pública correspondiente debe estar en `~/.ssh/authorized_keys` del servidor (comentario típico: `promanage-cd@github-actions`).

La clave privada local de desarrollo (si existe) vive en `.deploy-secrets/` y **no** se versiona (está en `.gitignore`).

### 9.3 Activar / forzar un deploy

- Automático: push a la rama principal con el workflow ya en el repo.
- Manual en GitHub: Actions → **Deploy ProManage** → *Run workflow*.
- Manual desde PC (con clave local):

```bash
bash deploy/deploy-local.sh
```

## 10. Despliegue manual paso a paso (sin Actions)

En una máquina con JDK 21, Node 22 y Maven:

```bash
# 1) Build
cd backend && mvn -DskipTests package
cd ../frontend && npm ci && npm run build -- --configuration=production

# 2) Subir (ejemplo con scp + clave CD)
scp -i .deploy-secrets/deploy_ed25519 backend/target/promanage-*.jar root@167.148.33.105:/opt/promanage/incoming/promanage.jar
rsync -az -e "ssh -i .deploy-secrets/deploy_ed25519" --delete \
  frontend/dist/frontend/browser/ root@167.148.33.105:/opt/promanage/incoming/frontend/

# 3) Aplicar en servidor
ssh -i .deploy-secrets/deploy_ed25519 root@167.148.33.105 'bash /opt/promanage/deploy.sh'
```

## 11. Instalación inicial del servidor (ya aplicada)

Resumen de lo que se provisionó la primera vez (para reproducir en otro VPS):

1. Swap 2 GB.
2. Paquetes: `nginx`, `openjdk-21-jre-headless`, `mariadb-server`, `curl`, `rsync`.
3. Usuario sistema `promanage`, directorios `/opt/promanage` y `/var/www/promanage`.
4. BD y usuario MySQL/MariaDB `promanage`.
5. Copiar `promanage.conf`, `promanage.service`, `promanage.env`, `deploy.sh`.
6. `nginx -t && systemctl reload nginx`
7. `systemctl enable --now promanage`
8. UFW: `allow 80/tcp` (y 443 si aplica).
9. Instalar clave pública de CD en `authorized_keys`.

## 12. Pruebas de humo

```bash
# Frontend
curl -I http://167.148.33.105/promanage/

# API pública
curl http://167.148.33.105/promanage/api/publico/estado

# Login
curl -X POST http://167.148.33.105/promanage/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123"}'
```

Respuesta esperada de estado: JSON con `"backend":"UP"`, `"seguridad":"JWT"`, `"persistencia":"MySQL"`.

## 13. Operación y troubleshooting

| Síntoma | Qué revisar |
|---------|-------------|
| 502 en `/promanage/api/` | `systemctl status promanage`; `journalctl -u promanage -n 100` |
| 404 en rutas Angular | `baseHref` y que existan archivos en `/var/www/promanage` |
| Timeout externo | UFW puerto 80; `nginx -t`; `ss -tlnp \| grep ':80'` |
| Error BD al arrancar | `/opt/promanage/promanage.env`, `systemctl status mariadb` |
| Memoria / OOM | `free -h`, swap activo, heap `-Xmx384m` |
| CD falla en Actions | Secrets, clave en `authorized_keys`, logs del workflow |

Comandos útiles:

```bash
systemctl status nginx promanage mariadb
nginx -t
df -h /
free -h
```

## 14. Seguridad (recomendaciones)

- No versionar `promanage.env` ni claves privadas (usar `.deploy-secrets/` local / secrets de GitHub).
- Rotar la contraseña root del VPS si se compartió por chat u otro canal inseguro.
- Preferir SSH por clave y deshabilitar login root por password cuando el CD esté estable.
- Planificar HTTPS (Let’s Encrypt) delante de Nginx cuando haya dominio.
- Cambiar `JWT_SECRET` y contraseñas demo en un entorno real de usuarios finales.

## 15. Archivos de este directorio

| Archivo | Rol |
|---------|-----|
| `nginx/promanage.conf` | Sitio Nginx |
| `systemd/promanage.service` | Unidad systemd |
| `promanage.env.example` | Plantilla de variables |
| `deploy.sh` | Script remoto de aplicación de artefactos |
| `deploy-local.sh` | Build + upload + deploy desde el PC |
| `README.md` | Esta guía operativa |

## 16. Relación con el informe académico

Para el rubro **11. Despliegue y consideraciones de publicación** del informe técnico, usar también:

- `docs/DESPLIEGUE.md` (versión orientada al entregable)
- Diagrama de arquitectura: `docs/diagrama_arquitectura_promanage.html` / `.svg`

