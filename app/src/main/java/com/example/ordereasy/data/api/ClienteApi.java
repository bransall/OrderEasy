package com.example.ordereasy.data.api;

import android.util.Log;

import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Crea el cliente Retrofit de la API y convierte sus respuestas en {@link Resultado}.
 * Cada petición lleva el token de Firebase Authentication del usuario que inició sesión
 * (cabecera "Authorization: Bearer ..."); la API lo verifica y revisa su rol.
 */
public final class ClienteApi {

    private static final String ETIQUETA = "OrderEasy";
    private static final Gson GSON = new Gson();

    private ClienteApi() {
    }

    public static ApiEasyOrder crear(FirebaseAuth auth) {
        OkHttpClient http = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(cadena -> {
                    Request.Builder peticion = cadena.request().newBuilder();
                    String token = tokenActual(auth);
                    if (token != null) {
                        peticion.header("Authorization", "Bearer " + token);
                    }
                    return cadena.proceed(peticion.build());
                })
                .build();
        return new Retrofit.Builder()
                .baseUrl(Constantes.API_URL_BASE)
                .client(http)
                .addConverterFactory(GsonConverterFactory.create(GSON))
                .build()
                .create(ApiEasyOrder.class);
    }

    /** Se ejecuta en el hilo de OkHttp (no en el principal), por eso puede esperar la tarea. */
    private static String tokenActual(FirebaseAuth auth) {
        FirebaseUser usuario = auth.getCurrentUser();
        if (usuario == null) {
            return null;
        }
        try {
            return Tasks.await(usuario.getIdToken(false), 15, TimeUnit.SECONDS).getToken();
        } catch (Exception e) {
            Log.w(ETIQUETA, "No se pudo obtener el token de Firebase", e);
            return null;
        }
    }

    /** Ejecuta la llamada y entrega el resultado en el hilo principal (Retrofit lo hace en Android). */
    public static <A, B> void entregar(Call<A> llamada, Function<A, B> conversion, ResultadoCallback<B> callback) {
        llamada.enqueue(new Callback<A>() {
            @Override
            public void onResponse(Call<A> c, Response<A> respuesta) {
                if (respuesta.isSuccessful()) {
                    B dato;
                    try {
                        dato = conversion.apply(respuesta.body());
                    } catch (RuntimeException e) {
                        Log.w(ETIQUETA, "Respuesta inesperada de la API", e);
                        callback.alCompletar(Resultado.error(ErrorApp.DESCONOCIDO));
                        return;
                    }
                    callback.alCompletar(Resultado.exito(dato));
                } else {
                    callback.alCompletar(aResultado(respuesta.code(), respuesta.errorBody()));
                }
            }

            @Override
            public void onFailure(Call<A> c, Throwable t) {
                Log.w(ETIQUETA, "Error de red con la API", t);
                callback.alCompletar(Resultado.error(
                        t instanceof IOException ? ErrorApp.SIN_CONEXION : ErrorApp.DESCONOCIDO));
            }
        });
    }

    /** Para operaciones que no devuelven dato (DELETE, PATCH). */
    public static <A> void entregarSinDato(Call<A> llamada, ResultadoCallback<Void> callback) {
        entregar(llamada, cuerpo -> null, callback);
    }

    /** Convierte {"error": {"codigo", "mensaje", "campo"}} en un error que la interfaz sabe mostrar. */
    static <T> Resultado<T> aResultado(int estado, ResponseBody cuerpo) {
        Dtos.ErrorRespuesta.Detalle detalle = null;
        try {
            if (cuerpo != null) {
                Dtos.ErrorRespuesta e = GSON.fromJson(cuerpo.charStream(), Dtos.ErrorRespuesta.class);
                detalle = e == null ? null : e.error;
            }
        } catch (RuntimeException ignorado) {
            // cuerpo que no es JSON: se usa el código HTTP
        }
        Log.w(ETIQUETA, "API respondió " + estado + (detalle == null ? "" : " " + detalle.codigo));
        String codigo = detalle == null ? "" : String.valueOf(detalle.codigo);
        switch (codigo) {
            case "DATOS_INVALIDOS":
                return Resultado.error(ErrorApp.DATOS_INVALIDOS, detalle.campo);
            case "NO_AUTENTICADO":
                return Resultado.error(ErrorApp.SESION_EXPIRADA);
            case "SIN_PERMISO":
                return Resultado.error(ErrorApp.SIN_PERMISO);
            case "USUARIO_INACTIVO":
                return Resultado.error(ErrorApp.USUARIO_INACTIVO);
            case "NO_ENCONTRADO":
                return Resultado.error(ErrorApp.DATOS_DESACTUALIZADOS);
            case "MESA_DUPLICADA":
                return Resultado.error(ErrorApp.MESA_DUPLICADA);
            case "MESA_CON_VISITA_ACTIVA":
                return Resultado.error(ErrorApp.MESA_CON_VISITA_ACTIVA);
            case "USUARIO_DUPLICADO":
                return Resultado.error(ErrorApp.USUARIO_DUPLICADO);
            case "NO_PUEDE_MODIFICARSE":
                return Resultado.error(ErrorApp.NO_PUEDE_MODIFICARSE);
            case "DEMASIADOS_INTENTOS":
                return Resultado.error(ErrorApp.DEMASIADOS_INTENTOS);
            default:
                if (estado == 401) return Resultado.error(ErrorApp.SESION_EXPIRADA);
                if (estado == 403) return Resultado.error(ErrorApp.SIN_PERMISO);
                if (estado == 429) return Resultado.error(ErrorApp.DEMASIADOS_INTENTOS);
                if (estado == 502 || estado == 503 || estado == 504) return Resultado.error(ErrorApp.SIN_CONEXION);
                return Resultado.error(ErrorApp.DESCONOCIDO);
        }
    }
}
