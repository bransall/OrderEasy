package com.example.ordereasy.ui.admin;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.databinding.ActivityFormularioUsuarioBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Modulos;

/**
 * Figma: "Formulario de usuario". Al crear se piden nombre, usuario, contraseña y rol.
 * Al editar solo cambian el nombre y el rol; el usuario se muestra sin poder tocarlo.
 */
public class FormularioUsuarioActivity extends AppCompatActivity {

    private static final String EXTRA_UID = "uid";
    private static final String EXTRA_NOMBRE = "nombre";
    private static final String EXTRA_USUARIO = "usuario";
    private static final String EXTRA_ROL = "rol";

    private ActivityFormularioUsuarioBinding vista;
    private FormularioUsuarioViewModel modelo;

    public static Intent paraEditar(Context ctx, Usuario usuario) {
        return new Intent(ctx, FormularioUsuarioActivity.class)
                .putExtra(EXTRA_UID, usuario.getId())
                .putExtra(EXTRA_NOMBRE, usuario.getNombre())
                .putExtra(EXTRA_USUARIO, usuario.getUsuario())
                .putExtra(EXTRA_ROL, usuario.getRol() == null ? null : usuario.getRol().name());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SesionAdmin.vigente(this)) {
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityFormularioUsuarioBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());

        modelo = new ViewModelProvider(this).get(FormularioUsuarioViewModel.class);
        Intent datos = getIntent();
        modelo.iniciar(datos.getStringExtra(EXTRA_UID), leerRol(datos.getStringExtra(EXTRA_ROL)));
        boolean edicion = modelo.esEdicion();

        Encabezado.configurar(vista.barra, getString(edicion ? R.string.usuario_editar_titulo
                : R.string.usuario_nuevo_titulo), R.color.modulo_admin, v -> finish(), null);

        if (edicion) {
            if (savedInstanceState == null) {
                vista.campoNombre.setText(datos.getStringExtra(EXTRA_NOMBRE));
            }
            vista.campoUsuario.setText(datos.getStringExtra(EXTRA_USUARIO));
            vista.campoUsuario.setEnabled(false);
            vista.etiquetaContrasena.setVisibility(View.GONE);
            vista.campoContrasena.setVisibility(View.GONE);
            vista.ayudaContrasena.setVisibility(View.GONE);
        }

        vista.chipCocina.setOnClickListener(v -> modelo.elegirRol(Rol.COCINA));
        vista.chipMesero.setOnClickListener(v -> modelo.elegirRol(Rol.MESERO));
        vista.chipAdmin.setOnClickListener(v -> modelo.elegirRol(Rol.ADMIN));
        vista.btnGuardar.setOnClickListener(v -> modelo.guardar(
                vista.campoNombre.getText().toString(),
                vista.campoUsuario.getText().toString(),
                vista.campoContrasena.getText().toString()));

        modelo.getRol().observe(this, this::pintarChips);
        modelo.getGuardando().observe(this, guardando -> {
            vista.btnGuardar.setEnabled(!guardando);
            vista.btnGuardar.setText(guardando ? R.string.usuario_guardando : R.string.usuario_guardar);
        });
        modelo.getError().observe(this, mensaje -> {
            vista.textoError.setText(mensaje);
            vista.textoError.setVisibility(mensaje == null ? View.GONE : View.VISIBLE);
        });
        modelo.getGuardado().observe(this, evento -> {
            String usuario = evento.tomar();
            if (usuario != null) {
                Toast.makeText(this, usuario.isEmpty() ? getString(R.string.usuario_actualizado)
                        : getString(R.string.usuario_creado, usuario), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private static Rol leerRol(String valor) {
        if (valor == null) {
            return null;
        }
        try {
            return Rol.valueOf(valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void pintarChips(Rol elegido) {
        pintarChip(vista.chipCocina, Rol.COCINA, elegido);
        pintarChip(vista.chipMesero, Rol.MESERO, elegido);
        pintarChip(vista.chipAdmin, Rol.ADMIN, elegido);
    }

    /** Igual que en "Acceso del personal": el chip elegido toma el color de su módulo. */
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
