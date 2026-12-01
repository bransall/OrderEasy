package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.domain.usecase.admin.GestionarUsuarios;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Estado de "Usuarios y roles": activos primero, por nombre. */
public class UsuariosAdminViewModel extends ViewModel {

    private final GestionarUsuarios gestionar;
    private final String miUid;
    private final MediatorLiveData<Resultado<List<Usuario>>> usuarios = new MediatorLiveData<>();
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();

    public UsuariosAdminViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        gestionar = c.getGestionarUsuarios();
        miUid = c.getSesionPersonal().getUid();
        Collator alfabetico = Collator.getInstance(new Locale("es"));
        usuarios.addSource(gestionar.usuarios(), r -> {
            if (!r.esExito() || r.getDato() == null) {
                usuarios.setValue(r);
                return;
            }
            List<Usuario> lista = new ArrayList<>(r.getDato());
            lista.sort((a, b) -> {
                if (a.isActivo() != b.isActivo()) {
                    return a.isActivo() ? -1 : 1;
                }
                return alfabetico.compare(a.getNombre() == null ? "" : a.getNombre(),
                        b.getNombre() == null ? "" : b.getNombre());
            });
            usuarios.setValue(Resultado.exito(lista));
        });
    }

    public LiveData<Resultado<List<Usuario>>> getUsuarios() { return usuarios; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }
    public String getMiUid() { return miUid; }

    /** @param textoExito "X fue desactivado" / "X puede volver a iniciar sesión", ya armado por la pantalla */
    public void cambiarActivo(Usuario usuario, String textoExito) {
        gestionar.cambiarActivo(usuario.getId(), !usuario.isActivo(), r ->
                mensaje.setValue(new Evento<>(r.esExito() ? textoExito : r.getMensaje())));
    }

    public void eliminar(Usuario usuario, String textoExito) {
        gestionar.eliminar(usuario.getId(), r ->
                mensaje.setValue(new Evento<>(r.esExito() ? textoExito : r.getMensaje())));
    }
}
