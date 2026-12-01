-- phpMyAdmin / MariaDB SQL Dump actualizado (incluye Prácticas 16, 16-bis y 17)
-- Base de datos: `creditos_db`

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

CREATE DATABASE IF NOT EXISTS `creditos_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `creditos_db`;

SET FOREIGN_KEY_CHECKS = 0;

-- --------------------------------------------------------
-- Estructura y datos de `actividades_tipo`
-- --------------------------------------------------------

DROP TABLE IF EXISTS `actividades_tipo`;
CREATE TABLE `actividades_tipo` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nombre_tipo` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `actividades_tipo` (`id`, `nombre_tipo`, `descripcion`) VALUES
(1, 'Academicas', 'Actividades de rubro academico');

-- --------------------------------------------------------
-- Estructura y datos de `actividades_subtipo`
-- --------------------------------------------------------

DROP TABLE IF EXISTS `actividades_subtipo`;
CREATE TABLE `actividades_subtipo` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `id_tipo` int(11) NOT NULL,
  `nombre_subtipo` varchar(100) NOT NULL,
  `creditos` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_actividad_tipo` (`id_tipo`),
  CONSTRAINT `fk_actividad_tipo` FOREIGN KEY (`id_tipo`) REFERENCES `actividades_tipo` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `actividades_subtipo` (`id`, `id_tipo`, `nombre_subtipo`, `creditos`) VALUES
(1, 1, 'Jornada Academicas', 80);

-- --------------------------------------------------------
-- Estructura y datos de `programas_educativos`
-- --------------------------------------------------------

DROP TABLE IF EXISTS `programas_educativos`;
CREATE TABLE `programas_educativos` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(150) NOT NULL,
  `total_creditos_requeridos` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `programas_educativos` (`id`, `nombre`, `total_creditos_requeridos`) VALUES
(1, 'software', 230);

-- --------------------------------------------------------
-- Estructura y datos de `tutores`
-- --------------------------------------------------------

DROP TABLE IF EXISTS `tutores`;
CREATE TABLE `tutores` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `clave` varchar(50) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `telefono` varchar(20) NOT NULL,
  `correo` varchar(100) NOT NULL,
  `password` varchar(50) NOT NULL DEFAULT '1234',
  `fcm_token` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `tutores` (`id`, `clave`, `nombre`, `telefono`, `correo`, `password`, `fcm_token`) VALUES
(1, '1212', 'Jefe Maestro', '6667778888', 'jony@gmail.com', '1234', NULL);

-- --------------------------------------------------------
-- Estructura y datos de `usuarios`
-- --------------------------------------------------------

DROP TABLE IF EXISTS `usuarios`;
CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `matricula` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `id_tutor` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `matricula` (`matricula`),
  KEY `fk_usuario_tutor` (`id_tutor`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `usuarios` (`id`, `matricula`, `password`, `nombre`, `id_tutor`) VALUES
(1, '12345', 'admin123', 'Usuario Demo', 1),
(2, '22010002', '123456', 'Ana Sofía Martínez', 1),
(3, '22010003', '123456', 'Luis Fernando Ruiz', 1),
(4, '2000', '2000', 'Jeilo Verde', 1),
(5, '1979', '12345', 'Rulis Duarte', 1),
(6, '666', '12345', 'Herobrine', 1),
(9, '22010004', '123456', 'Mariana Beltrán Ramos', 1),
(10, '12121212121', '1q2w3e4r', 'Juanito', 1);

-- --------------------------------------------------------
-- Estructura y datos de `movimientos_actividades`
-- --------------------------------------------------------

DROP TABLE IF EXISTS `movimientos_actividades`;
CREATE TABLE `movimientos_actividades` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `matricula` varchar(50) NOT NULL,
  `id_subtipo` int(11) NOT NULL,
  `fecha` date NOT NULL,
  `horas` int(11) NOT NULL,
  `descripcion` text NOT NULL,
  `foto` longtext DEFAULT NULL,
  `ubicacion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_movimiento_usuario` (`matricula`),
  KEY `fk_movimiento_subtipo` (`id_subtipo`),
  CONSTRAINT `fk_movimiento_subtipo` FOREIGN KEY (`id_subtipo`) REFERENCES `actividades_subtipo` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_movimiento_usuario` FOREIGN KEY (`matricula`) REFERENCES `usuarios` (`matricula`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `movimientos_actividades` (`id`, `matricula`, `id_subtipo`, `fecha`, `horas`, `descripcion`, `foto`, `ubicacion`) VALUES
(2, '12345', 1, '2026-11-18', 80, 'Apoyo en la jornada', NULL, NULL),
(5, '12345', 1, '2026-12-02', 80, 'banba', NULL, NULL);

SET FOREIGN_KEY_CHECKS = 1;

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
