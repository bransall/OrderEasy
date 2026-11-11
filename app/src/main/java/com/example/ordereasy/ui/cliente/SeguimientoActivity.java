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
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.databinding.ActivitySeguimientoBinding;
import com.example.ordereasy.databinding.ViewPasoSeguimientoBinding;
import com.example.ordereasy.domain.reglas.ReglasVisita;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Estados;
import com.example.ordereasy.ui.comun.Modulos;
import com.example.ordereasy.ui.comun.NombreRestaurante;
import com.example.ordereasy.ui.comun.Tiempos;
import com.example.ordereasy.util.Formato;
import com.example.ordereasy.util.Resultado;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;

/**
 * Figma: "Seguimiento de la orden". Línea de tiempo Recibida → Cocinando → Lista → Entregada,
 * selector cuando la visita tiene varias órdenes, avisos en pantalla, "Tu cuenta" y el cierre:
 * "Terminar visita" sin consumo o "Pedir la cuenta" con consumo (la mesa se libera al cobrar).
 */
public class SeguimientoActivity extends AppCompatActivity {

    private static final EstadoOrden[] PASOS = {
            EstadoOrden.RECIBIDA, EstadoOrden.COCINANDO, EstadoOrden.LISTA, EstadoOrden.ENTREGADA};

    private ActivitySeguimientoBinding vista;
    private SeguimientoViewModel modelo;
    private List<Orden> ultimaLista;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** Nombre del restaurante (o null si no está configurado). */
    private String restaurante;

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
        vista.btnTerminar.setOnClickListener(v -> cerrarVisita());
        NombreRestaurante.observar(this, nombre -> {
            restaurante = nombre;
            vista.tituloCuenta.setText(nombre == null ? getString(R.string.seguimiento_cuenta_pedida_titulo)
                    : getString(R.string.seguimiento_cuenta_pedida_restaurante, nombre));
        });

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
        modelo.getProcesando().observe(this, t -> pintarCuenta());
        modelo.getEstadoVisita().observe(this, estado -> pintarCuenta());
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
        modelo.getVisitaFinalizada().observe(this, evento -> {
            if (evento.yaSeTomo()) {
                return;
            }
            Visita visita = evento.tomar();
            boolean pagada = visita != null && visita.getEstado() == EstadoVisita.CERRADA
                    && visita.getFormaPago() != null && visita.getTotalCobradoCentavos() != null;
            new MaterialAlertDialogBuilder(this)
                    .setTitle(!pagada ? getString(R.string.seguimiento_visita_terminada_titulo)
                            : restaurante == null ? getString(R.string.seguimiento_pagada_titulo)
                            : getString(R.string.seguimiento_pagada_titulo_restaurante, restaurante))
                    .setMessage(pagada
                            ? getString(R.string.seguimiento_pagada_mensaje,
                                    Formato.precio(visita.getTotalCobradoCentavos()),
                                    visita.getFormaPago().getEtiqueta().toLowerCase(Locale.ROOT))
                            : getString(R.string.seguimiento_visita_terminada_mensaje))
                    .setCancelable(false)
                    .setPositiveButton(R.string.aceptar, (d, w) -> Modulos.irAlInicio(this))
                    .show();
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
        pintarCuenta();
    }

    /**
     * Sin consumo: "Terminar visita" libera la mesa. Con consumo: "Pedir la cuenta" (solo cuando ya
     * se entregó todo lo que la cocina empezó).
     */
    private void cerrarVisita() {
        if (!ReglasVisita.tieneConsumo(ultimaLista)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.seguimiento_terminar_titulo)
                    .setMessage(R.string.seguimiento_terminar_mensaje)
                    .setPositiveButton(R.string.seguimiento_terminar, (d, w) -> modelo.terminar())
                    .setNegativeButton(R.string.cancelar, null)
                    .show();
            return;
        }
        boolean hayRecibidas = false;
        for (Orden o : ultimaLista) {
            if (o.getEstado() == EstadoOrden.COCINANDO || o.getEstado() == EstadoOrden.LISTA) {
                Snackbar.make(vista.raiz, R.string.seguimiento_cuenta_espera, Snackbar.LENGTH_LONG).show();
                return;
            }
            hayRecibidas |= o.getEstado() == EstadoOrden.RECIBIDA;
        }
        String mensaje = getString(R.string.seguimiento_cuenta_mensaje,
                Formato.precio(ReglasVisita.totalACobrar(ultimaLista)));
        if (hayRecibidas) {
            mensaje += getString(R.string.seguimiento_cuenta_cancela);
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.seguimiento_cuenta_titulo)
                .setMessage(mensaje)
                .setPositiveButton(R.string.seguimiento_pedir_cuenta, (d, w) -> modelo.pedirLaCuenta())
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    /** Tarjeta "Tu cuenta", botón de cierre y, con la cuenta pedida, el aviso de que pasarán a cobrar. */
    private void pintarCuenta() {
        boolean cuentaPedida = modelo.getEstadoVisita().getValue() == EstadoVisita.CUENTA_PEDIDA;
        long consumo = ReglasVisita.totalACobrar(ultimaLista);
        long pendiente = ReglasVisita.totalPendiente(ultimaLista);

        boolean hayOrdenes = ultimaLista != null && !ultimaLista.isEmpty();
        vista.tarjetaCuenta.setVisibility(hayOrdenes && !cuentaPedida ? View.VISIBLE : View.GONE);
        vista.consumo.setText(getString(R.string.seguimiento_consumo, Formato.precio(consumo)));
        vista.pendiente.setVisibility(pendiente > 0 ? View.VISIBLE : View.GONE);
        vista.pendiente.setText(getString(R.string.seguimiento_pendiente, Formato.precio(pendiente)));

        vista.avisoCuenta.setVisibility(cuentaPedida ? View.VISIBLE : View.GONE);
        vista.filaBotones.setVisibility(cuentaPedida ? View.GONE : View.VISIBLE);
        vista.totalCuenta.setText(getString(R.string.seguimiento_total_cuenta, Formato.precio(consumo)));
        vista.nota.setText(cuentaPedida ? R.string.seguimiento_nota_cuenta : R.string.seguimiento_nota);

        boolean ocupado = Boolean.TRUE.equals(modelo.getProcesando().getValue());
        boolean conConsumo = consumo > 0;
        vista.btnTerminar.setEnabled(!ocupado);
        if (ocupado) {
            vista.btnTerminar.setText(conConsumo ? R.string.seguimiento_pidiendo : R.string.seguimiento_terminando);
        } else {
            vista.btnTerminar.setText(conConsumo ? R.string.seguimiento_pedir_cuenta : R.string.seguimiento_terminar);
        }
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
            chip.setText(Formato.numeroOrden(o.getNumero())
                    + (o.getTiempo() == null ? "" : " · " + o.getTiempo().getEtiquetaCorta()));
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
        vista.subtitulo.setText(getString(R.string.seguimiento_subtitulo, mesa, Formato.numeroOrden(orden.getNumero()))
                + Tiempos.sufijo(orden.getTiempo()));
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
