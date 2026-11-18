package com.valenzuela.gestorcreditos;

import android.app.Application;
import com.google.android.material.color.DynamicColors;

public class GestorCreditosApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Habilitar los colores dinámicos de Material 3 en toda la app
        DynamicColors.applyToActivitiesIfAvailable(this);
        NotificacionesFirebase.crearCanal(this);
    }
}
