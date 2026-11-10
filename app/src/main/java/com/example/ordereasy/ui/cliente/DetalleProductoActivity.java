package com.example.ordereasy.ui.cliente;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.databinding.ActivityDetalleProductoBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Fotos;
import com.example.ordereasy.util.Formato;
import com.google.android.material.snackbar.Snackbar;

/** Figma: "Detalle del producto". La foto llega hasta arriba de la pantalla (sin encabezado). */
public class DetalleProductoActivity extends AppCompatActivity {

    private ActivityDetalleProductoBinding vista;
    private DetalleProductoViewModel modelo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityDetalleProductoBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        // La zona de la foto hace de "encabezado": cubre también la barra de estado.
        vista.zonaFoto.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT; // 260 dp + barra de estado
        vista.foto.getLayoutParams().height = (int) (260 * getResources().getDisplayMetrics().density);
        Bordes.aplicar(this, vista.raiz, vista.zonaFoto);
        // El fondo de la foto es claro: íconos oscuros en la barra de estado.
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(true);

        modelo = new ViewModelProvider(this).get(DetalleProductoViewModel.class);
        modelo.cargar(getIntent().getStringExtra(NavegacionCliente.EXTRA_PRODUCTO_ID));

        vista.btnVolver.setOnClickListener(v -> finish());
        vista.btnSumar.setOnClickListener(v -> modelo.sumar());
        vista.btnRestar.setOnClickListener(v -> modelo.restar());
        vista.btnAgregar.setOnClickListener(v -> modelo.agregar());
        vista.btnAgregar.setEnabled(false);
        vista.progreso.setVisibility(View.VISIBLE);

        modelo.getProducto().observe(this, p -> {
            vista.progreso.setVisibility(View.GONE);
            vista.nombre.setText(p.getNombre());
            vista.precio.setText(Formato.precio(p.getPrecioCentavos()));
            vista.descripcion.setText(p.getDescripcion());
            Fotos.cargar(vista.foto, p.getFotoUrl());
            pintarBoton();
        });
        modelo.getCantidad().observe(this, n -> {
            vista.cantidad.setText(String.valueOf(n));
            pintarBoton();
        });
        modelo.getAgregado().observe(this, evento -> {
            Producto p = modelo.getProducto().getValue();
            if (evento.tomar() != null && p != null) {
                Toast.makeText(this, getString(R.string.menu_agregado, p.getNombre()), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        modelo.getError().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /** "Agregar al pedido — $12.50" con el total según la cantidad; "Producto agotado" si no hay. */
    private void pintarBoton() {
        Producto p = modelo.getProducto().getValue();
        Integer n = modelo.getCantidad().getValue();
        if (p == null || n == null) {
            return;
        }
        boolean disponible = p.isDisponible();
        vista.selectorCantidad.setVisibility(disponible ? View.VISIBLE : View.GONE);
        vista.btnAgregar.setEnabled(disponible);
        vista.btnAgregar.setAlpha(disponible ? 1f : 0.5f);
        vista.btnAgregar.setText(disponible
                ? getString(R.string.detalle_agregar, Formato.precio(p.getPrecioCentavos() * n))
                : getString(R.string.detalle_agotado));
    }
}
