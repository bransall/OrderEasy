package com.example.ordereasy.ui.personal;

import android.content.Intent;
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
import com.example.ordereasy.databinding.ActivityAccesoPersonalBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Modulos;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** "Acceso del personal": elegir módulo (chip), usuario y contraseña. */
public class AccesoPersonalActivity extends AppCompatActivity {

    private ActivityAccesoPersonalBinding vista;
    private AccesoPersonalViewModel modelo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityAccesoPersonalBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, null);

        modelo = new ViewModelProvider(this).get(AccesoPersonalViewModel.class);

        vista.chipCocina.setOnClickListener(v -> modelo.elegirModulo(Rol.COCINA));
        vista.chipMesero.setOnClickListener(v -> modelo.elegirModulo(Rol.MESERO));
        vista.chipAdmin.setOnClickListener(v -> modelo.elegirModulo(Rol.ADMIN));

        vista.btnIniciar.setOnClickListener(v -> iniciar());
        vista.campoContrasena.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                iniciar();
                return true;
            }
            return false;
        });
        vista.btnOlvide.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.acceso_olvide_titulo)
                .setMessage(R.string.acceso_olvide_mensaje)
                .setPositiveButton(R.string.aceptar, null)
                .show());

        vista.btnCrearCuenta.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroPersonalActivity.class)));

        modelo.getModulo().observe(this, this::pintarChips);
        modelo.getCargando().observe(this, cargando -> {
            vista.btnIniciar.setEnabled(!cargando);
            vista.btnIniciar.setText(cargando ? R.string.acceso_ingresando : R.string.acceso_iniciar);
        });
        modelo.getError().observe(this, mensaje -> {
            vista.textoError.setText(mensaje);
            vista.textoError.setVisibility(mensaje == null ? View.GONE : View.VISIBLE);
        });
        modelo.getIngreso().observe(this, evento -> {
            Rol rol = evento.tomar();
            if (rol != null) {
                Modulos.abrir(this, rol);
            }
        });
    }

    private void iniciar() {
        modelo.iniciarSesion(vista.campoUsuario.getText().toString(),
                vista.campoContrasena.getText().toString(),
                getString(R.string.acceso_campos_vacios));
    }

    /** El chip elegido se pinta con el color de su módulo; los demás quedan blancos con borde. */
    private void pintarChips(Rol elegido) {
        pintarChip(vista.chipCocina, Rol.COCINA, elegido);
        pintarChip(vista.chipMesero, Rol.MESERO, elegido);
        pintarChip(vista.chipAdmin, Rol.ADMIN, elegido);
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
