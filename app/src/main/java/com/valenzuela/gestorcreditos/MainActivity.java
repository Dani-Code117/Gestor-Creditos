package com.valenzuela.gestorcreditos;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivityLogin";
    private EditText etUsuario;
    private EditText etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String usuario = etUsuario.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (usuario.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show();
                } else {
                    validarLoginServidor(usuario, password);
                }
            }
        });
    }

    private void validarLoginServidor(final String matricula, final String password) {
        btnLogin.setEnabled(false);
        Toast.makeText(this, "Conectando con el servidor...", Toast.LENGTH_SHORT).show();

        // Cola de peticiones de Volley
        RequestQueue queue = Volley.newRequestQueue(this);

        // Petición POST a la URL configurada en Config
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Config.URL_LOGIN,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        btnLogin.setEnabled(true);
                        Log.d(TAG, "Respuesta del servidor: " + response);

                        String jsonText = response != null ? response.trim() : "";
                        if (jsonText.startsWith("\uFEFF")) {
                            jsonText = jsonText.substring(1);
                        }

                        try {
                            JSONObject jsonObject = new JSONObject(jsonText);
                            boolean success = jsonObject.getBoolean("success");

                            if (success) {
                                String nombreUsuario = jsonObject.optString("nombre", "Usuario");
                                String tipoUsuario = jsonObject.optString("tipo_usuario",
                                        jsonObject.optString("rol", "alumno"));
                                int idTutor = jsonObject.optInt("id_tutor", 0);

                                Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                                intent.putExtra("TIPO_USUARIO", tipoUsuario);
                                intent.putExtra("ROL_USUARIO", tipoUsuario);

                                if ("tutor".equalsIgnoreCase(tipoUsuario)) {
                                    String nombreTutor = jsonObject.optString("nombre", "Tutor");
                                    getSharedPreferences("sesion_usuario", MODE_PRIVATE)
                                            .edit()
                                            .putString("TIPO_USUARIO", "tutor")
                                            .putString("ROL_USUARIO", "tutor")
                                            .putInt("ID_TUTOR", idTutor)
                                            .putString("NOMBRE_TUTOR", nombreTutor)
                                            .putString("NOMBRE_ALUMNO", nombreTutor)
                                            .remove("MATRICULA_ALUMNO")
                                            .apply();

                                    intent.putExtra("ID_TUTOR", idTutor);
                                    intent.putExtra("NOMBRE_TUTOR", nombreTutor);
                                    intent.putExtra("NOMBRE_ALUMNO", nombreTutor);
                                } else {
                                    String matAlumno = jsonObject.optString("matricula", matricula);
                                    getSharedPreferences("sesion_usuario", MODE_PRIVATE)
                                            .edit()
                                            .putString("TIPO_USUARIO", "alumno")
                                            .putString("ROL_USUARIO", "alumno")
                                            .putString("MATRICULA_ALUMNO", matAlumno)
                                            .putString("NOMBRE_ALUMNO", nombreUsuario)
                                            .putInt("ID_TUTOR", idTutor)
                                            .remove("NOMBRE_TUTOR")
                                            .apply();

                                    intent.putExtra("MATRICULA_ALUMNO", matAlumno);
                                    intent.putExtra("NOMBRE_ALUMNO", nombreUsuario);
                                    intent.putExtra("ID_TUTOR", idTutor);
                                }

                                startActivity(intent);
                                finish();
                            } else {
                                String errorMsg = jsonObject.optString("message", "Credenciales incorrectas");
                                Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e(TAG, "Error parseando JSON. Respuesta recibida: " + jsonText, e);
                            Toast.makeText(MainActivity.this, 
                                    "Error en respuesta PHP (JSON inválido). Revisa Logcat.", 
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        btnLogin.setEnabled(true);
                        String mensajeError;

                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            mensajeError = "Error del servidor HTTP " + statusCode;
                            if (error.networkResponse.data != null) {
                                String body = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                                Log.e(TAG, "Cuerpo de respuesta de error HTTP " + statusCode + ": " + body);
                            }
                        } else if (error.getMessage() != null && !error.getMessage().isEmpty()) {
                            mensajeError = "Error de red: " + error.getMessage();
                        } else {
                            String errorType = error.getClass().getSimpleName();
                            String causeMsg = (error.getCause() != null && error.getCause().getMessage() != null) 
                                    ? error.getCause().getMessage() : "";
                            mensajeError = "Error de conexión (" + errorType + (!causeMsg.isEmpty() ? ": " + causeMsg : "") + ")";
                        }

                        Log.e(TAG, "Error Volley: ", error);
                        Toast.makeText(MainActivity.this, mensajeError, Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("matricula", matricula);
                params.put("password", password);
                return params;
            }
        };

        // Aumentar el tiempo de espera (Timeout) a 10 segundos
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        queue.add(stringRequest);
    }
}