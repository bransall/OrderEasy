package com.example.ordereasy.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.databinding.ActivityFormularioProductoBinding;
import com.example.ordereasy.domain.usecase.admin.FormularioProducto;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Fotos;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Figma: "Formulario de producto". Sin extra crea uno nuevo; con EXTRA_PRODUCTO_ID lo edita. */
public class FormularioProductoActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCTO_ID = "producto_id";

    private ActivityFormularioProductoBinding vista;
    private FormularioProductoViewModel modelo;
    private final List<Categoria> categorias = new ArrayList<>();
    private ArrayAdapter<String> adapterCategorias;
    /** Categoría que hay que seleccionar cuando lleguen las opciones (modo edición). */
    private String categoriaPendiente;
    private boolean formularioRelleno;

    private final ActivityResultLauncher<PickVisualMediaRequest> elegirFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> modelo.elegirFoto(uri));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SesionAdmin.vigente(this)) {
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityFormularioProductoBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());

        modelo = new ViewModelProvider(this).get(FormularioProductoViewModel.class);
        modelo.iniciar(getIntent().getStringExtra(EXTRA_PRODUCTO_ID));
        // Tras girar la pantalla los campos ya tienen lo que escribió el admin: no se pisan.
        formularioRelleno = savedInstanceState != null;

        Encabezado.configurar(vista.barra, getString(modelo.esEdicion()
                        ? R.string.producto_editar_titulo : R.string.producto_nuevo_titulo),
                R.color.modulo_admin, v -> finish(), null);

        adapterCategorias = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>());
        adapterCategorias.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        vista.selectorCategoria.setAdapter(adapterCategorias);

        vista.btnFoto.setOnClickListener(v -> elegirFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        vista.btnGuardar.setOnClickListener(v -> modelo.guardar(leerFormulario()));
        vista.btnEliminar.setVisibility(modelo.esEdicion() ? View.VISIBLE : View.GONE);
        vista.btnEliminar.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.producto_eliminar_titulo)
                .setMessage(R.string.producto_eliminar_mensaje)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (d, w) -> modelo.eliminar())
                .show());

        modelo.getCategorias().observe(this, r -> {
            if (!r.esExito() || r.getDato() == null) {
                return;
            }
            int elegida = vista.selectorCategoria.getSelectedItemPosition();
            String idElegida = elegida >= 0 && elegida < categorias.size() ? categorias.get(elegida).getId() : null;
            categorias.clear();
            categorias.addAll(r.getDato());
            adapterCategorias.clear();
            for (Categoria c : categorias) {
                adapterCategorias.add(c.getNombre());
            }
            seleccionarCategoria(categoriaPendiente != null ? categoriaPendiente : idElegida);
        });
        modelo.getProducto().observe(this, this::rellenar);
        modelo.getFotoNueva().observe(this, uri -> {
            if (uri != null) {
                Glide.with(vista.foto).load(uri).centerCrop().into(vista.foto);
                mostrarIndicacionFoto(false);
            }
        });
        modelo.getTrabajando().observe(this, texto -> {
            boolean ocupado = texto != null;
            vista.btnGuardar.setEnabled(!ocupado);
            vista.btnEliminar.setEnabled(!ocupado);
            vista.btnFoto.setEnabled(!ocupado);
            vista.btnGuardar.setText(ocupado ? texto : R.string.producto_guardar);
        });
        modelo.getError().observe(this, mensaje -> {
            vista.textoError.setText(mensaje);
            vista.textoError.setVisibility(mensaje == null ? View.GONE : View.VISIBLE);
        });
        modelo.getTerminado().observe(this, evento -> {
            Boolean guardado = evento.tomar();
            if (guardado != null) {
                Toast.makeText(this, guardado ? R.string.producto_guardado : R.string.producto_eliminado,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void rellenar(Producto p) {
        if (p == null) {
            return;
        }
        if (modelo.getFotoNueva().getValue() == null && p.getFotoUrl() != null && !p.getFotoUrl().isEmpty()) {
            Fotos.cargar(vista.foto, p.getFotoUrl());
            mostrarIndicacionFoto(false);
        }
        if (formularioRelleno) {
            return;
        }
        formularioRelleno = true;
        vista.campoNombre.setText(p.getNombre());
        vista.campoDescripcion.setText(p.getDescripcion());
        vista.campoPrecio.setText(String.format(Locale.US, "%.2f", p.getPrecioCentavos() / 100.0));
        vista.interruptorDisponible.setChecked(p.isDisponible());
        categoriaPendiente = p.getCategoriaId();
        seleccionarCategoria(categoriaPendiente);
    }

    private void seleccionarCategoria(String id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < categorias.size(); i++) {
            if (id.equals(categorias.get(i).getId())) {
                vista.selectorCategoria.setSelection(i);
                categoriaPendiente = null;
                return;
            }
        }
    }

    /** Con foto elegida, el "+ Subir foto" se cambia por un aviso pequeño de "Cambiar foto". */
    private void mostrarIndicacionFoto(boolean sinFoto) {
        vista.indicacionFoto.setVisibility(sinFoto ? View.VISIBLE : View.GONE);
        vista.btnFoto.setContentDescription(getString(sinFoto ? R.string.producto_subir_foto : R.string.producto_cambiar_foto));
    }

    private FormularioProducto leerFormulario() {
        FormularioProducto form = new FormularioProducto();
        form.nombre = vista.campoNombre.getText().toString();
        form.descripcion = vista.campoDescripcion.getText().toString();
        form.precioTexto = vista.campoPrecio.getText().toString();
        int posicion = vista.selectorCategoria.getSelectedItemPosition();
        form.categoriaId = posicion >= 0 && posicion < categorias.size() ? categorias.get(posicion).getId() : null;
        form.disponible = vista.interruptorDisponible.isChecked();
        return form;
    }
}
