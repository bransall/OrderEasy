package com.example.ordereasy.data.api;

import com.example.ordereasy.data.model.Producto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Endpoints de la API REST de EasyOrder (servicio web propio en AWS EC2).
 * Retrofit genera la implementación; el token de Firebase lo agrega {@link ClienteApi}.
 */
public interface ApiEasyOrder {

    // ---------------------------------------------------------------- Productos
    @POST("productos")
    Call<Producto> crearProducto(@Body Dtos.ProductoSolicitud producto);

    @PUT("productos/{id}")
    Call<Producto> actualizarProducto(@Path("id") String id, @Body Dtos.ProductoSolicitud producto);

    @PATCH("productos/{id}/disponibilidad")
    Call<Void> cambiarDisponibilidad(@Path("id") String id, @Body Dtos.Disponibilidad cuerpo);

    @DELETE("productos/{id}")
    Call<Void> eliminarProducto(@Path("id") String id);

    // ---------------------------------------------------------------- Mesas
    @POST("mesas")
    Call<Dtos.MesaCreada> crearMesa(@Body Dtos.NuevaMesa cuerpo);

    @POST("mesas/{numero}/codigo")
    Call<Dtos.MesaCreada> regenerarCodigo(@Path("numero") int numero);

    @DELETE("mesas/{numero}")
    Call<Void> eliminarMesa(@Path("numero") int numero);

    // ---------------------------------------------------------------- Usuarios y registro
    @POST("registro")
    Call<Dtos.UsuarioRespuesta> registrar(@Body Dtos.UsuarioSolicitud cuerpo);

    @POST("usuarios")
    Call<Dtos.UsuarioRespuesta> crearUsuario(@Body Dtos.UsuarioSolicitud cuerpo);

    @PUT("usuarios/{uid}")
    Call<Dtos.UsuarioRespuesta> actualizarUsuario(@Path("uid") String uid, @Body Dtos.DatosUsuario cuerpo);

    @PATCH("usuarios/{uid}/activo")
    Call<Dtos.UsuarioRespuesta> cambiarActivo(@Path("uid") String uid, @Body Dtos.Activo cuerpo);

    @DELETE("usuarios/{uid}")
    Call<Void> eliminarUsuario(@Path("uid") String uid);
}
