<?php
$host = "localhost";
$user = "root";
$pass = "";
$db   = "creditos_db";

$conexion = new mysqli($host, $user, $pass, $db);
if ($conexion->connect_error) {
    die(json_encode(["success" => false, "message" => "Error de conexión: " . $conexion->connect_error]));
}
$conexion->set_charset("utf8mb4");
?>
