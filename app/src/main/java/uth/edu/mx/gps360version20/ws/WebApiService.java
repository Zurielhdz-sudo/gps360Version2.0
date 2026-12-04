
package uth.edu.mx.gps360version20.ws;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Field;

import uth.edu.mx.gps360version20.dto.AccesoResponse;
import uth.edu.mx.gps360version20.dto.CoordenadaResponse;
import uth.edu.mx.gps360version20.dto.DetalleTrayectoResponse;
import uth.edu.mx.gps360version20.dto.TrayectoResponse;
import uth.edu.mx.gps360version20.dto.EliminarTrayectoResponse;
import uth.edu.mx.gps360version20.dto.FinalizarTrayectoResponse;

public interface WebApiService {

    // Iniciar sesión
    @GET("login.php")
    Call<AccesoResponse> validaAcceso(
            @Query("username") String username,
            @Query("password") String password
    );

    // Guardar coordenadas
    @GET("guardar_coordenada.php")
    Call<CoordenadaResponse> guardarCoordenada(
            @Query("usuario") String usuario,
            @Query("trayecto") String trayecto,
            @Query("latitud") double latitud,
            @Query("longitud") double longitud
    );

    // Listar trayectos de un usuario
    @GET("listar_trayectos.php")
    Call<TrayectoResponse> listaTrayectos(
            @Query("usuario") String usuario
    );

    // Obtener coordenadas de un trayecto
    @GET("obtener_coordenadas.php")
    Call<DetalleTrayectoResponse> obtenerCoordenadas(
            @Query("usuario") String usuario,
            @Query("trayecto") String trayecto
    );

    // Eliminar lógicamente un trayecto mediante su ID
    @FormUrlEncoded
    @POST("eliminar_trayecto.php")
    Call<EliminarTrayectoResponse> eliminarTrayecto(
            @Field("usuario") String usuario,
            @Field("id") int id
    );
    // Finalizar trayecto y guardar distancia y duración
    @FormUrlEncoded
    @POST("finalizar_trayecto.php")
    Call<FinalizarTrayectoResponse> finalizarTrayecto(
            @Field("id") int id,
            @Field("usuario") String usuario,
            @Field("trayecto") String trayecto,
            @Field("distancia_km") double distanciaKm,
            @Field("duracion") String duracion
    );
}
