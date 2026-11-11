package com.example.ordereasy.ui.cocina;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.databinding.ActivityDetalleCocinaBinding;
import com.example.ordereasy.databinding.ItemProductoOrdenBinding;
import com.example.ordereasy.domain.usecase.cocina.ObtenerOrdenesActivas;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Estados;
import com.example.ordereasy.ui.comun.Tiempos;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.Formato;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/**
 * Figma: "Detalle de orden". Según el estado:
 * - Recibida: "Iniciar preparación" (pide los minutos estimados).
 * - Cocinando: tiempo estimado editable y "Marcar como lista".
 * - Lista / Entregada / Cancelada: solo información.
 */
public class DetalleCocinaActivity extends AppCompatActivity {

    private static final int MINUTOS_SUGERIDOS = 15;

    private ActivityDetalleCocinaBinding vista;
    private DetalleCocinaViewModel modelo;
    private String ordenId;
    private Orden actual;
    private final Handler handler = new Handler(Looper.getMainLooper());

    /** Recalcula "Listo en ~N min" / "Atrasada +N min" cada 30 segundos. */
    private final Runnable refresco = new Runnable() {
        @Override
        public void run() {
            pintarTiempo();
            handler.postDelayed(this, 30_000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityDetalleCocinaBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.detalle_orden_titulo), R.color.modulo_cocina,
                v -> finish(), null);

        ordenId = getIntent().getStringExtra(OrdenesCocinaActivity.EXTRA_ORDEN_ID);
        modelo = new ViewModelProvider(this).get(DetalleCocinaViewModel.class);

        vista.btnAccion.setOnClickListener(v -> alPulsarAccion());
        vista.btnGuardarMinutos.setOnClickListener(v -> guardarMinutos());
        vista.campoMinutos.setOnEditorActionListener((v, accion, e) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                guardarMinutos();
                return true;
            }
            return false;
        });
        vista.campoMinutos.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                boolean cambio = actual != null && actual.getMinutosEstimados() != null
                        && !String.valueOf(actual.getMinutosEstimados()).equals(s.toString());
                vista.btnGuardarMinutos.setVisibility(cambio ? View.VISIBLE : View.GONE);
            }
        });

        modelo.orden(ordenId).observe(this, r -> {
            if (!r.esExito()) {
                Snackbar.make(vista.raiz, r.getMensaje(), Snackbar.LENGTH_LONG).show();
                return;
            }
            if (r.getDato() == null) {
                finish();
                return;
            }
            mostrar(r.getDato());
        });
        modelo.getProcesando().observe(this, p -> {
            vista.btnAccion.setEnabled(!p);
            vista.btnGuardarMinutos.setEnabled(!p);
        });
        modelo.getMensaje().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void mostrar(Orden orden) {
        Integer minutosAntes = actual == null ? null : actual.getMinutosEstimados();
        actual = orden;
        String hora = orden.getHoraCreacion() == null ? "" : Formato.hora(orden.getHoraCreacion().toDate());
        vista.subtitulo.setText(getString(R.string.detalle_orden_subtitulo, orden.getMesaNumero(),
                Formato.numeroOrden(orden.getNumero()), hora) + Tiempos.sufijo(orden.getTiempo()));

        vista.productos.removeAllViews();
        if (orden.getItems() != null) {
            ItemOrden anterior = null;
            for (ItemOrden item : orden.getItems()) {
                Tiempos.encabezadoSiCambia(vista.productos, anterior, item);
                anterior = item;
                ItemProductoOrdenBinding fila = ItemProductoOrdenBinding.inflate(
                        LayoutInflater.from(this), vista.productos, false);
                fila.cantidad.setText(item.getCantidad() + "x");
                fila.nombre.setText(item.getNombre());
                vista.productos.addView(fila.getRoot());
            }
        }

        EstadoOrden estado = orden.getEstado();
        Estados.pintarBadge(vista.badge, estado);

        boolean cocinando = estado == EstadoOrden.COCINANDO;
        vista.seccionMinutos.setVisibility(cocinando ? View.VISIBLE : View.GONE);
        // Solo se reescribe el campo si los minutos cambiaron en el servidor (no mientras el cocinero escribe).
        if (cocinando && orden.getMinutosEstimados() != null
                && !orden.getMinutosEstimados().equals(minutosAntes)) {
            vista.campoMinutos.setText(String.valueOf(orden.getMinutosEstimados()));
        }
        pintarTiempo();

        switch (estado) {
            case RECIBIDA:
                mostrarAccion(R.string.cocina_iniciar);
                mostrarNota(0);
                break;
            case COCINANDO:
                mostrarAccion(R.string.cocina_marcar_lista);
                mostrarNota(0);
                break;
            case LISTA:
                mostrarAccion(0);
                mostrarNota(R.string.cocina_nota_lista);
                break;
            case ENTREGADA:
                mostrarAccion(0);
                mostrarNota(R.string.cocina_nota_entregada);
                break;
            default:
                mostrarAccion(0);
                mostrarNota(R.string.cocina_nota_cancelada);
                break;
        }
    }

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

    /** Tiempo de referencia: en color de cocina mientras va a tiempo, en rojo si se atrasó. */
    private void pintarTiempo() {
        if (actual == null || actual.getEstado() != EstadoOrden.COCINANDO) {
            return;
        }
        long ahora = System.currentTimeMillis();
        vista.textoTiempo.setText(ObtenerOrdenesActivas.textoTiempo(actual, ahora));
        vista.textoTiempo.setTextColor(ContextCompat.getColor(this,
                ObtenerOrdenesActivas.estaAtrasada(actual, ahora) ? R.color.error : R.color.modulo_cocina));
    }

    private void mostrarAccion(int texto) {
        vista.btnAccion.setVisibility(texto == 0 ? View.GONE : View.VISIBLE);
        if (texto != 0) {
            vista.btnAccion.setText(texto);
        }
    }

    private void mostrarNota(int texto) {
        vista.nota.setVisibility(texto == 0 ? View.GONE : View.VISIBLE);
        if (texto != 0) {
            vista.nota.setText(texto);
        }
    }

    private void alPulsarAccion() {
        if (actual == null) {
            return;
        }
        if (actual.getEstado() == EstadoOrden.RECIBIDA) {
            pedirMinutosEIniciar();
        } else if (actual.getEstado() == EstadoOrden.COCINANDO) {
            modelo.marcarLista(ordenId);
        }
    }

    /** Diálogo "¿Cuánto tiempo tomará?" con 15 minutos sugeridos. */
    private void pedirMinutosEIniciar() {
        View contenido = getLayoutInflater().inflate(R.layout.dialogo_minutos, null);
        EditText campo = contenido.findViewById(R.id.campoMinutos);
        campo.setText(String.valueOf(MINUTOS_SUGERIDOS));
        campo.setSelection(campo.getText().length());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cocina_minutos_titulo)
                .setMessage(R.string.cocina_minutos_mensaje)
                .setView(contenido)
                .setPositiveButton(R.string.cocina_iniciar, (d, w) -> modelo.iniciar(ordenId, leerMinutos(campo)))
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void guardarMinutos() {
        int minutos = leerMinutos(vista.campoMinutos);
        modelo.actualizarMinutos(ordenId, minutos, getString(R.string.cocina_minutos_guardados, minutos));
        vista.campoMinutos.clearFocus();
    }

    /** Lee los minutos; si el campo está vacío o es inválido devuelve 0 y el backend responde el error. */
    private static int leerMinutos(EditText campo) {
        try {
            int minutos = Integer.parseInt(campo.getText().toString().trim());
            return Math.min(minutos, Constantes.MAX_MINUTOS_ESTIMADOS + 1);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
