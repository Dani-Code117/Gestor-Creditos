<?php
header('Content-Type: application/json');
include 'conexion.php';
$method = $_SERVER['REQUEST_METHOD'];
switch ($method) {
    case 'GET':
        $result = $conexion->query("SELECT * FROM actividades_tipo");
        $datos = array();
        while ($row = $result->fetch_assoc()) {
            $datos[] = $row;
        }
        echo json_encode($datos);
        break;
    case 'POST':
        $data = json_decode(file_get_contents("php://input"), true);
        $nombre = $data['nombre_tipo'] ?? '';
        $descripcion = $data['descripcion'] ?? '';
        if (!empty($nombre)) {
            $stmt = $conexion->prepare("INSERT INTO actividades_tipo (nombre_tipo, descripcion) VALUES (?, ?)");
            $stmt->bind_param("ss", $nombre, $descripcion);
            if ($stmt->execute()) {
                echo json_encode(["success" => true, "message" => "Tipo de actividad registrado"]);
            } else {
                echo json_encode(["success" => false, "message" => "Error al registrar tipo"]);
            }
        } else {
            echo json_encode(["success" => false, "message" => "El nombre es obligatorio"]);
        }
        break;
}
?>
