package com.example.ordereasy.util;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.EnumMap;
import java.util.Map;

/** Dibuja el QR de una mesa para mostrarlo, imprimirlo o compartirlo desde Gestión de mesas. */
public final class GeneradorQr {

    private GeneradorQr() {
    }

    /**
     * @param contenido texto del QR (ver {@link ContenidoQr#generar})
     * @param tamano    ancho y alto en píxeles
     * @return la imagen, o null si el texto no se puede codificar
     */
    public static Bitmap crear(String contenido, int tamano) {
        Map<EncodeHintType, Object> opciones = new EnumMap<>(EncodeHintType.class);
        opciones.put(EncodeHintType.MARGIN, 1);
        // Nivel M: se sigue leyendo aunque el papel esté un poco manchado o doblado.
        opciones.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        try {
            BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, tamano, tamano, opciones);
            int ancho = matriz.getWidth();
            int alto = matriz.getHeight();
            int[] pixeles = new int[ancho * alto];
            for (int y = 0; y < alto; y++) {
                for (int x = 0; x < ancho; x++) {
                    pixeles[y * ancho + x] = matriz.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }
            return Bitmap.createBitmap(pixeles, ancho, alto, Bitmap.Config.ARGB_8888);
        } catch (WriterException | IllegalArgumentException e) {
            return null;
        }
    }
}
