package com.example.ordereasy.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.databinding.ActivityListaAdminBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.google.android.material.snackbar.Snackbar;

import java.util.Collections;
import java.util.List;

/** Figma: "Gestión del menú". Toca un producto para editarlo, o su etiqueta para cambiar la disponibilidad. */
public class ProductosAdminActivity extends AppCompatActivity {

    private ActivityListaAdminBinding vista;
    private ProductosAdminViewModel modelo;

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
        Encabezado.configurar(vista.barra, getString(R.string.admin_menu_titulo), R.color.modulo_admin,
                v -> finish(), null);

        modelo = new ViewModelProvider(this).get(ProductosAdminViewModel.class);

        ProductoAdminAdapter adapter = new ProductoAdminAdapter(new ProductoAdminAdapter.Acciones() {
            @Override
            public void editar(Producto producto) {
                startActivity(new Intent(ProductosAdminActivity.this, FormularioProductoActivity.class)
                        .putExtra(FormularioProductoActivity.EXTRA_PRODUCTO_ID, producto.getId()));
            }

            @Override
            public void cambiarDisponibilidad(Producto producto) {
                String nuevo = getString(producto.isDisponible() ? R.string.admin_agotado : R.string.admin_disponible);
                modelo.cambiarDisponibilidad(producto,
                        getString(R.string.admin_disponibilidad_cambiada, producto.getNombre(), nuevo.toLowerCase()));
            }
        });
        vista.lista.setAdapter(adapter);
        vista.textoVacio.setText(R.string.admin_menu_vacio);
        vista.btnAgregar.setVisibility(View.VISIBLE);
        vista.btnAgregar.setOnClickListener(v ->
                startActivity(new Intent(this, FormularioProductoActivity.class)));

        modelo.getProductos().observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            List<Producto> lista = r.esExito() && r.getDato() != null ? r.getDato() : Collections.emptyList();
            adapter.submitList(lista);
            vista.textoVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
            if (!r.esExito()) {
                vista.textoVacio.setText(r.getMensaje());
            }
        });
        modelo.getMensaje().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
