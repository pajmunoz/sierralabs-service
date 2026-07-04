# Proceso Spec Kit — Contact Registry

Este documento resume, en orden, los comandos de Claude (Spec Kit) usados para construir la
feature `001-contact-registry`: para qué sirve cada uno, qué se le pasó y qué resultado/artefacto
produjo en este repositorio.

## 1. `/speckit-constitution`

**Uso**: Define los principios de gobierno del proyecto (arquitectura, testing, calidad) que
todos los comandos posteriores deben respetar.

**Input pasado**:
> Genera constitution con las siguientes reglas: 1. La arquitectura a usar es una arquitectura
> limpia planteada por Robert Martin, 2. Genera Pruebas Unitarias, Integración y funcionales
> usando el concepto BDD, 3. Utilizar buenas prácticas de programación como SOLID, YAGNI, DRY,
> 4. Utilizar el concepto de API first para las APIs, siempre debe estar un contrato
> openapi-generator y utilizar openapi-generator para la generación de las mismas, 5. Validar
> las siguientes métricas: coverage por clase > 80% y coverage global >= 80% y utilizar jacoco
> para generar los reportes de pruebas.

**Resultado**: `.specify/memory/constitution.md` (v1.0.1) con 5 principios:
- I. Clean Architecture
- II. BDD Testing
- III. Programming Best Practices (SOLID, YAGNI, DRY)
- IV. API First
- V. Coverage & Quality Gates (JaCoCo, ≥80% por clase y global)

## 2. `/speckit-specify`

**Uso**: Convierte una descripción en lenguaje natural en una especificación funcional
(`spec.md`) — historias de usuario, criterios de aceptación, requisitos funcionales testeables
y criterios de éxito. No entra en detalles de implementación.

**Input pasado**:
> Como consultora independiente o propietario de pyme, quiero registrar en un solo lugar los
> contactos que me escriben, para dejar de depender de conversaciones sueltas de WhatsApp y no
> perder prospectos.

**Resultado**: `specs/001-contact-registry/spec.md` con 3 historias de usuario priorizadas
(registrar contacto, actualizar estado, listar/filtrar) y
`specs/001-contact-registry/checklists/requirements.md` con la checklist de calidad de la spec
(todos los ítems en ✅, sin marcadores `[NEEDS CLARIFICATION]` pendientes).

## 3. `/speckit-plan`

**Uso**: Traduce la spec aprobada en un plan técnico de implementación — stack, estructura de
paquetes, modelo de datos, contrato de API — verificando que respete la constitución.

**Input pasado** (primera corrida, sin argumentos):
> *(vacío — usa `spec.md` como entrada)*

**Resultado**: `specs/001-contact-registry/plan.md` (Java 25, Spring Boot 4.x, Clean
Architecture en capas domain → application → adapters → infrastructure),
`specs/001-contact-registry/research.md`, `specs/001-contact-registry/data-model.md` y
`specs/001-contact-registry/contracts/api.yaml` (contrato OpenAPI).

**Segunda corrida** (refinamiento), con input:
> actualiza el plan en la estructura del proyecto para tener en el paquete resources un db con
> los schemas y datos pre cargados

**Resultado**: `plan.md` actualizado para usar `schema.sql`/`data.sql` en `src/main/resources/`
como fuente de la BD (H2 en memoria) en vez de generación automática de esquema vía JPA.

## 4. `/speckit-tasks`

**Uso**: Descompone el plan en tareas concretas, ordenadas por dependencias y agrupadas por
historia de usuario, siguiendo TDD (tests en rojo antes de implementar).

**Input pasado**: *(vacío — usa `plan.md`, `data-model.md`, `contracts/` como entrada)*

**Resultado**: `specs/001-contact-registry/tasks.md` (se corrió dos veces, tras el refinamiento
del plan, para regenerar las tareas alineadas con la nueva estructura de BD).

## 5. `/speckit-analyze`

**Uso**: Auditoría de consistencia cruzada entre `spec.md`, `plan.md` y `tasks.md` (no
destructiva) para detectar contradicciones o huecos antes de implementar.

**Input pasado**: *(vacío)*

**Resultado**: Reporte de consistencia en la conversación (sin archivo persistente); validó que
los tres artefactos estuvieran alineados antes de pasar a implementación.

## 6. `/speckit-implement`

**Uso**: Ejecuta las tareas de `tasks.md` en orden, escribiendo código y tests siguiendo TDD.

**Input pasado**: *(vacío, ejecutado 3 veces en distintos momentos del flujo)*

**Resultado**: Código fuente en `src/main/java/org/ups/sierralabs/...` y tests en
`src/test/java/...` implementando las 3 historias de usuario (registro, actualización de
estado, listado/filtrado de contactos) más el contrato OpenAPI generado.

## 7. `/speckit-converge`

**Uso**: Compara el estado real del código contra `spec.md` + `plan.md` + `tasks.md` y agrega a
`tasks.md` cualquier trabajo pendiente que falte para cerrar la brecha entre lo especificado y
lo construido.

**Input pasado**: *(vacío, ejecutado 2 veces)*

**Resultado**: Tareas adicionales de cierre en `tasks.md` (ej. `T046` — completar cobertura de
FR-003 a nivel funcional, `T047` — eliminar `application.yaml` duplicado) bajo la sección
"Phase 8: Convergence".

## 8. `/quality:verify`

**Uso**: Verifica de extremo a extremo que el proyecto cumple las métricas de calidad definidas
en la constitución (tests, coverage, seguridad) corriendo el build real.

**Input pasado**:
> /Users/pablojara/Documents/projects/java/sierralabs-service

**Resultado**: `quality-output/verification.json` y `quality-output/report.html`:
- `./gradlew test jacocoTestReport` → **31/31 tests pasando**, **96.84% coverage** (supera el
  80% exigido por la constitución).
- Revisión de seguridad: 0 críticos, 0 altos, 0 secretos expuestos.
- 9 criterios funcionales (FR-001…) verificados contra `spec.md`, todos con estado `cumple`.

---

## Flujo completo (orden cronológico)

```
/speckit-constitution
/speckit-constitution <reglas detalladas>
/speckit-specify <descripción de la feature>
/speckit-plan
/speckit-tasks
/speckit-plan <refinamiento: BD con schema.sql + data.sql>
/speckit-tasks
/speckit-analyze
/speckit-implement
/speckit-converge
/speckit-implement
/speckit-implement
/speckit-converge
/quality:verify <path del proyecto>
/quality:verify <path del proyecto>
```

A nivel de terminal, el comando que finalmente levanta la app construida por este flujo es:

```
./gradlew bootRun
```
