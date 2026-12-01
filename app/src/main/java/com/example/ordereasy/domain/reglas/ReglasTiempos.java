package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.enums.Tiempo;
import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Orden;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Cómo se divide un pedido en tiempos de servicio para que la cocina saque primero lo que se
 * sirve primero:
 * - Entradas → primer tiempo.
 * - Platos fuertes → plato fuerte.
 * - Postres → postre (al final).
 * - Bebidas → según el cliente: "antes de la comida" (primer tiempo) o "con la comida" (con el
 *   plato fuerte o, si no pidió plato fuerte, con lo que haya pedido). Solo bebidas: primer tiempo,
 *   salen de inmediato.
 */
public final class ReglasTiempos {

    /** Grupo de una categoría del menú, en el orden en que se muestra dentro de una orden. */
    public enum Grupo { ENTRADA, BEBIDA, FUERTE, POSTRE }

    private ReglasTiempos() {
    }

    /**
     * Grupo por la categoría del producto. Usa el ID fijo de las 4 categorías y, por si una se
     * creó con otro ID, también su nombre ("Bebidas", "Entradas", "Postres"). Lo demás es plato fuerte.
     */
    public static Grupo grupoDe(String categoriaId, String categoriaNombre) {
        String texto = normalizar(categoriaId) + " " + normalizar(categoriaNombre);
        if (texto.contains("bebida")) {
            return Grupo.BEBIDA;
        }
        if (texto.contains("entrada")) {
            return Grupo.ENTRADA;
        }
        if (texto.contains("postre")) {
            return Grupo.POSTRE;
        }
        return Grupo.FUERTE;
    }

    /** Se le pregunta al cliente "¿Cuándo quieres tus bebidas?" solo si pidió bebidas y algo de comer. */
    public static boolean hayQuePreguntarPorBebidas(Collection<Grupo> gruposDelPedido) {
        Set<Grupo> grupos = conjunto(gruposDelPedido);
        return grupos.contains(Grupo.BEBIDA) && grupos.size() > 1;
    }

    /** El tiempo en que sale un producto del grupo indicado. */
    public static Tiempo tiempoDe(Grupo grupo, boolean bebidasConLaComida, Collection<Grupo> gruposDelPedido) {
        switch (grupo) {
            case ENTRADA:
                return Tiempo.PRIMERO;
            case POSTRE:
                return Tiempo.POSTRE;
            case FUERTE:
                return Tiempo.FUERTE;
            case BEBIDA:
            default:
                if (!bebidasConLaComida) {
                    return Tiempo.PRIMERO;
                }
                Set<Grupo> grupos = conjunto(gruposDelPedido);
                if (grupos.contains(Grupo.FUERTE)) {
                    return Tiempo.FUERTE;
                }
                if (grupos.contains(Grupo.ENTRADA)) {
                    return Tiempo.PRIMERO;
                }
                if (grupos.contains(Grupo.POSTRE)) {
                    return Tiempo.POSTRE;
                }
                return Tiempo.PRIMERO;
        }
    }

    /**
     * Divide las líneas del pedido en una lista por tiempo (primer tiempo, plato fuerte, postre;
     * solo los que tengan algo). Dentro de cada tiempo, las líneas quedan agrupadas por categoría
     * (entradas, bebidas, platos fuertes, postres) conservando el orden del carrito.
     */
    public static Map<Tiempo, List<ItemOrden>> dividir(List<ItemOrden> items, boolean bebidasConLaComida) {
        List<Grupo> grupos = new ArrayList<>();
        for (ItemOrden item : items) {
            grupos.add(grupoDe(item.getCategoriaId(), item.getCategoriaNombre()));
        }
        Map<Tiempo, Map<Grupo, List<ItemOrden>>> porTiempo = new EnumMap<>(Tiempo.class);
        for (int i = 0; i < items.size(); i++) {
            Tiempo tiempo = tiempoDe(grupos.get(i), bebidasConLaComida, grupos);
            porTiempo.computeIfAbsent(tiempo, t -> new EnumMap<>(Grupo.class))
                    .computeIfAbsent(grupos.get(i), g -> new ArrayList<>())
                    .add(items.get(i));
        }
        Map<Tiempo, List<ItemOrden>> resultado = new LinkedHashMap<>();
        for (Map.Entry<Tiempo, Map<Grupo, List<ItemOrden>>> entrada : porTiempo.entrySet()) {
            List<ItemOrden> lineas = new ArrayList<>();
            for (List<ItemOrden> delGrupo : entrada.getValue().values()) {
                lineas.addAll(delGrupo);
            }
            resultado.put(entrada.getKey(), lineas);
        }
        return resultado;
    }

    /**
     * Qué lleva cada tiempo del pedido, en orden de servicio (para avisar al cliente antes de
     * confirmar: "Entradas y bebidas → Plato fuerte → Postre").
     */
    public static Map<Tiempo, Set<Grupo>> gruposPorTiempo(Collection<Grupo> gruposDelPedido,
                                                         boolean bebidasConLaComida) {
        Map<Tiempo, Set<Grupo>> resultado = new EnumMap<>(Tiempo.class);
        for (Grupo g : gruposDelPedido) {
            resultado.computeIfAbsent(tiempoDe(g, bebidasConLaComida, gruposDelPedido),
                    t -> EnumSet.noneOf(Grupo.class)).add(g);
        }
        return resultado;
    }

    /**
     * Nombre de una orden según lo que lleva: "Entradas y bebidas", "Plato fuerte",
     * "Plato fuerte y bebidas", "Postre", "Bebidas"... Así cocina, mesero y cliente saben qué
     * contiene sin abrirla.
     */
    public static String etiqueta(Collection<Grupo> grupos) {
        Set<Grupo> g = conjunto(grupos);
        List<String> partes = new ArrayList<>();
        if (g.contains(Grupo.ENTRADA)) {
            partes.add("Entradas");
        }
        if (g.contains(Grupo.FUERTE)) {
            partes.add("Plato fuerte");
        }
        if (g.contains(Grupo.POSTRE)) {
            partes.add("Postre");
        }
        if (g.contains(Grupo.BEBIDA)) {
            partes.add(partes.isEmpty() ? "Bebidas" : "bebidas");
        }
        if (partes.isEmpty()) {
            return "";
        }
        if (partes.size() == 1) {
            return partes.get(0);
        }
        String ultima = partes.remove(partes.size() - 1);
        return String.join(", ", partes) + " y " + ultima.toLowerCase(Locale.ROOT);
    }

    /**
     * Etiqueta de una orden ya creada, según sus productos. Null si la orden es anterior a la
     * división por tiempos (no tiene tiempo).
     */
    public static String etiquetaDe(Orden orden) {
        if (orden == null || orden.getTiempo() == null) {
            return null;
        }
        List<Grupo> grupos = new ArrayList<>();
        if (orden.getItems() != null) {
            for (ItemOrden item : orden.getItems()) {
                grupos.add(grupoDe(item.getCategoriaId(), item.getCategoriaNombre()));
            }
        }
        String texto = etiqueta(grupos);
        return texto.isEmpty() ? orden.getTiempo().getEtiqueta() : texto;
    }

    private static Set<Grupo> conjunto(Collection<Grupo> grupos) {
        Set<Grupo> set = EnumSet.noneOf(Grupo.class);
        if (grupos != null) {
            set.addAll(grupos);
        }
        return set;
    }

    /** "Platos Fuertes" / "platos-fuertes" → "platos fuertes" sin tildes. */
    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).replace('-', ' ');
    }
}
