<?php

use Google\Auth\Credentials\ServiceAccountCredentials;

if (PHP_SAPI !== "cli") {
    http_response_code(403);
    header("Content-Type: application/json; charset=UTF-8");
    echo json_encode([
        "success" => false,
        "message" => "Este script solo se ejecuta desde la terminal."
    ]);
    exit;
}

function salida($datos, $codigo = 0) {
    echo json_encode(
        $datos,
        JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE
    ) . PHP_EOL;
    exit($codigo);
}

if ($argc !== 4) {
    salida([
        "success" => false,
        "message" => 'Uso: php enviar_notificacion_fcm.php '
            . '"TOKEN_FCM" "Título" "Mensaje"'
    ], 1);
}

$tokenDestino = trim($argv[1]);
$titulo = trim($argv[2]);
$mensaje = trim($argv[3]);

if ($tokenDestino === "" || $titulo === "" || $mensaje === "") {
    salida([
        "success" => false,
        "message" => "Token, título y mensaje son obligatorios."
    ], 1);
}

try {
    $autoload = __DIR__ . "/vendor/autoload.php";
    if (!is_file($autoload)) {
        throw new RuntimeException(
            "Falta vendor/autoload.php. Ejecuta composer require google/auth."
        );
    }
    require_once $autoload;

    if (!function_exists("curl_init")) {
        throw new RuntimeException(
            "La extensión cURL de PHP no está habilitada."
        );
    }

    $archivoCredenciales =
        "C:/xampp/firebase-secrets/gestor-creditos-service-account.json";
    if (!is_readable($archivoCredenciales)) {
        throw new RuntimeException(
            "No se encuentra el archivo privado de la cuenta de servicio."
        );
    }

    $credencialesJson = json_decode(
        file_get_contents($archivoCredenciales),
        true, 512, JSON_THROW_ON_ERROR
    );
    if (($credencialesJson["type"] ?? "") !== "service_account"
        || empty($credencialesJson["project_id"])) {
        throw new RuntimeException(
            "El archivo no corresponde a una cuenta de servicio."
        );
    }

    $proyecto = $credencialesJson["project_id"];
    $credenciales = new ServiceAccountCredentials(
        ["https://www.googleapis.com/auth/firebase.messaging"],
        $credencialesJson
    );
    $respuestaToken = $credenciales->fetchAuthToken();
    $accessToken = $respuestaToken["access_token"] ?? null;
    if (!$accessToken) {
        throw new RuntimeException(
            "No se pudo obtener el token OAuth del servidor."
        );
    }

    $payload = [
        "message" => [
            "token" => $tokenDestino,
            "notification" => [
                "title" => $titulo,
                "body" => $mensaje
            ],
            "android" => [
                "priority" => "HIGH",
                "notification" => [
                    "channel_id" => "gestor_creditos_avisos",
                    "icon" => "ic_school",
                    "sound" => "default"
                ]
            ]
        ]
    ];

    $url = "https://fcm.googleapis.com/v1/projects/"
        . rawurlencode($proyecto) . "/messages:send";
    $ch = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_POST => true,
        CURLOPT_HTTPHEADER => [
            "Authorization: Bearer " . $accessToken,
            "Content-Type: application/json"
        ],
        CURLOPT_POSTFIELDS => json_encode($payload, JSON_THROW_ON_ERROR),
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_CONNECTTIMEOUT => 10,
        CURLOPT_TIMEOUT => 30
    ]);

    $respuesta = curl_exec($ch);
    $codigoHttp = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    $errorCurl = curl_error($ch);
    curl_close($ch);

    if ($respuesta === false) {
        throw new RuntimeException(
            "Error de conexión con Firebase: " . $errorCurl
        );
    }

    $datos = json_decode($respuesta, true);
    if ($codigoHttp < 200 || $codigoHttp >= 300) {
        salida([
            "success" => false,
            "http_status" => $codigoHttp,
            "message" => $datos["error"]["message"]
                ?? "Firebase rechazó la solicitud.",
            "error_status" => $datos["error"]["status"] ?? null
        ], 1);
    }

    salida([
        "success" => true,
        "message" => "Firebase aceptó la solicitud de envío.",
        "message_name" => $datos["name"] ?? null
    ]);
} catch (Throwable $error) {
    salida([
        "success" => false,
        "message" => $error->getMessage()
    ], 1);
}
