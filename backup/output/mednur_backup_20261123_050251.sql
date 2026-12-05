-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: db_mednur_equipetrol
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `db_mednur_equipetrol`
--

/*!40000 DROP DATABASE IF EXISTS `db_mednur_equipetrol`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `db_mednur_equipetrol` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `db_mednur_equipetrol`;

--
-- Table structure for table `catalogo_costo`
--

DROP TABLE IF EXISTS `catalogo_costo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `catalogo_costo` (
  `id_costo` int NOT NULL AUTO_INCREMENT,
  `nombre_concepto` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `monto_base` decimal(10,2) NOT NULL,
  `descripcion` text COLLATE utf8mb4_unicode_ci,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_costo`),
  UNIQUE KEY `uq_cat_concepto` (`nombre_concepto`),
  CONSTRAINT `ck_monto_base` CHECK ((`monto_base` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Catálogo de costos y tarifas de servicios médicos (en Bolivianos)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `catalogo_costo`
--

LOCK TABLES `catalogo_costo` WRITE;
/*!40000 ALTER TABLE `catalogo_costo` DISABLE KEYS */;
INSERT INTO `catalogo_costo` (`id_costo`, `nombre_concepto`, `monto_base`, `descripcion`, `estado`) VALUES (1,'Consulta Cardiológica',350.00,'Consulta con especialista en Cardiología — incluye electrocardiograma básico',1),(2,'Consulta Pediátrica',250.00,'Consulta pediátrica general — incluye valoración completa del desarrollo',1),(3,'Consulta Medicina General',200.00,'Consulta de medicina general y atención primaria',1),(4,'Consulta Traumatológica',300.00,'Consulta de traumatología — incluye evaluación radiológica si requiere',1),(5,'Consulta Ginecológica',280.00,'Consulta ginecológica — incluye Papanicolau o ecografía básica',1),(6,'Consulta Neurológica',380.00,'Consulta neurológica — incluye evaluación cognitiva básica',1),(7,'Control / Seguimiento',150.00,'Control de paciente ya registrado — sin procedimientos adicionales',1),(8,'Ecografía Abdominal',450.00,'Estudio ecográfico abdominal completo',1),(9,'Electrocardiograma',180.00,'ECG de 12 derivaciones con interpretación médica',1),(10,'Radiografía Simple',220.00,'Radiografía digital simple (cualquier región anatómica)',1);
/*!40000 ALTER TABLE `catalogo_costo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cita`
--

DROP TABLE IF EXISTS `cita`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cita` (
  `id_cita` int NOT NULL AUTO_INCREMENT,
  `id_paciente` int NOT NULL COMMENT 'FK → paciente',
  `id_medico` int NOT NULL COMMENT 'FK → medico',
  `id_horario` int DEFAULT NULL COMMENT 'FK → horario_atencion (opcional)',
  `id_estado` int NOT NULL,
  `fecha_cita` date NOT NULL,
  `hora_cita` time NOT NULL,
  `motivo_consulta` text COLLATE utf8mb4_unicode_ci,
  `fecha_registro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `registrado_por` int DEFAULT NULL COMMENT 'FK → usuario (quién agendó)',
  PRIMARY KEY (`id_cita`),
  KEY `fk_cita_hor` (`id_horario`),
  KEY `fk_cita_estado` (`id_estado`),
  KEY `fk_cita_usr` (`registrado_por`),
  KEY `idx_cita_fecha` (`fecha_cita`),
  KEY `idx_cita_pac_est` (`id_paciente`,`id_estado`),
  KEY `idx_cita_med_fecha` (`id_medico`,`fecha_cita`),
  CONSTRAINT `fk_cita_estado` FOREIGN KEY (`id_estado`) REFERENCES `estado_cita` (`id_estado`),
  CONSTRAINT `fk_cita_hor` FOREIGN KEY (`id_horario`) REFERENCES `horario_atencion` (`id_horario`) ON DELETE SET NULL,
  CONSTRAINT `fk_cita_med` FOREIGN KEY (`id_medico`) REFERENCES `medico` (`id_persona`),
  CONSTRAINT `fk_cita_pac` FOREIGN KEY (`id_paciente`) REFERENCES `paciente` (`id_persona`),
  CONSTRAINT `fk_cita_usr` FOREIGN KEY (`registrado_por`) REFERENCES `usuario` (`id_usuario`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Citas médicas — entidad central del sistema MEDNUR';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cita`
--

LOCK TABLES `cita` WRITE;
/*!40000 ALTER TABLE `cita` DISABLE KEYS */;
INSERT INTO `cita` (`id_cita`, `id_paciente`, `id_medico`, `id_horario`, `id_estado`, `fecha_cita`, `hora_cita`, `motivo_consulta`, `fecha_registro`, `registrado_por`) VALUES (1,7,1,1,3,'2026-10-06','08:00:00','Dolor en el pecho y palpitaciones frecuentes','2026-11-23 04:49:28',2),(2,8,2,4,3,'2026-10-07','08:20:00','Control de crecimiento y vacunación','2026-11-23 04:49:28',2),(3,9,3,7,3,'2026-10-07','07:00:00','Fiebre persistente por 3 días y tos seca','2026-11-23 04:49:28',2),(4,10,4,12,3,'2026-10-08','14:00:00','Dolor lumbar crónico post-accidente laboral','2026-11-23 04:49:28',2),(5,11,5,15,3,'2026-10-08','08:00:00','Control prenatal — 2do trimestre','2026-11-23 04:49:28',2),(6,12,6,17,3,'2026-10-09','14:00:00','Cefaleas migrañosas recurrentes','2026-11-23 04:49:28',2),(7,13,1,2,3,'2026-10-15','08:00:00','Hipertensión arterial — control mensual','2026-11-23 04:49:28',2),(8,14,2,5,3,'2026-10-15','09:00:00','Fiebre y vómitos en niña de 8 años','2026-11-23 04:49:28',2),(9,15,3,8,3,'2026-10-20','14:00:00','Dolor de garganta recurrente','2026-11-23 04:49:28',2),(10,16,4,13,3,'2026-10-21','14:00:00','Esguince de tobillo grado II','2026-11-23 04:49:28',2),(11,17,1,3,2,'2026-11-28','14:00:00','Seguimiento post-cateterismo cardíaco','2026-11-23 04:49:28',2),(12,18,2,6,2,'2026-11-29','09:00:00','Control de asma infantil — 6 meses','2026-11-23 04:49:28',2),(13,19,5,16,2,'2026-11-29','08:00:00','Revisión ginecológica anual','2026-11-23 04:49:28',2),(14,20,3,9,1,'2026-12-01','07:20:00','Consulta por diabetes tipo 2 — primera vez','2026-11-23 04:49:28',2),(15,21,6,18,1,'2026-12-05','14:00:00','Dolor de cabeza y problemas de memoria','2026-11-23 04:49:28',2),(16,7,4,14,1,'2026-12-08','08:00:00','Control ortopédico rodilla derecha','2026-11-23 04:49:28',2),(17,9,1,1,1,'2026-12-10','08:30:00','Electrocardiograma de control','2026-11-23 04:49:28',2),(18,10,2,5,4,'2026-10-22','08:40:00','Control pediátrico — cancelado por el paciente','2026-11-23 04:49:28',2),(19,11,3,10,4,'2026-10-23','14:20:00','Consulta gripal — cancelada por mejoría','2026-11-23 04:49:28',2),(20,12,1,2,5,'2026-10-29','08:30:00','Control cardiológico — paciente no se presentó','2026-11-23 04:49:28',2);
/*!40000 ALTER TABLE `cita` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_cita_after_insert` AFTER INSERT ON `cita` FOR EACH ROW BEGIN
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'cita',
        'INSERT',
        NEW.id_cita,
        NULL,
        CONCAT(
            'id_cita=', NEW.id_cita,
            ', id_paciente=', NEW.id_paciente,
            ', id_medico=', NEW.id_medico,
            ', fecha_cita=', NEW.fecha_cita,
            ', hora_cita=', NEW.hora_cita,
            ', id_estado=', NEW.id_estado
        ),
        NOW()
    );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_cita_after_update` AFTER UPDATE ON `cita` FOR EACH ROW BEGIN
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'cita',
        'UPDATE',
        NEW.id_cita,
        CONCAT(
            'id_estado=', OLD.id_estado,
            ', motivo=', IFNULL(OLD.motivo_consulta, 'NULL')
        ),
        CONCAT(
            'id_estado=', NEW.id_estado,
            ', motivo=', IFNULL(NEW.motivo_consulta, 'NULL')
        ),
        NOW()
    );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_cita_after_delete` AFTER DELETE ON `cita` FOR EACH ROW BEGIN
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'cita',
        'DELETE',
        OLD.id_cita,
        CONCAT(
            'id_paciente=', OLD.id_paciente,
            ', id_medico=', OLD.id_medico,
            ', fecha_cita=', OLD.fecha_cita,
            ', id_estado=', OLD.id_estado
        ),
        NULL,
        NOW()
    );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `consulta_medica`
--

DROP TABLE IF EXISTS `consulta_medica`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `consulta_medica` (
  `id_consulta` int NOT NULL AUTO_INCREMENT,
  `id_cita` int NOT NULL,
  `id_historia_clinica` int NOT NULL COMMENT 'FK → historia_clinica',
  `fecha_atencion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `sintomas` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `diagnostico` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `tratamiento_recetado` text COLLATE utf8mb4_unicode_ci,
  `observaciones` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`id_consulta`),
  UNIQUE KEY `uq_consulta_cita` (`id_cita`) COMMENT 'Una cita genera máximo una consulta',
  KEY `fk_cons_historia` (`id_historia_clinica`),
  CONSTRAINT `fk_cons_cita` FOREIGN KEY (`id_cita`) REFERENCES `cita` (`id_cita`),
  CONSTRAINT `fk_cons_historia` FOREIGN KEY (`id_historia_clinica`) REFERENCES `historia_clinica` (`id_historia`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Consulta médica generada al atender una cita';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `consulta_medica`
--

LOCK TABLES `consulta_medica` WRITE;
/*!40000 ALTER TABLE `consulta_medica` DISABLE KEYS */;
INSERT INTO `consulta_medica` (`id_consulta`, `id_cita`, `id_historia_clinica`, `fecha_atencion`, `sintomas`, `diagnostico`, `tratamiento_recetado`, `observaciones`) VALUES (1,1,1,'2026-11-23 04:49:28','Palpitaciones, dolor precordial irradiado al brazo izquierdo, sudoración','Angina estable. HTA controlada.','Atenolol 50mg/día, Aspirina 100mg/día, dieta hiposódica, control en 30 días','ECG: ritmo sinusal, sin cambios ST. Derivar a hemodinamia si persiste dolor.'),(2,2,2,'2026-11-23 04:49:28','Retraso en talla para la edad. Falta de apetito ocasional.','Talla baja constitucional. Desarrollo psicomotor normal.','Suplemento vitamínico pediátrico, dieta enriquecida en proteínas','Prox. control en 2 meses. Vacuna neumocócica aplicada.'),(3,3,3,'2026-11-23 04:49:28','Fiebre 38.5°C, tos productiva, odinofagia, malestar general','Faringoamigdalitis bacteriana aguda.','Amoxicilina 500mg c/8h por 7 días, Paracetamol 500mg c/6h, reposo relativo','Cultivo faríngeo enviado. Control si no mejora en 72h.'),(4,4,4,'2026-11-23 04:49:28','Dolor lumbar irradiado a pierna derecha (EVA 7/10), parestesias','Hernia discal L4-L5 con radiculopatía derecha.','Ibuprofeno 600mg c/8h, Tramadol 50mg SOS, fisioterapia 3x semana por 4 semanas','Solicita RMN columna lumbar. Evitar cargar peso mayor a 5kg.'),(5,5,5,'2026-11-23 04:49:28','Sin molestias. Movimientos fetales presentes. PA 110/70.','Embarazo de 20 semanas. Feto en posición cefálica. Desarrollo normal.','Hierro 60mg/día, Ácido fólico 1mg/día, Calcio 1000mg/día','Ecosonograma de 2do trimestre: feto normal, sin malformaciones. Prox. control 24 sem.'),(6,6,6,'2026-11-23 04:49:28','Cefalea pulsátil hemicraneal derecha (EVA 8/10), fotofobia, náuseas','Migraña sin aura. Episodio agudo.','Sumatriptán 50mg VO dosis única, Metoclopramida 10mg, reposo en oscuridad','Propranolol 40mg/día como profilaxis. Llevar diario de cefaleas.'),(7,7,7,'2026-11-23 04:49:28','PA 155/95 mmHg, cefalea occipital leve','HTA primaria descompensada. Hiperglucemia leve (glucosa 142 mg/dL).','Enalapril 10mg/día, Metformina 500mg c/12h, control de glucosa en ayunas','Derivar a nutricionista. Prox. HbA1c. Control en 15 días.'),(8,8,8,'2026-11-23 04:49:28','Fiebre 39°C, vómitos 3 veces, diarrea acuosa, decaimiento general','Gastroenteritis aguda. Deshidratación leve.','Suero de rehidratación oral, Ondansetrón 4mg c/8h, dieta blanda progresiva','Se orienta a la madre sobre signos de alarma de deshidratación grave.'),(9,9,9,'2026-11-23 04:49:28','Dolor de garganta, odinofagia intensa, fiebre 38°C, ganglios cervicales palpables','Amigdalitis crónica reagudizada. Cuarto episodio en el año.','Penicilina V 500mg c/6h por 10 días, Ibuprofeno 400mg c/8h, gárgaras con agua tibia','Se confirma indicación de amigdalectomía. Derivar a ORL.'),(10,10,10,'2026-11-23 04:49:28','Dolor, edema e inestabilidad en tobillo derecho. No puede apoyar','Esguince de tobillo grado II (ligamento peroneo-astragalino anterior).','Vendaje funcional, Ibuprofeno 600mg c/8h, Crioterapia 15min c/4h, elevación','Reposo relativo 2 semanas. Radiografía descarta fractura. Fisioterapia tras 72h.');
/*!40000 ALTER TABLE `consulta_medica` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cuenta_por_cobrar`
--

DROP TABLE IF EXISTS `cuenta_por_cobrar`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cuenta_por_cobrar` (
  `id_cuenta` int NOT NULL AUTO_INCREMENT,
  `id_cita` int NOT NULL,
  `id_costo` int NOT NULL COMMENT 'FK → catalogo_costo (define tarifa)',
  `id_paciente` int NOT NULL COMMENT 'FK → paciente (asume deuda)',
  `monto_total` decimal(10,2) NOT NULL,
  `saldo_pendiente` decimal(10,2) NOT NULL,
  `id_estado_pago` int NOT NULL,
  `fecha_emision` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_cuenta`),
  UNIQUE KEY `uq_cxc_cita` (`id_cita`),
  KEY `fk_cxc_costo` (`id_costo`),
  KEY `fk_cxc_paciente` (`id_paciente`),
  KEY `fk_cxc_estado` (`id_estado_pago`),
  KEY `idx_cxc_saldo` (`saldo_pendiente`,`id_estado_pago`),
  CONSTRAINT `fk_cxc_cita` FOREIGN KEY (`id_cita`) REFERENCES `cita` (`id_cita`),
  CONSTRAINT `fk_cxc_costo` FOREIGN KEY (`id_costo`) REFERENCES `catalogo_costo` (`id_costo`),
  CONSTRAINT `fk_cxc_estado` FOREIGN KEY (`id_estado_pago`) REFERENCES `estado_cuenta` (`id_estado`),
  CONSTRAINT `fk_cxc_paciente` FOREIGN KEY (`id_paciente`) REFERENCES `paciente` (`id_persona`),
  CONSTRAINT `ck_monto_total` CHECK ((`monto_total` >= 0)),
  CONSTRAINT `ck_saldo_pend` CHECK ((`saldo_pendiente` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Cuenta por cobrar generada por cada cita médica';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cuenta_por_cobrar`
--

LOCK TABLES `cuenta_por_cobrar` WRITE;
/*!40000 ALTER TABLE `cuenta_por_cobrar` DISABLE KEYS */;
INSERT INTO `cuenta_por_cobrar` (`id_cuenta`, `id_cita`, `id_costo`, `id_paciente`, `monto_total`, `saldo_pendiente`, `id_estado_pago`, `fecha_emision`) VALUES (1,1,1,7,350.00,0.00,3,'2026-11-23 04:49:28'),(2,2,2,8,250.00,0.00,3,'2026-11-23 04:49:28'),(3,3,3,9,200.00,0.00,3,'2026-11-23 04:49:28'),(4,4,4,10,300.00,100.00,2,'2026-11-23 04:49:28'),(5,5,5,11,280.00,0.00,3,'2026-11-23 04:49:28'),(6,6,6,12,380.00,380.00,1,'2026-11-23 04:49:28'),(7,7,1,13,350.00,0.00,3,'2026-11-23 04:49:28'),(8,8,2,14,250.00,125.00,2,'2026-11-23 04:49:28'),(9,9,7,15,150.00,0.00,3,'2026-11-23 04:49:28'),(10,10,4,16,300.00,0.00,3,'2026-11-23 04:49:28'),(11,11,7,17,350.00,350.00,1,'2026-11-23 04:49:28'),(12,12,2,18,250.00,250.00,1,'2026-11-23 04:49:28'),(13,13,5,19,280.00,280.00,1,'2026-11-23 04:49:28'),(14,14,3,20,200.00,200.00,1,'2026-11-23 04:49:28'),(15,15,6,21,380.00,380.00,1,'2026-11-23 04:49:28'),(16,16,4,7,300.00,300.00,1,'2026-11-23 04:49:28'),(17,17,9,9,180.00,180.00,1,'2026-11-23 04:49:28'),(18,18,2,10,250.00,0.00,4,'2026-11-23 04:49:28'),(19,19,3,11,200.00,0.00,4,'2026-11-23 04:49:28'),(20,20,1,12,350.00,0.00,4,'2026-11-23 04:49:28');
/*!40000 ALTER TABLE `cuenta_por_cobrar` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `especialidad`
--

DROP TABLE IF EXISTS `especialidad`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `especialidad` (
  `id_especialidad` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` text COLLATE utf8mb4_unicode_ci,
  `estado` tinyint(1) NOT NULL DEFAULT '1' COMMENT '1=activo, 0=inactivo',
  PRIMARY KEY (`id_especialidad`),
  UNIQUE KEY `uq_espec_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Especialidades médicas (Cardiología, Pediatría, etc.)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `especialidad`
--

LOCK TABLES `especialidad` WRITE;
/*!40000 ALTER TABLE `especialidad` DISABLE KEYS */;
INSERT INTO `especialidad` (`id_especialidad`, `nombre`, `descripcion`, `estado`) VALUES (1,'Cardiología','Diagnóstico y tratamiento de enfermedades del corazón y sistema circulatorio',1),(2,'Pediatría','Atención médica integral de infantes, niños y adolescentes hasta los 18 años',1),(3,'Medicina General','Consulta primaria, prevención y diagnóstico inicial de enfermedades comunes',1),(4,'Traumatología','Enfermedades y lesiones del sistema músculo-esquelético',1),(5,'Ginecología','Salud reproductiva y aparato genital femenino',1),(6,'Neurología','Enfermedades del sistema nervioso central y periférico',1);
/*!40000 ALTER TABLE `especialidad` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `estado_cita`
--

DROP TABLE IF EXISTS `estado_cita`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `estado_cita` (
  `id_estado` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_estado`),
  UNIQUE KEY `uq_est_cita` (`nombre`),
  CONSTRAINT `ck_est_cita` CHECK ((`nombre` in (_utf8mb4'PROGRAMADA',_utf8mb4'CONFIRMADA',_utf8mb4'ATENDIDA',_utf8mb4'CANCELADA',_utf8mb4'NO_ASISTIO')))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Catálogo enum EstadoCita del diagrama UML';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `estado_cita`
--

LOCK TABLES `estado_cita` WRITE;
/*!40000 ALTER TABLE `estado_cita` DISABLE KEYS */;
INSERT INTO `estado_cita` (`id_estado`, `nombre`) VALUES (3,'ATENDIDA'),(4,'CANCELADA'),(2,'CONFIRMADA'),(5,'NO_ASISTIO'),(1,'PROGRAMADA');
/*!40000 ALTER TABLE `estado_cita` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `estado_cuenta`
--

DROP TABLE IF EXISTS `estado_cuenta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `estado_cuenta` (
  `id_estado` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_estado`),
  UNIQUE KEY `uq_est_cuenta` (`nombre`),
  CONSTRAINT `ck_est_cuenta` CHECK ((`nombre` in (_utf8mb4'PENDIENTE',_utf8mb4'PAGADO_PARCIAL',_utf8mb4'PAGADO',_utf8mb4'ANULADO')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Catálogo enum EstadoCuenta del diagrama UML';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `estado_cuenta`
--

LOCK TABLES `estado_cuenta` WRITE;
/*!40000 ALTER TABLE `estado_cuenta` DISABLE KEYS */;
INSERT INTO `estado_cuenta` (`id_estado`, `nombre`) VALUES (4,'ANULADO'),(3,'PAGADO'),(2,'PAGADO_PARCIAL'),(1,'PENDIENTE');
/*!40000 ALTER TABLE `estado_cuenta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historia_clinica`
--

DROP TABLE IF EXISTS `historia_clinica`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historia_clinica` (
  `id_historia` int NOT NULL AUTO_INCREMENT,
  `id_paciente` int NOT NULL,
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `antecedentes_personales` text COLLATE utf8mb4_unicode_ci,
  `antecedentes_familiares` text COLLATE utf8mb4_unicode_ci,
  `alergias` text COLLATE utf8mb4_unicode_ci,
  `observaciones_generales` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`id_historia`),
  UNIQUE KEY `uq_hist_paciente` (`id_paciente`) COMMENT 'Un paciente → una historia clínica',
  CONSTRAINT `fk_hist_paciente` FOREIGN KEY (`id_paciente`) REFERENCES `paciente` (`id_persona`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Historia clínica (BCNF: separada de ConsultaMedica para evitar transitivas)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historia_clinica`
--

LOCK TABLES `historia_clinica` WRITE;
/*!40000 ALTER TABLE `historia_clinica` DISABLE KEYS */;
INSERT INTO `historia_clinica` (`id_historia`, `id_paciente`, `fecha_creacion`, `antecedentes_personales`, `antecedentes_familiares`, `alergias`, `observaciones_generales`) VALUES (1,7,'2026-11-23 04:49:28','HTA diagnosticada 2020. Dislipidemia. Tabaquismo ex-fumador.','Padre falleció IAM. Madre con HTA.','Ninguna conocida','Paciente con buen apego al tratamiento antihipertensivo.'),(2,8,'2026-11-23 04:49:28','Sin antecedentes patológicos relevantes.','Abuela materna con diabetes tipo 2.','Penicilina (rash cutáneo)','Desarrollo psicomotor normal para la edad.'),(3,9,'2026-11-23 04:49:28','Infecciones respiratorias recurrentes en infancia.','Sin antecedentes familiares relevantes.','Ibuprofeno (crisis asmática)','Paciente con trabajo en área de polvo.'),(4,10,'2026-11-23 04:49:28','Lumbalgia crónica post-accidente laboral 2022. Sobrepeso (IMC 28.5).','Sin antecedentes relevantes.','Ninguna conocida','Fisioterapia en curso.'),(5,11,'2026-11-23 04:49:28','Embarazo de 20 semanas. G2P1A0.','Madre con pre-eclampsia.','Ninguna conocida','Control prenatal en curso — riesgo obstétrico bajo.'),(6,12,'2026-11-23 04:49:28','Migraña crónica diagnosticada 2019. Ansiedad leve.','Madre con migraña.','Aspirina (gastritis)','Responde bien a sumatriptán.'),(7,13,'2026-11-23 04:49:28','HTA diagnosticada 2015. Hipotiroidismo. DM tipo 2.','Dos hermanos con DM tipo 2.','Sulfas','Paciente mayor adulto con múltiples comorbilidades.'),(8,14,'2026-11-23 04:49:28','Sin antecedentes patológicos relevantes.','Sin antecedentes familiares relevantes.','Ninguna conocida','Niña con desarrollo normal.'),(9,15,'2026-11-23 04:49:28','Amigdalitis de repetición (4 episodios/año).','Sin antecedentes relevantes.','Ninguna conocida','Candidata a amigdalectomía.'),(10,16,'2026-11-23 04:49:28','Deportista amateur. Sin enfermedades crónicas.','Sin antecedentes relevantes.','Ninguna conocida','Esguince recurrente del tobillo derecho.');
/*!40000 ALTER TABLE `historia_clinica` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `horario_atencion`
--

DROP TABLE IF EXISTS `horario_atencion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `horario_atencion` (
  `id_horario` int NOT NULL AUTO_INCREMENT,
  `id_medico` int NOT NULL,
  `dia_semana` varchar(12) COLLATE utf8mb4_unicode_ci NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `duracion_cita_min` int NOT NULL DEFAULT '30' COMMENT 'Duración de cada cita en minutos',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_horario`),
  KEY `idx_horario_medico` (`id_medico`,`dia_semana`),
  CONSTRAINT `fk_hor_medico` FOREIGN KEY (`id_medico`) REFERENCES `medico` (`id_persona`),
  CONSTRAINT `ck_dia_semana` CHECK ((`dia_semana` in (_utf8mb4'LUNES',_utf8mb4'MARTES',_utf8mb4'MIERCOLES',_utf8mb4'JUEVES',_utf8mb4'VIERNES',_utf8mb4'SABADO'))),
  CONSTRAINT `ck_duracion_min` CHECK (((`duracion_cita_min` > 0) and (`duracion_cita_min` <= 120))),
  CONSTRAINT `ck_hora_valida` CHECK ((`hora_fin` > `hora_inicio`))
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Horarios de atención de médicos (cardinalidad 1 médico → 1..* horarios)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `horario_atencion`
--

LOCK TABLES `horario_atencion` WRITE;
/*!40000 ALTER TABLE `horario_atencion` DISABLE KEYS */;
INSERT INTO `horario_atencion` (`id_horario`, `id_medico`, `dia_semana`, `hora_inicio`, `hora_fin`, `duracion_cita_min`, `activo`) VALUES (1,1,'LUNES','08:00:00','12:00:00',30,1),(2,1,'MIERCOLES','08:00:00','12:00:00',30,1),(3,1,'VIERNES','14:00:00','18:00:00',30,1),(4,2,'MARTES','08:00:00','13:00:00',20,1),(5,2,'JUEVES','08:00:00','13:00:00',20,1),(6,2,'SABADO','09:00:00','12:00:00',20,1),(7,3,'LUNES','07:00:00','12:00:00',20,1),(8,3,'MARTES','14:00:00','18:00:00',20,1),(9,3,'MIERCOLES','07:00:00','12:00:00',20,1),(10,3,'JUEVES','14:00:00','18:00:00',20,1),(11,3,'VIERNES','07:00:00','12:00:00',20,1),(12,4,'LUNES','14:00:00','18:00:00',30,1),(13,4,'MIERCOLES','14:00:00','18:00:00',30,1),(14,4,'VIERNES','08:00:00','12:00:00',30,1),(15,5,'MARTES','08:00:00','12:00:00',30,1),(16,5,'JUEVES','14:00:00','18:00:00',30,1),(17,6,'MIERCOLES','14:00:00','18:00:00',45,1),(18,6,'VIERNES','14:00:00','18:00:00',45,1);
/*!40000 ALTER TABLE `horario_atencion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `log_auditoria`
--

DROP TABLE IF EXISTS `log_auditoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `log_auditoria` (
  `id_log` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int DEFAULT NULL COMMENT 'Usuario que realizó la operación',
  `usuario_responsable` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'username en el momento del log',
  `tabla_afectada` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `operacion` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'INSERT, UPDATE, DELETE, LOGIN',
  `registro_id` int DEFAULT NULL COMMENT 'PK del registro afectado',
  `datos_anteriores` text COLLATE utf8mb4_unicode_ci COMMENT 'Estado antes de la operación',
  `datos_nuevos` text COLLATE utf8mb4_unicode_ci COMMENT 'Estado después de la operación',
  `ip_cliente` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha_hora` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_log`),
  KEY `fk_log_usuario` (`id_usuario`),
  KEY `idx_log_tabla_fecha` (`tabla_afectada`,`fecha_hora`),
  CONSTRAINT `fk_log_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE SET NULL,
  CONSTRAINT `ck_log_operacion` CHECK ((`operacion` in (_utf8mb4'INSERT',_utf8mb4'UPDATE',_utf8mb4'DELETE',_utf8mb4'LOGIN',_utf8mb4'LOGOUT')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Log de auditoría completo según diagrama UML MEDNUR';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `log_auditoria`
--

LOCK TABLES `log_auditoria` WRITE;
/*!40000 ALTER TABLE `log_auditoria` DISABLE KEYS */;
INSERT INTO `log_auditoria` (`id_log`, `id_usuario`, `usuario_responsable`, `tabla_afectada`, `operacion`, `registro_id`, `datos_anteriores`, `datos_nuevos`, `ip_cliente`, `fecha_hora`) VALUES (1,NULL,'admin','usuario','LOGIN',NULL,NULL,'Inicio de sesión exitoso','127.0.0.1','2026-11-23 05:01:11'),(2,NULL,'recepcion1','usuario','LOGIN',NULL,NULL,'Inicio de sesión exitoso','127.0.0.1','2026-11-23 05:01:11'),(3,NULL,'dr.mendez','usuario','LOGIN',NULL,NULL,'Inicio de sesión exitoso','127.0.0.1','2026-11-23 05:01:11'),(4,3,'dr.mendez','usuario','LOGOUT',3,NULL,'Cierre de sesión','127.0.0.1','2026-11-23 05:01:12');
/*!40000 ALTER TABLE `log_auditoria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medico`
--

DROP TABLE IF EXISTS `medico`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medico` (
  `id_persona` int NOT NULL,
  `matricula_profesional` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `consultorio` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_especialidad` int NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_persona`),
  UNIQUE KEY `uq_matricula` (`matricula_profesional`),
  KEY `fk_med_espec` (`id_especialidad`),
  CONSTRAINT `fk_med_espec` FOREIGN KEY (`id_especialidad`) REFERENCES `especialidad` (`id_especialidad`),
  CONSTRAINT `fk_med_persona` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Médicos de la clínica MEDNUR Equipetrol';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medico`
--

LOCK TABLES `medico` WRITE;
/*!40000 ALTER TABLE `medico` DISABLE KEYS */;
INSERT INTO `medico` (`id_persona`, `matricula_profesional`, `consultorio`, `id_especialidad`, `activo`) VALUES (1,'REG-SCZ-MED-1001','Consultorio 101',1,1),(2,'REG-SCZ-MED-1002','Consultorio 102',2,1),(3,'REG-SCZ-MED-1003','Consultorio 201',3,1),(4,'REG-SCZ-MED-1004','Consultorio 202',4,1),(5,'REG-SCZ-MED-1005','Consultorio 203',5,1),(6,'REG-SCZ-MED-1006','Consultorio 301',6,1);
/*!40000 ALTER TABLE `medico` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `metodo_pago`
--

DROP TABLE IF EXISTS `metodo_pago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `metodo_pago` (
  `id_metodo` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_metodo`),
  UNIQUE KEY `uq_met_nombre` (`nombre`),
  CONSTRAINT `ck_met_nombre` CHECK ((`nombre` in (_utf8mb4'EFECTIVO',_utf8mb4'TARJETA_DEBITO',_utf8mb4'TARJETA_CREDITO',_utf8mb4'TRANSFERENCIA',_utf8mb4'SEGURO_MEDICO')))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Catálogo enum MetodoPago del diagrama UML';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `metodo_pago`
--

LOCK TABLES `metodo_pago` WRITE;
/*!40000 ALTER TABLE `metodo_pago` DISABLE KEYS */;
INSERT INTO `metodo_pago` (`id_metodo`, `nombre`) VALUES (1,'EFECTIVO'),(5,'SEGURO_MEDICO'),(3,'TARJETA_CREDITO'),(2,'TARJETA_DEBITO'),(4,'TRANSFERENCIA');
/*!40000 ALTER TABLE `metodo_pago` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `paciente`
--

DROP TABLE IF EXISTS `paciente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `paciente` (
  `id_persona` int NOT NULL,
  `numero_historia_clinica` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `direccion` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contacto_emergencia` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `seguro_medico` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_persona`),
  UNIQUE KEY `uq_nro_historia` (`numero_historia_clinica`),
  CONSTRAINT `fk_pac_persona` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Pacientes de la clínica MEDNUR Equipetrol';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `paciente`
--

LOCK TABLES `paciente` WRITE;
/*!40000 ALTER TABLE `paciente` DISABLE KEYS */;
INSERT INTO `paciente` (`id_persona`, `numero_historia_clinica`, `direccion`, `contacto_emergencia`, `seguro_medico`, `activo`) VALUES (7,'HC-2024-001','Barrio Equipetrol Norte C/9 #145','Rosa Gutierrez - 79812346','Bisa Seguros',1),(8,'HC-2024-002','Av. San Blás #450, Barrio El Cristo','Jorge Suárez - 76098766','Alianza Seguros',1),(9,'HC-2024-003','Condominio Las Palmas Torre B Dpto 503','Carmen Ribera - 75315985','Nacional Seguros',1),(10,'HC-2024-004','Calle Sirari #80, Equipetrol Norte','Luis Aguilar - 71234568',NULL,1),(11,'HC-2024-005','Av. Roca y Coronado #230, Zona Norte','Elena Paniagua - 76543211','Bisa Seguros',1),(12,'HC-2024-006','Urb. Los Jardines Mz. 15 Lote 3','Pedro Medina - 79012346',NULL,1),(13,'HC-2024-007','Av. Piraí #670, Plan Tres Mil','Lucia Ortiz - 71098766','Seguros Illimani',1),(14,'HC-2024-008','Calle Cochabamba #190, Casco Viejo','Mario Castro - 76789013','Alianza Seguros',1),(15,'HC-2024-009','Barrio Hamacas Lote 25','Sandra Villanueva - 79876544',NULL,1),(16,'HC-2024-010','Av. Monseñor Rivero #340','Carlos Cruz - 75432110','Bisa Seguros',1),(17,'HC-2024-011','Urb. Las Américas Casa 118','Rosa Zambrana - 71543211','Nacional Seguros',1),(18,'HC-2024-012','Barrio Villa Olímpica C/3 #22','Juan Aguirre - 70654322',NULL,1),(19,'HC-2024-013','Av. Alemana #1200, Equipetrol Sur','María Calvimontes - 79765433','Bisa Seguros',1),(20,'HC-2024-014','Calle España #55, Centro','Daniel Bracamonte - 76876544','Seguros Illimani',1),(21,'HC-2024-015','Urb. Equipetrol Norte C/15 #890','Gloria Navia - 71987655','Alianza Seguros',1);
/*!40000 ALTER TABLE `paciente` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_paciente_after_insert` AFTER INSERT ON `paciente` FOR EACH ROW BEGIN
    
    INSERT INTO historia_clinica (id_paciente, fecha_creacion)
    VALUES (NEW.id_persona, NOW())
    ON DUPLICATE KEY UPDATE id_paciente = NEW.id_persona;

    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'paciente',
        'INSERT',
        NEW.id_persona,
        NULL,
        CONCAT('nro_historia=', NEW.numero_historia_clinica, ', seguro=', IFNULL(NEW.seguro_medico, 'NULL')),
        NOW()
    );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `pago`
--

DROP TABLE IF EXISTS `pago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pago` (
  `id_pago` int NOT NULL AUTO_INCREMENT,
  `id_cuenta` int NOT NULL COMMENT 'FK → cuenta_por_cobrar',
  `monto_pagado` decimal(10,2) NOT NULL,
  `id_metodo_pago` int NOT NULL,
  `fecha_pago` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `numero_comprobante` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `registrado_por` int DEFAULT NULL COMMENT 'FK → usuario',
  PRIMARY KEY (`id_pago`),
  UNIQUE KEY `uq_comprobante` (`numero_comprobante`),
  KEY `fk_pago_cuenta` (`id_cuenta`),
  KEY `fk_pago_metodo` (`id_metodo_pago`),
  KEY `fk_pago_usr` (`registrado_por`),
  CONSTRAINT `fk_pago_cuenta` FOREIGN KEY (`id_cuenta`) REFERENCES `cuenta_por_cobrar` (`id_cuenta`),
  CONSTRAINT `fk_pago_metodo` FOREIGN KEY (`id_metodo_pago`) REFERENCES `metodo_pago` (`id_metodo`),
  CONSTRAINT `fk_pago_usr` FOREIGN KEY (`registrado_por`) REFERENCES `usuario` (`id_usuario`) ON DELETE SET NULL,
  CONSTRAINT `ck_monto_pagado` CHECK ((`monto_pagado` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Pagos realizados sobre cuentas por cobrar';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pago`
--

LOCK TABLES `pago` WRITE;
/*!40000 ALTER TABLE `pago` DISABLE KEYS */;
INSERT INTO `pago` (`id_pago`, `id_cuenta`, `monto_pagado`, `id_metodo_pago`, `fecha_pago`, `numero_comprobante`, `registrado_por`) VALUES (1,1,350.00,2,'2026-10-06 09:30:00','COMP-TD-001001',2),(2,2,250.00,1,'2026-10-07 09:00:00','COMP-EF-001002',2),(3,3,200.00,1,'2026-10-07 08:00:00','COMP-EF-001003',2),(4,4,200.00,3,'2026-10-08 15:00:00','COMP-TC-001004',2),(5,5,280.00,5,'2026-10-08 09:00:00','COMP-SM-001005',2),(6,7,350.00,4,'2026-10-15 09:30:00','COMP-TR-001006',2),(7,8,125.00,1,'2026-10-15 10:00:00','COMP-EF-001007',2),(8,9,150.00,1,'2026-10-20 15:00:00','COMP-EF-001008',2),(9,10,300.00,2,'2026-10-21 15:30:00','COMP-TD-001009',2);
/*!40000 ALTER TABLE `pago` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_pago_after_insert` AFTER INSERT ON `pago` FOR EACH ROW BEGIN
    
    UPDATE cuenta_por_cobrar
    SET saldo_pendiente = saldo_pendiente - NEW.monto_pagado
    WHERE id_cuenta = NEW.id_cuenta;

    
    UPDATE cuenta_por_cobrar
    SET id_estado_pago = CASE
        WHEN saldo_pendiente <= 0 THEN (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PAGADO')
        WHEN saldo_pendiente < monto_total THEN (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PAGADO_PARCIAL')
        ELSE (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PENDIENTE')
    END
    WHERE id_cuenta = NEW.id_cuenta;

    
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'pago',
        'INSERT',
        NEW.id_pago,
        NULL,
        CONCAT(
            'id_cuenta=', NEW.id_cuenta,
            ', monto=', NEW.monto_pagado,
            ', metodo=', NEW.id_metodo_pago,
            ', comprobante=', IFNULL(NEW.numero_comprobante, 'NULL')
        ),
        NOW()
    );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `persona`
--

DROP TABLE IF EXISTS `persona`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `persona` (
  `id_persona` int NOT NULL AUTO_INCREMENT,
  `documento_identidad` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'CI boliviano (ej: 4512789SC)',
  `nombres` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `apellidos` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_nacimiento` date DEFAULT NULL,
  `genero` char(1) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'M=Masculino, F=Femenino, O=Otro',
  `telefono` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo_persona` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'PACIENTE o MEDICO',
  PRIMARY KEY (`id_persona`),
  UNIQUE KEY `uq_documento_id` (`documento_identidad`),
  KEY `idx_persona_doc` (`documento_identidad`),
  CONSTRAINT `ck_genero` CHECK (((`genero` in (_utf8mb4'M',_utf8mb4'F',_utf8mb4'O')) or (`genero` is null))),
  CONSTRAINT `ck_tipo_persona` CHECK ((`tipo_persona` in (_utf8mb4'PACIENTE',_utf8mb4'MEDICO')))
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Superclase abstracta Persona del diagrama UML MEDNUR';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `persona`
--

LOCK TABLES `persona` WRITE;
/*!40000 ALTER TABLE `persona` DISABLE KEYS */;
INSERT INTO `persona` (`id_persona`, `documento_identidad`, `nombres`, `apellidos`, `fecha_nacimiento`, `genero`, `telefono`, `email`, `tipo_persona`) VALUES (1,'4512789SC','Roberto Carlos','Méndez Vaca','1978-03-15','M','71034567','rmendez@mednur.bo','MEDICO'),(2,'6234981SC','Carla Alejandra','Salvatierra Peña','1985-07-22','F','70891234','csalvatierra@mednur.bo','MEDICO'),(3,'7891234SC','Miguel Ángel','Torrico Suárez','1972-11-08','M','76123456','mtorrico@mednur.bo','MEDICO'),(4,'3456789SC','Alejandra María','Roca Gutiérrez','1990-05-30','F','79345678','aroca@mednur.bo','MEDICO'),(5,'9123456SC','Fernando José','Vargas Ibáñez','1980-09-14','M','71567890','fvargas@mednur.bo','MEDICO'),(6,'5678901SC','Patricia Elena','Flores Montaño','1983-02-28','F','70789012','pflores@mednur.bo','MEDICO'),(7,'3918273SC','Alejandro','Roca Gutierrez','1990-04-12','M','79812345','aroca.pac@gmail.com','PACIENTE'),(8,'5192837SC','Maria Fernanda','Suárez Vaca','1995-08-25','F','76098765','mfsuarez@hotmail.com','PACIENTE'),(9,'7281920SC','Carlos Alberto','Durán Ribera','1978-12-03','M','75315984','cduran@yahoo.com','PACIENTE'),(10,'4938271SC','Luciana','Montero Aguilar','2001-02-18','F','71234567','lmontero@gmail.com','PACIENTE'),(11,'6172839SC','Diego Ernesto','Vázquez Paniagua','1985-06-30','M','76543210','dvazquez@gmail.com','PACIENTE'),(12,'8291047SC','Valentina','Chávez Medina','2003-11-07','F','79012345','vchavez@outlook.com','PACIENTE'),(13,'1029384SC','Hugo Ramiro','Flores Ortiz','1965-03-22','M','71098765','hflores.pac@gmail.com','PACIENTE'),(14,'3847291SC','Sofía Beatriz','Morales Castro','1998-09-14','F','76789012','smorales@gmail.com','PACIENTE'),(15,'7362819SC','Rodrigo','Peña Villanueva','2010-01-05','M','79876543','rpenafam@gmail.com','PACIENTE'),(16,'2938471SC','Ana Gabriela','Sandoval Cruz','1972-07-19','F','75432109','asandoval@hotmail.com','PACIENTE'),(17,'5847362SC','Martín Fabio','Quiroga Zambrana','1988-05-28','M','71543210','mquiroga@gmail.com','PACIENTE'),(18,'8473920SC','Camila','Torres Aguirre','2005-10-15','F','70654321','ctorres.pac@gmail.com','PACIENTE'),(19,'1839274SC','José Luis','Herbas Calvimontes','1955-08-02','M','79765432','jherbas@gmail.com','PACIENTE'),(20,'4729381SC','Daniela','Ríos Bracamonte','1993-04-09','F','76876543','drios@outlook.com','PACIENTE'),(21,'6384729SC','Pablo César','Cabrera Navia','1982-12-20','M','71987654','pcabrera@gmail.com','PACIENTE');
/*!40000 ALTER TABLE `persona` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol_usuario`
--

DROP TABLE IF EXISTS `rol_usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol_usuario` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `uq_rol_nombre` (`nombre`),
  CONSTRAINT `ck_rol_nombre` CHECK ((`nombre` in (_utf8mb4'ADMINISTRADOR',_utf8mb4'RECEPCION',_utf8mb4'MEDICO')))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Catálogo de roles del sistema (BCNF: cada rol es único determinante)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol_usuario`
--

LOCK TABLES `rol_usuario` WRITE;
/*!40000 ALTER TABLE `rol_usuario` DISABLE KEYS */;
INSERT INTO `rol_usuario` (`id_rol`, `nombre`) VALUES (1,'ADMINISTRADOR'),(3,'MEDICO'),(2,'RECEPCION');
/*!40000 ALTER TABLE `rol_usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'SHA-256 con salt hexadecimal',
  `salt` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Salt aleatorio para hash',
  `id_rol` int NOT NULL,
  `id_persona` int DEFAULT NULL COMMENT 'Vínculo opcional a Persona real',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `ultimo_acceso` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `uq_username` (`username`),
  KEY `fk_usr_rol` (`id_rol`),
  KEY `fk_usr_persona` (`id_persona`),
  CONSTRAINT `fk_usr_persona` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`) ON DELETE SET NULL,
  CONSTRAINT `fk_usr_rol` FOREIGN KEY (`id_rol`) REFERENCES `rol_usuario` (`id_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Usuarios del sistema con autenticación segura (SHA-256+salt)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` (`id_usuario`, `username`, `password_hash`, `salt`, `id_rol`, `id_persona`, `activo`, `ultimo_acceso`, `created_at`) VALUES (1,'admin','f48b6b8733b1bb654203033ef8cf8597a6a4f8e5b98c6a5badbdfd1f706cecd2','mednur_salt_admin_2024',1,NULL,1,'2026-11-23 05:01:11','2026-11-23 04:49:28'),(2,'recepcion1','acda9784973a37fe622cf8bbe44e78687bb5f439efc2f41a1dd72a86d4f1a71e','mednur_salt_recep_2024',2,NULL,1,'2026-11-23 05:01:11','2026-11-23 04:49:28'),(3,'dr.mendez','5ffedd10ac5edd93e7e379f01bead2ad1077ca77221d99fe70a473c46c232851','mednur_salt_med1_2024',3,1,1,'2026-11-23 05:01:11','2026-11-23 04:49:28'),(4,'dra.salvatierra','b2dfbef1b1d318989bbd406828989ca57307a48dc29e6f296767f19885c9a95a','mednur_salt_med2_2024',3,2,1,NULL,'2026-11-23 04:49:28');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `v_citas_completas`
--

DROP TABLE IF EXISTS `v_citas_completas`;
/*!50001 DROP VIEW IF EXISTS `v_citas_completas`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_citas_completas` AS SELECT 
 1 AS `id_cita`,
 1 AS `fecha_cita`,
 1 AS `hora_cita`,
 1 AS `estado_cita`,
 1 AS `paciente_nombre`,
 1 AS `paciente_ci`,
 1 AS `medico_nombre`,
 1 AS `especialidad`,
 1 AS `consultorio`,
 1 AS `motivo_consulta`,
 1 AS `fecha_registro`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_cuentas_resumen`
--

DROP TABLE IF EXISTS `v_cuentas_resumen`;
/*!50001 DROP VIEW IF EXISTS `v_cuentas_resumen`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_cuentas_resumen` AS SELECT 
 1 AS `id_cuenta`,
 1 AS `paciente`,
 1 AS `ci_paciente`,
 1 AS `servicio`,
 1 AS `monto_total`,
 1 AS `saldo_pendiente`,
 1 AS `estado_pago`,
 1 AS `fecha_emision`,
 1 AS `fecha_cita`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_dashboard_citas_mes`
--

DROP TABLE IF EXISTS `v_dashboard_citas_mes`;
/*!50001 DROP VIEW IF EXISTS `v_dashboard_citas_mes`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_dashboard_citas_mes` AS SELECT 
 1 AS `anio`,
 1 AS `mes`,
 1 AS `nombre_mes`,
 1 AS `total_citas`,
 1 AS `atendidas`,
 1 AS `canceladas`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_medicos_completos`
--

DROP TABLE IF EXISTS `v_medicos_completos`;
/*!50001 DROP VIEW IF EXISTS `v_medicos_completos`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_medicos_completos` AS SELECT 
 1 AS `id_persona`,
 1 AS `nombre_completo`,
 1 AS `documento_identidad`,
 1 AS `telefono`,
 1 AS `email`,
 1 AS `matricula_profesional`,
 1 AS `consultorio`,
 1 AS `especialidad`,
 1 AS `activo`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_pacientes_completos`
--

DROP TABLE IF EXISTS `v_pacientes_completos`;
/*!50001 DROP VIEW IF EXISTS `v_pacientes_completos`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_pacientes_completos` AS SELECT 
 1 AS `id_persona`,
 1 AS `nombre_completo`,
 1 AS `documento_identidad`,
 1 AS `fecha_nacimiento`,
 1 AS `genero`,
 1 AS `telefono`,
 1 AS `email`,
 1 AS `numero_historia_clinica`,
 1 AS `direccion`,
 1 AS `contacto_emergencia`,
 1 AS `seguro_medico`,
 1 AS `edad`,
 1 AS `activo`*/;
