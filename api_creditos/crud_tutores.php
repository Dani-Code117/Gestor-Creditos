<?php
// crud_tutores.php - API REST para la gestión de Tutores
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$host = "localhost";
$user = "root";
$pass = "";
$db   = "creditos_db";

$conexion = new mysqli($host, $user, $pass, $db);
if ($conexion->connect_error) {
    die(json_encode(["success" => false, "message" => "Error de conexión BD: " . $conexion->connect_error]));
}

$conexion->set_charset("utf8");
$metodo = $_SERVER['REQUEST_METHOD'];

switch ($metodo) {
    case 'GET':
        $sql = "SELECT id, clave, nombre, telefono, correo FROM tutores ORDER BY id ASC";
        $resultado = $conexion->query($sql);
        $tutores = [];
        if ($resultado) {
            while ($row = $resultado->fetch_assoc()) {
                $tutores[] = [
                    "id" => (int)$row['id'],
                    "clave" => $row['clave'],
                    "nombre" => $row['nombre'],
                    "telefono" => $row['telefono'],
                    "correo" => $row['correo']
                ];
            }
        }
        echo json_encode($tutores);
        break;

    case 'POST':
        $cuerpo = file_get_contents("php://input");
        $data = json_decode($cuerpo, true);

        $clave = $data['clave'] ?? '';
        $nombre = $data['nombre'] ?? '';
        $telefono = $data['telefono'] ?? '';
        $correo = $data['correo'] ?? '';

        if (!empty($clave) && !empty($nombre) && !empty($telefono) && !empty($correo)) {
            $stmt = $conexion->prepare("INSERT INTO tutores (clave, nombre, telefono, correo) VALUES (?, ?, ?, ?)");
            $stmt->bind_param("ssss", $clave, $nombre, $telefono, $correo);
            if ($stmt->execute()) {
                echo json_encode(["success" => true, "message" => "Tutor registrado correctamente"]);
            } else {
                echo json_encode(["success" => false, "message" => "Error al registrar: " . $stmt->error]);
            }
            $stmt->close();
        } else {
            http_response_code(400);
            echo json_encode(["success" => false, "message" => "Faltan datos obligatorios"]);
        }
        break;

    case 'DELETE':
        $id = isset($_GET['id']) ? (int)$_GET['id'] : 0;
        if ($id > 0) {
            $stmt = $conexion->prepare("DELETE FROM tutores WHERE id = ?");
            $stmt->bind_param("i", $id);
            if ($stmt->execute()) {
                echo json_encode(["success" => true, "message" => "Tutor eliminado"]);
            } else {
                echo json_encode(["success" => false, "message" => "Error al eliminar: " . $stmt->error]);
            }
            $stmt->close();
        } else {
            http_response_code(400);
            echo json_encode(["success" => false, "message" => "ID inválido"]);
        }
        break;

    default:
        http_response_code(405);
        echo json_encode(["success" => false, "message" => "Método no permitido"]);
        break;
}

$conexion->close();
?>
