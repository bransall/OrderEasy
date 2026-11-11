package com.example.ordereasy.ui.inicio;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityInicioBinding;
import com.example.ordereasy.domain.usecase.personal.RestaurarSesion;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.cliente.NavegacionCliente;
import com.example.ordereasy.ui.comun.Modulos;
import com.example.ordereasy.ui.personal.AccesoPersonalActivity;

/**
 * Pantalla de entrada ("¿Cómo deseas continuar?"). Arranca con la pantalla de apertura (logo).
 * Si un empleado dejó su sesión abierta, lo lleva directo a su módulo.
 */
public class InicioActivity extends AppCompatActivity {

    private ActivityInicioBinding vista;
    /** La pantalla de apertura (logo) se queda mientras se comprueba una sesión guardada. */
    private boolean comprobandoSesion = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Antes de super.onCreate: muestra el logo y luego cambia al tema normal de la app.
        SplashScreen apertura = SplashScreen.installSplashScreen(this);
        apertura.setKeepOnScreenCondition(() -> comprobandoSesion);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityInicioBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, null);

        vista.btnCliente.setOnClickListener(v -> NavegacionCliente.entrar(this,
                OrderEasyApp.getInstancia().getContenedor().getSeguirOrdenes().hayVisitaActiva()));
        vista.btnPersonal.setOnClickListener(v ->
                startActivity(new Intent(this, AccesoPersonalActivity.class)));

        revisarSesionGuardada();
    }

    private void revisarSesionGuardada() {
        ContenedorDependencias contenedor = OrderEasyApp.getInstancia().getContenedor();
        // Un cliente con visita en curso vuelve directo a su seguimiento.
        if (contenedor.getSeguirOrdenes().hayVisitaActiva()) {
            comprobandoSesion = false;
            NavegacionCliente.entrar(this, true);
            finish();
            return;
        }
        RestaurarSesion restaurar = contenedor.getRestaurarSesion();
        if (!restaurar.haySesionGuardada()) {
            mostrarOpciones();
            return;
        }
        restaurar.ejecutar(r -> {
            if (isFinishing()) {
                return;
            }
            if (r.esExito()) {
                Modulos.abrir(this, r.getDato());
                // Si el módulo todavía no existe (fases siguientes), se muestran las opciones.
                mostrarOpciones();
            } else {
                Toast.makeText(this, r.getMensaje(), Toast.LENGTH_LONG).show();
                mostrarOpciones();
            }
        });
    }

    private void mostrarOpciones() {
        comprobandoSesion = false;
        vista.progreso.setVisibility(View.GONE);
        vista.contenido.setVisibility(View.VISIBLE);
    }
}
