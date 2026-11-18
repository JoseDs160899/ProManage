# Registro de pruebas — ProManage

Registro por módulo de las pruebas automatizadas (JUnit) y manuales (API/UI)
asociadas a las funcionalidades nuevas y existentes.

Fecha: 2026-11-17 · Backend: Spring Boot 3.4 / Java 21 · Frontend: Angular 19

---

## Módulo: Proyectos vencidos (JPQL)

| ID | Tipo | Caso | Resultado esperado | Evidencia |
|----|------|------|--------------------|-----------|
| VEN-01 | JUnit repo | `buscarVencidos` excluye completados y futuros | Solo el proyecto con fecha pasada y no COMPLETADA | `ProyectoRepositoryTest.buscarVencidos_debeExcluirCompletadosYFuturos` |
| VEN-02 | JUnit service | `listarVencidos` delega con fecha actual | Lista no vacía mockeada | `ProyectoServiceTest.listarVencidos_debeDelegarConFechaActual` |
| VEN-03 | JUnit controller | `GET /api/projects/vencidos` | 200 + JSON | `ProyectoControllerTest.vencidos_debeRetornar200` |
| VEN-04 | Manual API | Login + GET vencidos con Bearer | 200, proyectos con fecha &lt; hoy | Postman / curl |
| VEN-05 | Manual UI | Menú **Vencidos** | Tabla con atraso en días | Frontend `/projects/vencidos` |

```bash
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
curl -s http://localhost:8081/api/projects/vencidos -H "Authorization: Bearer $TOKEN"
```

---

## Módulo: Notas / comentarios por proyecto

| ID | Tipo | Caso | Resultado esperado | Evidencia |
|----|------|------|--------------------|-----------|
| NOT-01 | JUnit service | Crear nota en proyecto existente | Nota con autor + actividad NOTA | `NotaServiceTest.crear_siProyectoExiste_debeGuardarYRegistrarActividad` |
| NOT-02 | JUnit service | Crear nota en proyecto inexistente | Optional empty | `NotaServiceTest.crear_siProyectoNoExiste_debeRetornarEmpty` |
| NOT-03 | Manual API | POST `/api/notas/proyecto/{id}` | 201 Created | curl abajo |
| NOT-04 | Manual API | GET `/api/notas/proyecto/{id}` | 200 lista ordenada | curl |
| NOT-05 | Manual UI | Sección Notas en tareas del proyecto | Alta (ADMIN/OPERADOR) y baja (ADMIN) | `/projects/:id/tareas` |

```bash
curl -i -X POST http://localhost:8081/api/notas/proyecto/1 \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"contenido":"Avance de prueba REGISTRO"}'
curl -s http://localhost:8081/api/notas/proyecto/1 -H "Authorization: Bearer $TOKEN"
```

---

## Módulo: Historial de actividad (auditoría)

| ID | Tipo | Caso | Resultado esperado | Evidencia |
|----|------|------|--------------------|-----------|
| ACT-01 | JUnit service | `registrar` persiste evento | Actividad con id | `ActividadServiceTest.registrar_debePersistirEvento` |
| ACT-02 | JUnit service | `listarRecientes` limita a 50 | Tamaño 50 | `ActividadServiceTest.listarRecientes_debeLimitarA50` |
| ACT-03 | JUnit service | Crear/actualizar proyecto registra actividad | `actividadService.registrar` invocado | `ProyectoServiceTest.crear_*` / `actualizar_*` |
| ACT-04 | Manual API | GET `/api/actividades` | 200 lista reciente | curl |
| ACT-05 | Manual UI | Menú **Actividad** | Timeline con tipo, usuario, fecha | Frontend `/actividad` |

### Historial de actividades de pruebas (seed)

Al arrancar el backend, si no existen eventos `tipo=PRUEBA`, `DataInitializer`
carga un historial demo alineado a este registro:

| Marca | Detalle (resumen) |
|-------|-------------------|
| VEN-01 / VEN-03 / VEN-05 | JPQL y UI de vencidos OK |
| NOT-01 / NOT-03 | Notas + API POST OK |
| ACT-01 / ACT-04 | Persistencia y listado OK |
| PRO-03 / REP-01 | CRUD MockMvc y resumen con `vencidos` |
| E2E | Checklist login admin + operador |

Ver en UI: menú **Actividad** (badges azules `PRUEBA`).

```bash
curl -s http://localhost:8081/api/actividades -H "Authorization: Bearer $TOKEN"
curl -s http://localhost:8081/api/actividades/proyecto/1 -H "Authorization: Bearer $TOKEN"
```

---

## Módulo: Proyectos (CRUD + completar)

| ID | Tipo | Caso | Evidencia |
|----|------|------|-----------|
| PRO-01 | JUnit service | Crear sin estado → PENDIENTE | `ProyectoServiceTest.crear_sinEstado_*` |
| PRO-02 | JUnit service | Actualizar / eliminar / completar | `ProyectoServiceTest.*` |
| PRO-03 | JUnit controller | CRUD HTTP + PATCH completar | `ProyectoControllerTest.*` |
| PRO-04 | Manual UI | Completar proyecto | Botón en `/projects/:id/tareas` |

---

## Módulo: Reportes

| ID | Tipo | Caso | Evidencia |
|----|------|------|-----------|
| REP-01 | Manual API | GET `/api/reportes/resumen` incluye `vencidos` | JSON con campo `vencidos` |
| REP-02 | Manual UI | Card **Vencidos** en Reportes | `/reportes` |

---

## Cómo ejecutar las pruebas automatizadas

```bash
cd backend
./mvnw test
# o en Windows Git Bash:
mvn test
```

Salida esperada: `BUILD SUCCESS` con clases de prueba verdes, incluyendo
`ProyectoServiceTest`, `ProyectoControllerTest`, `ProyectoRepositoryTest`,
`NotaServiceTest`, `ActividadServiceTest`.

---

## Checklist de verificación rápida (manual E2E)

1. Login `admin` / `Admin123`
2. Menú **Vencidos** → aparecen “Portal de proveedores” e “Inventario de activos TI” (seed)
3. Abrir un proyecto → agregar nota → aparece en lista
4. Menú **Actividad** → se ven eventos NOTA / PROYECTO_*
5. **Reportes** → contador Vencidos &gt; 0
6. Login `operador` / `Operador123` → puede ver vencidos/actividad/notas; no elimina notas ni proyectos
