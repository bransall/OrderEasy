package com.example.ordereasy.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.databinding.ActivityListaAdminBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Figma: "Usuarios y roles". Los usuarios no se borran: se desactivan. */
public class UsuariosAdminActivity extends AppCompatActivity {

    private ActivityListaAdminBinding vista;
    private UsuariosAdminViewModel modelo;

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
        Encabezado.configurar(vista.barra, getString(R.string.admin_usuarios_titulo), R.color.modulo_admin,
                v -> finish(), null);

        modelo = new ViewModelProvider(this).get(UsuariosAdminViewModel.class);

        UsuarioAdapter adapter = new UsuarioAdapter(modelo.getMiUid(), this::mostrarOpciones);
        vista.lista.setAdapter(adapter);
        vista.textoVacio.setText(R.string.admin_usuarios_vacio);
        vista.btnAgregar.setVisibility(View.VISIBLE);
        vista.btnAgregar.setOnClickListener(v ->
                startActivity(new Intent(this, FormularioUsuarioActivity.class)));

        modelo.getUsuarios().observe(this, r -> {
            vista.progreso.setVisibility(View.GONE);
            List<Usuario> lista = r.esExito() && r.getDato() != null ? r.getDato() : Collections.emptyList();
            adapter.submitList(lista);
            vista.textoVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
            if (!r.esExito()) {
                vista.textoVacio.setText(r.getMensaje());
            }
        });
        modelo.getMensaje().observe(this, evento -> {
            String texto = evento.tomar();
            if (texto != null) {
                Snackbar.make(vista.raiz, texto, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Opciones del usuario. Sobre uno mismo solo se puede editar el nombre (no desactivarse ni
     * eliminarse). Una cuenta creada desde "Crear cuenta" aparece "Pendiente" y se aprueba aquí.
     */
    private void mostrarOpciones(Usuario usuario) {
        boolean soyYo = Objects.equals(usuario.getId(), modelo.getMiUid());
        String activar = getString(usuario.isPendiente() ? R.string.usuario_aprobar
                : usuario.isActivo() ? R.string.usuario_desactivar : R.string.usuario_activar);
        String[] opciones = soyYo
                ? new String[]{getString(R.string.usuario_editar)}
                : new String[]{getString(R.string.usuario_editar), activar, getString(R.string.usuario_eliminar)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(usuario.getNombre())
                .setItems(opciones, (d, i) -> {
                    if (i == 0) {
                        startActivity(FormularioUsuarioActivity.paraEditar(this, usuario));
                    } else if (i == 1) {
                        confirmarActivo(usuario);
                    } else {
                        confirmarEliminar(usuario);
                    }
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void confirmarEliminar(Usuario usuario) {
        String nombre = usuario.getNombre();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.usuario_eliminar)
                .setMessage(getString(R.string.usuario_eliminar_mensaje, nombre))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (d, w) ->
                        modelo.eliminar(usuario, getString(R.string.usuario_eliminado, nombre)))
                .show();
    }

    private void confirmarActivo(Usuario usuario) {
        String nombre = usuario.getNombre();
        if (!usuario.isActivo()) {
            modelo.cambiarActivo(usuario, getString(usuario.isPendiente()
                    ? R.string.usuario_aprobado : R.string.usuario_activado, nombre));
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.usuario_desactivar)
                .setMessage(getString(R.string.usuario_desactivar_mensaje, nombre))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.usuario_desactivar, (d, w) ->
                        modelo.cambiarActivo(usuario, getString(R.string.usuario_desactivado, nombre)))
                .show();
    }
}
