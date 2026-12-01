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
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {
    private TextView tvBienvenida;
    private BottomNavigationView bottomNavigationView;
    private MaterialCardView cardProgramas, cardTutores, cardTiposActividad, cardSubtiposActividad, cardRegistrarActividad;
    private String matriculaAlumno = "";
    private String nombreAlumno = "";
    private String rolUsuario = "alumno";
    private int idTutor = 0;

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
        boolean vieneDeLogin = intentRecibido != null &&
                (intentRecibido.hasExtra("TIPO_USUARIO") || intentRecibido.hasExtra("ROL_USUARIO"));

        if (vieneDeLogin) {
            String tipoExtra = intentRecibido.getStringExtra("TIPO_USUARIO");
            if (tipoExtra == null || tipoExtra.isEmpty()) {
                tipoExtra = intentRecibido.getStringExtra("ROL_USUARIO");
            }
            rolUsuario = (tipoExtra != null && !tipoExtra.isEmpty()) ? tipoExtra : "alumno";
            idTutor = intentRecibido.getIntExtra("ID_TUTOR", 0);

            if ("tutor".equalsIgnoreCase(rolUsuario)) {
                String nomTutor = intentRecibido.getStringExtra("NOMBRE_TUTOR");
                if (nomTutor == null || nomTutor.isEmpty()) {
                    nomTutor = intentRecibido.getStringExtra("NOMBRE_ALUMNO");
                }
                nombreAlumno = nomTutor != null ? nomTutor : "Tutor";
                matriculaAlumno = "";
            } else {
                String matExtra = intentRecibido.getStringExtra("MATRICULA_ALUMNO");
                String nomExtra = intentRecibido.getStringExtra("NOMBRE_ALUMNO");
                matriculaAlumno = matExtra != null ? matExtra : "";
                nombreAlumno = nomExtra != null ? nomExtra : "";
            }
        } else {
            rolUsuario = sesionPrefs.getString("TIPO_USUARIO",
                    sesionPrefs.getString("ROL_USUARIO", "alumno"));
            idTutor = sesionPrefs.getInt("ID_TUTOR", 0);
            if ("tutor".equalsIgnoreCase(rolUsuario)) {
                nombreAlumno = sesionPrefs.getString("NOMBRE_TUTOR",
                        sesionPrefs.getString("NOMBRE_ALUMNO", "Tutor"));
                matriculaAlumno = "";
            } else {
                matriculaAlumno = sesionPrefs.getString("MATRICULA_ALUMNO", "");
                nombreAlumno = sesionPrefs.getString("NOMBRE_ALUMNO", "");
            }
        }

        SharedPreferences.Editor editor = sesionPrefs.edit()
                .putString("TIPO_USUARIO", rolUsuario)
                .putString("ROL_USUARIO", rolUsuario)
                .putInt("ID_TUTOR", idTutor);
        if ("tutor".equalsIgnoreCase(rolUsuario)) {
            editor.putString("NOMBRE_TUTOR", nombreAlumno)
                    .putString("NOMBRE_ALUMNO", nombreAlumno)
                    .remove("MATRICULA_ALUMNO");
        } else if (!matriculaAlumno.isEmpty()) {
            editor.putString("MATRICULA_ALUMNO", matriculaAlumno)
                    .putString("NOMBRE_ALUMNO", nombreAlumno)
                    .remove("NOMBRE_TUTOR");
        }
        editor.apply();

        if ("tutor".equalsIgnoreCase(rolUsuario) && !nombreAlumno.isEmpty()) {
            tvBienvenida.setText("Bienvenido, Tutor " + nombreAlumno);
        } else if (!nombreAlumno.isEmpty()) {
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
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        if ("tutor".equalsIgnoreCase(rolUsuario) && idTutor > 0) {
            obtenerYGuardarTokenTutor(idTutor);
        } else {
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

    private void obtenerYGuardarTokenTutor(int idTutorActual) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("FCM_TOKEN", "Error al obtener el token FCM", task.getException());
                        return;
                    }

                    String tokenFCM = task.getResult();
                    if (tokenFCM == null || tokenFCM.isEmpty()) return;

                    getSharedPreferences("firebase_messaging", MODE_PRIVATE)
                            .edit().putString("token_actual", tokenFCM).apply();
                    Log.d("FCM_TOKEN", tokenFCM);

                    TokenTutorRequest req = new TokenTutorRequest(idTutorActual, tokenFCM);
                    RetrofitClient.getInstance().getApi().actualizarTokenTutor(req)
                            .enqueue(new Callback<>() {
                                @Override
                                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                    if (isFinishing() || isDestroyed()) return;
                                    if (response.isSuccessful()) {
                                        Log.d("FCM_EVENTOS", "Token FCM del tutor actualizado en el servidor");
                                        Toast.makeText(
                                                DashboardActivity.this,
                                                "Notificaciones de tutor activadas",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    } else {
                                        Log.w("FCM_EVENTOS", "No se pudo guardar token del tutor. HTTP " + response.code());
                                    }
                                }

                                @Override
                                public void onFailure(Call<ResponseBody> call, Throwable t) {
                                    Log.e("FCM_TOKEN", "Error al guardar token del tutor: " + t.getMessage(), t);
                                }
                            });
                });
    }
}
