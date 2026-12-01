package com.valenzuela.gestorcreditos;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.os.BundleCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroActividadesActivity extends AppCompatActivity {
    private static final int MAX_IMAGE_DIMENSION = 1024;

    private TextView tvAlumnoActual;
    private Spinner spinnerTipo, spinnerSubtipo;
    private EditText etFecha, etHoras, etDescripcion;
    private ImageView imgEvidencia;
    private Button btnCamara, btnGaleria, btnUbicacion, btnRegistrar;
    private TextView tvUbicacion;
    private LinearLayout llMisActividades;

    private List<ActividadTipo> listaTiposGlobal;
    private List<ActividadSubtipo> listaSubtiposGlobal;
    private List<ActividadSubtipo> listaSubtiposFiltrados;

    private DatabaseHelper dbHelper;
    private String matriculaAlumno = "";
    private String nombreAlumno = "";
    private String fotoBase64 = "";
    private String ubicacionGPS = "";

    private FusedLocationProviderClient fusedLocationClient;
    private CancellationTokenSource locationCancellationTokenSource;
    private final ExecutorService imageExecutor = Executors.newSingleThreadExecutor();

    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<String[]> locationPermissionLauncher;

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
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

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
        imgEvidencia = findViewById(R.id.imgPrevisualizacionEvidencia);
        btnCamara = findViewById(R.id.btnTomarFoto);
        btnGaleria = findViewById(R.id.btnAbrirGaleria);
        btnUbicacion = findViewById(R.id.btnObtenerUbicacion);
        tvUbicacion = findViewById(R.id.tvUbicacionCapturada);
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

        configurarActivityResultLaunchers();

        etFecha.setOnClickListener(v -> mostrarSelectorFecha());
        btnCamara.setOnClickListener(v -> abrirCamara());
        btnGaleria.setOnClickListener(v -> abrirGaleria());
        btnUbicacion.setOnClickListener(v -> obtenerUbicacionGPS());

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

    private void configurarActivityResultLaunchers() {
        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        lanzarIntentCamara();
                    } else {
                        Toast.makeText(this, "Se requiere permiso de cámara para tomar fotografías", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                permissions -> {
                    Boolean fineGranted = permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                    Boolean coarseGranted = permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                    if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                        solicitarCoordenadasGPS();
                    } else {
                        Toast.makeText(this, "Se requiere permiso de ubicación para obtener el GPS", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getExtras() != null) {
                        Bitmap photo = BundleCompat.getParcelable(result.getData().getExtras(), "data", Bitmap.class);
                        if (photo != null) {
                            imgEvidencia.setImageBitmap(photo);
                            imageExecutor.execute(() -> {
                                String base64 = convertirBitmapABase64(photo);
                                runOnUiThread(() -> {
                                    if (isFinishing() || isDestroyed()) return;
                                    fotoBase64 = base64;
                                    Toast.makeText(this, "Evidencia fotográfica capturada", Toast.LENGTH_SHORT).show();
                                });
                            });
                        }
                    }
                }
        );

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImage = result.getData().getData();
                        if (selectedImage != null) {
                            imageExecutor.execute(() -> {
                                try (InputStream imageStream = getContentResolver().openInputStream(selectedImage)) {
                                    Bitmap bitmap = BitmapFactory.decodeStream(imageStream);
                                    if (bitmap != null) {
                                        Bitmap scaled = escalarBitmapSiEsNecesario(bitmap);
                                        String base64 = convertirBitmapABase64(scaled);
                                        runOnUiThread(() -> {
                                            if (isFinishing() || isDestroyed()) return;
                                            imgEvidencia.setImageBitmap(scaled);
                                            fotoBase64 = base64;
                                            Toast.makeText(this, "Imagen seleccionada de galería", Toast.LENGTH_SHORT).show();
                                        });
                                    } else {
                                        runOnUiThread(() -> {
                                            if (isFinishing() || isDestroyed()) return;
                                            Toast.makeText(this, "No se pudo leer la imagen seleccionada", Toast.LENGTH_SHORT).show();
                                        });
                                    }
                                } catch (Exception e) {
                                    runOnUiThread(() -> {
                                        if (isFinishing() || isDestroyed()) return;
                                        Toast.makeText(this, "Error al cargar imagen: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                                }
                            });
                        }
                    }
                }
        );
    }

    private void abrirCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }
        lanzarIntentCamara();
    }

    private void lanzarIntentCamara() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No se encontró aplicación de cámara disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
        try {
            galleryLauncher.launch(intent);
        } catch (Exception e) {
            Intent fallbackIntent = new Intent(Intent.ACTION_GET_CONTENT);
            fallbackIntent.setType("image/*");
            galleryLauncher.launch(fallbackIntent);
        }
    }

    private void obtenerUbicacionGPS() {
        boolean tieneFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean tieneCoarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (!tieneFine && !tieneCoarse) {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
            return;
        }
        solicitarCoordenadasGPS();
    }

    @SuppressLint("MissingPermission")
    private void solicitarCoordenadasGPS() {
        tvUbicacion.setText("Obteniendo ubicación GPS...");

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (isFinishing() || isDestroyed()) return;
            if (location != null) {
                mostrarUbicacionObtenida(location.getLatitude(), location.getLongitude());
            } else {
                // Si no hay última ubicación en caché, solicitar una lectura actual en tiempo real
                if (locationCancellationTokenSource != null) {
                    locationCancellationTokenSource.cancel();
                }
                locationCancellationTokenSource = new CancellationTokenSource();
                fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        locationCancellationTokenSource.getToken()
                ).addOnSuccessListener(this, currentLocation -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (currentLocation != null) {
                        mostrarUbicacionObtenida(currentLocation.getLatitude(), currentLocation.getLongitude());
                    } else {
                        restaurarTextoUbicacionSiVacia();
                        Toast.makeText(this, "Asegúrate de activar el GPS en el dispositivo", Toast.LENGTH_LONG).show();
                    }
                }).addOnFailureListener(this, e -> {
                    if (isFinishing() || isDestroyed()) return;
                    restaurarTextoUbicacionSiVacia();
                    Toast.makeText(this, "No se pudo obtener la ubicación GPS", Toast.LENGTH_SHORT).show();
                });
            }
        }).addOnFailureListener(this, e -> {
            if (isFinishing() || isDestroyed()) return;
            restaurarTextoUbicacionSiVacia();
            Toast.makeText(this, "Error al consultar el servicio de ubicación", Toast.LENGTH_SHORT).show();
        });
    }

    private void mostrarUbicacionObtenida(double lat, double lng) {
        ubicacionGPS = String.format(Locale.US, "%.6f, %.6f", lat, lng);
        tvUbicacion.setText("GPS: " + ubicacionGPS);
        Toast.makeText(this, "Ubicación obtenida", Toast.LENGTH_SHORT).show();
    }

    private void restaurarTextoUbicacionSiVacia() {
        if (ubicacionGPS.isEmpty()) {
            tvUbicacion.setText("Ubicación: No registrada");
        } else {
            tvUbicacion.setText("GPS: " + ubicacionGPS);
        }
    }

    private Bitmap escalarBitmapSiEsNecesario(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int maxDim = Math.max(width, height);
        if (maxDim <= MAX_IMAGE_DIMENSION) {
            return bitmap;
        }
        float scale = (float) MAX_IMAGE_DIMENSION / maxDim;
        int newWidth = Math.round(width * scale);
        int newHeight = Math.round(height * scale);
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    // Convertidor de Bitmap a String Base64 para enviar vía JSON a PHP
    private String convertirBitmapABase64(Bitmap bitmap) {
        Bitmap scaled = escalarBitmapSiEsNecesario(bitmap);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream); // Compresión al 70%
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.NO_WRAP);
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

        final String fotoEnviar = fotoBase64;
        final String ubicacionEnviar = ubicacionGPS;

        MovimientoActividad mov = new MovimientoActividad(
                matriculaAlumno,
                subtipoElegido.getId(),
                subtipoElegido.getNombre_subtipo(),
                fecha,
                horasIngresadas,
                desc,
                fotoEnviar,
                ubicacionEnviar,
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
                            fotoEnviar,
                            ubicacionEnviar,
                            1
                    );
                    Toast.makeText(
                            RegistroActividadesActivity.this,
                            !mensaje.isEmpty() ? mensaje : "Actividad registrada. Tu tutor ha sido notificado.",
                            Toast.LENGTH_LONG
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
                        fotoEnviar,
                        ubicacionEnviar,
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

            StringBuilder texto = new StringBuilder();
            texto.append("• ").append(subtipo)
                    .append(" (").append(act.getHoras()).append(" hrs) - ").append(act.getFecha())
                    .append("\n  ").append(act.getDescripcion()).append(estado);

            boolean tieneFoto = act.getFoto() != null && !act.getFoto().isEmpty();
            boolean tieneUbicacion = act.getUbicacion() != null && !act.getUbicacion().isEmpty();
            if (tieneFoto || tieneUbicacion) {
                texto.append("\n  ");
                if (tieneFoto) {
                    texto.append("📷 Evidencia adjunta");
                }
                if (tieneFoto && tieneUbicacion) {
                    texto.append("  |  ");
                }
                if (tieneUbicacion) {
                    texto.append("📍 ").append(act.getUbicacion());
                }
            }

            tvItem.setText(texto.toString());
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
        fotoBase64 = "";
        ubicacionGPS = "";
        imgEvidencia.setImageDrawable(null);
        tvUbicacion.setText("Ubicación: No registrada");
    }

    @Override
    protected void onDestroy() {
        if (locationCancellationTokenSource != null) {
            locationCancellationTokenSource.cancel();
        }
        imageExecutor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
