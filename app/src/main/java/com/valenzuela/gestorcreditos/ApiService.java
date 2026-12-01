package com.valenzuela.gestorcreditos;

import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface ApiService {

    // LEER: Obtiene la lista completa de programas educativos
    @GET("crud_programas.php")
    Call<List<ProgramaEducativo>> getProgramas();

    // CREAR: Envía un objeto ProgramaEducativo en formato JSON (POST)
    @POST("crud_programas.php")
    Call<ResponseBody> crearPrograma(@Body ProgramaEducativo programa);

    // ACTUALIZAR: Envía el objeto con ID modificado en formato JSON (PUT)
    @PUT("crud_programas.php")
    Call<ResponseBody> actualizarPrograma(@Body ProgramaEducativo programa);

    // ELIMINAR: Envía el ID por parámetro URL (DELETE)
    @DELETE("crud_programas.php")
    Call<ResponseBody> eliminarPrograma(@Query("id") int id);

    // --- MÉTODOS PARA TUTORES ---

    @GET("crud_tutores.php")
    Call<List<Tutor>> getTutores();

    @POST("crud_tutores.php")
    Call<ResponseBody> crearTutor(@Body Tutor tutor);

    @DELETE("crud_tutores.php")
    Call<ResponseBody> eliminarTutor(@Query("id") int id);

    @POST("actualizar_token_tutor.php")
    Call<ResponseBody> actualizarTokenTutor(@Body TokenTutorRequest request);

    // --- MÉTODOS PARA ACTIVIDADES TIPO Y SUBTIPO ---

    @GET("crud_actividades_tipo.php")
    Call<List<ActividadTipo>> getTipos();

    @POST("crud_actividades_tipo.php")
    Call<ResponseBody> crearTipo(@Body ActividadTipo tipo);

    @GET("crud_actividades_subtipo.php")
    Call<List<ActividadSubtipo>> getSubtipos();

    @POST("crud_actividades_subtipo.php")
    Call<ResponseBody> crearSubtipo(@Body ActividadSubtipo subtipo);

    // --- MÉTODOS PARA MOVIMIENTOS ACTIVIDADES ---

    @GET("crud_movimientos_actividades.php")
    Call<List<MovimientoActividad>> getMovimientos(@Query("matricula") String matricula);

    @POST("crud_movimientos_actividades.php")
    Call<ResponseBody> registrarMovimiento(@Body MovimientoActividad movimiento);
}
