package com.example.ordereasy.ui.admin;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityListaAdminBinding;
import com.example.ordereasy.databinding.ViewFiltrosHistorialBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.util.Periodo;
import com.google.android.material.snackbar.Snackbar;

/** Figma: "Historial de órdenes" con los filtros Hoy / Esta semana / Este mes. */
public class HistorialActivity extends AppCompatActivity {

    /** Cuántas filas antes del final se pide la página siguiente. */
    private static final int ANTICIPO = 4;

    private ActivityListaAdminBinding vista;
    private ViewFiltrosHistorialBinding filtros;
    private HistorialViewModel modelo;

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
        Encabezado.configurar(vista.barra, getString(R.string.historial_titulo), R.color.modulo_admin,
                v -> finish(), null);

        modelo = new ViewModelProvider(this).get(HistorialViewModel.class);

        vista.cabecera.setVisibility(View.VISIBLE);
        filtros = ViewFiltrosHistorialBinding.inflate(getLayoutInflater(), vista.cabecera, true);
        filtros.chipHoy.setOnClickListener(v -> modelo.elegir(Periodo.HOY));
        filtros.chipSemana.setOnClickListener(v -> modelo.elegir(Periodo.SEMANA));
        filtros.chipMes.setOnClickListener(v -> modelo.elegir(Periodo.MES));

        HistorialAdapter adapter = new HistorialAdapter();
        vista.lista.setAdapter(adapter);
        vista.lista.setPadding(vista.lista.getPaddingLeft(), Math.round(14 * getResources().getDisplayMetrics().density),
                vista.lista.getPaddingRight(), Math.round(24 * getResources().getDisplayMetrics().density));
        vista.textoVacio.setText(R.string.historial_vacio);
        vista.lista.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView lista, int dx, int dy) {
                LinearLayoutManager lm = (LinearLayoutManager) lista.getLayoutManager();
                if (dy > 0 && lm != null && lm.findLastVisibleItemPosition() >= adapter.getItemCount() - ANTICIPO) {
                    modelo.cargarMas();
                }
            }
        });

        modelo.getPeriodo().observe(this, this::pintarFiltros);
        modelo.getOrdenes().observe(this, lista -> {
            adapter.submitList(lista, () -> {
                // Al cambiar de filtro, volver arriba.
                if (lista == null || lista.isEmpty()) {
                    vista.lista.scrollToPosition(0);
                }
            });
            boolean sinDatos = lista != null && lista.isEmpty();
            vista.textoVacio.setVisibility(sinDatos ? View.VISIBLE : View.GONE);
        });
        modelo.getCargando().observe(this, cargando -> {
            boolean primera = modelo.getOrdenes().getValue() == null;
            vista.progreso.setVisibility(cargando && primera ? View.VISIBLE : View.GONE);
        });
        modelo.getMensaje().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void pintarFiltros(Periodo elegido) {
        pintar(filtros.chipHoy, elegido == Periodo.HOY);
        pintar(filtros.chipSemana, elegido == Periodo.SEMANA);
        pintar(filtros.chipMes, elegido == Periodo.MES);
    }

    private void pintar(TextView chip, boolean seleccionado) {
        chip.setSelected(seleccionado);
        if (seleccionado) {
            chip.setBackgroundResource(R.drawable.bg_chip_seleccionado);
            chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.modulo_admin)));
            chip.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setBackgroundTintList(null);
            chip.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        }
    }
}
