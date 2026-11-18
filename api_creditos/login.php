<?php
// login.php - API de autenticación para la app Gestor de Créditos
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

// Configuración de la Base de Datos
$host = "localhost";
$user = "root";       // Usuario por defecto de XAMPP
$pass = "";           // Contraseña vacía por defecto según requerimiento
$db   = "creditos_db";

// Conectar a MySQL
$conexion = new mysqli($host, $user, $pass, $db);
if ($conexion->connect_error) {
    die(json_encode(["success" => false, "message" => "Error de conexión a la BD: " . $conexion->connect_error]));
}

// Recibir los datos enviados por POST desde Android (Volley)
$matricula = isset($_POST['matricula']) ? trim($_POST['matricula']) : '';
$password = isset($_POST['password']) ? trim($_POST['password']) : '';

// Validar campos obligatorios
if (empty($matricula) || empty($password)) {
    echo json_encode(["success" => false, "message" => "Faltan datos (matrícula o contraseña vacía)"]);
    exit();
}

try {
    // Consultar la base de datos mediante sentencias preparadas para seguridad
    $stmt = $conexion->prepare("SELECT nombre FROM usuarios WHERE matricula = ? AND password = ?");
    $stmt->bind_param("ss", $matricula, $password);
    $stmt->execute();
    $resultado = $stmt->get_result();

    if ($resultado->num_rows > 0) {
        $fila = $resultado->fetch_assoc();
        echo json_encode([
            "success" => true,
            "message" => "Login exitoso",
            "nombre" => $fila['nombre']
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "Matrícula o contraseña incorrectos"
        ]);
    }

    $stmt->close();
} catch (Exception $e) {
    echo json_encode([
        "success" => false,
        "message" => "Error en la base de datos: " . $e->getMessage()
    ]);
}
$conexion->close();
?>
