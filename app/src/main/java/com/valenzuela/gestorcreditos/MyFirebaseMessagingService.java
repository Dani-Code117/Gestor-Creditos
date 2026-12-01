package com.valenzuela.gestorcreditos;

import android.content.SharedPreferences;
import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        getSharedPreferences("firebase_messaging", MODE_PRIVATE)
                .edit().putString("token_actual", token).apply();
        Log.d("FCM_TOKEN", token);

        SharedPreferences sesion = getSharedPreferences("sesion_usuario", MODE_PRIVATE);
        String rol = sesion.getString("TIPO_USUARIO", sesion.getString("ROL_USUARIO", ""));
        int idTutor = sesion.getInt("ID_TUTOR", 0);
        if ("tutor".equalsIgnoreCase(rol) && idTutor > 0) {
            TokenTutorRequest req = new TokenTutorRequest(idTutor, token);
            RetrofitClient.getInstance().getApi().actualizarTokenTutor(req)
                    .enqueue(new Callback<>() {
                        @Override
                        public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                            Log.d("FCM_EVENTOS", "Nuevo token de tutor sincronizado: HTTP " + response.code());
                        }

                        @Override
                        public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                            Log.e("FCM_EVENTOS", "Error sincronizando nuevo token de tutor", t);
                        }
                    });
        }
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
