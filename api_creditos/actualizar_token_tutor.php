<?php
// actualizar_token_tutor.php - Guarda/actualiza el token FCM de un tutor
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $id_tutor = isset($data['id_tutor']) ? (int)$data['id_tutor'] : 0;
    $fcm_token = isset($data['fcm_token']) ? trim($data['fcm_token']) : '';

    if ($id_tutor > 0 && $fcm_token !== '') {
        try {
            $stmt = $conexion->prepare("UPDATE tutores SET fcm_token = ? WHERE id = ?");
            $stmt->bind_param("si", $fcm_token, $id_tutor);

            if ($stmt->execute()) {
                if ($stmt->affected_rows > 0) {
                    echo json_encode(["success" => true, "message" => "Token FCM del tutor actualizado"]);
                } else {
                    // Verificar si el tutor existe (affected_rows puede ser 0 si el token ya era el mismo)
                    $check = $conexion->prepare("SELECT id FROM tutores WHERE id = ?");
                    $check->bind_param("i", $id_tutor);
                    $check->execute();
                    $existe = $check->get_result()->num_rows > 0;
                    $check->close();

                    if ($existe) {
                        echo json_encode(["success" => true, "message" => "Token FCM del tutor verificado"]);
                    } else {
                        http_response_code(404);
                        echo json_encode(["success" => false, "message" => "Tutor no encontrado"]);
                    }
                }
            } else {
                http_response_code(500);
                echo json_encode(["success" => false, "message" => "Error al actualizar token: " . $stmt->error]);
            }
            $stmt->close();
        } catch (Throwable $e) {
            http_response_code(500);
            echo json_encode(["success" => false, "message" => "Error en BD: " . $e->getMessage()]);
        }
    } else {
        http_response_code(400);
        echo json_encode(["success" => false, "message" => "Datos incompletos (id_tutor y fcm_token requeridos)"]);
    }
} else {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Método no permitido"]);
}

$conexion->close();
?>
