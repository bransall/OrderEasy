package com.example.ordereasy.ui.mesero;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.databinding.ActivityListaAdminBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Modulos;

import java.util.Collections;
import java.util.List;

/** "Cuentas por cobrar" del mesero: mesas que pidieron la cuenta, la que lleva más tiempo primero. */
public class CuentasPorCobrarActivity extends AppCompatActivity {

    private ActivityListaAdminBinding vista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!OrderEasyApp.getInstancia().getContenedor().getRestaurarSesion().haySesionGuardada()) {
            Modulos.irAlInicio(this);
            finish();
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityListaAdminBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.cuentas_titulo), R.color.modulo_mesero,
                v -> finish(), null);

        CuentasPorCobrarViewModel modelo = new ViewModelProvider(this).get(CuentasPorCobrarViewModel.class);
        CuentaAdapter adapter = new CuentaAdapter(v ->
                startActivity(CobrarCuentaActivity.abrir(this, v.getId(), v.getMesaNumero(), Rol.MESERO)));
        vista.lista.setAdapter(adapter);
        vista.textoVacio.setText(R.string.cuentas_vacio);

        modelo.getCuentas().observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            List<Visita> lista = r.esExito() && r.getDato() != null ? r.getDato() : Collections.emptyList();
            adapter.submitList(lista);
            vista.textoVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
            if (!r.esExito()) {
                vista.textoVacio.setText(r.getMensaje());
            }
        });
    }
}
