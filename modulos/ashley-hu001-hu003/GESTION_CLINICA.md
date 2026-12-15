# VetCare-360 – Módulo de gestión clínica

Responsable: Stephanie Chavarría Araya · Rama: `feature/stephanie-gestion-clinica`

## Alcance (ST-01 a ST-08)

| ID | Tarea | Qué se hizo |
|----|-------|-------------|
| ST-01 | Expedientes y consultas | Crear y editar expedientes (alergias y antecedentes), un expediente por mascota. Se corrigió que editar una consulta creaba una consulta nueva. |
| ST-02 | Diagnósticos y tratamientos | Nuevo campo `tratamiento`. Validación con `ConsultaForm` (`@NotBlank`, `@Size`). No se permite consulta en citas canceladas ni dos consultas por cita. Se guarda el veterinario que atendió. |
| ST-03 | Módulo de vacunas | `Vacuna.java`, `VacunaRepository`, `VacunaService`, `VacunaController`, vistas `vacunas/*` (registrar, editar, eliminar, listar). |
| ST-04 | Relación con mascotas y expedientes | `Vacuna` → `Mascota` (`@ManyToOne`). Las vacunas se muestran en el expediente. Al registrar una consulta o una vacuna se crea el expediente si no existe. |
| ST-05 | Historial clínico y filtros | Línea de tiempo con consultas y vacunas en el detalle del expediente. Filtros JPQL: consultas por mascota, rango de fechas y texto; expedientes por mascota, propietario o identificación; vacunas por mascota, texto y estado (vigente, próxima, vencida, sin refuerzo). |
| ST-06 | Permisos, i18n y diseño | Se respetan los permisos de `SecurityConfig` (no se modificó). Botones de crear/editar visibles solo para VETERINARIO. Todos los textos en `messages*.properties` (ES/EN). Vistas con los fragmentos comunes. |
| ST-07 | Evidencia de cliente | Ver la guía al final de este documento (pendiente de recopilar). |
| ST-08 | Pruebas y PR | Ver “Pruebas funcionales”. |

## Transacción de consulta

`ConsultaMedicaService.guardar` es `@Transactional`: guarda la consulta, cambia la cita a **Realizada** y crea el expediente de la mascota si no existe. Si algo falla no se guarda nada.

## Permisos (definidos por Ashley en `SecurityConfig`, sin cambios)

| Ruta | Roles |
|------|-------|
| `/consultas/**`, `/vacunas/**` | VETERINARIO |
| `/expedientes/**` | ADMIN, VETERINARIO (los botones de crear y editar solo los ve el VETERINARIO) |

## Base de datos

Con `ddl-auto=update` Hibernate crea la tabla `vacunas` y agrega columnas nuevas (todas opcionales, no afectan datos existentes):

- `consultas_medicas`: `tratamiento`, `veterinario`
- `expedientes_medicos`: `alergias`, `fecha_actualizacion`

Script para el SQL consolidado (DA-08, Daniel):

```sql
CREATE TABLE IF NOT EXISTS vacunas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  fecha_aplicacion DATE NOT NULL,
  proxima_dosis DATE NULL,
  lote VARCHAR(50) NULL,
  veterinario VARCHAR(100) NULL,
  observaciones VARCHAR(500) NULL,
  fecha_registro DATETIME(6) NOT NULL,
  mascota_id BIGINT NOT NULL,
  CONSTRAINT fk_vacuna_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas(id)
);
ALTER TABLE consultas_medicas ADD COLUMN tratamiento VARCHAR(2000) NULL, ADD COLUMN veterinario VARCHAR(100) NULL;
ALTER TABLE expedientes_medicos ADD COLUMN alergias VARCHAR(500) NULL, ADD COLUMN fecha_actualizacion DATETIME(6) NULL;
```

## Cómo ejecutarlo (VS Code)

1. Extensiones: *Extension Pack for Java* y *Spring Boot Extension Pack*.
2. Abrir en VS Code la carpeta `modulos/ashley-hu001-hu003` (donde está `pom.xml`).
3. Configurar la conexión a la base de datos del equipo (Aiven) como variables de entorno, **nunca en el código ni en el repositorio**. En una terminal PowerShell de VS Code:

```powershell
$env:DB_URL="jdbc:mysql://HOST:PUERTO/defaultdb?sslMode=REQUIRED"
$env:DB_USER="avnadmin"
$env:DB_PASSWORD="(contraseña que pasó el equipo)"
mvn spring-boot:run
```

   El enlace que da Aiven (`mysql://usuario:clave@host:puerto/defaultdb?ssl-mode=REQUIRED`) se convierte así: cambiar `mysql://` por `jdbc:mysql://`, quitar `usuario:clave@` (van en `DB_USER` y `DB_PASSWORD`) y cambiar `ssl-mode` por `sslMode`.
4. Abrir http://localhost:8080. Las cuentas de prueba (`veterinario@vetcare.test`, etc.) usan la `DEMO_PASSWORD` que definió el equipo.

