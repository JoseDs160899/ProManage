# 11. Despliegue y consideraciones de publicación — ProManage

## 11.1 Arquitectura aplicada

ProManage está publicado en un VPS con Debian 13 en la URL:

**http://167.148.33.105/promanage/**

Componentes:

1. **Frontend Angular 19** compilado en modo producción (`baseHref=/promanage/`), servido como estáticos por **Nginx**.
2. **Backend Spring Boot 3.4.5** (Java 21) ejecutado como servicio **systemd**, escuchando solo en `127.0.0.1:8081`.
3. **MariaDB/MySQL** en el mismo host (base `promanage`).
4. **Nginx** como puerta de entrada HTTP (:80):
   - `/promanage/` → UI
   - `/promanage/api/` → proxy al API REST

Así, el navegador consume un **mismo origen**, lo que simplifica CORS en producción.

```
Usuario → Nginx (/promanage) → Angular
                └─ (/promanage/api) → Spring Boot → MariaDB
```

## 11.2 Configuración de servidores y servicios

| Capa | Detalle |
|------|---------|
| SO / VPS | Debian 13, ~1 GB RAM + swap 2 GB, IP `167.148.33.105` |
| Angular | `environment.prod.ts` → `apiBaseUrl: '/promanage/api'` |
| Spring | Perfil `prod` + `/opt/promanage/promanage.env` (BD, JWT, CORS) |
| Nginx | `deploy/nginx/promanage.conf` → estáticos + reverse proxy |
| Proceso | `deploy/systemd/promanage.service` (heap 128–384 MB) |
| BD | MariaDB `:3306`, usuario/app `promanage` |
| Red | UFW: 22, 80 (443 reservado). Puerto 8081 solo localhost |

Rutas en servidor: `/opt/promanage/` (JAR, env, deploy), `/var/www/promanage/` (SPA).

Script SQL de referencia: `database/script_base_datos.sql`.

## 11.3 Despliegue continuo (CD)

Se configuró **GitHub Actions** (`.github/workflows/deploy-promanage.yml`):

| Paso | Acción |
|------|--------|
| Trigger | Push a `main`/`master` o ejecución manual |
| Build | Maven (JAR) + npm (Angular producción) |
| Transferencia | SCP/SSH hacia `/opt/promanage/incoming` |
| Publicación | `/opt/promanage/deploy.sh` reinicia servicio y recarga Nginx |
| Auth | Clave SSH en secrets (`DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_SSH_KEY`) |

Guía operativa completa: `deploy/README.md`.

## 11.4 Evidencias de publicación

Comprobaciones reproducibles:

```bash
curl -I http://167.148.33.105/promanage/
curl http://167.148.33.105/promanage/api/publico/estado
curl -X POST http://167.148.33.105/promanage/api/auth/login   -H "Content-Type: application/json"   -d '{"username":"admin","password":"Admin123"}'
```

Credenciales de demostración: `admin` / `Admin123` (ADMIN).

## 11.5 Limitaciones y trabajo futuro

- Publicación actual por **HTTP** (sin TLS); se recomienda dominio + Let’s Encrypt.
- VPS con ~1 GB RAM: heap Java acotado y MariaDB con buffer reducido.
- Contraseñas demo aptas para evaluación académica, no para producción real de usuarios finales.
- Sin balanceo ni CDN (un solo nodo).
