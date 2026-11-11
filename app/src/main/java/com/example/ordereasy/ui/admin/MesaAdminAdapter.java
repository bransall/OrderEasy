package com.example.ordereasy.ui.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.databinding.ItemMesaAdminBinding;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

/** Cuadrícula de "Gestión de mesas": verde libre, rojo ocupada, ámbar si ya pidió la cuenta. */
class MesaAdminAdapter extends ListAdapter<Mesa, MesaAdminAdapter.Celda> {

    interface AlElegir {
        void mesa(Mesa mesa);
    }

    private final AlElegir alElegir;
    /** Visitas que pidieron la cuenta: su mesa se pinta en ámbar ("Cuenta"). */
    private Set<String> cuentasPedidas = Collections.emptySet();

    MesaAdminAdapter(AlElegir alElegir) {
        super(new DiffUtil.ItemCallback<Mesa>() {
            @Override
            public boolean areItemsTheSame(@NonNull Mesa a, @NonNull Mesa b) {
                return a.getNumero() == b.getNumero();
            }

            @Override
            public boolean areContentsTheSame(@NonNull Mesa a, @NonNull Mesa b) {
                return a.estaLibre() == b.estaLibre()
                        && Objects.equals(a.getVisitaActivaId(), b.getVisitaActivaId());
            }
        });
        this.alElegir = alElegir;
    }

    void setCuentasPedidas(Set<String> visitaIds) {
        cuentasPedidas = visitaIds == null ? Collections.emptySet() : visitaIds;
        notifyItemRangeChanged(0, getItemCount());
    }

    boolean pidioLaCuenta(Mesa mesa) {
        return !mesa.estaLibre() && mesa.getVisitaActivaId() != null
                && cuentasPedidas.contains(mesa.getVisitaActivaId());
    }

    @NonNull
    @Override
    public Celda onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Celda(ItemMesaAdminBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Celda celda, int posicion) {
        Mesa mesa = getItem(posicion);
        Context ctx = celda.itemView.getContext();
        boolean libre = mesa.estaLibre();
        boolean cuenta = pidioLaCuenta(mesa);
        int texto = libre ? R.string.mesa_libre : cuenta ? R.string.mesa_cuenta : R.string.mesa_ocupada;
        celda.vista.numero.setText(String.valueOf(mesa.getNumero()));
        celda.vista.estado.setText(texto);
        celda.vista.estado.setTextColor(ContextCompat.getColor(ctx,
                libre ? R.color.verde : cuenta ? R.color.ambar : R.color.rojo));
        celda.vista.tarjeta.setBackgroundResource(libre ? R.drawable.bg_mesa_libre
                : cuenta ? R.drawable.bg_mesa_cuenta : R.drawable.bg_mesa_ocupada);
        celda.vista.tarjeta.setContentDescription(ctx.getString(R.string.mesa_numero, mesa.getNumero()) + ", "
                + ctx.getString(cuenta ? R.string.mesa_cuenta_pedida : texto));
        celda.vista.tarjeta.setOnClickListener(v -> alElegir.mesa(mesa));
    }

    static class Celda extends RecyclerView.ViewHolder {
        final ItemMesaAdminBinding vista;

        Celda(ItemMesaAdminBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
