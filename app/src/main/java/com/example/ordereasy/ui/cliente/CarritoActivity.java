package com.example.ordereasy.ui.cliente;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.local.CarritoItemEntity;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.databinding.ActivityCarritoBinding;
import com.example.ordereasy.domain.usecase.cliente.PedidoConfirmado;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.Formato;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** Figma: "Carrito y Confirmación". Tocar una línea permite cambiar la cantidad o quitarla. */
public class CarritoActivity extends AppCompatActivity {

    private ActivityCarritoBinding vista;
    private CarritoViewModel modelo;
    private long total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityCarritoBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.carrito_titulo), R.color.modulo_cliente,
                v -> finish(), null);

        modelo = new ViewModelProvider(this).get(CarritoViewModel.class);

        LineaCarritoAdapter adaptador = new LineaCarritoAdapter(this::editarLinea);
        vista.lista.setAdapter(adaptador);
        vista.btnVerMenu.setOnClickListener(v -> finish());
        vista.btnConfirmar.setOnClickListener(v -> modelo.confirmar());

        modelo.getItems().observe(this, items -> {
            adaptador.submitList(items);
            mostrarTotal(items);
        });
        modelo.getConfirmando().observe(this, c -> pintarBotonConfirmar());
        modelo.getError().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
        modelo.getConfirmado().observe(this, evento -> {
            PedidoConfirmado pedido = evento.tomar();
            if (pedido != null) {
                alConfirmar(pedido);
            }
        });
    }

    private void mostrarTotal(List<CarritoItemEntity> items) {
        boolean vacio = items == null || items.isEmpty();
        total = CarritoRepository.calcularTotal(items);
        vista.total.setText(Formato.precio(total));
        vista.filaTotal.setVisibility(vacio ? View.GONE : View.VISIBLE);
        vista.textoAyuda.setVisibility(vacio ? View.GONE : View.VISIBLE);
        vista.vacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        vista.btnConfirmar.setVisibility(vacio ? View.GONE : View.VISIBLE);
        pintarBotonConfirmar();
    }

    private void pintarBotonConfirmar() {
        boolean confirmando = Boolean.TRUE.equals(modelo.getConfirmando().getValue());
        vista.btnConfirmar.setEnabled(!confirmando);
        vista.btnConfirmar.setText(confirmando
                ? getString(R.string.carrito_confirmando)
                : getString(R.string.carrito_confirmar, Formato.precio(total)));
    }

    private void editarLinea(CarritoItemEntity item) {
        boolean puedeSumar = item.cantidad < Constantes.MAX_CANTIDAD_POR_PRODUCTO;
        String[] opciones = puedeSumar
                ? new String[]{getString(R.string.carrito_sumar), getString(R.string.carrito_restar),
                getString(R.string.carrito_eliminar)}
                : new String[]{getString(R.string.carrito_restar), getString(R.string.carrito_eliminar)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(item.nombre)
                .setItems(opciones, (d, cual) -> {
                    String elegida = opciones[cual];
                    if (elegida.equals(getString(R.string.carrito_sumar))) {
                        modelo.cambiarCantidad(item, item.cantidad + 1);
                    } else if (elegida.equals(getString(R.string.carrito_restar))) {
                        modelo.cambiarCantidad(item, item.cantidad - 1); // con 0 se quita
                    } else {
                        modelo.quitar(item);
                    }
                })
                .show();
    }

    /** Pedido enviado: al seguimiento. Si algún precio cambió, se avisa primero. */
    private void alConfirmar(PedidoConfirmado pedido) {
        if (!pedido.isCambiaronPrecios()) {
            NavegacionCliente.abrirSeguimiento(this);
            finish();
            return;
        }
        Orden orden = pedido.getOrden();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.carrito_precios_titulo)
                .setMessage(getString(R.string.carrito_precios_mensaje,
                        Formato.numeroOrden(orden.getNumero()), Formato.precio(orden.getTotalCentavos())))
                .setCancelable(false)
                .setPositiveButton(R.string.aceptar, (d, w) -> {
                    NavegacionCliente.abrirSeguimiento(this);
                    finish();
                })
                .show();
    }
}
