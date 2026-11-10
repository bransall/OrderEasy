package com.example.ordereasy.ui.comun;

import android.widget.ImageView;

import com.bumptech.glide.Glide;

/** Carga las fotos de los productos (Cloudinary) con Glide, con caché en el teléfono. */
public final class Fotos {

    private Fotos() {
    }

    /** Si no hay URL, deja el fondo del lugar de la foto (sin imagen). */
    public static void cargar(ImageView destino, String url) {
        if (url == null || url.isEmpty()) {
            Glide.with(destino).clear(destino);
            destino.setImageDrawable(null);
            return;
        }
        Glide.with(destino).load(url).centerCrop().into(destino);
    }
}
