# Sistema de Gestión de Citas Médicas — Clínica MEDNUR (Sucursal Equipetrol)

Proyecto semestral de **Base de Datos I — Universidad NUR (Santa Cruz de la Sierra, Bolivia, 2026)**.

Sistema de escritorio desarrollado en **Java (Swing + JDBC + JFreeChart)** conectado a **MySQL 8.0** con modelo relacional normalizado hasta **BCNF (17 tablas, 22 llaves foráneas, 7 índices, 5 vistas, 5 triggers y 2 procedimientos almacenados)**.

---

## Integrantes
- **Maximo Argandoña**
- **Antony Algarañas**
- **Radamel Soza**
- **Franco Quiroz**

---

## Módulos Principales
1. **Dashboard Estadístico (JFreeChart):** 6 tarjetas KPI en vivo + 5 gráficos obligatorios (2 Tortas, 1 Histograma por rangos de edad, Top Médicos y Evolución Mensual).
2. **Citas y Consultas Médicas:** Agendamiento con control de solapamiento de horarios, generación automática de `CuentaPorCobrar` en transacción ACID, confirmación, reprogramación, cancelación y registro de `ConsultaMedica` con emisión de receta.
3. **Pacientes e Historia Clínica (BCNF):** CRUD completo y relación 1:1 con `HistoriaClinica` (creación automática vía trigger).
4. **Médicos, Especialidades y Horarios:** Gestión de especialidades y composición `Medico 1 *-- 1..* HorarioAtencion`.
5. **Contabilidad y Cobros:** Cuentas por cobrar, pagos parciales/totales con actualización automática de saldo vía trigger, **Comprobante Contable por partida doble (Debe = Haber)** y **Libro Mayor Contable**.
6. **10 Consultas Operativas y 7 Reportes Obligatorios:** Ejecución SQL en vivo con exportación a CSV y botones para abrir los diagramas PDF oficiales (`recursos/diagramas/`).
7. **Seguridad y Auditoría:** Control de acceso por roles (`ADMINISTRADOR`, `RECEPCION`, `MEDICO`), contraseñas con **SHA-256 + salt**, `log_auditoria` y respaldo automatizado (`backup/backup_citas_medicas.bat`).

---

## Estructura del Proyecto
- `sql/` — Scripts `00` a `04` (evolución 0FN→BCNF, esquema BCNF, datos semilla de Santa Cruz, 10 consultas + 7 reportes + `EXPLAIN`, seguridad/triggers/procedimientos).
- `src/com/mednur/` — Código fuente Java organizado en `model`, `dao`, `service`, `ui`, `util`.
- `lib/` — `mysql-connector-j-8.4.0.jar` y `jfreechart-1.5.5.jar`.
- `recursos/diagramas/` — `Diagrama_Clases_MEDNUR.pdf` y `Diagrama_Base_Datos_MEDNUR.pdf`.
- `backup/` — Script automatizado `backup_citas_medicas.bat` con `mysqldump`.
- `Informe_Final_Proyecto_TimesNewRoman.docx` — Informe técnico completo en formato APA 7.ª edición.

---

## Requisitos y Ejecución

### 1. Cargar la Base de Datos en MySQL 8.0
Ejecuta los scripts en orden en tu servidor MySQL local (`localhost:3306`):
```sql
SOURCE sql/01_schema_bcnf.sql;
SOURCE sql/02_seed_santacruz.sql;
SOURCE sql/04_seguridad_auditoria_backup.sql;
```

### 2. Compilar y Ejecutar la Aplicación (Windows)
```bat
compile.bat
run.bat
```
*(Opcional)* Prueba rápida de consola sin GUI:
```bat
run.bat --smoke-test
```

---

## Usuarios de Prueba

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `admin` | `Admin123!` | `ADMINISTRADOR` |
| `recepcion1` | `Recep456@` | `RECEPCION` |
| `dr.mendez` | `Medico789#` | `MEDICO` |
| `dra.salvatierra` | `Medico789#` | `MEDICO` |
