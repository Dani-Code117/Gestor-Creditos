package com.valenzuela.gestorcreditos;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.messaging.FirebaseMessaging;

public class DashboardActivity extends AppCompatActivity {
    private TextView tvBienvenida;
    private BottomNavigationView bottomNavigationView;
    private MaterialCardView cardProgramas, cardTutores, cardTiposActividad, cardSubtiposActividad, cardRegistrarActividad;
    private String matriculaAlumno = "";
    private String nombreAlumno = "";

    private final ActivityResultLauncher<String> permisoNotificaciones =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    concedido -> {
                        if (concedido) {
                            Log.d("FCM_EVENTOS", "Permiso de notificaciones concedido");
                        } else {
                            Toast.makeText(
                                    this,
                                    "Las notificaciones están desactivadas. Puedes habilitarlas en Ajustes.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvBienvenida = findViewById(R.id.tvBienvenida1);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        cardProgramas = findViewById(R.id.cardProgramas);
        cardTutores = findViewById(R.id.cardTutores);
        cardTiposActividad = findViewById(R.id.cardTiposActividad);
        cardSubtiposActividad = findViewById(R.id.cardSubtiposActividad);
        cardRegistrarActividad = findViewById(R.id.cardRegistrarActividad);

        SharedPreferences sesionPrefs = getSharedPreferences("sesion_usuario", MODE_PRIVATE);
        Intent intentRecibido = getIntent();
        if (intentRecibido != null) {
            String matExtra = intentRecibido.getStringExtra("MATRICULA_ALUMNO");
            if (matExtra != null && !matExtra.isEmpty()) {
                matriculaAlumno = matExtra;
            }
            String nomExtra = intentRecibido.getStringExtra("NOMBRE_ALUMNO");
            if (nomExtra != null && !nomExtra.isEmpty()) {
                nombreAlumno = nomExtra;
            }
        }
        if (matriculaAlumno.isEmpty()) {
            matriculaAlumno = sesionPrefs.getString("MATRICULA_ALUMNO", "");
        }
        if (nombreAlumno.isEmpty()) {
            nombreAlumno = sesionPrefs.getString("NOMBRE_ALUMNO", "");
        }
        if (!matriculaAlumno.isEmpty()) {
            sesionPrefs.edit()
                    .putString("MATRICULA_ALUMNO", matriculaAlumno)
                    .putString("NOMBRE_ALUMNO", nombreAlumno)
                    .apply();
        }

        if (!nombreAlumno.isEmpty()) {
            tvBienvenida.setText("Bienvenido, " + nombreAlumno);
        } else if (!matriculaAlumno.isEmpty()) {
            tvBienvenida.setText("Bienvenido, Matrícula: " + matriculaAlumno);
        }

        if (cardProgramas != null) {
            cardProgramas.setOnClickListener(v -> startActivity(new Intent(this, ProgramasActivity.class)));
        }
        if (cardTutores != null) {
            cardTutores.setOnClickListener(v -> startActivity(new Intent(this, TutoresActivity.class)));
        }
        if (cardTiposActividad != null) {
            cardTiposActividad.setOnClickListener(v -> startActivity(new Intent(this, ActividadesTipoActivity.class)));
        }
        if (cardSubtiposActividad != null) {
            cardSubtiposActividad.setOnClickListener(v -> startActivity(new Intent(this, ActividadesSubtipoActivity.class)));
        }

        if (cardRegistrarActividad != null) {
            cardRegistrarActividad.setOnClickListener(v -> {
                Intent intent = new Intent(this, RegistroActividadesActivity.class);
                intent.putExtra("MATRICULA_ALUMNO", matriculaAlumno);
                intent.putExtra("NOMBRE_ALUMNO", nombreAlumno);
                startActivity(intent);
            });
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_programas) {
                startActivity(new Intent(this, ProgramasActivity.class));
                return true;
            } else if (itemId == R.id.menu_usuarios) {
                startActivity(new Intent(this, UsuariosActivity.class));
                return true;
            } else if (itemId == R.id.menu_logout) {
                sesionPrefs.edit().clear().apply();
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            }
            return false;
        });

        configurarFirebaseMessaging();
    }

    private void configurarFirebaseMessaging() {
        NotificacionesFirebase.crearCanal(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                        this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            SharedPreferences preferencias =
                    getSharedPreferences("firebase_messaging", MODE_PRIVATE);
            boolean solicitado = preferencias.getBoolean(
                    "permiso_solicitado", false
            );

            if (!solicitado) {
                preferencias.edit()
                        .putBoolean("permiso_solicitado", true).apply();
                permisoNotificaciones.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                );
            }
        }

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.e("FCM_EVENTOS",
                                "No se pudo obtener el token FCM",
                                task.getException());
                        return;
                    }

                    String token = task.getResult();
                    getSharedPreferences("firebase_messaging", MODE_PRIVATE)
                            .edit().putString("token_actual", token).apply();
                    Log.d("FCM_TOKEN", token);
                });
    }
}
