package com.valenzuela.gestorcreditos;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroActividadesActivity extends AppCompatActivity {
    private TextView tvAlumnoActual;
    private Spinner spinnerTipo, spinnerSubtipo;
    private EditText etFecha, etHoras, etDescripcion;
    private Button btnRegistrar;
    private LinearLayout llMisActividades;

    private List<ActividadTipo> listaTiposGlobal;
    private List<ActividadSubtipo> listaSubtiposGlobal;
    private List<ActividadSubtipo> listaSubtiposFiltrados;

    private DatabaseHelper dbHelper;
    private String matriculaAlumno = "";
    private String nombreAlumno = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_actividades);

        Toolbar toolbar = findViewById(R.id.toolbarRegistro);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Registrar Mis Actividades");
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        dbHelper = new DatabaseHelper(this);

        // Recuperar matrícula y nombre desde Intent o SharedPreferences
        SharedPreferences sesionPrefs = getSharedPreferences("sesion_usuario", MODE_PRIVATE);
        if (getIntent() != null) {
            String matExtra = getIntent().getStringExtra("MATRICULA_ALUMNO");
            if (matExtra != null && !matExtra.isEmpty()) {
                matriculaAlumno = matExtra;
            }
            String nomExtra = getIntent().getStringExtra("NOMBRE_ALUMNO");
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

        tvAlumnoActual = findViewById(R.id.tvAlumnoActual);
        spinnerTipo = findViewById(R.id.spinnerTipo);
        spinnerSubtipo = findViewById(R.id.spinnerSubtipo);
        etFecha = findViewById(R.id.etFecha);
        etHoras = findViewById(R.id.etHoras);
        etDescripcion = findViewById(R.id.etDescripcion);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        llMisActividades = findViewById(R.id.llMisActividades);

        if (matriculaAlumno.isEmpty()) {
            tvAlumnoActual.setText("Alumno: Sin sesión activa (inicie sesión primero)");
            btnRegistrar.setEnabled(false);
        } else if (!nombreAlumno.isEmpty()) {
            tvAlumnoActual.setText("Alumno: " + nombreAlumno + " (Matrícula: " + matriculaAlumno + ")");
        } else {
            tvAlumnoActual.setText("Alumno - Matrícula: " + matriculaAlumno);
        }

        listaSubtiposFiltrados = new ArrayList<>();

        etFecha.setOnClickListener(v -> mostrarSelectorFecha());

        cargarTiposYSubtipos();

        spinnerTipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (listaTiposGlobal != null && !listaTiposGlobal.isEmpty() && position < listaTiposGlobal.size()) {
                    int idTipoSeleccionado = listaTiposGlobal.get(position).getId();
                    filtrarSubtipos(idTipoSeleccionado);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnRegistrar.setOnClickListener(v -> validarFormularioYRegistrar());

        if (!matriculaAlumno.isEmpty()) {
            if (NetworkUtils.hayConexionInternet(this)) {
                sincronizarPendientes();
            }
            cargarMisActividades();
        }
    }

    private void mostrarSelectorFecha() {
        Calendar cal = Calendar.getInstance();
        String fechaActual = etFecha.getText().toString().trim();
        if (fechaActual.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            String[] partes = fechaActual.split("-");
            cal.set(
                    Integer.parseInt(partes[0]),
                    Integer.parseInt(partes[1]) - 1,
                    Integer.parseInt(partes[2])
            );
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String fechaFormateada = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etFecha.setText(fechaFormateada);
                    etFecha.setError(null);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void cargarTiposYSubtipos() {
        RetrofitClient.getInstance().getApi().getTipos().enqueue(new Callback<List<ActividadTipo>>() {
            @Override
            public void onResponse(Call<List<ActividadTipo>> call, Response<List<ActividadTipo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaTiposGlobal = response.body();
                    ArrayAdapter<ActividadTipo> adapter = new ArrayAdapter<>(
                            RegistroActividadesActivity.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            listaTiposGlobal
                    );
                    spinnerTipo.setAdapter(adapter);

                    if (listaSubtiposGlobal != null && !listaSubtiposGlobal.isEmpty()) {
                        int pos = spinnerTipo.getSelectedItemPosition();
                        if (pos >= 0 && pos < listaTiposGlobal.size()) {
                            filtrarSubtipos(listaTiposGlobal.get(pos).getId());
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<List<ActividadTipo>> call, Throwable t) {
                Toast.makeText(RegistroActividadesActivity.this, "Error al cargar tipos de actividad", Toast.LENGTH_SHORT).show();
            }
        });

        RetrofitClient.getInstance().getApi().getSubtipos().enqueue(new Callback<List<ActividadSubtipo>>() {
            @Override
            public void onResponse(Call<List<ActividadSubtipo>> call, Response<List<ActividadSubtipo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaSubtiposGlobal = response.body();
                    if (listaTiposGlobal != null && !listaTiposGlobal.isEmpty()) {
                        int pos = spinnerTipo.getSelectedItemPosition();
                        if (pos >= 0 && pos < listaTiposGlobal.size()) {
                            filtrarSubtipos(listaTiposGlobal.get(pos).getId());
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<List<ActividadSubtipo>> call, Throwable t) {
                Toast.makeText(RegistroActividadesActivity.this, "Error al cargar subtipos de actividad", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarSubtipos(int idTipoPadre) {
        if (listaSubtiposGlobal == null) return;
        listaSubtiposFiltrados.clear();
        ArrayList<String> nombresMostrar = new ArrayList<>();

        for (ActividadSubtipo sub : listaSubtiposGlobal) {
            if (sub.getId_tipo() == idTipoPadre) {
                listaSubtiposFiltrados.add(sub);
                nombresMostrar.add(sub.getNombre_subtipo() + " (" + sub.getCreditos() + " hrs)");
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, nombresMostrar);
        spinnerSubtipo.setAdapter(adapter);
    }

    private void validarFormularioYRegistrar() {
        if (matriculaAlumno.isEmpty()) {
            Toast.makeText(this, "No se identificó al alumno. Inicie sesión nuevamente.", Toast.LENGTH_LONG).show();
            return;
        }

        if (spinnerSubtipo.getSelectedItem() == null || listaSubtiposFiltrados.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar un subtipo de actividad válido", Toast.LENGTH_SHORT).show();
            return;
        }

        String fecha = etFecha.getText().toString().trim();
        String horasStr = etHoras.getText().toString().trim();
        String desc = etDescripcion.getText().toString().trim();

        if (fecha.isEmpty() || horasStr.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Debe llenar todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!fecha.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            etFecha.setError("Use formato YYYY-MM-DD");
            etFecha.requestFocus();
            return;
        }

        int posicionSeleccionada = spinnerSubtipo.getSelectedItemPosition();
        if (posicionSeleccionada < 0 || posicionSeleccionada >= listaSubtiposFiltrados.size()) {
            Toast.makeText(this, "Selección inválida de subtipo", Toast.LENGTH_SHORT).show();
            return;
        }

        ActividadSubtipo subtipoElegido = listaSubtiposFiltrados.get(posicionSeleccionada);
        int horasIngresadas;
        try {
            horasIngresadas = Integer.parseInt(horasStr);
        } catch (NumberFormatException e) {
            etHoras.setError("Ingrese un número válido de horas");
            return;
        }
        int horasBaseSubtipo = subtipoElegido.getCreditos();

        if (horasIngresadas != horasBaseSubtipo) {
            etHoras.setError("Error: Debe capturar exactamente " + horasBaseSubtipo + " horas.");
            etHoras.requestFocus();
            Toast.makeText(this, "Las horas ingresadas no coinciden con las horas oficiales de la actividad.", Toast.LENGTH_LONG).show();
            return;
        }

        MovimientoActividad mov = new MovimientoActividad(
                matriculaAlumno,
                subtipoElegido.getId(),
                subtipoElegido.getNombre_subtipo(),
                fecha,
                horasIngresadas,
                desc,
                0
        );

        btnRegistrar.setEnabled(false);

        RetrofitClient.getInstance().getApi().registrarMovimiento(mov).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isFinishing() || isDestroyed()) return;
                btnRegistrar.setEnabled(true);

                boolean exito = false;
                String mensaje = "";

                try (ResponseBody body = response.isSuccessful() ? response.body() : response.errorBody()) {
                    if (body != null) {
                        String raw = body.string().trim();
                        if (!raw.isEmpty()) {
                            JSONObject json = new JSONObject(raw);
                            exito = json.optBoolean("success", response.isSuccessful());
                            mensaje = json.optString("message", "");
                        }
                    }
                } catch (Exception e) {
                    exito = response.isSuccessful();
                }

                if (response.isSuccessful() && exito) {
                    dbHelper.insertarMovimiento(
                            matriculaAlumno,
                            subtipoElegido.getId(),
                            subtipoElegido.getNombre_subtipo(),
                            fecha,
                            horasIngresadas,
                            desc,
                            1
                    );
                    Toast.makeText(
                            RegistroActividadesActivity.this,
                            !mensaje.isEmpty() ? mensaje : "Actividad registrada con éxito",
                            Toast.LENGTH_SHORT
                    ).show();
                    limpiarFormulario();
                    cargarMisActividades();
                } else {
                    String err = !mensaje.isEmpty() ? mensaje : "Error al guardar en el servidor (HTTP " + response.code() + ")";
                    Toast.makeText(RegistroActividadesActivity.this, err, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                btnRegistrar.setEnabled(true);

                // Guardar localmente como pendiente para sincronizar cuando haya conexión
                long localId = dbHelper.insertarMovimiento(
                        matriculaAlumno,
                        subtipoElegido.getId(),
                        subtipoElegido.getNombre_subtipo(),
                        fecha,
                        horasIngresadas,
                        desc,
                        0
                );
                if (localId != -1) {
                    Toast.makeText(
                            RegistroActividadesActivity.this,
                            "Sin conexión: actividad guardada localmente (pendiente de sincronizar)",
                            Toast.LENGTH_LONG
                    ).show();
                    limpiarFormulario();
                    cargarMisActividades();
                } else {
                    Toast.makeText(RegistroActividadesActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void sincronizarPendientes() {
        List<MovimientoActividad> pendientes = dbHelper.obtenerMovimientosPendientes(matriculaAlumno);
        for (MovimientoActividad mov : pendientes) {
            RetrofitClient.getInstance().getApi().registrarMovimiento(mov).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (isFinishing() || isDestroyed()) return;
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            JSONObject json = new JSONObject(response.body().string().trim());
                            if (json.optBoolean("success", false)) {
                                dbHelper.marcarMovimientoSincronizado(mov.getId());
                                cargarMisActividades();
                            }
                        } catch (Exception ignored) {}
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {}
            });
        }
    }

    private void cargarMisActividades() {
        if (matriculaAlumno.isEmpty()) return;

        RetrofitClient.getInstance().getApi().getMovimientos(matriculaAlumno).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<MovimientoActividad>> call, Response<List<MovimientoActividad>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null) {
                    List<MovimientoActividad> combinada = new ArrayList<>();
                    List<MovimientoActividad> pendientesLocales = dbHelper.obtenerMovimientosPendientes(matriculaAlumno);
                    combinada.addAll(pendientesLocales);
                    for (MovimientoActividad item : response.body()) {
                        item.setSincronizado(1);
                        combinada.add(item);
                    }
                    mostrarListaActividades(combinada);
                } else {
                    mostrarListaActividades(dbHelper.obtenerMovimientosPorMatricula(matriculaAlumno));
                }
            }

            @Override
            public void onFailure(Call<List<MovimientoActividad>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                mostrarListaActividades(dbHelper.obtenerMovimientosPorMatricula(matriculaAlumno));
            }
        });
    }

    private void mostrarListaActividades(List<MovimientoActividad> actividades) {
        llMisActividades.removeAllViews();

        if (actividades == null || actividades.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("No tienes actividades registradas aún.");
            tvVacio.setPadding(8, 16, 8, 16);
            llMisActividades.addView(tvVacio);
            return;
        }

        for (MovimientoActividad act : actividades) {
            TextView tvItem = new TextView(this);
            String estado = act.getSincronizado() == 0 ? " [Pendiente]" : "";
            String subtipo = act.getNombre_subtipo() != null && !act.getNombre_subtipo().isEmpty()
                    ? act.getNombre_subtipo()
                    : "Subtipo #" + act.getId_subtipo();

            tvItem.setText("• " + subtipo + " (" + act.getHoras() + " hrs) - " + act.getFecha()
                    + "\n  " + act.getDescripcion() + estado);
            tvItem.setPadding(16, 16, 16, 16);
            tvItem.setBackgroundColor(Color.parseColor("#F5F5F5"));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 12);
            tvItem.setLayoutParams(params);
            llMisActividades.addView(tvItem);
        }
    }

    private void limpiarFormulario() {
        etFecha.setText("");
        etHoras.setText("");
        etDescripcion.setText("");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
