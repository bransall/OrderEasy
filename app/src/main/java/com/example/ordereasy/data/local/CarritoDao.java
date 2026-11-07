package com.example.ordereasy.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/** Consultas de Room sobre el carrito. Se llaman siempre fuera del hilo principal. */
@Dao
public interface CarritoDao {

    @Query("SELECT * FROM carrito_item ORDER BY agregadoEn")
    List<CarritoItemEntity> obtenerTodos();

    @Query("SELECT * FROM carrito_item WHERE productoId = :productoId LIMIT 1")
    CarritoItemEntity obtener(String productoId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void guardar(CarritoItemEntity item);

    @Query("UPDATE carrito_item SET cantidad = :cantidad WHERE productoId = :productoId")
    int actualizarCantidad(String productoId, int cantidad);

    @Query("DELETE FROM carrito_item WHERE productoId = :productoId")
    void eliminar(String productoId);

    @Query("DELETE FROM carrito_item")
    void vaciar();
}
