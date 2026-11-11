package com.example.ordereasy.ui.mesero;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.databinding.ItemCuentaBinding;
import com.example.ordereasy.domain.usecase.mesero.ObtenerCuentasPorCobrar;

import java.util.Objects;

/** Filas de "Cuentas por cobrar". */
class CuentaAdapter extends ListAdapter<Visita, CuentaAdapter.Fila> {

    interface AlElegir {
        void cuenta(Visita visita);
    }

    private final AlElegir alElegir;

    CuentaAdapter(AlElegir alElegir) {
        super(new DiffUtil.ItemCallback<Visita>() {
            @Override
            public boolean areItemsTheSame(@NonNull Visita a, @NonNull Visita b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Visita a, @NonNull Visita b) {
                return Objects.equals(a.getHoraCuenta(), b.getHoraCuenta());
            }
        });
        this.alElegir = alElegir;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemCuentaBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Visita v = getItem(posicion);
        fila.vista.mesa.setText(fila.itemView.getContext().getString(R.string.mesa_numero, v.getMesaNumero()));
        fila.vista.espera.setText(ObtenerCuentasPorCobrar.textoEspera(v, System.currentTimeMillis()));
        fila.itemView.setOnClickListener(x -> alElegir.cuenta(v));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemCuentaBinding vista;

        Fila(ItemCuentaBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
