package com.example.ordereasy.ui.mesero;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.databinding.ActivityDetalleEntregaBinding;
import com.example.ordereasy.databinding.ItemCheckEntregaBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Tiempos;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.util.Formato;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Figma: "Detalles de entrega". El mesero toca cada producto para verificarlo; "Marcar como
 * entregada" se activa cuando todos están marcados.
 */
public class DetalleEntregaActivity extends AppCompatActivity {

    private ActivityDetalleEntregaBinding vista;
    private DetalleEntregaViewModel modelo;
    private String ordenId;
    private int totalProductos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityDetalleEntregaBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.entrega_titulo), R.color.modulo_mesero,
                v -> finish(), null);

        ordenId = getIntent().getStringExtra(OrdenesListasActivity.EXTRA_ORDEN_ID);
        modelo = new ViewModelProvider(this).get(DetalleEntregaViewModel.class);

        vista.btnEntregar.setOnClickListener(v -> modelo.entregar(ordenId));

        modelo.orden(ordenId).observe(this, r -> {
            if (!r.esExito()) {
                Snackbar.make(vista.raiz, r.getMensaje(), Snackbar.LENGTH_LONG).show();
                return;
            }
            Orden orden = r.getDato();
            if (orden == null) {
                finish();
                return;
            }
            // Si otro mesero ya la entregó, no se puede volver a marcar.
            boolean laEstoyEntregando = Boolean.TRUE.equals(modelo.getProcesando().getValue())
                    || modelo.getEntregada().getValue() != null;
            if (orden.getEstado() != EstadoOrden.LISTA && !laEstoyEntregando) {
                Toast.makeText(this, R.string.entrega_ya_no_lista, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            mostrar(orden);
        });
        modelo.getProcesando().observe(this, p -> actualizarBoton());
        modelo.getError().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
        modelo.getEntregada().observe(this, evento -> {
            Orden orden = evento.tomar();
            if (orden != null) {
                Toast.makeText(this, getString(R.string.entrega_hecha, Formato.numeroOrden(orden.getNumero())),
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void mostrar(Orden orden) {
        vista.mesa.setText(getString(R.string.mesa_numero, orden.getMesaNumero()) + Tiempos.sufijo(orden.getTiempo()));
        vista.productos.removeAllViews();
        List<ItemOrden> items = orden.getItems();
        totalProductos = items == null ? 0 : items.size();
        for (int i = 0; i < totalProductos; i++) {
            ItemOrden item = items.get(i);
            Tiempos.encabezadoSiCambia(vista.productos, i == 0 ? null : items.get(i - 1), item);
            ItemCheckEntregaBinding fila = ItemCheckEntregaBinding.inflate(
                    LayoutInflater.from(this), vista.productos, false);
            fila.cantidad.setText(item.getCantidad() + "x");
            fila.nombre.setText(item.getNombre());
            int posicion = i;
            pintarCheck(fila, modelo.estaMarcado(posicion));
            fila.getRoot().setOnClickListener(v -> {
                modelo.alternar(posicion);
                pintarCheck(fila, modelo.estaMarcado(posicion));
                actualizarBoton();
            });
            vista.productos.addView(fila.getRoot());
        }
        actualizarBoton();
    }

    private static void pintarCheck(ItemCheckEntregaBinding fila, boolean marcado) {
        fila.check.setBackgroundResource(marcado ? R.drawable.bg_check_marcado : R.drawable.bg_check_vacio);
        fila.check.setText(marcado ? "✓" : "");
    }

    private void actualizarBoton() {
        boolean listo = modelo.todosMarcados(totalProductos)
                && !Boolean.TRUE.equals(modelo.getProcesando().getValue());
        vista.btnEntregar.setEnabled(listo);
        vista.btnEntregar.setAlpha(listo ? 1f : 0.5f);
    }
}
