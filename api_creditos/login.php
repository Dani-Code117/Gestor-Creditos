<?php
// login.php - API de autenticación dual (Alumnos y Tutores) en Gestor de Créditos
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include 'conexion.php';

// Recibir los datos enviados por POST desde Android (Volley)
// Acepta 'matricula' o 'usuario' como identificador (matrícula de alumno, clave o correo de tutor)
$identificador = '';
if (isset($_POST['matricula'])) {
    $identificador = trim($_POST['matricula']);
} elseif (isset($_POST['usuario'])) {
    $identificador = trim($_POST['usuario']);
}
$password = isset($_POST['password']) ? trim($_POST['password']) : '';

// Validar campos obligatorios
if ($identificador === '' || $password === '') {
    echo json_encode(["success" => false, "message" => "Faltan datos (usuario o contraseña vacía)"]);
    exit();
}

try {
    // 1. Buscar primero como Alumno en la tabla usuarios
    $stmt = $conexion->prepare("SELECT id, matricula, nombre, id_tutor FROM usuarios WHERE matricula = ? AND password = ? LIMIT 1");
    $stmt->bind_param("ss", $identificador, $password);
    $stmt->execute();
    $resultado = $stmt->get_result();

    if ($resultado->num_rows > 0) {
        $fila = $resultado->fetch_assoc();
        $stmt->close();
        echo json_encode([
            "success" => true,
            "message" => "Login exitoso",
            "tipo_usuario" => "alumno",
            "rol" => "alumno",
            "matricula" => $fila['matricula'],
            "id_tutor" => isset($fila['id_tutor']) ? (int)$fila['id_tutor'] : 0,
            "nombre" => $fila['nombre']
        ]);
        $conexion->close();
        exit();
    }
    $stmt->close();

    // 2. Buscar como Tutor por clave o correo y password en la tabla tutores (Práctica 16-bis)
    $stmtTutor = $conexion->prepare("SELECT id AS id_tutor, clave, nombre, correo FROM tutores WHERE (clave = ? OR correo = ?) AND password = ? LIMIT 1");
    $stmtTutor->bind_param("sss", $identificador, $identificador, $password);
    $stmtTutor->execute();
    $resTutor = $stmtTutor->get_result();

    if ($resTutor->num_rows > 0) {
        $tutor = $resTutor->fetch_assoc();
        $stmtTutor->close();
        echo json_encode([
            "success" => true,
            "message" => "Login exitoso (Tutor)",
            "tipo_usuario" => "tutor",
            "rol" => "tutor",
            "id_tutor" => (int)$tutor['id_tutor'],
            "clave" => $tutor['clave'],
            "nombre" => $tutor['nombre'],
            "correo" => $tutor['correo']
        ]);
        $conexion->close();
        exit();
    }
    $stmtTutor->close();

    echo json_encode([
        "success" => false,
        "message" => "Matrícula/Clave/Correo o contraseña incorrectos"
    ]);
} catch (Throwable $e) {
    echo json_encode([
        "success" => false,
        "message" => "Error en la base de datos: " . $e->getMessage()
    ]);
}
$conexion->close();
?>
