package com.example.ordereasy.data.semilla;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Datos de ejemplo para la demo: las 4 categorías fijas del menú, productos típicos y 10 mesas.
 * Se cargan una sola vez, con la base vacía, desde el panel del admin (solo en la versión de desarrollo).
 * Todos los documentos tienen un ID fijo: si la carga se corta, se puede repetir sin duplicar nada.
 * El primer usuario admin se crea a mano en la consola de Firebase; el resto del personal, desde la app.
 */
public final class DatosIniciales {

    public static final int CANTIDAD_MESAS = 10;

    public static final List<CategoriaSemilla> CATEGORIAS = Collections.unmodifiableList(Arrays.asList(
            new CategoriaSemilla("entradas", "Entradas", 1),
            new CategoriaSemilla("platos-fuertes", "Platos fuertes", 2),
            new CategoriaSemilla("postres", "Postres", 3),
            new CategoriaSemilla("bebidas", "Bebidas", 4)));

    public static final List<ProductoSemilla> PRODUCTOS = Collections.unmodifiableList(Arrays.asList(
            new ProductoSemilla("pupusas-revueltas-3", "entradas", "Pupusas revueltas (3)",
                    "Tres pupusas de chicharrón, frijol y queso, con curtido y salsa de tomate.", 350, true),
            new ProductoSemilla("yuca-frita-con-chicharron", "entradas", "Yuca frita con chicharrón",
                    "Yuca frita crujiente con chicharrón, curtido y salsa.", 300, true),
            new ProductoSemilla("pastelitos-de-carne-4", "entradas", "Pastelitos de carne (4)",
                    "Pastelitos dorados rellenos de carne y papa, con curtido.", 275, true),
            new ProductoSemilla("tamales-de-pollo-2", "entradas", "Tamales de pollo (2)",
                    "Tamales de masa suave rellenos de pollo y salsa, envueltos en hoja de plátano.", 250, true),
            new ProductoSemilla("casamiento-con-carne-asada", "platos-fuertes", "Casamiento con carne asada",
                    "Arroz con frijol casamentado, acompañado de carne asada a la plancha, curtido y una tortilla recién hecha.",
                    625, true),
            new ProductoSemilla("tajadas-con-crema-y-frijol", "platos-fuertes", "Tajadas con crema y frijol",
                    "Plátano frito en tajadas con crema, frijoles molidos y queso duro.", 400, true),
            new ProductoSemilla("sopa-de-gallina-india", "platos-fuertes", "Sopa de gallina india",
                    "Caldo de gallina india con verduras, arroz y tortillas.", 700, false),
            new ProductoSemilla("pollo-encebollado", "platos-fuertes", "Pollo encebollado",
                    "Pollo en salsa de cebolla y tomate, con arroz y ensalada.", 650, true),
            new ProductoSemilla("quesadilla-salvadorena", "postres", "Quesadilla salvadoreña",
                    "Pan dulce de queso con ajonjolí, horneado en casa.", 175, true),
            new ProductoSemilla("nuegados-con-chilate", "postres", "Nuegados con chilate",
                    "Nuegados de yuca bañados en miel de panela, con una taza de chilate.", 225, true),
            new ProductoSemilla("empanadas-de-platano", "postres", "Empanadas de plátano",
                    "Empanadas de plátano maduro rellenas de leche poleada.", 150, true),
            new ProductoSemilla("horchata", "bebidas", "Horchata",
                    "Horchata de morro bien fría.", 150, true),
            new ProductoSemilla("cafe-de-palo", "bebidas", "Café de palo",
                    "Café de la casa, recién colado.", 100, true),
            new ProductoSemilla("fresco-de-ensalada", "bebidas", "Fresco de ensalada",
                    "Fresco de frutas picadas: marañón, mango, manzana y piña.", 125, true),
            new ProductoSemilla("chocolate-caliente", "bebidas", "Chocolate caliente",
                    "Chocolate de tablilla con leche.", 150, true)));

    private DatosIniciales() {
    }

    /** Cuántos productos de ejemplo hay en una categoría (para su campo cantidadProductos). */
    public static int productosEn(String categoriaId) {
        int cantidad = 0;
        for (ProductoSemilla p : PRODUCTOS) {
            if (p.categoriaId.equals(categoriaId)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public static final class CategoriaSemilla {
        public final String id;
        public final String nombre;
        public final int orden;

        CategoriaSemilla(String id, String nombre, int orden) {
            this.id = id;
            this.nombre = nombre;
            this.orden = orden;
        }
    }

    public static final class ProductoSemilla {
        /** ID fijo del documento (ej. "pupusas-revueltas-3"). */
        public final String id;
        public final String categoriaId;
        public final String nombre;
        public final String descripcion;
        public final long precioCentavos;
        public final boolean disponible;

        ProductoSemilla(String id, String categoriaId, String nombre, String descripcion, long precioCentavos,
                        boolean disponible) {
            this.id = id;
            this.categoriaId = categoriaId;
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioCentavos = precioCentavos;
            this.disponible = disponible;
        }
    }
}
