package com.example.ordereasy.ui.cliente;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.databinding.ItemCategoriaBinding;

import java.util.Locale;
import java.util.Objects;

/** Tarjetas de "Menu - Categorías". */
class CategoriaAdapter extends ListAdapter<Categoria, CategoriaAdapter.Fila> {

    interface AlElegir {
        void categoria(Categoria categoria);
    }

    private final AlElegir alElegir;

    CategoriaAdapter(AlElegir alElegir) {
        super(new DiffUtil.ItemCallback<Categoria>() {
            @Override
            public boolean areItemsTheSame(@NonNull Categoria a, @NonNull Categoria b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Categoria a, @NonNull Categoria b) {
                return Objects.equals(a.getNombre(), b.getNombre())
                        && a.getCantidadProductos() == b.getCantidadProductos();
            }
        });
        this.alElegir = alElegir;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemCategoriaBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Categoria c = getItem(posicion);
        String nombre = c.getNombre() == null ? "" : c.getNombre();
        fila.vista.nombre.setText(nombre);
        // Inicial de la categoría en el recuadro (el prototipo no define íconos).
        fila.vista.icono.setText(nombre.isEmpty() ? "" : nombre.substring(0, 1).toUpperCase(Locale.ROOT));
        int n = c.getCantidadProductos();
        fila.vista.cantidad.setText(n == 1
                ? fila.itemView.getContext().getString(R.string.menu_un_producto)
                : fila.itemView.getContext().getString(R.string.menu_productos, n));
        fila.itemView.setOnClickListener(v -> alElegir.categoria(c));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemCategoriaBinding vista;

        Fila(ItemCategoriaBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
