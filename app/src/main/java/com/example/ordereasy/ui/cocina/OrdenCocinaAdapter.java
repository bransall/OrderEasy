package com.example.ordereasy.ui.cocina;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.databinding.ItemOrdenCocinaBinding;
import com.example.ordereasy.domain.usecase.cocina.ObtenerOrdenesActivas;
import com.example.ordereasy.ui.comun.Estados;
import com.example.ordereasy.ui.comun.Tiempos;
import com.example.ordereasy.util.Formato;

import java.util.Objects;

/** Tarjetas de "Órdenes activas". */
class OrdenCocinaAdapter extends ListAdapter<Orden, OrdenCocinaAdapter.Fila> {

    interface AlElegir {
        void orden(Orden orden);
    }

    private final AlElegir alElegir;

    OrdenCocinaAdapter(AlElegir alElegir) {
        super(new DiffUtil.ItemCallback<Orden>() {
            @Override
            public boolean areItemsTheSame(@NonNull Orden a, @NonNull Orden b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Orden a, @NonNull Orden b) {
                return a.getEstado() == b.getEstado()
                        && Objects.equals(a.getMinutosEstimados(), b.getMinutosEstimados())
                        && Objects.equals(a.getHoraInicioPreparacion(), b.getHoraInicioPreparacion())
                        && Objects.equals(a.getHoraCreacion(), b.getHoraCreacion());
            }
        });
        this.alElegir = alElegir;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemOrdenCocinaBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Orden o = getItem(posicion);
        fila.vista.mesa.setText(fila.itemView.getContext().getString(R.string.mesa_numero, o.getMesaNumero()));
        fila.vista.hora.setText(o.getHoraCreacion() == null ? "" : Formato.hora(o.getHoraCreacion().toDate()));
        fila.vista.resumen.setText(o.resumenItems());
        Tiempos.pintarEtiqueta(fila.vista.etiquetaTiempo, o.getTiempo());
        Estados.pintarBadge(fila.vista.badge, o.getEstado());
        long ahora = System.currentTimeMillis();
        fila.vista.tiempo.setText(ObtenerOrdenesActivas.textoTiempo(o, ahora));
        fila.vista.tiempo.setTextColor(ContextCompat.getColor(fila.itemView.getContext(),
                ObtenerOrdenesActivas.estaAtrasada(o, ahora) ? R.color.error : R.color.modulo_cocina));
        fila.itemView.setOnClickListener(v -> alElegir.orden(o));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemOrdenCocinaBinding vista;

        Fila(ItemOrdenCocinaBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
