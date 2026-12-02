# INFORME TÉCNICO — AVANCE 3 DEL PROYECTO FINAL
### Desarrollo Web Integrado · Proyecto: **ProManage**

**Equipo:** [integrantes] · **Clase:** [NRC] · **Fecha:** [fecha]

> Documento alineado a la estructura oficial del Avance 3 (12 rubros).
> Completar capturas donde se indique `(captura)`.

---

## 1. Introducción
ProManage es una aplicación Full Stack para gestionar proyectos, tareas y operadores.
- **Avance 1:** API REST en memoria + Angular CRUD.
- **Avance 2:** persistencia MySQL/JPA, JPQL, transacciones, Spring Security + JWT.
- **Avance 3:** consolidación de la integración **Angular ↔ Spring Boot ↔ MySQL**, con pantallas adicionales (reportes, mis tareas, estado API, usuarios) y demostración de extremo a extremo.

## 2. Problema, requerimientos y continuidad
**Problema:** las organizaciones necesitan registrar proyectos/tareas, controlar avances y restringir operaciones según perfil.

| Requerimiento | Funcionalidad | Estado |
|---------------|---------------|--------|
| Consultar proyectos | Listado Angular + GET `/api/projects` | Integrado E2E |
| Buscar / filtrar | Búsqueda JPQL desde Angular | Integrado E2E |
| Gestionar proyectos | Formularios CRUD (ADMIN) | Integrado E2E |
| Gestionar tareas y operadores | Pantalla de tareas + asignación | Integrado E2E |
| Acceso por perfil | Login JWT + roles ADMIN/OPERADOR | Integrado E2E |
| Ver indicadores | Reportes (`/api/reportes/resumen`) | Integrado E2E |
| Ver mis asignaciones | Mis tareas (`/api/tareas/mias`) | Integrado E2E |
| Verificar API pública | Estado API (`/api/publico/saludo`) | Integrado E2E |
| Alta de usuarios | Usuarios (ADMIN) | Integrado E2E |

## 3. Descripción de la solución integrada
```
Usuario → Interfaz Angular → Servicio Angular/HttpClient
        → Endpoint REST → Controller → Service → Repository
        → JPA/Hibernate → MySQL
```
Angular (puerto 4200) consume la API en `http://localhost:8081`. CORS permite el origen del frontend. Las rutas privadas usan `authGuard`; el interceptor adjunta `Authorization: Bearer <JWT>`.

## 4. Alcances, limitaciones y estado del avance

| Funcionalidad | Backend | Frontend | Integrado E2E | Pendiente |
|---------------|---------|----------|---------------|-----------|
| GET `/api/publico/saludo` | Sí | Estado API | Sí | — |
| Login JWT | Sí | Login + localStorage | Sí | — |
| Bearer en peticiones | Sí | Interceptor | Sí | — |
| CRUD proyectos | Sí | Formularios | Sí | — |
| Tareas + operadores | Sí | Pantalla tareas | Sí | — |
| Reportes agregados | Sí | Reportes | Sí | — |
| Mis tareas | Sí | Mis tareas | Sí | — |
| Alta usuarios | Sí | Usuarios (ADMIN) | Sí | — |
| Paginación avanzada | No | No | — | Sí |
| Despliegue remoto | Sí | Sí (Nginx `/promanage`) | Sí | HTTPS / dominio |

## 5. Arquitectura y estructura Full Stack
**Frontend Angular 19**
```
src/app/
  auth/          login
  projects/      listado, form, delete, tasks
  reports/       dashboard de indicadores
  status/        consumo GET público
  tasks/         mis tareas
  users/         gestión de usuarios
  services/      HttpClient + URL base 8081
  interceptors/  JWT Bearer
  guards/        authGuard
```
**Backend Spring Boot 3.4.5 / Java 21**
```
controller → service → repository → model/entity → MySQL
security/  JwtService, JwtAuthenticationFilter
config/    SecurityConfig, DataInitializer, CORS
```
(captura: diagrama arquitectura + árbol de carpetas)

