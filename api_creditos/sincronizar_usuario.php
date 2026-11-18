<?php
// sincronizar_usuario.php - API de sincronización Offline-First para Gestor de Créditos
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

// Configuración de la Base de Datos
$host = "localhost";
$user = "root";
$pass = "";
$db   = "creditos_db";

// Conectar a MySQL
$conexion = new mysqli($host, $user, $pass, $db);
if ($conexion->connect_error) {
    echo json_encode(["success" => false, "message" => "Error de conexión a la BD: " . $conexion->connect_error]);
    exit();
}

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $matricula = isset($_POST['matricula']) ? trim($_POST['matricula']) : '';
    $password = isset($_POST['password']) ? trim($_POST['password']) : '';
    $nombre = isset($_POST['nombre']) ? trim($_POST['nombre']) : '';

    if (!empty($matricula) && !empty($password) && !empty($nombre)) {
        try {
            // Insertar o actualizar en MySQL usando ON DUPLICATE KEY UPDATE por matrícula
            $stmt = $conexion->prepare("INSERT INTO usuarios (matricula, password, nombre) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE password=?, nombre=?");
            $stmt->bind_param("sssss", $matricula, $password, $nombre, $password, $nombre);

            if ($stmt->execute()) {
                echo json_encode(["success" => true, "message" => "Usuario sincronizado con éxito"]);
            } else {
                echo json_encode(["success" => false, "message" => "Error al ejecutar en BD: " . $stmt->error]);
            }
            $stmt->close();
        } catch (Exception $e) {
            echo json_encode(["success" => false, "message" => "Error en BD: " . $e->getMessage()]);
        }
    } else {
        echo json_encode(["success" => false, "message" => "Datos incompletos"]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Método no permitido"]);
}

$conexion->close();
?>