SET character_set_client = @saved_cs_client;

--
-- Dumping events for database 'db_mednur_equipetrol'
--

--
-- Dumping routines for database 'db_mednur_equipetrol'
--
/*!50003 DROP PROCEDURE IF EXISTS `sp_agendar_cita` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_agendar_cita`(
    IN p_id_paciente    INT,
    IN p_id_medico      INT,
    IN p_id_horario     INT,
    IN p_fecha_cita     DATE,
    IN p_hora_cita      TIME,
    IN p_motivo         TEXT,
    IN p_registrado_por INT,
    OUT p_id_cita       INT,
    OUT p_mensaje       VARCHAR(200)
)
BEGIN
    DECLARE v_solapamiento INT DEFAULT 0;
    DECLARE v_id_estado_prog INT;
    DECLARE v_id_costo INT;

    
    SELECT COUNT(*) INTO v_solapamiento
    FROM cita c
    JOIN estado_cita ec ON c.id_estado = ec.id_estado
    WHERE c.id_medico = p_id_medico
      AND c.fecha_cita = p_fecha_cita
      AND c.hora_cita = p_hora_cita
      AND ec.nombre NOT IN ('CANCELADA', 'NO_ASISTIO');

    IF v_solapamiento > 0 THEN
        SET p_id_cita = -1;
        SET p_mensaje = 'ERROR: El médico ya tiene una cita agendada en ese horario.';
    ELSE
        
        SELECT id_estado INTO v_id_estado_prog FROM estado_cita WHERE nombre = 'PROGRAMADA';

        
        INSERT INTO cita (id_paciente, id_medico, id_horario, id_estado, fecha_cita, hora_cita, motivo_consulta, registrado_por)
        VALUES (p_id_paciente, p_id_medico, p_id_horario, v_id_estado_prog, p_fecha_cita, p_hora_cita, p_motivo, p_registrado_por);

        SET p_id_cita = LAST_INSERT_ID();

        
        SELECT id_costo INTO v_id_costo
        FROM catalogo_costo cc
        JOIN medico m ON m.id_especialidad IN (SELECT id_especialidad FROM especialidad)
        WHERE m.id_persona = p_id_medico
          AND cc.estado = 1
        LIMIT 1;

        IF v_id_costo IS NOT NULL THEN
            INSERT INTO cuenta_por_cobrar (id_cita, id_costo, id_paciente, monto_total, saldo_pendiente, id_estado_pago)
            SELECT p_id_cita, cc.id_costo, p_id_paciente, cc.monto_base, cc.monto_base,
                   (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PENDIENTE')
            FROM catalogo_costo cc
            JOIN medico m ON m.id_persona = p_id_medico
            JOIN especialidad e ON m.id_especialidad = e.id_especialidad
            WHERE cc.estado = 1
            ORDER BY CASE WHEN cc.nombre_concepto LIKE CONCAT('%', LEFT(e.nombre, 6), '%') THEN 0 ELSE 1 END, cc.id_costo
            LIMIT 1;
        END IF;

        SET p_mensaje = CONCAT('OK: Cita agendada con ID=', p_id_cita);
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_cancelar_cita` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_cancelar_cita`(
    IN p_id_cita    INT,
    IN p_motivo     TEXT,
    OUT p_mensaje   VARCHAR(200)
)
BEGIN
    DECLARE v_estado_actual VARCHAR(20);
    DECLARE v_id_cancelada INT;

    SELECT ec.nombre INTO v_estado_actual
    FROM cita c JOIN estado_cita ec ON c.id_estado = ec.id_estado
    WHERE c.id_cita = p_id_cita;

    IF v_estado_actual = 'ATENDIDA' THEN
        SET p_mensaje = 'ERROR: No se puede cancelar una cita ya atendida.';
    ELSEIF v_estado_actual IN ('CANCELADA', 'NO_ASISTIO') THEN
        SET p_mensaje = 'ERROR: La cita ya está cancelada o marcada como no asistió.';
    ELSE
        SELECT id_estado INTO v_id_cancelada FROM estado_cita WHERE nombre = 'CANCELADA';
        UPDATE cita SET id_estado = v_id_cancelada WHERE id_cita = p_id_cita;
        
        UPDATE cuenta_por_cobrar
        SET id_estado_pago = (SELECT id_estado FROM estado_cuenta WHERE nombre = 'ANULADO'),
            saldo_pendiente = 0
        WHERE id_cita = p_id_cita;
        SET p_mensaje = CONCAT('OK: Cita ID=', p_id_cita, ' cancelada. ', IFNULL(p_motivo,''));
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Current Database: `db_mednur_equipetrol`
--

USE `db_mednur_equipetrol`;

--
-- Final view structure for view `v_citas_completas`
--

/*!50001 DROP VIEW IF EXISTS `v_citas_completas`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_citas_completas` AS select `c`.`id_cita` AS `id_cita`,`c`.`fecha_cita` AS `fecha_cita`,`c`.`hora_cita` AS `hora_cita`,`ec`.`nombre` AS `estado_cita`,concat(`pp`.`nombres`,' ',`pp`.`apellidos`) AS `paciente_nombre`,`pp`.`documento_identidad` AS `paciente_ci`,concat(`pm`.`nombres`,' ',`pm`.`apellidos`) AS `medico_nombre`,`e`.`nombre` AS `especialidad`,`m`.`consultorio` AS `consultorio`,`c`.`motivo_consulta` AS `motivo_consulta`,`c`.`fecha_registro` AS `fecha_registro` from ((((((`cita` `c` join `paciente` `pa` on((`c`.`id_paciente` = `pa`.`id_persona`))) join `persona` `pp` on((`pa`.`id_persona` = `pp`.`id_persona`))) join `medico` `m` on((`c`.`id_medico` = `m`.`id_persona`))) join `persona` `pm` on((`m`.`id_persona` = `pm`.`id_persona`))) join `especialidad` `e` on((`m`.`id_especialidad` = `e`.`id_especialidad`))) join `estado_cita` `ec` on((`c`.`id_estado` = `ec`.`id_estado`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_cuentas_resumen`
--

/*!50001 DROP VIEW IF EXISTS `v_cuentas_resumen`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_cuentas_resumen` AS select `cxc`.`id_cuenta` AS `id_cuenta`,concat(`pp`.`nombres`,' ',`pp`.`apellidos`) AS `paciente`,`pp`.`documento_identidad` AS `ci_paciente`,`cc`.`nombre_concepto` AS `servicio`,`cxc`.`monto_total` AS `monto_total`,`cxc`.`saldo_pendiente` AS `saldo_pendiente`,`ec`.`nombre` AS `estado_pago`,`cxc`.`fecha_emision` AS `fecha_emision`,`c`.`fecha_cita` AS `fecha_cita` from (((((`cuenta_por_cobrar` `cxc` join `cita` `c` on((`cxc`.`id_cita` = `c`.`id_cita`))) join `paciente` `pa` on((`cxc`.`id_paciente` = `pa`.`id_persona`))) join `persona` `pp` on((`pa`.`id_persona` = `pp`.`id_persona`))) join `catalogo_costo` `cc` on((`cxc`.`id_costo` = `cc`.`id_costo`))) join `estado_cuenta` `ec` on((`cxc`.`id_estado_pago` = `ec`.`id_estado`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_dashboard_citas_mes`
--

/*!50001 DROP VIEW IF EXISTS `v_dashboard_citas_mes`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_dashboard_citas_mes` AS select year(`cita`.`fecha_cita`) AS `anio`,month(`cita`.`fecha_cita`) AS `mes`,monthname(`cita`.`fecha_cita`) AS `nombre_mes`,count(0) AS `total_citas`,sum((case when (`cita`.`id_estado` = (select `estado_cita`.`id_estado` from `estado_cita` where (`estado_cita`.`nombre` = 'ATENDIDA'))) then 1 else 0 end)) AS `atendidas`,sum((case when (`cita`.`id_estado` = (select `estado_cita`.`id_estado` from `estado_cita` where (`estado_cita`.`nombre` = 'CANCELADA'))) then 1 else 0 end)) AS `canceladas` from `cita` group by year(`cita`.`fecha_cita`),month(`cita`.`fecha_cita`),monthname(`cita`.`fecha_cita`) order by `anio`,`mes` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_medicos_completos`
--

/*!50001 DROP VIEW IF EXISTS `v_medicos_completos`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_medicos_completos` AS select `m`.`id_persona` AS `id_persona`,concat(`p`.`nombres`,' ',`p`.`apellidos`) AS `nombre_completo`,`p`.`documento_identidad` AS `documento_identidad`,`p`.`telefono` AS `telefono`,`p`.`email` AS `email`,`m`.`matricula_profesional` AS `matricula_profesional`,`m`.`consultorio` AS `consultorio`,`e`.`nombre` AS `especialidad`,`m`.`activo` AS `activo` from ((`medico` `m` join `persona` `p` on((`m`.`id_persona` = `p`.`id_persona`))) join `especialidad` `e` on((`m`.`id_especialidad` = `e`.`id_especialidad`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_pacientes_completos`
--

/*!50001 DROP VIEW IF EXISTS `v_pacientes_completos`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_pacientes_completos` AS select `pa`.`id_persona` AS `id_persona`,concat(`p`.`nombres`,' ',`p`.`apellidos`) AS `nombre_completo`,`p`.`documento_identidad` AS `documento_identidad`,`p`.`fecha_nacimiento` AS `fecha_nacimiento`,`p`.`genero` AS `genero`,`p`.`telefono` AS `telefono`,`p`.`email` AS `email`,`pa`.`numero_historia_clinica` AS `numero_historia_clinica`,`pa`.`direccion` AS `direccion`,`pa`.`contacto_emergencia` AS `contacto_emergencia`,`pa`.`seguro_medico` AS `seguro_medico`,timestampdiff(YEAR,`p`.`fecha_nacimiento`,curdate()) AS `edad`,`pa`.`activo` AS `activo` from (`paciente` `pa` join `persona` `p` on((`pa`.`id_persona` = `p`.`id_persona`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-23  5:02:52
