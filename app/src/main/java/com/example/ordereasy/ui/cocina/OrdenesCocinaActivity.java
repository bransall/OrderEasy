package com.example.ordereasy.ui.cocina;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityListaOrdenesBinding;
import com.example.ordereasy.domain.usecase.cocina.ObtenerOrdenesActivas;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Modulos;
import com.google.android.material.snackbar.Snackbar;

/** Figma: "Órdenes activas" (cocina). Las órdenes nuevas aparecen solas, la más antigua primero. */
public class OrdenesCocinaActivity extends AppCompatActivity {

    static final String EXTRA_ORDEN_ID = "ordenId";

    private ActivityListaOrdenesBinding vista;
    private OrdenCocinaAdapter adaptador;
    private final Handler handler = new Handler(Looper.getMainLooper());

    /** Recalcula "Listo en ~N min" cada 30 segundos. */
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

        OrdenesCocinaViewModel modelo = new ViewModelProvider(this).get(OrdenesCocinaViewModel.class);
        Encabezado.configurar(vista.barra, getString(R.string.cocina_titulo), R.color.modulo_cocina, null, v -> {
            modelo.salir();
            Modulos.irAlInicio(this);
        });

        adaptador = new OrdenCocinaAdapter(o -> startActivity(
                new Intent(this, DetalleCocinaActivity.class).putExtra(EXTRA_ORDEN_ID, o.getId())));
        vista.lista.setAdapter(adaptador);
        vista.textoVacio.setText(R.string.cocina_sin_ordenes);

        modelo.getOrdenes().observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            if (!r.esExito()) {
                Snackbar.make(vista.raiz, r.getMensaje(), Snackbar.LENGTH_LONG).show();
                return;
            }
            adaptador.submitList(r.getDato());
            vista.contador.setText(ObtenerOrdenesActivas.textoContador(r.getDato()));
            vista.textoVacio.setVisibility(r.getDato().isEmpty() ? View.VISIBLE : View.GONE);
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
