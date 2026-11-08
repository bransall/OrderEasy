package com.example.ordereasy.domain.usecase.admin;

import android.net.Uri;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.repository.ImagenRepository;
import com.example.ordereasy.data.repository.MenuRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.domain.reglas.ValidacionAdmin;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/** Gestión del menú y Formulario de producto. */
public class GestionarProductos {

    private final MenuRepository menu;
    private final OrdenRepository ordenes;
    private final ImagenRepository imagenes;
    private final SesionDePersonal sesion;

    public GestionarProductos(MenuRepository menu, OrdenRepository ordenes, ImagenRepository imagenes,
                              SesionDePersonal sesion) {
        this.menu = menu;
        this.ordenes = ordenes;
        this.imagenes = imagenes;
        this.sesion = sesion;
    }

    /** Todos los productos, por categoría y nombre, con su badge Disponible / Agotado. */
    public LiveData<Resultado<List<Producto>>> productos() {
        return menu.escucharTodosLosProductos();
    }

    /** Opciones del selector "Categoría". */
    public LiveData<Resultado<List<Categoria>>> categorias() {
        return menu.escucharCategorias();
    }

    /**
     * "Guardar producto": valida, sube la foto nueva (si eligió una) y crea o actualiza el producto.
     *
     * @param fotoNueva imagen elegida con "Subir foto", o null para no cambiarla
     */
    public void guardar(FormularioProducto form, Uri fotoNueva, ResultadoCallback<Producto> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        long[] precio = new long[1];
        if (!SoloAdmin.validar(() -> precio[0] = ValidacionAdmin.validarProducto(
                form.nombre, form.descripcion, form.precioTexto, form.categoriaId), callback)) {
            return;
        }
        Producto datos = new Producto();
        datos.setNombre(form.nombre.trim());
        datos.setDescripcion(form.descripcion == null ? "" : form.descripcion.trim());
        datos.setPrecioCentavos(precio[0]);
        datos.setCategoriaId(form.categoriaId);
        datos.setDisponible(form.disponible);

        if (fotoNueva == null) {
            guardarDatos(form.id, datos, callback);
            return;
        }
        imagenes.subirFotoProducto(fotoNueva, foto -> {
            if (!foto.esExito()) {
                callback.alCompletar(Resultado.error(foto.getError()));
                return;
            }
            datos.setFotoUrl(foto.getDato());
            guardarDatos(form.id, datos, callback);
        });
    }

    private void guardarDatos(String id, Producto datos, ResultadoCallback<Producto> callback) {
        if (id == null) {
            menu.crearProducto(datos, callback);
        } else {
            menu.actualizarProducto(id, datos, callback);
        }
    }

    /** Interruptor "Disponible en el menú" desde la lista. */
    public void cambiarDisponibilidad(String productoId, boolean disponible, ResultadoCallback<Void> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        menu.cambiarDisponibilidad(productoId, disponible, callback);
    }

    /**
     * Elimina el producto. Si está en una orden que todavía no termina, no se borra: se pide
     * marcarlo como no disponible.
     */
    public void eliminar(String productoId, ResultadoCallback<Void> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        ordenes.productoTieneOrdenesEnCurso(productoId, enUso -> {
            if (!enUso.esExito()) {
                callback.alCompletar(Resultado.error(enUso.getError()));
                return;
            }
            if (Boolean.TRUE.equals(enUso.getDato())) {
                callback.alCompletar(Resultado.error(ErrorApp.PRODUCTO_CON_ORDENES_ACTIVAS));
                return;
            }
            menu.eliminarProducto(productoId, callback);
        });
    }
}
