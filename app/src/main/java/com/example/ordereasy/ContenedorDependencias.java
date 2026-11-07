package com.example.ordereasy;

import android.content.Context;

import com.example.ordereasy.data.local.AppDatabase;
import com.example.ordereasy.data.remote.AuthRemote;
import com.example.ordereasy.data.remote.MenuRemote;
import com.example.ordereasy.data.remote.MesaRemote;
import com.example.ordereasy.data.remote.OrdenRemote;
import com.example.ordereasy.data.remote.UsuarioRemote;
import com.example.ordereasy.data.remote.VisitaRemote;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.data.repository.MenuRepository;
import com.example.ordereasy.data.repository.MesaRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.UsuarioRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.domain.usecase.cliente.ConfirmarPedido;
import com.example.ordereasy.domain.usecase.cliente.ConsultarMesa;
import com.example.ordereasy.domain.usecase.cliente.ObtenerMenu;
import com.example.ordereasy.domain.usecase.cliente.RegistrarLlegada;
import com.example.ordereasy.domain.usecase.cliente.SeguirOrdenes;
import com.example.ordereasy.domain.usecase.cliente.TerminarVisita;
import com.example.ordereasy.session.SesionCliente;
import com.example.ordereasy.session.SesionPersonal;
import com.example.ordereasy.util.Ejecutores;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Crea una sola vez cada repositorio y lo comparte con toda la app (inyección de dependencias manual).
 * Los ViewModels lo obtienen con {@code OrderEasyApp.getInstancia().getContenedor()}.
 */
public class ContenedorDependencias {

    private final AuthRepository authRepository;
    private final UsuarioRepository usuarioRepository;
    private final MesaRepository mesaRepository;
    private final MenuRepository menuRepository;
    private final VisitaRepository visitaRepository;
    private final OrdenRepository ordenRepository;
    private final CarritoRepository carritoRepository;
    private final SesionCliente sesionCliente;
    private final SesionPersonal sesionPersonal;

    // Casos de uso del cliente
    private final ConsultarMesa consultarMesa;
    private final RegistrarLlegada registrarLlegada;
    private final ObtenerMenu obtenerMenu;
    private final ConfirmarPedido confirmarPedido;
    private final SeguirOrdenes seguirOrdenes;
    private final TerminarVisita terminarVisita;

    public ContenedorDependencias(Context context) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        MesaRemote mesaRemote = new MesaRemote(db);
        MenuRemote menuRemote = new MenuRemote(db);
        VisitaRemote visitaRemote = new VisitaRemote(db);
        OrdenRemote ordenRemote = new OrdenRemote(db);

        authRepository = new AuthRepository(new AuthRemote(context, auth));
        usuarioRepository = new UsuarioRepository(new UsuarioRemote(db));
        mesaRepository = new MesaRepository(mesaRemote);
        menuRepository = new MenuRepository(menuRemote);
        visitaRepository = new VisitaRepository(visitaRemote, mesaRemote, ordenRemote);
        ordenRepository = new OrdenRepository(ordenRemote, visitaRemote, mesaRemote, menuRemote);
        carritoRepository = new CarritoRepository(AppDatabase.getInstancia(context).carritoDao(),
                Ejecutores.disco(), Ejecutores.principal());
        sesionCliente = new SesionCliente(context);
        sesionPersonal = new SesionPersonal(context);

        consultarMesa = new ConsultarMesa(authRepository, mesaRepository);
        registrarLlegada = new RegistrarLlegada(authRepository, visitaRepository, sesionCliente, carritoRepository);
        obtenerMenu = new ObtenerMenu(menuRepository);
        confirmarPedido = new ConfirmarPedido(authRepository, ordenRepository, carritoRepository, sesionCliente);
        seguirOrdenes = new SeguirOrdenes(authRepository, ordenRepository, visitaRepository, sesionCliente,
                carritoRepository);
        terminarVisita = new TerminarVisita(authRepository, ordenRepository, visitaRepository, sesionCliente,
                carritoRepository);
    }

    public AuthRepository getAuthRepository() { return authRepository; }
    public UsuarioRepository getUsuarioRepository() { return usuarioRepository; }
    public MesaRepository getMesaRepository() { return mesaRepository; }
    public MenuRepository getMenuRepository() { return menuRepository; }
    public VisitaRepository getVisitaRepository() { return visitaRepository; }
    public OrdenRepository getOrdenRepository() { return ordenRepository; }
    public CarritoRepository getCarritoRepository() { return carritoRepository; }
    public SesionCliente getSesionCliente() { return sesionCliente; }
    public SesionPersonal getSesionPersonal() { return sesionPersonal; }

    public ConsultarMesa getConsultarMesa() { return consultarMesa; }
    public RegistrarLlegada getRegistrarLlegada() { return registrarLlegada; }
    public ObtenerMenu getObtenerMenu() { return obtenerMenu; }
    public ConfirmarPedido getConfirmarPedido() { return confirmarPedido; }
    public SeguirOrdenes getSeguirOrdenes() { return seguirOrdenes; }
    public TerminarVisita getTerminarVisita() { return terminarVisita; }
}
