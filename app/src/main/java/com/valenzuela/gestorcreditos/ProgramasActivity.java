package com.valenzuela.gestorcreditos;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProgramasActivity extends AppCompatActivity {
    private ListView listView;
    private FloatingActionButton fabAgregar;
    private TextView tvVacio;
    private List<ProgramaEducativo> listaActual = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_programas);

        Toolbar toolbar = findViewById(R.id.toolbarProgramas);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Programas Educativos");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        listView = findViewById(R.id.listViewProgramas);
        fabAgregar = findViewById(R.id.fabAgregar);
        tvVacio = findViewById(R.id.tvVacio);

        // Cargar los programas desde el backend al iniciar
        cargarDatos();

        // IMPLEMENTACIÓN DEL RETO: Diálogo interactivo con EditTexts para agregar programas
        fabAgregar.setOnClickListener(v -> mostrarDialogoAgregar());

        // Clic corto: Opciones para Editar o ver detalles
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < listaActual.size()) {
                ProgramaEducativo seleccionado = listaActual.get(position);
                mostrarDialogoEditar(seleccionado);
            }
        });

        // Clic largo: Confirmar y eliminar registro
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < listaActual.size()) {
                ProgramaEducativo seleccionado = listaActual.get(position);
                confirmarEliminacion(seleccionado);
            }
            return true;
        });
    }

    /**
     * Consulta el backend mediante Retrofit (GET) y llena el ListView.
     */
    private void cargarDatos() {
        Call<List<ProgramaEducativo>> call = RetrofitClient.getInstance().getApi().getProgramas();
        call.enqueue(new Callback<List<ProgramaEducativo>>() {
            @Override
            public void onResponse(Call<List<ProgramaEducativo>> call, Response<List<ProgramaEducativo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaActual = response.body();

                    if (listaActual.isEmpty()) {
                        tvVacio.setVisibility(View.VISIBLE);
                        listView.setVisibility(View.GONE);
                    } else {
                        tvVacio.setVisibility(View.GONE);
                        listView.setVisibility(View.VISIBLE);

                        ArrayList<String> nombres = new ArrayList<>();
                        for (ProgramaEducativo p : listaActual) {
                            nombres.add(p.getId() + ". " + p.getNombre() + " (" + p.getTotal_creditos_requeridos() + " créditos)");
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                ProgramasActivity.this,
                                android.R.layout.simple_list_item_1,
                                nombres
                        );
                        listView.setAdapter(adapter);
                    }
                } else {
                    Toast.makeText(ProgramasActivity.this, "Error al obtener datos del servidor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ProgramaEducativo>> call, Throwable t) {
                Toast.makeText(ProgramasActivity.this, 
                        "Error de conexión con el servidor (Retrofit): " + t.getMessage(), 
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * RETO RESUELTO: Muestra un AlertDialog con campos de texto para ingresar
     * el nombre y los créditos requeridos dinámicamente.
     */
    private void mostrarDialogoAgregar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nuevo Programa Educativo");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_agregar_programa, null);
        EditText etNombre = dialogView.findViewById(R.id.etDialogNombre);
        EditText etCreditos = dialogView.findViewById(R.id.etDialogCreditos);

        builder.setView(dialogView);
        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String creditosStr = etCreditos.getText().toString().trim();

            if (nombre.isEmpty() || creditosStr.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            int creditos;
            try {
                creditos = Integer.parseInt(creditosStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Los créditos deben ser un número válido", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear objeto y enviar por POST mediante Retrofit
            ProgramaEducativo nuevo = new ProgramaEducativo(nombre, creditos);
            Call<ResponseBody> call = RetrofitClient.getInstance().getApi().crearPrograma(nuevo);

            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(ProgramasActivity.this, "Programa creado exitosamente", Toast.LENGTH_SHORT).show();
                        cargarDatos(); // Recargar lista
                    } else {
                        Toast.makeText(ProgramasActivity.this, "No se pudo crear el programa", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(ProgramasActivity.this, "Error de red al crear: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    /**
     * Muestra diálogo para editar un registro existente (PUT).
     */
    private void mostrarDialogoEditar(ProgramaEducativo programa) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar Programa #" + programa.getId());

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_agregar_programa, null);
        EditText etNombre = dialogView.findViewById(R.id.etDialogNombre);
        EditText etCreditos = dialogView.findViewById(R.id.etDialogCreditos);

        etNombre.setText(programa.getNombre());
        etCreditos.setText(String.valueOf(programa.getTotal_creditos_requeridos()));

        builder.setView(dialogView);
        builder.setPositiveButton("Actualizar", (dialog, which) -> {
            String nuevoNombre = etNombre.getText().toString().trim();
            String nuevosCreditosStr = etCreditos.getText().toString().trim();

            if (nuevoNombre.isEmpty() || nuevosCreditosStr.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            int nuevosCreditos;
            try {
                nuevosCreditos = Integer.parseInt(nuevosCreditosStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Los créditos deben ser un número válido", Toast.LENGTH_SHORT).show();
                return;
            }

            ProgramaEducativo actualizado = new ProgramaEducativo(programa.getId(), nuevoNombre, nuevosCreditos);
            Call<ResponseBody> call = RetrofitClient.getInstance().getApi().actualizarPrograma(actualizado);

            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(ProgramasActivity.this, "Programa actualizado exitosamente", Toast.LENGTH_SHORT).show();
                        cargarDatos();
                    } else {
                        Toast.makeText(ProgramasActivity.this, "Error al actualizar programa", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(ProgramasActivity.this, "Error de red al actualizar", Toast.LENGTH_SHORT).show();
                }
            });
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    /**
     * Confirmación previa antes de eliminar (DELETE).
     */
    private void confirmarEliminacion(ProgramaEducativo programa) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Programa")
                .setMessage("¿Estás seguro de que deseas eliminar '" + programa.getNombre() + "'?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    Call<ResponseBody> call = RetrofitClient.getInstance().getApi().eliminarPrograma(programa.getId());
                    call.enqueue(new Callback<ResponseBody>() {
                        @Override
                        public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(ProgramasActivity.this, "Programa eliminado exitosamente", Toast.LENGTH_SHORT).show();
                                cargarDatos();
                            } else {
                                Toast.makeText(ProgramasActivity.this, "Error al eliminar programa", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ResponseBody> call, Throwable t) {
                            Toast.makeText(ProgramasActivity.this, "Error de red al eliminar", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
