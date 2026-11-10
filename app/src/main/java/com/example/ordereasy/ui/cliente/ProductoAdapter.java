package com.example.ordereasy.ui.cliente;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.databinding.ItemProductoBinding;
import com.example.ordereasy.ui.comun.Fotos;
import com.example.ordereasy.util.Formato;

import java.util.Objects;

/** Tarjetas de "Menu - Productos de Categoría". Los agotados se ven atenuados y sin "+". */
class ProductoAdapter extends ListAdapter<Producto, ProductoAdapter.Fila> {

    interface Acciones {
        void verDetalle(Producto producto);

        void agregarUno(Producto producto);
    }

    private final Acciones acciones;

    ProductoAdapter(Acciones acciones) {
        super(new DiffUtil.ItemCallback<Producto>() {
            @Override
            public boolean areItemsTheSame(@NonNull Producto a, @NonNull Producto b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Producto a, @NonNull Producto b) {
                return Objects.equals(a.getNombre(), b.getNombre())
                        && a.getPrecioCentavos() == b.getPrecioCentavos()
                        && a.isDisponible() == b.isDisponible()
                        && Objects.equals(a.getFotoUrl(), b.getFotoUrl());
            }
        });
        this.acciones = acciones;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemProductoBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Producto p = getItem(posicion);
        fila.vista.nombre.setText(p.getNombre());
        fila.vista.precio.setText(Formato.precio(p.getPrecioCentavos()));
        Fotos.cargar(fila.vista.foto, p.getFotoUrl());

        boolean disponible = p.isDisponible();
        fila.itemView.setAlpha(disponible ? 1f : 0.55f);
        fila.vista.btnAgregar.setVisibility(disponible ? View.VISIBLE : View.GONE);
        fila.vista.tagAgotado.setVisibility(disponible ? View.GONE : View.VISIBLE);
        fila.vista.btnAgregar.setOnClickListener(v -> acciones.agregarUno(p));
        fila.itemView.setOnClickListener(v -> acciones.verDetalle(p));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemProductoBinding vista;

        Fila(ItemProductoBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
