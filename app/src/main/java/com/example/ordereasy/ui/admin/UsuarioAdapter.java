package com.example.ordereasy.ui.admin;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.databinding.ItemUsuarioBinding;
import com.example.ordereasy.ui.comun.Modulos;

import java.util.Objects;

/** Filas de "Usuarios y roles". El avatar y el chip toman el color del módulo del rol. */
class UsuarioAdapter extends ListAdapter<Usuario, UsuarioAdapter.Fila> {

    interface AlElegir {
        void usuario(Usuario usuario);
    }

    private final AlElegir alElegir;
    private final String miUid;

    UsuarioAdapter(String miUid, AlElegir alElegir) {
        super(new DiffUtil.ItemCallback<Usuario>() {
            @Override
            public boolean areItemsTheSame(@NonNull Usuario a, @NonNull Usuario b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Usuario a, @NonNull Usuario b) {
                return Objects.equals(a.getNombre(), b.getNombre())
                        && a.getRol() == b.getRol()
                        && a.isActivo() == b.isActivo()
                        && a.isPendiente() == b.isPendiente();
            }
        });
        this.miUid = miUid;
        this.alElegir = alElegir;
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new Fila(ItemUsuarioBinding.inflate(LayoutInflater.from(padre.getContext()), padre, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Usuario u = getItem(posicion);
        Context ctx = fila.itemView.getContext();
        ColorStateList color = ColorStateList.valueOf(ContextCompat.getColor(ctx,
                u.isActivo() ? Modulos.color(u.getRol()) : R.color.texto_secundario));
        fila.vista.iniciales.setText(u.obtenerIniciales());
        fila.vista.iniciales.setBackgroundTintList(color);
        String nombre = u.getNombre() == null ? "" : u.getNombre();
        fila.vista.nombre.setText(Objects.equals(u.getId(), miUid)
                ? nombre + " " + ctx.getString(R.string.usuario_tu) : nombre);
        fila.vista.rol.setText(u.getRol() == null ? "" : u.getRol().getEtiqueta());
        fila.vista.rol.setBackgroundTintList(color);
        fila.vista.inactivo.setVisibility(u.isActivo() ? View.GONE : View.VISIBLE);
        fila.vista.inactivo.setText(u.isPendiente() ? R.string.usuario_pendiente : R.string.usuario_inactivo);
        fila.vista.usuario.setText(u.getUsuario());
        fila.itemView.setAlpha(u.isActivo() ? 1f : 0.7f);
        fila.itemView.setOnClickListener(v -> alElegir.usuario(u));
    }

    static class Fila extends RecyclerView.ViewHolder {
        final ItemUsuarioBinding vista;

        Fila(ItemUsuarioBinding vista) {
            super(vista.getRoot());
            this.vista = vista;
        }
    }
}
