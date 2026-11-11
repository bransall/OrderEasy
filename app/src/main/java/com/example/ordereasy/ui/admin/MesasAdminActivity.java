package com.example.ordereasy.ui.admin;

import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.databinding.ActivityListaAdminBinding;
import com.example.ordereasy.databinding.DialogoNumeroBinding;
import com.example.ordereasy.databinding.DialogoQrBinding;
import com.example.ordereasy.databinding.ViewLeyendaMesasBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.NombreRestaurante;
import com.example.ordereasy.ui.mesero.CobrarCuentaActivity;
import com.example.ordereasy.util.ContenidoQr;
import com.example.ordereasy.util.GeneradorQr;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Figma: "Gestión de mesas". Cuadrícula Libre / Ocupada / Cuenta; al tocar una mesa se ven sus
 * opciones (Cobrar cuenta, Ver QR, Regenerar código, Liberar, Eliminar). El "+" crea una mesa y
 * muestra su QR.
 */
public class MesasAdminActivity extends AppCompatActivity {

    private static final int TAMANO_QR = 720;

    private ActivityListaAdminBinding vista;
    private MesasAdminViewModel modelo;
    private MesaAdminAdapter adapter;
    /** Nombre del restaurante para el QR impreso (o null). */
    private String restaurante;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SesionAdmin.vigente(this)) {
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityListaAdminBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.admin_mesas_titulo), R.color.modulo_admin,
                v -> finish(), null);

        modelo = new ViewModelProvider(this).get(MesasAdminViewModel.class);

        vista.cabecera.setVisibility(View.VISIBLE);
        ViewLeyendaMesasBinding.inflate(getLayoutInflater(), vista.cabecera, true);

        adapter = new MesaAdminAdapter(this::mostrarOpciones);
        vista.lista.setLayoutManager(new GridLayoutManager(this, 3));
        // Cada celda ya trae 6dp de margen: 10dp más dejan los bordes alineados a 16dp como las otras listas.
        int borde = Math.round(10 * getResources().getDisplayMetrics().density);
        vista.lista.setPadding(borde, vista.lista.getPaddingTop(), borde, vista.lista.getPaddingBottom());
        vista.lista.setAdapter(adapter);
        vista.textoVacio.setText(R.string.admin_mesas_vacio);
        vista.btnAgregar.setVisibility(View.VISIBLE);
        vista.btnAgregar.setOnClickListener(v -> pedirNumero());

        modelo.getMesas().observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            List<Mesa> lista = r.esExito() && r.getDato() != null ? r.getDato() : Collections.emptyList();
            adapter.submitList(lista);
            vista.textoVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
            if (!r.esExito()) {
                vista.textoVacio.setText(r.getMensaje());
            }
        });
        modelo.getCuentasPedidas().observe(this, adapter::setCuentasPedidas);
        NombreRestaurante.observar(this, nombre -> restaurante = nombre);
        modelo.getTrabajando().observe(this, ocupado -> vista.btnAgregar.setEnabled(!ocupado));
        modelo.getMensaje().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
        modelo.getQr().observe(this, evento -> {
            ContenidoQr.DatosMesa datos = evento.tomar();
            if (datos != null) {
                mostrarQr(datos);
            }
        });
    }

    private void mostrarOpciones(Mesa mesa) {
        int numero = mesa.getNumero();
        List<String> textos = new ArrayList<>();
        List<Runnable> acciones = new ArrayList<>();
        if (!mesa.estaLibre() && mesa.getVisitaActivaId() != null) {
            textos.add(getString(R.string.mesa_cobrar));
            acciones.add(() -> startActivity(CobrarCuentaActivity.abrir(this, mesa.getVisitaActivaId(), numero, Rol.ADMIN)));
        }
        textos.add(getString(R.string.mesa_ver_qr));
        acciones.add(() -> modelo.verQr(numero));
        textos.add(getString(R.string.mesa_regenerar));
        acciones.add(() -> confirmar(getString(R.string.mesa_regenerar_titulo, numero),
                getString(R.string.mesa_regenerar_mensaje), getString(R.string.mesa_regenerar),
                () -> modelo.regenerarCodigo(numero)));
        if (mesa.estaLibre()) {
            textos.add(getString(R.string.mesa_eliminar));
            acciones.add(() -> confirmar(getString(R.string.mesa_eliminar_titulo, numero), null,
                    getString(R.string.eliminar),
                    () -> modelo.eliminar(numero, getString(R.string.mesa_eliminada, numero))));
        } else {
            textos.add(getString(R.string.mesa_liberar));
            acciones.add(() -> confirmar(getString(R.string.mesa_liberar_titulo, numero),
                    getString(R.string.mesa_liberar_mensaje), getString(R.string.mesa_liberar),
                    () -> modelo.liberar(numero, getString(R.string.mesa_liberada, numero))));
        }
        String titulo = getString(R.string.mesa_numero, numero);
        if (adapter.pidioLaCuenta(mesa)) {
            titulo += " · " + getString(R.string.mesa_cuenta_pedida);
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(titulo)
                .setItems(textos.toArray(new String[0]), (d, i) -> acciones.get(i).run())
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void confirmar(String titulo, String mensaje, String boton, Runnable alAceptar) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(titulo)
                .setMessage(mensaje)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(boton, (d, w) -> alAceptar.run())
                .show();
    }

    /** Diálogo "Nueva mesa" con el siguiente número ya escrito. */
    private void pedirNumero() {
        DialogoNumeroBinding campo = DialogoNumeroBinding.inflate(getLayoutInflater());
        String sugerido = String.valueOf(modelo.siguienteNumero());
        campo.campoNumero.setText(sugerido);
        campo.campoNumero.setSelection(sugerido.length());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mesa_nueva_titulo)
                .setMessage(R.string.mesa_nueva_mensaje)
                .setView(campo.getRoot())
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.mesa_crear, (d, w) -> {
                    int numero;
                    try {
                        numero = Integer.parseInt(campo.campoNumero.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        numero = 0; // la validación del caso de uso da el mensaje
                    }
                    modelo.crear(numero);
                })
                .show();
        campo.campoNumero.requestFocus();
    }

    /** Diálogo con el QR, el código escrito debajo y "Compartir / imprimir". */
    private void mostrarQr(ContenidoQr.DatosMesa datos) {
        Bitmap imagen = GeneradorQr.crear(ContenidoQr.generar(datos.getNumero(), datos.getCodigo()), TAMANO_QR);
        if (imagen == null) {
            Snackbar.make(vista.raiz, R.string.qr_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        DialogoQrBinding contenido = DialogoQrBinding.inflate(getLayoutInflater());
        contenido.imagenQr.setImageBitmap(imagen);
        contenido.codigo.setText(getString(R.string.qr_codigo, datos.getCodigo()));
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.qr_compartir_titulo, datos.getNumero()))
                .setView(contenido.getRoot())
                .setNegativeButton(R.string.cerrar, null)
                .setPositiveButton(R.string.qr_compartir, (d, w) -> compartir(paraImprimir(imagen, datos), datos.getNumero()))
                .show();
    }

    /**
     * QR con el nombre del restaurante y "Mesa N" arriba, y el código abajo, sobre blanco, listo
     * para imprimir y pegar en la mesa.
     */
    private Bitmap paraImprimir(Bitmap qr, ContenidoQr.DatosMesa datos) {
        int ancho = qr.getWidth();
        int extra = restaurante == null ? 0 : 80;
        int arriba = 140 + extra;
        int abajo = 150;
        Bitmap hoja = Bitmap.createBitmap(ancho, arriba + qr.getHeight() + abajo, Bitmap.Config.ARGB_8888);
        Canvas lienzo = new Canvas(hoja);
        lienzo.drawColor(Color.WHITE);
        lienzo.drawBitmap(qr, 0, arriba, null);
        Paint texto = new Paint(Paint.ANTI_ALIAS_FLAG);
        texto.setColor(Color.BLACK);
        texto.setTextAlign(Paint.Align.CENTER);
        texto.setTypeface(Typeface.DEFAULT_BOLD);
        if (restaurante != null) {
            texto.setTextSize(48);
            texto.setColor(ContextCompat.getColor(this, R.color.modulo_cliente));
            lienzo.drawText(ajustar(restaurante, texto, ancho - 40), ancho / 2f, 80, texto);
            texto.setColor(Color.BLACK);
        }
        texto.setTextSize(72);
        lienzo.drawText(getString(R.string.mesa_numero, datos.getNumero()), ancho / 2f, 100 + extra, texto);
        texto.setTextSize(52);
        lienzo.drawText(getString(R.string.qr_codigo, datos.getCodigo()), ancho / 2f, arriba + qr.getHeight() + 60, texto);
        texto.setTypeface(Typeface.DEFAULT);
        texto.setTextSize(36);
        texto.setColor(Color.DKGRAY);
        lienzo.drawText(getString(R.string.app_name), ancho / 2f, arriba + qr.getHeight() + 120, texto);
        return hoja;
    }

    /** Recorta con "…" un texto que no cabe en el ancho de la imagen. */
    private static String ajustar(String texto, Paint pintura, int anchoMaximo) {
        if (pintura.measureText(texto) <= anchoMaximo) {
            return texto;
        }
        String corto = texto;
        while (corto.length() > 1 && pintura.measureText(corto + "…") > anchoMaximo) {
            corto = corto.substring(0, corto.length() - 1);
        }
        return corto.trim() + "…";
    }

    /**
     * Guarda el QR como PNG en la caché y lo pasa a otra app (WhatsApp, Drive, imprimir...).
     */
    private void compartir(Bitmap imagen, int numero) {
        try {
            File carpeta = new File(getCacheDir(), "qr");
            if (!carpeta.exists() && !carpeta.mkdirs()) {
                throw new IOException("No se pudo crear " + carpeta);
            }
            File archivo = new File(carpeta, "mesa_" + numero + ".png");
            try (FileOutputStream salida = new FileOutputStream(archivo)) {
                imagen.compress(Bitmap.CompressFormat.PNG, 100, salida);
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".archivos", archivo);
            String titulo = getString(R.string.qr_compartir_titulo, numero);
            Intent enviar = new Intent(Intent.ACTION_SEND)
                    .setType("image/png")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .putExtra(Intent.EXTRA_SUBJECT, titulo)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            enviar.setClipData(ClipData.newRawUri(titulo, uri));
            startActivity(Intent.createChooser(enviar, getString(R.string.qr_compartir)));
        } catch (IOException | IllegalArgumentException e) {
            Log.e("OrderEasy", "No se pudo compartir el QR", e);
            Snackbar.make(vista.raiz, R.string.qr_error, Snackbar.LENGTH_LONG).show();
        }
    }
}
