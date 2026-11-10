package com.example.ordereasy.ui.cliente;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.data.local.CarritoItemEntity;
import com.example.ordereasy.databinding.ItemLineaCarritoBinding;
import com.example.ordereasy.util.Formato;

import java.util.Objects;

/** Líneas de "Carrito y Confirmación": "x2  Pupusas revueltas (3)  $14.00". */
class LineaCarritoAdapter extends ListAdapter<CarritoItemEntity, LineaCarritoAdapter.Fila> {

    interface AlTocar {
        void linea(CarritoItemEntity item);
    }

    private final AlTocar alTocar;

    LineaCarritoAdapter(AlTocar alTocar) {
        super(new DiffUtil.ItemCallback<CarritoItemEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull CarritoItemEntity a, @NonNull CarritoItemEntity b) {
                return a.productoId.equals(b.productoId);
            }

            @Override
            public boolean areContentsTheSame(@NonNull CarritoItemEntity a, @NonNull CarritoItemEntity b) {
                return a.cantidad == b.cantidad && a.precioCentavos == b.precioCentavos
                        && Objects.equals(a.nombre, b.nombre);
            }
        });
        this.alTocar = alTocar;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemLineaCarritoBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        CarritoItemEntity item = getItem(posicion);
        fila.vista.cantidad.setText("x" + item.cantidad);
        fila.vista.nombre.setText(item.nombre);
        fila.vista.subtotal.setText(Formato.precio(item.subtotalCentavos()));
        fila.vista.fila.setOnClickListener(v -> alTocar.linea(item));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemLineaCarritoBinding vista;

        Fila(ItemLineaCarritoBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
