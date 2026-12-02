# ProManage

Gestión de proyectos Full Stack: **Angular 19** + **Spring Boot 3.4.5** + **MySQL** + **JWT**.

## Avances
| Avance | Contenido |
|--------|-----------|
| 1 | API REST + Angular CRUD (memoria) |
| 2 | JPA/MySQL, JPQL, transacciones, Security + JWT |
| 3 | Integración E2E, reportes, mis tareas, estado API, usuarios |

## Estructura
```
ProManage/
  backend/   Spring Boot (puerto 8081)
  frontend/  Angular (puerto 4200)
  database/  script_base_datos.sql
  docs/      informes, guías, diagrama de arquitectura (HTML/SVG)
```

## Arranque
1. MySQL activo (Laragon: puerto **3307**, `root` sin password por defecto).
2. Ajustar `backend/src/main/resources/application.properties` si hace falta.
3. Backend: `cd backend && mvn spring-boot:run`
4. Frontend: `cd frontend && npm start`

## Usuarios
- `admin` / `Admin123` (ADMIN)
- `operador`, `operador2`, `maria`, `carlos` / `Operador123` (OPERADOR)

## Pantallas Angular
| Ruta | Descripción |
|------|-------------|
| `/login` | Autenticación JWT |
| `/projects` | Listado + búsqueda/filtro JPQL |
| `/projects/:id/tareas` | Tareas y operadores |
| `/reportes` | Dashboard desde `/api/reportes/resumen` |
| `/mis-tareas` | Tareas del usuario autenticado |
| `/usuarios` | Alta de usuarios (ADMIN) |
| `/estado-api` | Consumo GET público (evidencia S14) |

## Documentación
- Informe Avance 3: `docs/INFORME_AVANCE3.md`
- Guía de demo: `docs/GUIA_DEMO_AVANCE3.md`
- Esquema SQL: `database/script_base_datos.sql`
- Diagrama de arquitectura (Archify): `docs/diagrama_arquitectura_promanage.html` (también `.svg`)
- Despliegue (informe): `docs/DESPLIEGUE.md`
- Despliegue (operativo): `deploy/README.md`

## Producción / despliegue

| | |
|--|--|
| URL | http://167.148.33.105/promanage/ |
| API | http://167.148.33.105/promanage/api/ |
| CD | GitHub Actions → `.github/workflows/deploy-promanage.yml` |
| Guía operativa | [`deploy/README.md`](deploy/README.md) |
| Rubro informe (despliegue) | [`docs/DESPLIEGUE.md`](docs/DESPLIEGUE.md) |

Login demo en producción: `admin` / `Admin123`.
