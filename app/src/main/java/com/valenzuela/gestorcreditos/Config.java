package com.valenzuela.gestorcreditos;

/**
 * Configuración centralizada de red para la aplicación.
 * IMPORTANTE PARA ENTORNO FÍSICO:
 * 1. Conecta tu teléfono y tu computadora a la misma red Wi-Fi.
 * 2. En tu PC con Windows, abre CMD y ejecuta 'ipconfig'.
 * 3. Copia tu Dirección IPv4 y colócala en SERVIDOR_IP.
 */
public class Config {
    // Reemplaza esta IP por la IP local de tu computadora en la red Wi-Fi
    public static final String SERVIDOR_IP = "10.0.2.2";
    // Le agregamos un puerto explícito para evitar confusiones de socket
    public static final String URL_LOGIN = "http://" + SERVIDOR_IP + ":80/api_creditos/login.php";

    // URL para el servicio de Login (consumido con Volley)

    // URL base para el catálogo de Programas Educativos (consumido con Retrofit)
    public static final String BASE_URL_API = "http://" + SERVIDOR_IP + "/api_creditos/";
}
