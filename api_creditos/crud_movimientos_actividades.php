<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include 'conexion.php';
$method = $_SERVER['REQUEST_METHOD'];

switch ($method) {
    case 'GET':
        $matricula = isset($_GET['matricula']) ? trim($_GET['matricula']) : '';

        $baseSql = "SELECT m.id, m.matricula, m.id_subtipo, m.fecha, m.horas, m.descripcion, s.nombre_subtipo
                    FROM movimientos_actividades m
                    INNER JOIN actividades_subtipo s ON m.id_subtipo = s.id";

        if (!empty($matricula)) {
            $stmt = $conexion->prepare($baseSql . " WHERE m.matricula = ? ORDER BY m.id DESC");
            $stmt->bind_param("s", $matricula);
            $stmt->execute();
            $result = $stmt->get_result();
        } else {
            $result = $conexion->query($baseSql . " ORDER BY m.id DESC");
        }

        $datos = array();
        if ($result) {
            while ($row = $result->fetch_assoc()) {
                $datos[] = [
                    "id" => (int)$row['id'],
                    "matricula" => $row['matricula'],
                    "id_subtipo" => (int)$row['id_subtipo'],
                    "fecha" => $row['fecha'],
                    "horas" => (int)$row['horas'],
                    "descripcion" => $row['descripcion'],
                    "nombre_subtipo" => $row['nombre_subtipo'],
                    "sincronizado" => 1
                ];
            }
        }
        echo json_encode($datos);
        break;

    case 'POST':
        $data = json_decode(file_get_contents("php://input"), true);
        $matricula = isset($data['matricula']) ? trim($data['matricula']) : '';
        $id_subtipo = isset($data['id_subtipo']) ? (int)$data['id_subtipo'] : 0;
        $fecha = isset($data['fecha']) ? trim($data['fecha']) : '';
        $horas = isset($data['horas']) ? (int)$data['horas'] : 0;
        $descripcion = isset($data['descripcion']) ? trim($data['descripcion']) : '';

        if (empty($matricula) || $id_subtipo <= 0 || empty($fecha) || $horas <= 0 || empty($descripcion)) {
            http_response_code(400);
            echo json_encode(["success" => false, "message" => "Datos incompletos para registrar la actividad"]);
            break;
        }

        // Validar formato de fecha YYYY-MM-DD
        $fechaObj = DateTime::createFromFormat('Y-m-d', $fecha);
        if (!$fechaObj || $fechaObj->format('Y-m-d') !== $fecha) {
            http_response_code(400);
            echo json_encode(["success" => false, "message" => "Formato de fecha inválido. Use YYYY-MM-DD"]);
            break;
        }

        // Verificar que el alumno exista en la tabla usuarios
        $stmtAlumno = $conexion->prepare("SELECT id FROM usuarios WHERE matricula = ?");
        $stmtAlumno->bind_param("s", $matricula);
        $stmtAlumno->execute();
        $resAlumno = $stmtAlumno->get_result();
        if ($resAlumno->num_rows === 0) {
            $stmtAlumno->close();
            http_response_code(404);
            echo json_encode(["success" => false, "message" => "El alumno con matrícula $matricula no existe en la base de datos"]);
            break;
        }
        $stmtAlumno->close();

        // Verificar que el subtipo exista
        $stmtSubtipo = $conexion->prepare("SELECT id FROM actividades_subtipo WHERE id = ?");
        $stmtSubtipo->bind_param("i", $id_subtipo);
        $stmtSubtipo->execute();
        $resSubtipo = $stmtSubtipo->get_result();
        if ($resSubtipo->num_rows === 0) {
            $stmtSubtipo->close();
            http_response_code(404);
            echo json_encode(["success" => false, "message" => "El subtipo de actividad seleccionado no existe"]);
            break;
        }
        $stmtSubtipo->close();

        $stmt = $conexion->prepare("INSERT INTO movimientos_actividades (matricula, id_subtipo, fecha, horas, descripcion) VALUES (?, ?, ?, ?, ?)");
        $stmt->bind_param("sisis", $matricula, $id_subtipo, $fecha, $horas, $descripcion);

        if ($stmt->execute()) {
            echo json_encode([
                "success" => true,
                "id" => $conexion->insert_id,
                "message" => "Actividad registrada con éxito"
            ]);
        } else {
            http_response_code(500);
            echo json_encode(["success" => false, "message" => "Error al guardar en la BD: " . $stmt->error]);
        }
        $stmt->close();
        break;

    default:
        http_response_code(405);
        echo json_encode(["success" => false, "message" => "Método no permitido"]);
        break;
}

$conexion->close();
?>
