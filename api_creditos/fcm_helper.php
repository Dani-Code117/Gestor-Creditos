<?php
// fcm_helper.php - Envío de notificaciones Push mediante Firebase Cloud Messaging HTTP v1

use Google\Auth\Credentials\ServiceAccountCredentials;
use GuzzleHttp\Client;
use GuzzleHttp\Exception\GuzzleException;

function enviarNotificacionFCMv1(string $tokenDestino, string $titulo, string $mensaje, array $datosExtra = []): array {
    $tokenDestino = trim($tokenDestino);
    $titulo = trim($titulo);
    $mensaje = trim($mensaje);

    if ($tokenDestino === '' || $titulo === '' || $mensaje === '') {
        return [
            "success" => false,
            "message" => "Token, título y mensaje son obligatorios para FCM."
        ];
    }

    try {
        $autoload = __DIR__ . "/vendor/autoload.php";
        if (!is_file($autoload)) {
            return [
                "success" => false,
                "message" => "Falta vendor/autoload.php. Ejecuta composer install en api_creditos."
            ];
        }
        require_once $autoload;

        $archivoCredenciales = "C:/xampp/firebase-secrets/gestor-creditos-service-account.json";
        if (!is_readable($archivoCredenciales)) {
            return [
                "success" => false,
                "message" => "No se encuentra el archivo de cuenta de servicio de Firebase."
            ];
        }

        $credencialesJson = json_decode(
            file_get_contents($archivoCredenciales),
            true,
            512,
            JSON_THROW_ON_ERROR
        );
        if (($credencialesJson["type"] ?? "") !== "service_account" || empty($credencialesJson["project_id"])) {
            return [
                "success" => false,
                "message" => "El archivo de credenciales no corresponde a una cuenta de servicio válida."
            ];
        }

        $proyecto = $credencialesJson["project_id"];
        $credenciales = new ServiceAccountCredentials(
            ["https://www.googleapis.com/auth/firebase.messaging"],
            $credencialesJson
        );
        $respuestaToken = $credenciales->fetchAuthToken();
        $accessToken = $respuestaToken["access_token"] ?? null;
        if (!$accessToken) {
            return [
                "success" => false,
                "message" => "No se pudo obtener el token OAuth2 de Firebase."
            ];
        }

        $dataPayload = [
            "titulo" => $titulo,
            "mensaje" => $mensaje
        ];
        foreach ($datosExtra as $k => $v) {
            $dataPayload[(string)$k] = (string)$v;
        }

        $payload = [
            "message" => [
                "token" => $tokenDestino,
                "notification" => [
                    "title" => $titulo,
                    "body" => $mensaje
                ],
                "data" => $dataPayload,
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

        $url = "https://fcm.googleapis.com/v1/projects/" . rawurlencode($proyecto) . "/messages:send";

        // Usar Guzzle (soporta cURL si está cargado o PHP streams automáticamente si cURL no está activo en Apache)
        $caBundle = "C:/xampp/apache/bin/curl-ca-bundle.crt";
        $clientConfig = [
            "connect_timeout" => 10,
            "timeout" => 20,
            "http_errors" => false
        ];
        if (is_readable($caBundle)) {
            $clientConfig["verify"] = $caBundle;
        }

        $client = new Client($clientConfig);
        $response = $client->post($url, [
            "headers" => [
                "Authorization" => "Bearer " . $accessToken,
                "Content-Type" => "application/json"
            ],
            "json" => $payload
        ]);

        $codigoHttp = $response->getStatusCode();
        $cuerpo = (string)$response->getBody();
        $datos = json_decode($cuerpo, true);

        if ($codigoHttp < 200 || $codigoHttp >= 300) {
            return [
                "success" => false,
                "http_status" => $codigoHttp,
                "message" => $datos["error"]["message"] ?? "Firebase rechazó la notificación."
            ];
        }

        return [
            "success" => true,
            "message" => "Notificación enviada por FCM HTTP v1.",
            "message_name" => $datos["name"] ?? null
        ];
    } catch (GuzzleException | Throwable $error) {
        return [
            "success" => false,
            "message" => $error->getMessage()
        ];
    }
}
?>
