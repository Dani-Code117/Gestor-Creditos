# Gestor de Créditos (Android + PHP/MySQL + Firebase)

Aplicación Android en Java (Material 3) para el registro y seguimiento de créditos complementarios universitarios, con sincronización local en SQLite, autenticación dual (Alumnos y Tutores), notificaciones Push vía Firebase Cloud Messaging (FCM HTTP v1), captura de evidencia fotográfica (Cámara/Galería) y geolocalización GPS.

---

## Estructura del repositorio

```text
GestorCreditos/
├── app/                   # Proyecto Android (Java, XML, Retrofit, Volley, Room/SQLite, FCM)
├── api_creditos/          # Backend PHP + Composer + Dump SQL para XAMPP
│   ├── creditos_db.sql    # Esquema completo y datos iniciales de prueba
│   ├── composer.json      # Dependencia google/auth (FCM HTTP v1)
│   └── *.php              # Endpoints REST (login, CRUDs, token FCM, movimientos)
└── README.md
```

---

## Requisitos para ejecutarlo en local

- **Android Studio** (JDK 17, Android SDK 36)
- **XAMPP** (Apache + MySQL/MariaDB + PHP 8+)
- **Composer** (para instalar `vendor/` en el backend PHP)

---

## Guía de instalación local (paso a paso)

### 1. Clonar el repositorio
```bash
git clone https://github.com/Dani-Code117/Gestor-Creditos.git
cd Gestor-Creditos
```

### 2. Configurar XAMPP y el backend PHP
1. Abre el panel de **XAMPP** e inicia **Apache** y **MySQL**.
2. Copia la carpeta `api_creditos/` del repositorio dentro de la carpeta pública de XAMPP:
   ```text
   C:\xampp\htdocs\api_creditos\
   ```
3. Verifica que MySQL use el usuario `root` sin contraseña (configuración por defecto en `api_creditos/conexion.php`). Si tu MySQL tiene contraseña, ajústala en `conexion.php` y `crud_tutores.php`.

### 3. Instalar dependencias PHP (`vendor/`)
La carpeta `vendor/` no se sube a GitHub. Abre una terminal dentro de `C:\xampp\htdocs\api_creditos` y ejecuta:
```bash
composer install
```
*(Si no tienes Composer instalado globalmente, puedes usar `php composer.phar install`).*

### 4. Importar la base de datos en phpMyAdmin
1. Entra a `http://localhost/phpmyadmin`.
2. Ve a la pestaña **Importar**, selecciona el archivo `api_creditos/creditos_db.sql` y ejecútalo.
   - El script crea automáticamente la base de datos `creditos_db`, todas las tablas (incluyendo las columnas de `fcm_token`, `password`, `foto` y `ubicacion`) y los registros de prueba.
   - *(No es necesario ejecutar los archivos `migracion_practica*.sql` si importaste `creditos_db.sql` desde cero).*

### 5. Configurar credenciales privadas de Firebase (Notificaciones Push)
Por seguridad, la clave privada del servidor **no está en el repositorio**.

- El backend (`api_creditos/fcm_helper.php` y `enviar_notificacion_fcm.php`) busca la cuenta de servicio en:
  ```text
  C:\xampp\firebase-secrets\gestor-creditos-service-account.json
  ```
- **Opciones:**
  - **Usar el mismo proyecto Firebase del equipo:** solicita el archivo `gestor-creditos-service-account.json` por un medio privado y guárdalo en esa ruta.
  - **Usar tu propio proyecto Firebase:** descarga tu `google-services.json` en `app/google-services.json` y tu clave privada de cuenta de servicio en `C:\xampp\firebase-secrets\gestor-creditos-service-account.json`.

> **Nota:** Si omites este paso, toda la aplicación (login, CRUDs, SQLite offline, cámara, galería y GPS) funcionará con normalidad; únicamente no se enviarán notificaciones Push al tutor.

### 6. Configurar la IP del servidor en Android (`Config.java`)
Abre `app/src/main/java/com/valenzuela/gestorcreditos/Config.java`:
- **Si pruebas en Emulador de Android Studio:** déjalo tal como está (`SERVIDOR_IP = "10.0.2.2"`).
- **Si pruebas en un teléfono físico por Wi-Fi:** cambia `"10.0.2.2"` por la dirección IPv4 local de tu PC (`ipconfig` en Windows) y asegúrate de que el teléfono y la PC estén en la misma red Wi-Fi.

### 7. Abrir y ejecutar en Android Studio
1. Abre la carpeta `GestorCreditos` en Android Studio y espera a que termine **Gradle Sync**.
2. Ejecuta la app (`Run 'app'`) en tu emulador o dispositivo.

---

## Credenciales de prueba incluidas en `creditos_db.sql`

| Rol | Usuario / Matrícula / Clave | Contraseña |
|---|---|---|
| **Alumno** | `12345` | `admin123` |
| **Tutor (por clave)** | `1212` | `1234` |
| **Tutor (por correo)** | `jony@gmail.com` | `1234` |
