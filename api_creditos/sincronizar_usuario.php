<?php
// sincronizar_usuario.php - API de sincronización Offline-First para Gestor de Créditos
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $matricula = isset($_POST['matricula']) ? trim($_POST['matricula']) : '';
    $password = isset($_POST['password']) ? trim($_POST['password']) : '';
    $nombre = isset($_POST['nombre']) ? trim($_POST['nombre']) : '';
    $id_tutor = isset($_POST['id_tutor']) && (int)$_POST['id_tutor'] > 0 ? (int)$_POST['id_tutor'] : null;

    if (!empty($matricula) && !empty($password) && !empty($nombre)) {
        try {
            // Verificar si existe la columna id_tutor en la tabla usuarios
            $colCheck = $conexion->query("SHOW COLUMNS FROM usuarios LIKE 'id_tutor'");
            $tieneIdTutor = $colCheck && $colCheck->num_rows > 0;

            if ($tieneIdTutor) {
                $stmt = $conexion->prepare(
                    "INSERT INTO usuarios (matricula, password, nombre, id_tutor) VALUES (?, ?, ?, ?)
                     ON DUPLICATE KEY UPDATE password = VALUES(password), nombre = VALUES(nombre), id_tutor = VALUES(id_tutor)"
                );
                $stmt->bind_param("sssi", $matricula, $password, $nombre, $id_tutor);
            } else {
                $stmt = $conexion->prepare(
                    "INSERT INTO usuarios (matricula, password, nombre) VALUES (?, ?, ?)
                     ON DUPLICATE KEY UPDATE password = ?, nombre = ?"
                );
                $stmt->bind_param("sssss", $matricula, $password, $nombre, $password, $nombre);
            }

            if ($stmt->execute()) {
                echo json_encode(["success" => true, "message" => "Usuario sincronizado con éxito"]);
            } else {
                echo json_encode(["success" => false, "message" => "Error al ejecutar en BD: " . $stmt->error]);
            }
            $stmt->close();
        } catch (Throwable $e) {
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
