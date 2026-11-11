package com.example.ordereasy.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/** Base de datos local de la app. Por ahora solo contiene el carrito. */
@Database(entities = {CarritoItemEntity.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String NOMBRE = "ordereasy.db";
    private static volatile AppDatabase instancia;

    public abstract CarritoDao carritoDao();

    public static AppDatabase getInstancia(Context context) {
        if (instancia == null) {
            synchronized (AppDatabase.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, NOMBRE)
                            // Versión 2 agregó la categoría al carrito. El carrito es temporal:
                            // al actualizar la app se vacía en lugar de migrarlo.
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return instancia;
    }
}
