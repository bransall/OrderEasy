package com.example.ordereasy.data.repository;

import android.content.ContentResolver;
import android.net.Uri;

import com.example.ordereasy.data.remote.CloudinaryRemote;
import com.example.ordereasy.util.CompresorImagen;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.io.IOException;
import java.util.concurrent.Executor;

/**
 * Fotos de los productos: las achica en el teléfono y las sube a Cloudinary.
 * Nota: si se reemplaza la foto de un producto, la anterior queda en Cloudinary; borrarla exige
 * una clave secreta que no debe guardarse en la app (se puede limpiar desde la consola de Cloudinary).
 */
public class ImagenRepository {

    private final ContentResolver resolver;
    private final CloudinaryRemote cloudinary;
    private final Executor red;
    private final Executor principal;

    public ImagenRepository(ContentResolver resolver, CloudinaryRemote cloudinary, Executor red, Executor principal) {
        this.resolver = resolver;
        this.cloudinary = cloudinary;
        this.red = red;
        this.principal = principal;
    }

    /** Devuelve la URL https de la foto ya subida. */
    public void subirFotoProducto(Uri imagen, ResultadoCallback<String> callback) {
        red.execute(() -> {
            Resultado<String> resultado;
            try {
                byte[] jpeg = CompresorImagen.comprimir(resolver, imagen);
                resultado = Resultado.exito(cloudinary.subir(jpeg));
            } catch (IOException | RuntimeException e) {
                resultado = Resultado.error(ErrorApp.FOTO_NO_SUBIDA);
            }
            Resultado<String> fin = resultado;
            principal.execute(() -> callback.alCompletar(fin));
        });
    }
}
