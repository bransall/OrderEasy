package com.example.ordereasy.ui.mesero;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityListaOrdenesBinding;
import com.example.ordereasy.domain.usecase.mesero.ObtenerOrdenesListas;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Modulos;
import com.google.android.material.snackbar.Snackbar;

/**
 * Figma: "Órdenes listas para entregar" (mesero). Una orden aparece aquí en cuanto la cocina la
 * marca como lista; el teléfono vibra cuando llega una nueva. Arriba aparece el aviso
 * "N mesas pidieron la cuenta", que lleva a Cuentas por cobrar.
 */
public class OrdenesListasActivity extends AppCompatActivity {

    static final String EXTRA_ORDEN_ID = "ordenId";

    private ActivityListaOrdenesBinding vista;
    private OrdenListaAdapter adaptador;
    private int cantidadAnterior = -1;
    private int cuentasAnteriores = -1;
    private final Handler handler = new Handler(Looper.getMainLooper());

    /** Recalcula "Lista hace N min" cada 30 segundos. */
    private final Runnable refresco = new Runnable() {
        @Override
        public void run() {
            adaptador.notifyItemRangeChanged(0, adaptador.getItemCount());
            handler.postDelayed(this, 30_000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!OrderEasyApp.getInstancia().getContenedor().getRestaurarSesion().haySesionGuardada()) {
            Modulos.irAlInicio(this);
            finish();
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityListaOrdenesBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());

        OrdenesListasViewModel modelo = new ViewModelProvider(this).get(OrdenesListasViewModel.class);
        Encabezado.configurar(vista.barra, getString(R.string.mesero_titulo), R.color.modulo_mesero, null, v -> {
            modelo.salir();
            Modulos.irAlInicio(this);
        });

        adaptador = new OrdenListaAdapter(o -> startActivity(
                new Intent(this, DetalleEntregaActivity.class).putExtra(EXTRA_ORDEN_ID, o.getId())));
        vista.lista.setAdapter(adaptador);
        vista.textoVacio.setText(R.string.mesero_sin_ordenes);

        modelo.getOrdenes().observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            if (!r.esExito()) {
                Snackbar.make(vista.raiz, r.getMensaje(), Snackbar.LENGTH_LONG).show();
                return;
            }
            int cantidad = r.getDato().size();
            if (cantidadAnterior >= 0 && cantidad > cantidadAnterior) {
                vista.raiz.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
            cantidadAnterior = cantidad;
            adaptador.submitList(r.getDato());
            vista.contador.setText(ObtenerOrdenesListas.textoContador(r.getDato()));
            vista.textoVacio.setVisibility(cantidad == 0 ? View.VISIBLE : View.GONE);
        });

        vista.avisoCuentas.setOnClickListener(v -> startActivity(new Intent(this, CuentasPorCobrarActivity.class)));
        modelo.getCuentas().observe(this, r -> {
            if (!r.esExito()) {
                return;
            }
            int cuentas = r.getDato().size();
            if (cuentasAnteriores >= 0 && cuentas > cuentasAnteriores) {
                vista.raiz.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
            cuentasAnteriores = cuentas;
            vista.avisoCuentas.setVisibility(cuentas > 0 ? View.VISIBLE : View.GONE);
            vista.textoCuentas.setText(getResources().getQuantityString(R.plurals.mesero_cuentas_aviso,
                    cuentas, cuentas));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (adaptador != null) {
            handler.postDelayed(refresco, 30_000);
        }
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(refresco);
        super.onStop();
    }
}