## 6. API REST y contrato de comunicación
| Método | Ruta | Auth | Consumido Angular |
|--------|------|------|-------------------|
| GET | `/api/publico/saludo` | Público | Estado API |
| GET | `/api/publico/estado` | Público | Estado API |
| POST | `/api/auth/login` | Público | Login |
| GET | `/api/projects` | JWT | Proyectos |
| GET | `/api/projects/buscar?texto=` | JWT | Proyectos (JPQL) |
| GET | `/api/projects/estado/{e}` | JWT | Proyectos (JPQL) |
| POST/PUT/DELETE | `/api/projects...` | JWT ADMIN | Formularios |
| PATCH | `/api/projects/{id}/completar` | JWT ADMIN | Tareas |
| GET | `/api/tareas/proyecto/{id}` | JWT | Tareas |
| GET | `/api/tareas/mias` | JWT | Mis tareas |
| PATCH | `/api/tareas/{id}/completar` | JWT | Tareas / Mis tareas |
| GET | `/api/reportes/resumen` | JWT | Reportes |
| GET/POST | `/api/usuarios` | JWT ADMIN | Usuarios |

Ejemplo login:
```json
POST /api/auth/login
{ "username": "admin", "password": "Admin123" }
→ { "token": "...", "username": "admin", "rol": "ADMIN" }
```

## 7. Integración Angular–Spring Boot
- **HttpClient** en servicios (`ProyectoService`, `AuthService`, `PublicoService`, etc.).
- **URL base:** `http://localhost:8081/api/...`
- **CORS:** origen `http://localhost:4200` en `SecurityConfig`.
- **Trazabilidad ejemplo (público):**
  `ApiStatusComponent` → `PublicoService.saludo()` → HttpClient GET → `PublicoController` → JSON en pantalla.
- **Trazabilidad ejemplo (protegido):**
  `ProjectListComponent` → `ProyectoService.listar()` → interceptor Bearer → `ProyectoController` → MySQL.

## 8. Interfaz y funcionalidades del frontend
Pantallas: Login, Proyectos (búsqueda/filtro), Nuevo/Editar/Eliminar, Tareas, Reportes, Mis tareas, Usuarios (ADMIN), Estado API.
**Todos los listados/formularios principales consumen datos reales del backend** (no simulados).
(captura: cada pantalla con Network mostrando la petición)

## 9. Persistencia y seguridad (continuidad backend)
- Entidades: `Proyecto`, `Tarea` (con `operador`), `Usuario`.
- MySQL `promanage` (Laragon puerto 3307 en este entorno).
- JWT: Angular obtiene token en login, lo guarda en `localStorage` y lo envía en `Authorization: Bearer`.
- Roles: ADMIN (gestión total) / OPERADOR (lectura + completar tareas; no desmarcar).

## 10. Pruebas y evidencias
Ver `docs/GUIA_DEMO_AVANCE3.md`.
Evidencias mínimas:
1. Backend + Angular en ejecución.
2. Estado API: GET público visible en UI.
3. Login JWT + listado protegido.
4. CRUD o completar tarea y verificación en MySQL.
5. Reportes con datos agregados.
(captura: cada caso con URL, status y resultado)

## 11. Conclusiones y trabajo pendiente
**Logrado:** solución Full Stack operativa con JWT desde Angular, CRUD integrado, reportes, mis tareas y evidencia del recurso público.
**Pendiente priorizado:**
1. Paginación y validaciones avanzadas.
2. Manejo de errores HTTP más descriptivo en UI.
3. HTTPS (Let’s Encrypt) y dominio propio.

**Publicación actual:** http://167.148.33.105/promanage/ — detalle en `docs/DESPLIEGUE.md` y `deploy/README.md`.

## 12. Anexos técnicos
- Diagrama arquitectura (frontend–REST–backend–MySQL): `docs/diagrama_arquitectura_promanage.html`.
- Listado de endpoints (rubro 6 / README).
- Fragmentos: interceptor JWT, `SecurityConfig`, `PublicoService`, `ReporteController`.
- `docs/GUIA_DEMO_AVANCE3.md`, `database/script_base_datos.sql`.
- Despliegue: `docs/DESPLIEGUE.md`, `deploy/README.md`, `.github/workflows/deploy-promanage.yml`.
