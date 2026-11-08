package com.example.ordereasy.data.repository;

import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.CodigoMesa;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.semilla.DatosIniciales;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.GeneradorCodigo;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

/** Carga los datos de ejemplo de {@link DatosIniciales} en una sola escritura por lotes. */
public class CargaInicialRepository {

    private final FirebaseFirestore db;

    public CargaInicialRepository(FirebaseFirestore db) {
        this.db = db;
    }

    /** True si ya existe al menos una categoría (la carga solo se permite con la base vacía). */
    public void hayDatos(ResultadoCallback<Boolean> callback) {
        Tareas.entregar(db.collection(Constantes.COL_CATEGORIAS).limit(1).get(),
                consulta -> !consulta.isEmpty(), callback);
    }

    /** Escribe categorías, productos, mesas y sus códigos. O se guarda todo o nada. */
    public void cargar(ResultadoCallback<Void> callback) {
        WriteBatch lote = db.batch();
        CollectionReference categorias = db.collection(Constantes.COL_CATEGORIAS);
        CollectionReference productos = db.collection(Constantes.COL_PRODUCTOS);
        CollectionReference mesas = db.collection(Constantes.COL_MESAS);
        CollectionReference codigos = db.collection(Constantes.COL_CODIGOS_MESA);

        for (DatosIniciales.CategoriaSemilla c : DatosIniciales.CATEGORIAS) {
            Categoria categoria = new Categoria(c.nombre, c.orden);
            categoria.setCantidadProductos(DatosIniciales.productosEn(c.id));
            lote.set(categorias.document(c.id), categoria);
        }
        for (DatosIniciales.ProductoSemilla p : DatosIniciales.PRODUCTOS) {
            Producto producto = new Producto();
            producto.setNombre(p.nombre);
            producto.setDescripcion(p.descripcion);
            producto.setPrecioCentavos(p.precioCentavos);
            producto.setCategoriaId(p.categoriaId);
            producto.setCategoriaNombre(nombreDeCategoria(p.categoriaId));
            producto.setDisponible(p.disponible);
            lote.set(productos.document(), producto);
        }
        for (int numero = 1; numero <= DatosIniciales.CANTIDAD_MESAS; numero++) {
            lote.set(mesas.document(String.valueOf(numero)), new Mesa(numero));
            lote.set(codigos.document(String.valueOf(numero)), new CodigoMesa(GeneradorCodigo.generar()));
        }
        Tareas.entregar(lote.commit(), callback);
    }

    private static String nombreDeCategoria(String id) {
        for (DatosIniciales.CategoriaSemilla c : DatosIniciales.CATEGORIAS) {
            if (c.id.equals(id)) {
                return c.nombre;
            }
        }
        return null;
    }
}
