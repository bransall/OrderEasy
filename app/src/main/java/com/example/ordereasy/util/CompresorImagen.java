package com.example.ordereasy.util;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Prepara la foto que elige el admin antes de subirla: la achica a {@link Constantes#FOTO_LADO_MAXIMO}
 * píxeles, la endereza según la orientación de la cámara y la guarda como JPEG.
 * Una foto de 4 MB de la cámara queda en unos 150 KB, así el menú carga rápido.
 */
public final class CompresorImagen {

    private CompresorImagen() {
    }

    /** Debe llamarse fuera del hilo principal. */
    public static byte[] comprimir(ContentResolver resolver, Uri imagen) throws IOException {
        BitmapFactory.Options medidas = new BitmapFactory.Options();
        medidas.inJustDecodeBounds = true;
        try (InputStream in = abrir(resolver, imagen)) {
            BitmapFactory.decodeStream(in, null, medidas);
        }
        if (medidas.outWidth <= 0 || medidas.outHeight <= 0) {
            throw new IOException("El archivo no es una imagen");
        }

        // Primero se lee a menor resolución (más rápido y sin agotar la memoria).
        int muestra = 1;
        while (medidas.outWidth / (muestra * 2) >= Constantes.FOTO_LADO_MAXIMO
                || medidas.outHeight / (muestra * 2) >= Constantes.FOTO_LADO_MAXIMO) {
            muestra *= 2;
        }
        BitmapFactory.Options lectura = new BitmapFactory.Options();
        lectura.inSampleSize = muestra;
        Bitmap bitmap;
        try (InputStream in = abrir(resolver, imagen)) {
            bitmap = BitmapFactory.decodeStream(in, null, lectura);
        }
        if (bitmap == null) {
            throw new IOException("No se pudo leer la imagen");
        }

        Matrix ajuste = new Matrix();
        float escala = Math.min(1f, (float) Constantes.FOTO_LADO_MAXIMO
                / Math.max(bitmap.getWidth(), bitmap.getHeight()));
        ajuste.postScale(escala, escala);
        int grados = gradosDeRotacion(resolver, imagen);
        if (grados != 0) {
            ajuste.postRotate(grados);
        }
        if (escala < 1f || grados != 0) {
            Bitmap ajustado = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), ajuste, true);
            if (ajustado != bitmap) {
                bitmap.recycle();
                bitmap = ajustado;
            }
        }

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, Constantes.FOTO_CALIDAD_JPEG, salida);
        bitmap.recycle();
        return salida.toByteArray();
    }

    private static InputStream abrir(ContentResolver resolver, Uri imagen) throws IOException {
        InputStream in = resolver.openInputStream(imagen);
        if (in == null) {
            throw new IOException("No se pudo abrir la imagen");
        }
        return in;
    }

    /** Las cámaras guardan la foto "acostada" y anotan cómo girarla; sin esto saldría de lado. */
    private static int gradosDeRotacion(ContentResolver resolver, Uri imagen) {
        try (InputStream in = abrir(resolver, imagen)) {
            int orientacion = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientacion) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (IOException e) {
            return 0;
        }
    }
}
