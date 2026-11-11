package com.example.ordereasy.ui.cliente;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityMenuListaBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.NombreRestaurante;
import com.google.android.material.snackbar.Snackbar;

/** Figma: "Menu - Categorías". Es la pantalla base del cliente durante su visita. */
public class CategoriasActivity extends AppCompatActivity {

    private ActivityMenuListaBinding vista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityMenuListaBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.menu_titulo), R.color.modulo_cliente, null, null);

        NombreRestaurante.mostrarConMesa(this, vista.subtitulo);
        MenuViewModel modelo = new ViewModelProvider(this).get(MenuViewModel.class);

        CategoriaAdapter adaptador = new CategoriaAdapter(c -> {
            Intent intent = new Intent(this, ProductosActivity.class);
            intent.putExtra(NavegacionCliente.EXTRA_CATEGORIA_ID, c.getId());
            intent.putExtra(NavegacionCliente.EXTRA_CATEGORIA_NOMBRE, c.getNombre());
            startActivity(intent);
        });
        vista.lista.setAdapter(adaptador);

        vista.btnInferior.setVisibility(View.VISIBLE);
        vista.btnInferior.setText(R.string.menu_mis_pedidos);
        vista.btnInferior.setTextSize(14);
        vista.btnInferior.setOnClickListener(v -> NavegacionCliente.abrirSeguimiento(this));

        modelo.categorias().observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            if (!r.esExito()) {
                Snackbar.make(vista.raiz, r.getMensaje(), Snackbar.LENGTH_LONG).show();
                return;
            }
            adaptador.submitList(r.getDato());
            vista.textoVacio.setText(R.string.menu_vacio);
            vista.textoVacio.setVisibility(r.getDato().isEmpty() ? View.VISIBLE : View.GONE);
        });
        modelo.getUnidadesEnCarrito().observe(this, n ->
                Encabezado.mostrarCarrito(vista.barra, n, v -> NavegacionCliente.abrirCarrito(this)));
    }
}
