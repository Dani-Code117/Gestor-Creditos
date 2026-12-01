package com.valenzuela.gestorcreditos;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.messaging.FirebaseMessaging;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TutoresActivity extends AppCompatActivity {

    private EditText etClave, etNombre, etTelefono, etCorreo;
    private Button btnGuardar;
    private ListView lvTutores;
    private List<Tutor> listaTutores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutores);

        Toolbar toolbar = findViewById(R.id.toolbarTutores);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        etClave = findViewById(R.id.etClaveTutor);
        etNombre = findViewById(R.id.etNombreTutor);
        etTelefono = findViewById(R.id.etTelefonoTutor);
        etCorreo = findViewById(R.id.etCorreoTutor);
        btnGuardar = findViewById(R.id.btnGuardarTutor);
        lvTutores = findViewById(R.id.lvTutores);

        cargarTutores();

        btnGuardar.setOnClickListener(v -> validarYEnviar());

        // Clic corto: vincular este dispositivo al tutor para recibir notificaciones push
        lvTutores.setOnItemClickListener((parent, view, position, id) -> {
            if (listaTutores != null && position >= 0 && position < listaTutores.size()) {
                Tutor t = listaTutores.get(position);
                confirmarVincularDispositivo(t);
            }
        });

        // Eliminar con clic largo
        lvTutores.setOnItemLongClickListener((parent, view, position, id) -> {
            if (listaTutores != null && position >= 0 && position < listaTutores.size()) {
                Tutor t = listaTutores.get(position);
                eliminarTutor(t.getId());
            }
            return true;
        });
    }

    private void confirmarVincularDispositivo(Tutor tutor) {
        new AlertDialog.Builder(this)
                .setTitle("Notificaciones Push")
                .setMessage("¿Deseas registrar este dispositivo para recibir notificaciones de las actividades de los alumnos del tutor " + tutor.getNombre() + "?")
                .setPositiveButton("Vincular", (dialog, which) -> registrarTokenEnTutor(tutor))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void registrarTokenEnTutor(Tutor tutor) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || task.getResult() == null || task.getResult().isEmpty()) {
                Toast.makeText(this, "No se pudo obtener el token FCM de este dispositivo", Toast.LENGTH_LONG).show();
                return;
            }
            String tokenFCM = task.getResult();
            TokenTutorRequest req = new TokenTutorRequest(tutor.getId(), tokenFCM);
            RetrofitClient.getInstance().getApi().actualizarTokenTutor(req).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(TutoresActivity.this,
                                "Dispositivo vinculado al tutor " + tutor.getNombre(),
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(TutoresActivity.this,
                                "Error al vincular token (HTTP " + response.code() + ")",
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(TutoresActivity.this, "Error de red al guardar token", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    private void validarYEnviar() {
        String clave = etClave.getText().toString().trim();
        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();

        // 1. Validación de campos vacíos
        if (clave.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || correo.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Validación de formato de correo electrónico
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.setError("Correo electrónico inválido");
            etCorreo.requestFocus();
            return;
        }

        // 3. Validación de longitud de teléfono (ej. 10 dígitos)
        if (telefono.length() < 10) {
            etTelefono.setError("El teléfono debe tener al menos 10 dígitos");
            etTelefono.requestFocus();
            return;
        }

        // Si pasa las validaciones, enviar con Retrofit
        Tutor nuevoTutor = new Tutor(clave, nombre, telefono, correo);
        Call<ResponseBody> call = RetrofitClient.getInstance().getApi().crearTutor(nuevoTutor);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String resStr = response.body().string();
                        org.json.JSONObject json = new org.json.JSONObject(resStr);
                        boolean success = json.optBoolean("success", false);
                        String mensaje = json.optString("message", "Sin mensaje");

                        if (success) {
                            Toast.makeText(TutoresActivity.this, "Éxito: " + mensaje, Toast.LENGTH_SHORT).show();
                            limpiarFormulario();
                            cargarTutores();
                        } else {
                            Toast.makeText(TutoresActivity.this, "Error: " + mensaje, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(TutoresActivity.this, "Error al procesar respuesta del servidor", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errBody = "";
                    try {
                        if (response.errorBody() != null) {
                            errBody = response.errorBody().string();
                        }
                    } catch (Exception ignored) {}
                    Toast.makeText(TutoresActivity.this, "Error HTTP " + response.code() + ": " + errBody, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(TutoresActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarTutores() {
        Call<List<Tutor>> call = RetrofitClient.getInstance().getApi().getTutores();
        call.enqueue(new Callback<List<Tutor>>() {
            @Override
            public void onResponse(Call<List<Tutor>> call, Response<List<Tutor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaTutores = response.body();
                    ArrayList<String> nombres = new ArrayList<>();
                    for (Tutor t : listaTutores) {
                        nombres.add(t.getClave() + " - " + t.getNombre() + " (" + t.getCorreo() + ")");
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(TutoresActivity.this, android.R.layout.simple_list_item_1, nombres);
                    lvTutores.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Tutor>> call, Throwable t) {
                Toast.makeText(TutoresActivity.this, "Error al cargar tutores", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void eliminarTutor(int id) {
        Call<ResponseBody> call = RetrofitClient.getInstance().getApi().eliminarTutor(id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String resStr = response.body().string();
                        org.json.JSONObject json = new org.json.JSONObject(resStr);
                        boolean success = json.optBoolean("success", false);
                        String mensaje = json.optString("message", "Sin mensaje");

                        if (success) {
                            Toast.makeText(TutoresActivity.this, "Tutor eliminado", Toast.LENGTH_SHORT).show();
                            cargarTutores();
                        } else {
                            Toast.makeText(TutoresActivity.this, "Error al eliminar: " + mensaje, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(TutoresActivity.this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(TutoresActivity.this, "Error del servidor HTTP " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(TutoresActivity.this, "Error al eliminar: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void limpiarFormulario() {
        etClave.setText("");
        etNombre.setText("");
        etTelefono.setText("");
        etCorreo.setText("");
    }
}