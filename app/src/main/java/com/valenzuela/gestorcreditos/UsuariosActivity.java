package com.valenzuela.gestorcreditos;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsuariosActivity extends AppCompatActivity {

    private EditText etMatricula, etPassword, etNombre;
    private Spinner spinnerTutor;
    private Button btnGuardarLocal, btnSincronizar;
    private ListView lvUsuarios;

    private DatabaseHelper dbHelper;
    private List<Usuario> listaUsuarios;
    private List<Tutor> listaTutores;

    // Utiliza la URL de la API desde Config
    private static final String URL_SYNC = Config.BASE_URL_API + "sincronizar_usuario.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);

        Toolbar toolbar = findViewById(R.id.toolbarUsuarios);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        dbHelper = new DatabaseHelper(this);
        dbHelper.cargarDatosDePruebaSiEstaVacia();

        etMatricula = findViewById(R.id.etMatriculaUser);
        etPassword = findViewById(R.id.etPasswordUser);
        etNombre = findViewById(R.id.etNombreUser);
        spinnerTutor = findViewById(R.id.spinnerTutorAsignado);
        btnGuardarLocal = findViewById(R.id.btnGuardarLocal);
        btnSincronizar = findViewById(R.id.btnSincronizar);
        lvUsuarios = findViewById(R.id.lvUsuarios);

        cargarTutoresEnSpinner();

        // Cargar lista inicial desde SQLite
        cargarUsuariosLocales();

        // Guardar Localmente en SQLite
        btnGuardarLocal.setOnClickListener(v -> {
            String mat = etMatricula.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String nom = etNombre.getText().toString().trim();

            Tutor tutorSeleccionado = (Tutor) spinnerTutor.getSelectedItem();
            if (mat.isEmpty() || pass.isEmpty() || nom.isEmpty() || tutorSeleccionado == null) {
                Toast.makeText(this, "Por favor llena todos los campos y asigna un tutor", Toast.LENGTH_SHORT).show();
                return;
            }

            int idTutor = tutorSeleccionado.getId();
            boolean insertado = dbHelper.insertarUsuario(mat, pass, nom, idTutor, 0); // 0 = Pendiente
            if (insertado) {
                Toast.makeText(this, "Guardado localmente en SQLite", Toast.LENGTH_SHORT).show();
                limpiarCampos();
                cargarUsuariosLocales();

                // Intento automático de sincronización si hay red
                if (NetworkUtils.hayConexionInternet(this)) {
                    sincronizarPendientes();
                }
            } else {
                Toast.makeText(this, "Error al guardar localmente", Toast.LENGTH_SHORT).show();
            }
        });

        // Botón Manual de Sincronización
        btnSincronizar.setOnClickListener(v -> {
            if (NetworkUtils.hayConexionInternet(this)) {
                sincronizarPendientes();
            } else {
                Toast.makeText(this, "Sin conexión a Internet. Se sincronizará más tarde.", Toast.LENGTH_LONG).show();
            }
        });

        // Eliminar con Clic Largo
        lvUsuarios.setOnItemLongClickListener((parent, view, position, id) -> {
            Usuario u = listaUsuarios.get(position);
            dbHelper.eliminarUsuario(u.getId());
            Toast.makeText(this, "Usuario eliminado de SQLite", Toast.LENGTH_SHORT).show();
            cargarUsuariosLocales();
            return true;
        });
    }

    private void cargarTutoresEnSpinner() {
        RetrofitClient.getInstance().getApi().getTutores().enqueue(new Callback<List<Tutor>>() {
            @Override
            public void onResponse(Call<List<Tutor>> call, Response<List<Tutor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaTutores = response.body();
                    ArrayAdapter<Tutor> adapter = new ArrayAdapter<>(
                            UsuariosActivity.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            listaTutores
                    );
                    spinnerTutor.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Tutor>> call, Throwable t) {
                Toast.makeText(UsuariosActivity.this, "Error cargando tutores", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    private void cargarUsuariosLocales() {
        listaUsuarios = dbHelper.obtenerTodosUsuarios();
        ArrayList<String> visualizacion = new ArrayList<>();

        for (Usuario u : listaUsuarios) {
            String estado = (u.getSincronizado() == 1) ? " [Sincronizado ✅]" : " [Pendiente ⏳]";
            visualizacion.add(u.getMatricula() + " - " + u.getNombre() + estado);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, visualizacion);
        lvUsuarios.setAdapter(adapter);
    }

    private void sincronizarPendientes() {
        List<Usuario> pendientes = dbHelper.obtenerUsuariosPendientes();

        if (pendientes.isEmpty()) {
            Toast.makeText(this, "No hay registros pendientes por sincronizar", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestQueue queue = Volley.newRequestQueue(this);

        for (Usuario u : pendientes) {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_SYNC,
                    response -> {
                        String jsonText = response != null ? response.trim() : "";
                        if (jsonText.startsWith("\uFEFF")) {
                            jsonText = jsonText.substring(1);
                        }
                        try {
                            JSONObject json = new JSONObject(jsonText);
                            if (json.getBoolean("success")) {
                                dbHelper.marcarComoSincronizado(u.getId());
                                cargarUsuariosLocales();
                                Toast.makeText(this, "Sincronizado: " + u.getNombre(), Toast.LENGTH_SHORT).show();
                            } else {
                                String msg = json.optString("message", "Error en servidor PHP");
                                Toast.makeText(this, "Respuesta PHP: " + msg, Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            android.util.Log.e("UsuariosActivity", "Error al parsear JSON: " + response, e);
                            Toast.makeText(this, "Error de formato en respuesta PHP (Revisa Logcat)", Toast.LENGTH_LONG).show();
                        }
                    },
                    error -> {
                        String errorDetalle = "Error de conexión con el servidor";
                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            errorDetalle = "Error del servidor (HTTP " + statusCode + ")";
                            if (error.networkResponse.data != null) {
                                String body = new String(error.networkResponse.data, java.nio.charset.StandardCharsets.UTF_8);
                                android.util.Log.e("UsuariosActivity", "Cuerpo del error PHP (HTTP " + statusCode + "): " + body);
                            }
                        } else if (error.getMessage() != null) {
                            errorDetalle = "Error: " + error.getMessage();
                        }
                        android.util.Log.e("UsuariosActivity", "Error Volley intentando conectar a: " + URL_SYNC, error);
                        Toast.makeText(this, errorDetalle + ". URL: " + URL_SYNC, Toast.LENGTH_LONG).show();
                    }) {

                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("matricula", u.getMatricula());
                    params.put("password", u.getPassword());
                    params.put("nombre", u.getNombre());
                    params.put("id_tutor", String.valueOf(u.getId_tutor()));
                    return params;
                }
            };

            queue.add(stringRequest);
        }
    }

    private void limpiarCampos() {
        etMatricula.setText("");
        etPassword.setText("");
        etNombre.setText("");
    }
}
