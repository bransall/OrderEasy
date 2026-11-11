package com.example.ordereasy.ui.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.databinding.ItemHistorialBinding;
import com.example.ordereasy.domain.usecase.admin.ObtenerHistorial;
import com.example.ordereasy.ui.comun.Estados;
import com.example.ordereasy.util.Formato;

import java.util.Objects;

/** Filas de "Historial de órdenes". */
class HistorialAdapter extends ListAdapter<Orden, HistorialAdapter.Fila> {

    HistorialAdapter() {
        super(new DiffUtil.ItemCallback<Orden>() {
            @Override
            public boolean areItemsTheSame(@NonNull Orden a, @NonNull Orden b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Orden a, @NonNull Orden b) {
                return a.getEstado() == b.getEstado() && a.getTotalCentavos() == b.getTotalCentavos();
            }
        });
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemHistorialBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Orden o = getItem(posicion);
        Context ctx = fila.itemView.getContext();
        fila.vista.mesa.setText(ctx.getString(R.string.historial_mesa_orden, o.getMesaNumero(),
                Formato.numeroOrden(o.getNumero())));
        fila.vista.fecha.setText(ObtenerHistorial.textoFecha(o, System.currentTimeMillis()));
        fila.vista.total.setText(Formato.precio(o.getTotalCentavos()));
        if (o.getEstado() != null) {
            Estados.pintarBadge(fila.vista.estado, o.getEstado());
        }
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemHistorialBinding vista;

        Fila(ItemHistorialBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
