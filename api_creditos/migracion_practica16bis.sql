-- Migración Práctica 16-bis: Inicio de sesión de tutores (password) y token FCM
ALTER TABLE `tutores`
    MODIFY `fcm_token` TEXT NULL,
    ADD `password` VARCHAR(50) NOT NULL DEFAULT '1234' AFTER `correo`;
