-- Migración SQL para Práctica 17: Evidencia Fotográfica y Ubicación GPS
-- Ejecutar en phpMyAdmin sobre la base de datos `creditos_db`

ALTER TABLE `movimientos_actividades`
  ADD COLUMN IF NOT EXISTS `foto` LONGTEXT NULL AFTER `descripcion`,
  ADD COLUMN IF NOT EXISTS `ubicacion` VARCHAR(255) NULL AFTER `foto`;
