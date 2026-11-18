<?php
header('Content-Type: application/json');
include 'conexion.php';
$method = $_SERVER['REQUEST_METHOD'];
switch ($method) {
    case 'GET':
        $query = "SELECT s.id, s.id_tipo, s.nombre_subtipo, s.creditos, t.nombre_tipo
                  FROM actividades_subtipo s
                  INNER JOIN actividades_tipo t ON s.id_tipo = t.id";
        $result = $conexion->query($query);
        $datos = array();
        while ($row = $result->fetch_assoc()) {
            $datos[] = $row;
        }
        echo json_encode($datos);
        break;
    case 'POST':
        $data = json_decode(file_get_contents("php://input"), true);
        $id_tipo = $data['id_tipo'] ?? 0;
        $nombre_subtipo = $data['nombre_subtipo'] ?? '';
        $creditos = $data['creditos'] ?? 0;
        if ($id_tipo > 0 && !empty($nombre_subtipo)) {
            $stmt = $conexion->prepare("INSERT INTO actividades_subtipo (id_tipo, nombre_subtipo, creditos) VALUES (?, ?, ?)");
            $stmt->bind_param("isi", $id_tipo, $nombre_subtipo, $creditos);
            if ($stmt->execute()) {
                echo json_encode(["success" => true, "message" => "Subtipo registrado correctamente"]);
            } else {
                echo json_encode(["success" => false, "message" => "Error al registrar subtipo"]);
            }
        } else {
            echo json_encode(["success" => false, "message" => "Datos incompletos o tipo inválido"]);
        }
        break;
}
?>
