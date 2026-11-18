# Guía de demostración — Avance 3 (ProManage)

Demostración sugerida (~3 minutos) + evidencias para la sustentación.

## Arranque
```bash
# Terminal 1 — Backend
cd backend
mvn spring-boot:run

# Terminal 2 — Frontend
cd frontend
npm start
```
- API: http://localhost:8081  
- Angular: http://localhost:4200  
- MySQL Laragon: puerto **3307**, user `root`, password vacío (ver `application.properties`)

## Usuarios
| Usuario | Clave | Rol |
|---------|-------|-----|
| admin | Admin123 | ADMIN |
| operador / maria / carlos | Operador123 | OPERADOR |

## Flujo de demostración (orden recomendado)

### 1. Evidencia mínima S14 — recurso público
1. Login como cualquier usuario.
2. Menú **Estado API**.
3. Mostrar JSON de `GET /api/publico/saludo` (sin necesidad de Bearer en ese endpoint).
4. En DevTools → Network: status **200**.

### 2. Autenticación JWT desde Angular
1. Cerrar sesión → Login `admin` / `Admin123`.
2. Network: `POST /api/auth/login` → 200 + token.
3. Application → Local Storage: `promanage_token`.

### 3. Endpoint protegido + CRUD integrado
1. **Proyectos**: listado con Bearer automático.
2. Buscar por título (JPQL) o filtrar por estado.
3. Crear/editar proyecto (ADMIN).
4. Abrir **Tareas**, asignar operador, completar o usar **Completar proyecto**.

### 4. Reportes (datos reales MySQL)
1. Menú **Reportes**.
2. Mostrar totales desde `GET /api/reportes/resumen`.

### 5. Rol OPERADOR
1. Login `operador` / `Operador123`.
2. Ver listado (sí) / crear proyecto (UI oculta; Postman → **403**).
3. **Mis tareas**: completar una tarea asignada; no desmarcar.

### 6. Persistencia
En MySQL Workbench / CLI:
```sql
USE promanage;
SELECT id, titulo, estado FROM proyectos;
SELECT id, titulo, completada, operador_id FROM tareas;
SELECT id, username, rol FROM usuarios;
```

## Preguntas típicas (respuestas cortas)
- **HttpClient:** cliente HTTP de Angular; los servicios encapsulan las URLs.
- **Interceptor:** añade `Authorization: Bearer` a cada request (salvo login).
- **CORS:** permite que el navegador en :4200 llame a :8081.
- **401 vs 403:** sin/ inválido token vs autenticado sin permiso.
- **Controller/Service/Repository:** HTTP / negocio / datos.
