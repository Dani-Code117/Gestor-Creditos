-- Migración SQL para Práctica 16: Notificaciones Push Automáticas al Tutor
-- Ejecutar en phpMyAdmin sobre la base de datos `creditos_db`

-- 1. Agregar columna fcm_token en la tabla tutores
ALTER TABLE `tutores`
  ADD COLUMN IF NOT EXISTS `fcm_token` VARCHAR(255) NULL AFTER `correo`;

-- 2. Agregar columna id_tutor en la tabla usuarios para vincular cada alumno con su tutor
ALTER TABLE `usuarios`
  ADD COLUMN IF NOT EXISTS `id_tutor` INT(11) NULL AFTER `nombre`;

-- 3. Índice y llave foránea opcional hacia tutores
ALTER TABLE `usuarios`
  ADD KEY IF NOT EXISTS `fk_usuario_tutor` (`id_tutor`);

-- 4. Asignar el tutor 1 por defecto a los alumnos existentes sin tutor asignado
UPDATE `usuarios`
SET `id_tutor` = 1
WHERE `id_tutor` IS NULL
  AND EXISTS (SELECT 1 FROM `tutores` WHERE `id` = 1);
