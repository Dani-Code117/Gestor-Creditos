package com.valenzuela.gestorcreditos;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

public final class NotificacionesFirebase {
    public static final String CHANNEL_ID = "gestor_creditos_avisos";

    private NotificacionesFirebase() { }

    public static void crearCanal(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);
            if (manager == null) return;

            NotificationChannel canal = new NotificationChannel(
                    CHANNEL_ID,
                    "Avisos de Gestor de Créditos",
                    NotificationManager.IMPORTANCE_HIGH
            );
            canal.setDescription(
                    "Notificaciones sobre actividades y avisos del sistema"
            );
            manager.createNotificationChannel(canal);
        }
    }

    public static void mostrar(Context context, String titulo, String mensaje) {
        crearCanal(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManager manager =
                context.getSystemService(NotificationManager.class);
        if (manager == null || !manager.areNotificationsEnabled()) return;

        Intent abrirAplicacion = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());
        if (abrirAplicacion == null) return;

        abrirAplicacion.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK
        );
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, abrirAplicacion,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder notificacion =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_school)
                        .setContentTitle(titulo)
                        .setContentText(mensaje)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(mensaje))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        int id = (int) (System.currentTimeMillis() & 0x7fffffff);
        manager.notify(id, notificacion.build());
    }
}
