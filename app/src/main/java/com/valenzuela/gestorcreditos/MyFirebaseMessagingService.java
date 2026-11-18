package com.valenzuela.gestorcreditos;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        getSharedPreferences("firebase_messaging", MODE_PRIVATE)
                .edit().putString("token_actual", token).apply();
        Log.d("FCM_TOKEN", token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        String titulo = null;
        String mensaje = null;
        RemoteMessage.Notification notificacion = remoteMessage.getNotification();

        if (notificacion != null) {
            titulo = notificacion.getTitle();
            mensaje = notificacion.getBody();
        } else if (!remoteMessage.getData().isEmpty()) {
            titulo = remoteMessage.getData().get("titulo");
            mensaje = remoteMessage.getData().get("mensaje");
        }

        if (titulo == null && mensaje == null) return;
        if (titulo == null || titulo.trim().isEmpty()) {
            titulo = "Gestor de Créditos";
        }
        if (mensaje == null) mensaje = "";

        Log.d("FCM_EVENTOS", "Mensaje recibido por el servicio");
        NotificacionesFirebase.mostrar(this, titulo, mensaje);
    }
}
