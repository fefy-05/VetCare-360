# Gestión clínica – Stephanie

## Qué hice
- **Consultas:** se agregó el tratamiento y validaciones. Al guardar una consulta, la cita pasa a Realizada.
- **Expedientes:** se pueden crear y editar (alergias y antecedentes). Una mascota tiene un solo expediente.
- **Vacunas:** módulo nuevo para registrar, editar y eliminar vacunas. Cada vacuna muestra si está vigente, próxima o vencida.
- **Historial:** en el expediente se ven las consultas y vacunas de la mascota.
- **Filtros:** búsqueda en consultas, expedientes y vacunas.
- **Idiomas:** todo en español e inglés.

Del código de Ashley solo agregué el enlace de Vacunas en el menú y las traducciones.

## Cómo correrlo
En la terminal de VS Code, dentro de `modulos/ashley-hu001-hu003`:

```powershell
$env:DB_URL="jdbc:mysql://HOST:PUERTO/defaultdb?sslMode=REQUIRED"
$env:DB_USER="avnadmin"
$env:DB_PASSWORD="(contraseña del equipo)"
mvn spring-boot:run
```

Después abrir http://localhost:8080 y entrar como veterinario.

## Base de datos (para el script de Daniel)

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

## Pruebas

| # | Prueba | Resultado esperado |
|---|--------|-------------------|
| 1 | Registrar una consulta con diagnóstico y tratamiento | Se guarda y la cita queda Realizada |
| 2 | Guardar una consulta sin diagnóstico o sin tratamiento | Muestra el error |
| 3 | Editar una consulta | Se actualiza la misma consulta |
| 4 | Filtrar consultas por mascota, fecha o texto | Solo salen las que coinciden |
| 5 | Crear un expediente | Se abre el detalle del expediente |
| 6 | Crear otro expediente para la misma mascota | No lo permite |
| 7 | Registrar una vacuna | Aparece en Vacunas y en el expediente |
| 8 | Vacuna con próxima dosis antes de la fecha de aplicación | Muestra el error |
| 9 | Filtrar vacunas pendientes | Solo próximas y vencidas |
| 10 | Editar y eliminar una vacuna | Se refleja en la lista |
| 11 | Ver el detalle de un expediente | Muestra datos, alergias, historial, consultas y vacunas |
| 12 | Entrar como recepcionista o cliente a Consultas o Vacunas | Acceso denegado |
| 13 | Cambiar a inglés | Todo el módulo en inglés |

## Pendiente
- Evidencia de cliente potencial (entrevista a una veterinaria o encuesta).
