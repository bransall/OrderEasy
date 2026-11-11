package com.example.ordereasy.ui.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityDatosRestauranteBinding;
import com.example.ordereasy.domain.usecase.cliente.ObtenerNombreRestaurante;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;

/** "Datos del restaurante": el admin escribe el nombre y ve cómo le aparecerá al cliente. */
public class DatosRestauranteActivity extends AppCompatActivity {

    /** Mesa de ejemplo para la vista previa. */
    private static final int MESA_EJEMPLO = 4;

    private ActivityDatosRestauranteBinding vista;
    private DatosRestauranteViewModel modelo;
    /** El campo se llena una sola vez; después manda lo que escribe el admin. */
    private boolean campoLleno;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SesionAdmin.vigente(this)) {
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityDatosRestauranteBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.restaurante_titulo), R.color.modulo_admin,
                v -> finish(), null);

        modelo = new ViewModelProvider(this).get(DatosRestauranteViewModel.class);
        campoLleno = savedInstanceState != null;
        llenarCampo(modelo.getNombreGuardado());

        vista.campoNombre.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                pintarVistaPrevia();
            }
        });
        vista.campoNombre.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                guardar();
                return true;
            }
            return false;
        });
        vista.btnGuardar.setOnClickListener(v -> guardar());
        pintarVistaPrevia();

        modelo.getDatos().observe(this, r -> {
            if (r.esExito() && r.getDato() != null) {
                llenarCampo(r.getDato().getNombre());
            }
        });
        modelo.getGuardando().observe(this, g -> {
            vista.btnGuardar.setEnabled(!g);
            vista.btnGuardar.setText(g ? R.string.restaurante_guardando : R.string.restaurante_guardar);
        });
        modelo.getError().observe(this, mensaje -> {
            vista.textoError.setText(mensaje);
            vista.textoError.setVisibility(mensaje == null ? View.GONE : View.VISIBLE);
        });
        modelo.getGuardado().observe(this, evento -> {
            if (evento.tomar() != null) {
                Toast.makeText(this, R.string.restaurante_guardado, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void llenarCampo(String nombre) {
        if (campoLleno || nombre == null) {
            return;
        }
        campoLleno = true;
        vista.campoNombre.setText(nombre);
        vista.campoNombre.setSelection(vista.campoNombre.length());
    }

    private void guardar() {
        modelo.guardar(vista.campoNombre.getText().toString());
    }

    /** Lo mismo que verá el cliente en la bienvenida y en el menú. */
    private void pintarVistaPrevia() {
        String nombre = ObtenerNombreRestaurante.limpiar(vista.campoNombre.getText().toString());
        vista.previaBienvenida.setText(nombre == null ? getString(R.string.bienvenida_generica)
                : getString(R.string.bienvenida_restaurante, nombre));
        vista.previaMesa.setText(nombre == null ? getString(R.string.mesa_numero, MESA_EJEMPLO)
                : getString(R.string.restaurante_mesa, nombre, MESA_EJEMPLO));
    }
}
