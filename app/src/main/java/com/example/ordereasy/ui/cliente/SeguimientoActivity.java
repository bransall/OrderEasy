package com.example.ordereasy.ui.cliente;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.databinding.ActivitySeguimientoBinding;
import com.example.ordereasy.databinding.ViewPasoSeguimientoBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Estados;
import com.example.ordereasy.ui.comun.Modulos;
import com.example.ordereasy.util.Formato;
import com.example.ordereasy.util.Resultado;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Figma: "Seguimiento de la orden". Línea de tiempo Recibida → Cocinando → Lista → Entregada,
 * selector cuando la visita tiene varias órdenes, avisos en pantalla y "Terminar visita".
 */
public class SeguimientoActivity extends AppCompatActivity {

    private static final EstadoOrden[] PASOS = {
            EstadoOrden.RECIBIDA, EstadoOrden.COCINANDO, EstadoOrden.LISTA, EstadoOrden.ENTREGADA};

    private ActivitySeguimientoBinding vista;
    private SeguimientoViewModel modelo;
    private List<Orden> ultimaLista;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivitySeguimientoBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.seguimiento_titulo), R.color.modulo_cliente,
                null, null);

        modelo = new ViewModelProvider(this).get(SeguimientoViewModel.class);
        if (!modelo.hayVisita()) {
            Modulos.irAlInicio(this);
            finish();
            return;
        }

        vista.btnPedirMas.setOnClickListener(v -> {
            startActivity(new Intent(this, CategoriasActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            finish();
        });
        vista.btnTerminar.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.seguimiento_terminar_titulo)
                .setMessage(R.string.seguimiento_terminar_mensaje)
                .setPositiveButton(R.string.seguimiento_terminar, (d, w) -> modelo.terminar())
                .setNegativeButton(R.string.cancelar, null)
                .show());

        modelo.getOrdenes().observe(this, this::mostrarOrdenes);
        modelo.getOrdenElegidaId().observe(this, id -> {
            pintarSelector();
            pintar();
        });
        modelo.getAviso().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                vista.raiz.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
        modelo.getTerminando().observe(this, t -> {
            vista.btnTerminar.setEnabled(!t);
            vista.btnTerminar.setText(t ? R.string.seguimiento_terminando : R.string.seguimiento_terminar);
        });
        modelo.getError().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
        modelo.getVisitaTerminada().observe(this, evento -> {
            if (evento.tomar() != null) {
                Toast.makeText(this, R.string.seguimiento_gracias, Toast.LENGTH_LONG).show();
                Modulos.irAlInicio(this);
            }
        });
        modelo.getVisitaCerradaPorFuera().observe(this, evento -> {
            if (evento.tomar() != null) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.seguimiento_visita_terminada_titulo)
                        .setMessage(R.string.seguimiento_visita_terminada_mensaje)
                        .setCancelable(false)
                        .setPositiveButton(R.string.aceptar, (d, w) -> Modulos.irAlInicio(this))
                        .show();
            }
        });
    }

    /** Refresca cada 30 s el "Tiempo estimado" sin esperar cambios de Firestore. */
    private final Runnable refresco = new Runnable() {
        @Override
        public void run() {
            pintar();
            handler.postDelayed(this, 30_000);
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(refresco, 30_000);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(refresco);
        super.onStop();
    }

    private void mostrarOrdenes(Resultado<List<Orden>> r) {
        if (!r.esExito()) {
            Snackbar.make(vista.raiz, r.getMensaje(), Snackbar.LENGTH_LONG).show();
            return;
        }
        ultimaLista = r.getDato();
        pintarSelector();
        pintar();
    }

    /** Chips "#128 #129…" para cambiar de orden (solo si hay más de una). */
    private void pintarSelector() {
        if (ultimaLista == null) {
            return;
        }
        vista.chipsOrdenes.removeAllViews();
        boolean varias = ultimaLista != null && ultimaLista.size() > 1;
        vista.selectorOrdenes.setVisibility(varias ? View.VISIBLE : View.GONE);
        if (!varias) {
            return;
        }
        Orden mostrada = SeguimientoViewModel.ordenAMostrar(ultimaLista, modelo.getOrdenElegidaId().getValue());
        int margen = (int) (8 * getResources().getDisplayMetrics().density);
        for (Orden o : ultimaLista) {
            TextView chip = (TextView) getLayoutInflater().inflate(R.layout.item_chip_orden, vista.chipsOrdenes, false);
            chip.setText(Formato.numeroOrden(o.getNumero()));
            boolean elegido = mostrada != null && o.getId().equals(mostrada.getId());
            if (elegido) {
                chip.setBackgroundResource(R.drawable.bg_chip_seleccionado);
                chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.modulo_cliente)));
                chip.setTextColor(ContextCompat.getColor(this, R.color.white));
            }
            chip.setOnClickListener(v -> modelo.elegirOrden(o.getId()));
            ((android.widget.LinearLayout.LayoutParams) chip.getLayoutParams()).setMarginEnd(margen);
            vista.chipsOrdenes.addView(chip);
        }
    }

    private void pintar() {
        if (ultimaLista == null) {
            return;
        }
        Orden orden = SeguimientoViewModel.ordenAMostrar(ultimaLista, modelo.getOrdenElegidaId().getValue());
        int mesa = modelo.getMesaNumero();
        if (orden == null) {
            vista.subtitulo.setText(getString(R.string.seguimiento_subtitulo_sin_orden, mesa));
            vista.textoSinOrdenes.setVisibility(View.VISIBLE);
            vista.detalleOrden.setVisibility(View.GONE);
            return;
        }
        vista.textoSinOrdenes.setVisibility(View.GONE);
        vista.detalleOrden.setVisibility(View.VISIBLE);
        vista.subtitulo.setText(getString(R.string.seguimiento_subtitulo, mesa, Formato.numeroOrden(orden.getNumero())));
        vista.textoCancelada.setVisibility(orden.getEstado() == EstadoOrden.CANCELADA ? View.VISIBLE : View.GONE);
        vista.resumen.setText(orden.resumenItems());
        vista.total.setText(getString(R.string.seguimiento_total, Formato.precio(orden.getTotalCentavos())));

        int actual = indiceDe(orden.getEstado());
        pintarPaso(vista.paso1, 0, actual, getString(R.string.paso_recibida), getString(R.string.paso_recibida_ayuda));
        pintarPaso(vista.paso2, 1, actual, getString(R.string.paso_cocinando), textoCocinando(orden));
        pintarPaso(vista.paso3, 2, actual, getString(R.string.paso_lista), getString(R.string.paso_lista_ayuda));
        pintarPaso(vista.paso4, 3, actual, getString(R.string.paso_entregada), getString(R.string.paso_entregada_ayuda));
    }

    private String textoCocinando(Orden orden) {
        Integer minutos = orden.getMinutosEstimados();
        if (minutos == null) {
            return getString(R.string.paso_cocinando_espera);
        }
        String texto = getString(R.string.paso_cocinando_tiempo, minutos);
        if (orden.getEstado() == EstadoOrden.COCINANDO && orden.getHoraInicioPreparacion() != null) {
            texto += " · " + Formato.textoTiempoParaCliente(orden.getHoraInicioPreparacion().toDate(),
                    minutos, System.currentTimeMillis());
        }
        return texto;
    }

    /** Posición del estado en la línea de tiempo; una orden cancelada se queda en "Recibida". */
    private static int indiceDe(EstadoOrden estado) {
        for (int i = 0; i < PASOS.length; i++) {
            if (PASOS[i] == estado) {
                return i;
            }
        }
        return 0;
    }

    /**
     * Paso completado: color de su estado con ✓. Paso actual: color de su estado con su número
     * (Entregada, al ser el último, se muestra completado). Paso pendiente: gris.
     */
    private void pintarPaso(ViewPasoSeguimientoBinding paso, int indice, int actual, String titulo, String descripcion) {
        EstadoOrden estado = PASOS[indice];
        boolean completado = indice < actual || (indice == actual && estado == EstadoOrden.ENTREGADA);
        boolean enCurso = indice == actual && !completado;
        boolean alcanzado = completado || enCurso;

        int fondo = alcanzado ? Estados.fondo(estado) : R.color.paso_pendiente;
        int texto = alcanzado ? Estados.texto(estado) : R.color.texto_gris;
        paso.circulo.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, fondo)));
        paso.circulo.setTextColor(ContextCompat.getColor(this, texto));
        paso.circulo.setText(completado ? "✓" : String.valueOf(indice + 1));

        paso.titulo.setText(titulo);
        paso.titulo.setTextColor(ContextCompat.getColor(this, alcanzado ? R.color.texto_titulo : R.color.texto_gris));
        paso.descripcion.setText(descripcion);
    }
}
