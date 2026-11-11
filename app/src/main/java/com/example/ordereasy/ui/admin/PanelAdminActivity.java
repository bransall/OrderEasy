package com.example.ordereasy.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityPanelAdminBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Modulos;
import com.example.ordereasy.ui.comun.NombreRestaurante;
import com.google.android.material.snackbar.Snackbar;

/** "Panel principal" del admin: resumen del día y accesos a las pantallas de gestión. */
public class PanelAdminActivity extends AppCompatActivity {

    private ActivityPanelAdminBinding vista;
    private PanelAdminViewModel modelo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Si la sesión ya no es válida (cerrada en otro lado), vuelve al inicio.
        if (!OrderEasyApp.getInstancia().getContenedor().getRestaurarSesion().haySesionGuardada()) {
            Modulos.irAlInicio(this);
            finish();
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityPanelAdminBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());

        modelo = new ViewModelProvider(this).get(PanelAdminViewModel.class);

        Encabezado.configurar(vista.barra, getString(R.string.panel_titulo), R.color.modulo_admin,
                null, v -> {
                    modelo.salir();
                    Modulos.irAlInicio(this);
                });
        vista.textoSaludo.setText(modelo.getSaludo());

        vista.tarjetaRestaurante.setOnClickListener(v -> abrir(DatosRestauranteActivity.class));
        NombreRestaurante.observar(this, nombre -> vista.nombreRestaurante.setText(
                nombre != null ? nombre : getString(R.string.panel_restaurante_sin_nombre)));
        vista.tileMenu.setOnClickListener(v -> abrir(ProductosAdminActivity.class));
        vista.tileMesas.setOnClickListener(v -> abrir(MesasAdminActivity.class));
        vista.tileUsuarios.setOnClickListener(v -> abrir(UsuariosAdminActivity.class));
        vista.tileHistorial.setOnClickListener(v -> abrir(HistorialActivity.class));

        vista.seccionDesarrollo.setVisibility(modelo.puedeCargarDatos() ? View.VISIBLE : View.GONE);
        vista.btnCargarDatos.setOnClickListener(v -> modelo.cargarDatosDeEjemplo());

        modelo.getTotales().observe(this, t -> {
            vista.valorOrdenes.setText(String.valueOf(t.getOrdenesHoy()));
            vista.valorIngresos.setText(PanelAdminViewModel.precio(t.getIngresosCentavos()));
            vista.textoCobros.setVisibility(View.VISIBLE);
            vista.textoCobros.setText(getString(R.string.panel_cobros,
                    PanelAdminViewModel.precio(t.getEfectivoCentavos()),
                    PanelAdminViewModel.precio(t.getTarjetaCentavos())));
        });
        modelo.getMesasOcupadas().observe(this, texto -> {
            if (texto != null) {
                vista.valorMesas.setText(texto);
            }
        });
        modelo.getCargandoDatos().observe(this, cargando -> {
            vista.btnCargarDatos.setEnabled(!cargando);
            vista.btnCargarDatos.setText(cargando ? R.string.panel_cargando_datos : R.string.panel_cargar_datos);
        });
        modelo.getDatosCargados().observe(this, evento -> {
            if (evento.tomar() != null) {
                Snackbar.make(vista.raiz, R.string.panel_datos_cargados, Snackbar.LENGTH_LONG).show();
            }
        });
        modelo.getMensaje().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void abrir(Class<?> pantalla) {
        startActivity(new Intent(this, pantalla));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (modelo != null) {
            modelo.actualizarTotales();
        }
    }
}
