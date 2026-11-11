package com.example.ordereasy.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/** Prueba la tabla del carrito en una base de datos en memoria. Se ejecuta en un emulador o teléfono. */
@RunWith(AndroidJUnit4.class)
public class CarritoDaoTest {

    private AppDatabase db;
    private CarritoDao dao;

    @Before
    public void crearBase() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class).allowMainThreadQueries().build();
        dao = db.carritoDao();
    }

    @After
    public void cerrarBase() {
        db.close();
    }

    @Test
    public void guardaYDevuelveEnOrdenDeLlegada() {
        dao.guardar(new CarritoItemEntity("p2", "Horchata", 300, 2, null, 20, null, null));
        dao.guardar(new CarritoItemEntity("p1", "Casamiento", 625, 1, null, 10, null, null));

        List<CarritoItemEntity> items = dao.obtenerTodos();
        assertEquals(2, items.size());
        assertEquals("p1", items.get(0).productoId);
        assertEquals("p2", items.get(1).productoId);
    }

    @Test
    public void actualizaCantidadYElimina() {
        dao.guardar(new CarritoItemEntity("p1", "Casamiento", 625, 1, null, 10, null, null));
        dao.actualizarCantidad("p1", 4);
        assertEquals(4, dao.obtener("p1").cantidad);

        dao.eliminar("p1");
        assertNull(dao.obtener("p1"));
    }

    @Test
    public void vaciarBorraTodo() {
        dao.guardar(new CarritoItemEntity("p1", "Casamiento", 625, 1, null, 10, null, null));
        dao.guardar(new CarritoItemEntity("p2", "Horchata", 300, 2, null, 20, null, null));
        dao.vaciar();
        assertEquals(0, dao.obtenerTodos().size());
    }
}
