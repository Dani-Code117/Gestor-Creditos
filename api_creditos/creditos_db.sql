-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 18-11-2026 a las 10:33:39
-- Versión del servidor: 10.11.16-MariaDB
-- Versión de PHP: 8.5.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `creditos_db`
--
CREATE DATABASE IF NOT EXISTS `creditos_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `creditos_db`;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `actividades_subtipo`
--

CREATE TABLE `actividades_subtipo` (
  `id` int(11) NOT NULL,
  `id_tipo` int(11) NOT NULL,
  `nombre_subtipo` varchar(100) NOT NULL,
  `creditos` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `actividades_subtipo`
--

INSERT INTO `actividades_subtipo` (`id`, `id_tipo`, `nombre_subtipo`, `creditos`) VALUES
(1, 1, 'Jornada Academicas', 80);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `actividades_tipo`
--

CREATE TABLE `actividades_tipo` (
  `id` int(11) NOT NULL,
  `nombre_tipo` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `actividades_tipo`
--

INSERT INTO `actividades_tipo` (`id`, `nombre_tipo`, `descripcion`) VALUES
(1, 'Academicas', 'Actividades de rubro academico');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `movimientos_actividades`
--

CREATE TABLE `movimientos_actividades` (
  `id` int(11) NOT NULL,
  `matricula` varchar(50) NOT NULL,
  `id_subtipo` int(11) NOT NULL,
  `fecha` date NOT NULL,
  `horas` int(11) NOT NULL,
  `descripcion` text NOT NULL,
  `foto` longtext DEFAULT NULL,
  `ubicacion` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `movimientos_actividades`
--

INSERT INTO `movimientos_actividades` (`id`, `matricula`, `id_subtipo`, `fecha`, `horas`, `descripcion`, `foto`, `ubicacion`) VALUES
(2, '12345', 1, '2026-11-18', 80, 'Apoyo en la jornada', NULL, NULL);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `programas_educativos`
--

CREATE TABLE `programas_educativos` (
  `id` int(11) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `total_creditos_requeridos` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `programas_educativos`
--

INSERT INTO `programas_educativos` (`id`, `nombre`, `total_creditos_requeridos`) VALUES
(1, 'software', 230);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `tutores`
--

CREATE TABLE `tutores` (
  `id` int(11) NOT NULL,
  `clave` varchar(50) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `telefono` varchar(20) NOT NULL,
  `correo` varchar(100) NOT NULL,
  `password` varchar(50) NOT NULL DEFAULT '1234',
  `fcm_token` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `tutores`
--

INSERT INTO `tutores` (`id`, `clave`, `nombre`, `telefono`, `correo`, `password`, `fcm_token`) VALUES
(1, '1212', 'Jefe Maestro', '6667778888', 'jony@gmail.com', '1234', NULL);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `matricula` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `id_tutor` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `matricula`, `password`, `nombre`, `id_tutor`) VALUES
(1, '12345', 'admin123', 'Usuario Demo', 1),
(2, '22010002', '123456', 'Ana Sofía Martínez', 1),
(3, '22010003', '123456', 'Luis Fernando Ruiz', 1),
(4, '2000', '2000', 'Jeilo Verde', 1),
(5, '1979', '12345', 'Rulis Duarte', 1),
(6, '666', '12345', 'Herobrine', 1),
(9, '22010004', '123456', 'Mariana Beltrán Ramos', 1),
(10, '12121212121', '1q2w3e4r', 'Juanito', 1);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `actividades_subtipo`
--
ALTER TABLE `actividades_subtipo`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_actividad_tipo` (`id_tipo`);

--
-- Indices de la tabla `actividades_tipo`
--
ALTER TABLE `actividades_tipo`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `movimientos_actividades`
--
ALTER TABLE `movimientos_actividades`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_movimiento_usuario` (`matricula`),
  ADD KEY `fk_movimiento_subtipo` (`id_subtipo`);

--
-- Indices de la tabla `programas_educativos`
--
ALTER TABLE `programas_educativos`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `tutores`
--
ALTER TABLE `tutores`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `matricula` (`matricula`),
  ADD KEY `fk_usuario_tutor` (`id_tutor`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `actividades_subtipo`
--
ALTER TABLE `actividades_subtipo`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `actividades_tipo`
--
ALTER TABLE `actividades_tipo`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `movimientos_actividades`
--
ALTER TABLE `movimientos_actividades`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `programas_educativos`
--
ALTER TABLE `programas_educativos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `tutores`
--
ALTER TABLE `tutores`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `actividades_subtipo`
--
ALTER TABLE `actividades_subtipo`
  ADD CONSTRAINT `fk_actividad_tipo` FOREIGN KEY (`id_tipo`) REFERENCES `actividades_tipo` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `movimientos_actividades`
--
ALTER TABLE `movimientos_actividades`
  ADD CONSTRAINT `fk_movimiento_subtipo` FOREIGN KEY (`id_subtipo`) REFERENCES `actividades_subtipo` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_movimiento_usuario` FOREIGN KEY (`matricula`) REFERENCES `usuarios` (`matricula`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
