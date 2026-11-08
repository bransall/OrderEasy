package com.example.ordereasy.data.remote;

import com.example.ordereasy.util.Constantes;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Sube fotos a Cloudinary con un "upload preset" sin firma (no hace falta guardar claves en la app).
 * La carpeta, el tamaño máximo y los formatos permitidos se configuran en el preset, en la consola
 * de Cloudinary.
 */
public class CloudinaryRemote {

    private static final String URL_SUBIDA =
            "https://api.cloudinary.com/v1_1/" + Constantes.CLOUDINARY_CUENTA + "/image/upload";

    /**
     * Sube un JPEG y devuelve su URL pública (https). Debe llamarse fuera del hilo principal.
     *
     * @throws IOException si no hay conexión o Cloudinary rechaza la imagen
     */
    public String subir(byte[] jpeg) throws IOException {
        String limite = "OrderEasy" + System.currentTimeMillis();
        HttpURLConnection conexion = (HttpURLConnection) new URL(URL_SUBIDA).openConnection();
        try {
            conexion.setRequestMethod("POST");
            conexion.setDoOutput(true);
            conexion.setConnectTimeout(15_000);
            conexion.setReadTimeout(30_000);
            conexion.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + limite);

            try (DataOutputStream out = new DataOutputStream(conexion.getOutputStream())) {
                escribirCampo(out, limite, "upload_preset", Constantes.CLOUDINARY_PRESET);
                out.writeBytes("--" + limite + "\r\n");
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"producto.jpg\"\r\n");
                out.writeBytes("Content-Type: image/jpeg\r\n\r\n");
                out.write(jpeg);
                out.writeBytes("\r\n--" + limite + "--\r\n");
            }

            int codigo = conexion.getResponseCode();
            String respuesta = leer(codigo < 300 ? conexion.getInputStream() : conexion.getErrorStream());
            if (codigo >= 300) {
                throw new IOException("Cloudinary respondió " + codigo + ": " + respuesta);
            }
            return new JSONObject(respuesta).getString("secure_url");
        } catch (JSONException e) {
            throw new IOException("Respuesta inesperada de Cloudinary", e);
        } finally {
            conexion.disconnect();
        }
    }

    private static void escribirCampo(DataOutputStream out, String limite, String nombre, String valor)
            throws IOException {
        out.writeBytes("--" + limite + "\r\n");
        out.writeBytes("Content-Disposition: form-data; name=\"" + nombre + "\"\r\n\r\n");
        out.writeBytes(valor + "\r\n");
    }

    private static String leer(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        try (InputStream entrada = in) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] bloque = new byte[4096];
            int n;
            while ((n = entrada.read(bloque)) != -1) {
                buffer.write(bloque, 0, n);
            }
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
