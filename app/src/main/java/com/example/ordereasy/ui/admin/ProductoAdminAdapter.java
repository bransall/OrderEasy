package com.example.ordereasy.ui.admin;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.databinding.ItemProductoAdminBinding;
import com.example.ordereasy.util.Formato;

import java.util.Objects;

/** Filas de "Gestión del menú". */
class ProductoAdminAdapter extends ListAdapter<Producto, ProductoAdminAdapter.Fila> {

    interface Acciones {
        void editar(Producto producto);

        void cambiarDisponibilidad(Producto producto);
    }

    private final Acciones acciones;

    ProductoAdminAdapter(Acciones acciones) {
        super(new DiffUtil.ItemCallback<Producto>() {
            @Override
            public boolean areItemsTheSame(@NonNull Producto a, @NonNull Producto b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Producto a, @NonNull Producto b) {
                return Objects.equals(a.getNombre(), b.getNombre())
                        && Objects.equals(a.getCategoriaNombre(), b.getCategoriaNombre())
                        && a.getPrecioCentavos() == b.getPrecioCentavos()
                        && a.isDisponible() == b.isDisponible();
            }
        });
        this.acciones = acciones;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemProductoAdminBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Producto p = getItem(posicion);
        Context ctx = fila.itemView.getContext();
        fila.vista.nombre.setText(p.getNombre());
        String categoria = p.getCategoriaNombre() == null ? "" : p.getCategoriaNombre();
        fila.vista.detalle.setText(ctx.getString(R.string.admin_producto_linea, categoria,
                Formato.precio(p.getPrecioCentavos())));
        boolean disponible = p.isDisponible();
        fila.vista.disponibilidad.setText(disponible ? R.string.admin_disponible : R.string.admin_agotado);
        fila.vista.disponibilidad.setTextColor(ContextCompat.getColor(ctx, disponible ? R.color.verde : R.color.rojo));
        fila.vista.disponibilidad.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(ctx, disponible ? R.color.verde_12 : R.color.rojo_12)));
        fila.vista.disponibilidad.setOnClickListener(v -> acciones.cambiarDisponibilidad(p));
        fila.itemView.setOnClickListener(v -> acciones.editar(p));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemProductoAdminBinding vista;

        Fila(ItemProductoAdminBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
