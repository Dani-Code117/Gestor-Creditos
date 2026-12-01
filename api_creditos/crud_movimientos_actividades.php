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
require_once __DIR__ . '/fcm_helper.php';

$method = $_SERVER['REQUEST_METHOD'];

switch ($method) {
    case 'GET':
        $matricula = isset($_GET['matricula']) ? trim($_GET['matricula']) : '';

        $baseSql = "SELECT m.id, m.matricula, m.id_subtipo, m.fecha, m.horas, m.descripcion,
                           m.foto, m.ubicacion, s.nombre_subtipo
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
                    "foto" => $row['foto'] ?? "",
                    "ubicacion" => $row['ubicacion'] ?? "",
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
        $foto = isset($data['foto']) ? (string)$data['foto'] : '';
        $ubicacion = isset($data['ubicacion']) ? trim((string)$data['ubicacion']) : '';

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

        // 1. Insertar el movimiento con foto (Base64) y ubicación (GPS) en la base de datos
        $stmt = $conexion->prepare(
            "INSERT INTO movimientos_actividades (matricula, id_subtipo, fecha, horas, descripcion, foto, ubicacion)
             VALUES (?, ?, ?, ?, ?, ?, ?)"
        );
        $stmt->bind_param("sisisss", $matricula, $id_subtipo, $fecha, $horas, $descripcion, $foto, $ubicacion);

        if ($stmt->execute()) {
            $nuevoId = $conexion->insert_id;
            $stmt->close();

            // 2. Disparar Notificación Push al tutor asignado (FCM HTTP v1)
            $resultadoNotif = notificarAlTutor($conexion, $matricula, $horas);
            $notificacionEnviada = $resultadoNotif["enviada"];
            $mensajeRespuesta = $notificacionEnviada
                ? "Actividad con foto y ubicación guardada con éxito. Tu tutor ha sido notificado."
                : "Actividad con foto y ubicación guardada con éxito.";

            echo json_encode([
                "success" => true,
                "id" => $nuevoId,
                "message" => $mensajeRespuesta,
                "notificacion_enviada" => $notificacionEnviada,
                "notificacion_detalle" => $resultadoNotif["detalle"]
            ]);
        } else {
            http_response_code(500);
            echo json_encode(["success" => false, "message" => "Error al guardar en la BD: " . $stmt->error]);
            $stmt->close();
        }
        break;

    default:
        http_response_code(405);
        echo json_encode(["success" => false, "message" => "Método no permitido"]);
        break;
}

/**
 * Busca el tutor asignado al alumno y le envía una notificación Push por FCM HTTP v1.
 */
function notificarAlTutor(mysqli $conexion, string $matricula, int $horas): array {
    try {
        $stmt = $conexion->prepare(
            "SELECT u.nombre AS nombre_alumno, t.id AS id_tutor, t.nombre AS nombre_tutor, t.fcm_token
             FROM usuarios u
             INNER JOIN tutores t ON u.id_tutor = t.id
             WHERE u.matricula = ?
             LIMIT 1"
        );
        if (!$stmt) {
            return [
                "enviada" => false,
                "detalle" => "Esquema sin id_tutor o fcm_token: " . $conexion->error
            ];
        }

        $stmt->bind_param("s", $matricula);
        $stmt->execute();
        $res = $stmt->get_result();

        if ($res && ($row = $res->fetch_assoc())) {
            $nombreAlumno = $row['nombre_alumno'];
            $fcmToken = trim((string)($row['fcm_token'] ?? ''));
            $stmt->close();

            if ($fcmToken === '') {
                return [
                    "enviada" => false,
                    "detalle" => "El tutor asignado aún no tiene un token FCM registrado."
                ];
            }

            $titulo = "Nueva Actividad Registrada 📝";
            $mensaje = "El alumno " . $nombreAlumno . " ha registrado " . $horas . " hrs de actividad.";

            $envio = enviarNotificacionFCMv1($fcmToken, $titulo, $mensaje, [
                "matricula" => $matricula,
                "horas" => $horas
            ]);

            return [
                "enviada" => (bool)($envio["success"] ?? false),
                "detalle" => $envio["message"] ?? ""
            ];
        }

        $stmt->close();
        return [
            "enviada" => false,
            "detalle" => "El alumno no tiene un tutor asignado en la tabla usuarios."
        ];
    } catch (Throwable $e) {
        return [
            "enviada" => false,
            "detalle" => "No se pudo notificar al tutor: " . $e->getMessage()
        ];
    }
}

$conexion->close();
?>
