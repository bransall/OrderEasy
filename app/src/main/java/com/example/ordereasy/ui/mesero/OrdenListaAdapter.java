package com.example.ordereasy.ui.mesero;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.databinding.ItemOrdenListaBinding;
import com.example.ordereasy.ui.comun.Tiempos;
import com.example.ordereasy.domain.usecase.mesero.ObtenerOrdenesListas;

import java.util.Objects;

/** Tarjetas de "Órdenes listas para entregar". */
class OrdenListaAdapter extends ListAdapter<Orden, OrdenListaAdapter.Fila> {

    interface AlElegir {
        void orden(Orden orden);
    }

    private final AlElegir alElegir;

    OrdenListaAdapter(AlElegir alElegir) {
        super(new DiffUtil.ItemCallback<Orden>() {
            @Override
            public boolean areItemsTheSame(@NonNull Orden a, @NonNull Orden b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Orden a, @NonNull Orden b) {
                return Objects.equals(a.getHoraLista(), b.getHoraLista()) && a.getEstado() == b.getEstado();
            }
        });
        this.alElegir = alElegir;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemOrdenListaBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Orden o = getItem(posicion);
        fila.vista.mesa.setText(fila.itemView.getContext().getString(R.string.mesa_numero, o.getMesaNumero()));
        fila.vista.espera.setText(ObtenerOrdenesListas.textoEspera(o, System.currentTimeMillis()));
        fila.vista.resumen.setText(o.resumenItems());
        Tiempos.pintarEtiqueta(fila.vista.etiquetaTiempo, o.getTiempo());
        fila.itemView.setOnClickListener(v -> alElegir.orden(o));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemOrdenListaBinding vista;

        Fila(ItemOrdenListaBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
