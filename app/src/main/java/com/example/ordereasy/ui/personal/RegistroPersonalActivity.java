package com.example.ordereasy.ui.personal;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.databinding.ActivityRegistroPersonalBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Modulos;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * "Crear cuenta": el cocinero o mesero se registra. La cuenta se crea en el servidor (API REST)
 * y queda pendiente hasta que el administrador la apruebe en "Usuarios y roles".
 */
public class RegistroPersonalActivity extends AppCompatActivity {

    private ActivityRegistroPersonalBinding vista;
    private RegistroPersonalViewModel modelo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityRegistroPersonalBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, null);

        modelo = new ViewModelProvider(this).get(RegistroPersonalViewModel.class);

        vista.chipCocina.setOnClickListener(v -> modelo.elegirRol(Rol.COCINA));
        vista.chipMesero.setOnClickListener(v -> modelo.elegirRol(Rol.MESERO));
        vista.btnCrear.setOnClickListener(v -> crear());
        vista.btnVolver.setOnClickListener(v -> finish());
        vista.campoConfirmacion.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                crear();
                return true;
            }
            return false;
        });

        modelo.getRol().observe(this, elegido -> {
            pintarChip(vista.chipCocina, Rol.COCINA, elegido);
            pintarChip(vista.chipMesero, Rol.MESERO, elegido);
        });
        modelo.getCargando().observe(this, cargando -> {
            vista.btnCrear.setEnabled(!cargando);
            vista.btnCrear.setText(cargando ? R.string.cuenta_creando : R.string.cuenta_crear);
        });
        modelo.getError().observe(this, mensaje -> {
            vista.textoError.setText(mensaje);
            vista.textoError.setVisibility(mensaje == null ? View.GONE : View.VISIBLE);
        });
        modelo.getCreada().observe(this, evento -> {
            String usuario = evento.tomar();
            if (usuario != null) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.cuenta_listo_titulo)
                        .setMessage(getString(R.string.cuenta_listo_mensaje, usuario))
                        .setCancelable(false)
                        .setPositiveButton(R.string.aceptar, (d, w) -> finish())
                        .show();
            }
        });
    }

    private void crear() {
        modelo.crear(vista.campoNombre.getText().toString(),
                vista.campoUsuario.getText().toString(),
                vista.campoContrasena.getText().toString(),
                vista.campoConfirmacion.getText().toString());
    }

    private void pintarChip(TextView chip, Rol rol, Rol elegido) {
        boolean seleccionado = rol == elegido;
        chip.setSelected(seleccionado);
        if (seleccionado) {
            chip.setBackgroundResource(R.drawable.bg_chip_seleccionado);
            chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, Modulos.color(rol))));
            chip.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setBackgroundTintList(null);
            chip.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        }
    }
}
