package com.example.ordereasy.ui.cliente;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.databinding.ActivityMenuListaBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.NombreRestaurante;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

/** Figma: "Menu - Productos de Categoría". */
public class ProductosActivity extends AppCompatActivity {

    private ActivityMenuListaBinding vista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityMenuListaBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());

        String categoriaId = getIntent().getStringExtra(NavegacionCliente.EXTRA_CATEGORIA_ID);
        String nombre = getIntent().getStringExtra(NavegacionCliente.EXTRA_CATEGORIA_NOMBRE);
        Encabezado.configurar(vista.barra, nombre == null ? "" : nombre.toUpperCase(Locale.ROOT),
                R.color.modulo_cliente, v -> finish(), null);

        NombreRestaurante.mostrarConMesa(this, vista.subtitulo);
        MenuViewModel modelo = new ViewModelProvider(this).get(MenuViewModel.class);

        ProductoAdapter adaptador = new ProductoAdapter(new ProductoAdapter.Acciones() {
            @Override
            public void verDetalle(Producto p) {
                Intent intent = new Intent(ProductosActivity.this, DetalleProductoActivity.class);
                intent.putExtra(NavegacionCliente.EXTRA_PRODUCTO_ID, p.getId());
                startActivity(intent);
            }

            @Override
            public void agregarUno(Producto p) {
                modelo.agregarUno(p, getString(R.string.menu_agregado, p.getNombre()));
            }
        });
        vista.lista.setAdapter(adaptador);

        modelo.productos(categoriaId).observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            if (!r.esExito()) {
                Snackbar.make(vista.raiz, r.getMensaje(), Snackbar.LENGTH_LONG).show();
                return;
            }
            adaptador.submitList(r.getDato());
            vista.textoVacio.setText(R.string.menu_categoria_vacia);
            vista.textoVacio.setVisibility(r.getDato().isEmpty() ? View.VISIBLE : View.GONE);
        });
        modelo.getUnidadesEnCarrito().observe(this, n ->
                Encabezado.mostrarCarrito(vista.barra, n, v -> NavegacionCliente.abrirCarrito(this)));
        modelo.getMensaje().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_SHORT)
                        .setAction(R.string.menu_ver_pedido, v -> NavegacionCliente.abrirCarrito(this))
                        .show();
            }
        });
    }
}
