package com.example.ordereasy.data.repository;

import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.CodigoMesa;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.semilla.DatosIniciales;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.GeneradorCodigo;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

/**
 * Carga los datos de ejemplo de {@link DatosIniciales}.
 *
 * Se escribe en lotes pequeños porque las reglas de seguridad leen el perfil del admin en cada
 * escritura y Firestore permite como máximo 20 de esas lecturas por lote. Las categorías van en el
 * último lote: si existen, la carga terminó. Como todos los IDs son fijos, repetir una carga cortada
 * a la mitad no duplica nada.
 */
public class CargaInicialRepository {

    /** Escrituras por lote (cada una cuesta una lectura del perfil del admin en las reglas). */
    static final int ESCRITURAS_POR_LOTE = 10;

    private final FirebaseFirestore db;

    public CargaInicialRepository(FirebaseFirestore db) {
        this.db = db;
    }

    /** True si ya existe al menos una categoría (la carga ya se completó). */
    public void hayDatos(ResultadoCallback<Boolean> callback) {
        Tareas.entregar(db.collection(Constantes.COL_CATEGORIAS).limit(1).get(),
                consulta -> !consulta.isEmpty(), callback);
    }

    public void cargar(ResultadoCallback<Void> callback) {
        List<Escritura> escrituras = new ArrayList<>();

        for (DatosIniciales.ProductoSemilla p : DatosIniciales.PRODUCTOS) {
            Producto producto = new Producto();
            producto.setNombre(p.nombre);
            producto.setDescripcion(p.descripcion);
            producto.setPrecioCentavos(p.precioCentavos);
            producto.setCategoriaId(p.categoriaId);
            producto.setCategoriaNombre(nombreDeCategoria(p.categoriaId));
            producto.setDisponible(p.disponible);
            escrituras.add(new Escritura(db.collection(Constantes.COL_PRODUCTOS).document(p.id), producto));
        }
        for (int numero = 1; numero <= DatosIniciales.CANTIDAD_MESAS; numero++) {
            String id = String.valueOf(numero);
            escrituras.add(new Escritura(db.collection(Constantes.COL_MESAS).document(id), new Mesa(numero)));
            escrituras.add(new Escritura(db.collection(Constantes.COL_CODIGOS_MESA).document(id),
                    new CodigoMesa(GeneradorCodigo.generar())));
        }
        for (DatosIniciales.CategoriaSemilla c : DatosIniciales.CATEGORIAS) {
            Categoria categoria = new Categoria(c.nombre, c.orden);
            categoria.setCantidadProductos(DatosIniciales.productosEn(c.id));
            escrituras.add(new Escritura(db.collection(Constantes.COL_CATEGORIAS).document(c.id), categoria));
        }

        escribirDesde(escrituras, 0, callback);
    }

    /** Escribe un lote y, cuando termina, el siguiente. */
    private void escribirDesde(List<Escritura> escrituras, int inicio, ResultadoCallback<Void> callback) {
        if (inicio >= escrituras.size()) {
            callback.alCompletar(Resultado.exito(null));
            return;
        }
        int fin = Math.min(inicio + ESCRITURAS_POR_LOTE, escrituras.size());
        WriteBatch lote = db.batch();
        for (Escritura e : escrituras.subList(inicio, fin)) {
            lote.set(e.referencia, e.datos);
        }
        Tareas.entregar(lote.commit(), r -> {
            if (!r.esExito()) {
                callback.alCompletar(r);
                return;
            }
            escribirDesde(escrituras, fin, callback);
        });
    }

    private static String nombreDeCategoria(String id) {
        for (DatosIniciales.CategoriaSemilla c : DatosIniciales.CATEGORIAS) {
            if (c.id.equals(id)) {
                return c.nombre;
            }
        }
        return null;
    }

    private static final class Escritura {
        final DocumentReference referencia;
        final Object datos;

        Escritura(DocumentReference referencia, Object datos) {
            this.referencia = referencia;
            this.datos = datos;
        }
    }
}