Al iniciar, Hibernate crea la tabla `vacunas` y agrega las columnas nuevas en la base compartida. Son cambios que solo agregan, no borran datos.

## Archivos

Nuevos: `Vacuna.java`, `EventoClinico.java`, `ConsultaForm.java`, `ExpedienteForm.java`, `VacunaForm.java`, `VacunaRepository.java`, `VacunaService.java`, `Busqueda.java`, `VacunaController.java`, `Mensajes.java`, `templates/vacunas/*`, `templates/consultas/fragmentos.html`, `templates/expedientes/formulario.html`.

Modificados del módulo: `ConsultaMedica`, `ExpedienteMedico`, sus repositorios, servicios, controladores y vistas.

Archivos de otros integrantes (solo lo necesario, avisar en el PR):
- `general/fragmentos.html` (Ashley): una línea en el menú, enlace “Vacunas” para VETERINARIO.
- `messages*.properties` (Ashley): claves `clin.*` agregadas al final, como indica el README.

## Pruebas funcionales

Entrar como `veterinario@vetcare.test` salvo donde se indique otro rol. Tomar captura de cada caso.

| ID | Escenario | Resultado esperado |
|----|-----------|-------------------|
| GC-01 | Registrar consulta con diagnóstico y tratamiento sobre una cita Programada | Mensaje de éxito; la cita pasa a Realizada |
| GC-02 | Registrar consulta sin diagnóstico o sin tratamiento | Mensaje de campo obligatorio, no se guarda |
| GC-03 | Intentar consulta sobre cita Cancelada o ya atendida | No aparece en la lista de citas o muestra error |
| GC-04 | Editar consulta | Se actualiza la misma consulta (no se duplica) |
| GC-05 | Filtrar consultas por mascota, fechas y texto | Solo aparecen las que coinciden |
| GC-06 | Crear expediente con alergias y antecedentes | Se abre el detalle del expediente |
| GC-07 | Crear segundo expediente para la misma mascota | Mensaje “La mascota ya tiene un expediente médico” |
| GC-08 | Registrar consulta de una mascota sin expediente | El expediente se crea automáticamente |
| GC-09 | Registrar vacuna con próxima dosis | Aparece en Vacunas y en el expediente con su estado |
| GC-10 | Vacuna con próxima dosis anterior a la aplicación, o aplicación futura | Mensaje de error, no se guarda |
| GC-11 | Filtrar vacunas por estado “Pendientes” | Solo próximas (30 días) y vencidas |
| GC-12 | Editar y eliminar vacuna | Cambios reflejados en listado y expediente |
| GC-13 | Ver detalle del expediente | Datos de mascota y propietario, alergias, historial, consultas y vacunas |
| GC-14 | Buscar expediente por nombre de mascota, propietario o cédula | Resultados filtrados |
| GC-15 | Como ADMIN: ver expedientes | Puede consultarlos; no ve botones de crear/editar |
| GC-16 | Como RECEPCIONISTA: abrir `/consultas` y `/vacunas` | 403 |
| GC-17 | Como CLIENTE: abrir `/expedientes` o `/vacunas` | 403 |
| GC-18 | Cambiar a EN en cada pantalla del módulo | Todos los textos en inglés |
| GC-19 | Reiniciar la app | Consultas, expedientes y vacunas siguen en MySQL |

Verificación hecha antes de integrar: el proyecto compila con Java 21; las 8 consultas JPQL y los métodos derivados se validaron con Hibernate 6.5.3; los controladores y vistas se probaron con datos de ejemplo en ES y EN (sin MySQL). Falta repetir GC-01 a GC-19 en la aplicación real con la base de Aiven.

## ST-07 – Evidencia de cliente potencial (por recopilar)

Esta evidencia debe ser real; no se debe inventar. Opciones:

1. **Entrevista a una clínica veterinaria** (preferible). Preguntas sugeridas:
   - ¿Cómo registran hoy las consultas y vacunas (papel, Excel, software)?
   - ¿Cuánto tiempo les toma encontrar el historial de una mascota?
   - ¿Cómo avisan a los dueños de vacunas próximas o vencidas?
   - ¿Han tenido problemas por alergias o tratamientos no registrados?
   - ¿Qué valorarían más: historial clínico, recordatorios, acceso para el dueño?
   - ¿Pagarían por una solución así? ¿Cuánto aproximadamente?
   - Evidencia: nombre de la clínica y del entrevistado (con permiso), fecha, notas o grabación, foto o captura.
2. **Encuesta corta a dueños de mascotas** (Google Forms, mínimo 15–20 respuestas): cómo llevan el control de vacunas, si olvidan refuerzos, si les serviría ver el historial en línea.
3. **Análisis de mercado**: comparar 2–3 sistemas existentes (funciones y precio) con fuentes citadas, y relacionar con las funciones de VetCare-360 (historial, alertas de vacunas, acceso del cliente).
