<?php
// crud_programas.php - API REST para el catálogo de Programas Educativos (Retrofit)
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

// Responder inmediatamente a peticiones preflight OPTIONS
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$host = "localhost";
$user = "root";
$pass = ""; // Contraseña vacía por defecto según requerimiento
$db   = "creditos_db";

$conexion = new mysqli($host, $user, $pass, $db);
if ($conexion->connect_error) {
    die(json_encode(["success" => false, "message" => "Error de conexión a la BD: " . $conexion->connect_error]));
}

$conexion->set_charset("utf8");
$metodo = $_SERVER['REQUEST_METHOD'];

switch ($metodo) {
    case 'GET': // LEER TODOS LOS PROGRAMAS
        $sql = "SELECT id, nombre, total_creditos_requeridos FROM programas_educativos ORDER BY id ASC";
        $resultado = $conexion->query($sql);
        $programas = [];
        if ($resultado) {
            while ($fila = $resultado->fetch_assoc()) {
                $programas[] = [
                    "id" => (int)$fila['id'],
                    "nombre" => $fila['nombre'],
                    "total_creditos_requeridos" => (int)$fila['total_creditos_requeridos']
                ];
            }
        }
        echo json_encode($programas);
        break;

    case 'POST': // CREAR UN NUEVO PROGRAMA
        $cuerpo = file_get_contents("php://input");
        $datos = json_decode($cuerpo);
        if ($datos && !empty($datos->nombre) && isset($datos->total_creditos_requeridos)) {
            $stmt = $conexion->prepare("INSERT INTO programas_educativos (nombre, total_creditos_requeridos) VALUES (?, ?)");
            $stmt->bind_param("si", $datos->nombre, $datos->total_creditos_requeridos);
            $ejecutado = $stmt->execute();
            echo json_encode(["success" => $ejecutado, "id" => $conexion->insert_id]);
            $stmt->close();
        } else {
            http_response_code(400);
            echo json_encode(["success" => false, "message" => "Datos incompletos para crear"]);
        }
        break;

    case 'PUT': // ACTUALIZAR UN PROGRAMA EXISTENTE
        $cuerpo = file_get_contents("php://input");
        $datos = json_decode($cuerpo);
        if ($datos && isset($datos->id) && !empty($datos->nombre) && isset($datos->total_creditos_requeridos)) {
            $stmt = $conexion->prepare("UPDATE programas_educativos SET nombre=?, total_creditos_requeridos=? WHERE id=?");
            $stmt->bind_param("sii", $datos->nombre, $datos->total_creditos_requeridos, $datos->id);
            $ejecutado = $stmt->execute();
            echo json_encode(["success" => $ejecutado]);
            $stmt->close();
        } else {
            http_response_code(400);
            echo json_encode(["success" => false, "message" => "Datos incompletos para actualizar"]);
        }
        break;

    case 'DELETE': // ELIMINAR UN PROGRAMA POR ID
        $id = isset($_GET['id']) ? (int)$_GET['id'] : 0;
        if ($id > 0) {
            $stmt = $conexion->prepare("DELETE FROM programas_educativos WHERE id=?");
            $stmt->bind_param("i", $id);
            $ejecutado = $stmt->execute();
            echo json_encode(["success" => $ejecutado]);
            $stmt->close();
        } else {
            http_response_code(400);
            echo json_encode(["success" => false, "message" => "ID inválido para eliminar"]);
        }
        break;

    default:
        http_response_code(405);
        echo json_encode(["success" => false, "message" => "Método HTTP no soportado"]);
        break;
}

$conexion->close();
?>
