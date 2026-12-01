package com.example.ordereasy;

import android.content.Context;
import android.content.pm.ApplicationInfo;

import com.example.ordereasy.data.api.ApiEasyOrder;
import com.example.ordereasy.data.api.ClienteApi;
import com.example.ordereasy.data.dao.MesaDaoRest;
import com.example.ordereasy.data.dao.ProductoDaoRest;
import com.example.ordereasy.data.dao.UsuarioDaoRest;
import com.example.ordereasy.data.local.AppDatabase;
import com.example.ordereasy.data.remote.AuthRemote;
import com.example.ordereasy.data.remote.CloudinaryRemote;
import com.example.ordereasy.data.remote.MenuRemote;
import com.example.ordereasy.data.remote.MesaRemote;
import com.example.ordereasy.session.PreferenciasRestaurante;
import com.example.ordereasy.data.repository.RestauranteRepository;
import com.example.ordereasy.data.remote.ConfiguracionRemote;
import com.example.ordereasy.data.remote.OrdenRemote;
import com.example.ordereasy.data.remote.UsuarioRemote;
import com.example.ordereasy.data.remote.VisitaRemote;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.CargaInicialRepository;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.data.repository.ImagenRepository;
import com.example.ordereasy.data.repository.MenuRepository;
import com.example.ordereasy.data.repository.MesaRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.UsuarioRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.domain.usecase.admin.CargarDatosIniciales;
import com.example.ordereasy.domain.usecase.admin.GestionarMesas;
import com.example.ordereasy.domain.usecase.admin.GestionarProductos;
import com.example.ordereasy.domain.usecase.admin.GestionarRestaurante;
import com.example.ordereasy.domain.usecase.admin.GestionarUsuarios;
import com.example.ordereasy.domain.usecase.admin.ObtenerHistorial;
import com.example.ordereasy.domain.usecase.admin.ObtenerResumenDelDia;
import com.example.ordereasy.domain.usecase.cliente.ConfirmarPedido;
import com.example.ordereasy.domain.usecase.cliente.ConsultarMesa;
import com.example.ordereasy.domain.usecase.cliente.ObtenerMenu;
import com.example.ordereasy.domain.usecase.cliente.RegistrarLlegada;
import com.example.ordereasy.domain.usecase.cliente.SeguirOrdenes;
import com.example.ordereasy.domain.usecase.cliente.ObtenerNombreRestaurante;
import com.example.ordereasy.domain.usecase.cliente.PedirCuenta;
import com.example.ordereasy.domain.usecase.cliente.TerminarVisita;
import com.example.ordereasy.domain.usecase.cocina.ActualizarTiempoEstimado;
import com.example.ordereasy.domain.usecase.cocina.IniciarPreparacion;
import com.example.ordereasy.domain.usecase.cocina.MarcarLista;
import com.example.ordereasy.domain.usecase.cocina.ObtenerOrdenesActivas;
import com.example.ordereasy.domain.usecase.mesero.CobrarCuenta;
import com.example.ordereasy.domain.usecase.mesero.MarcarEntregada;
import com.example.ordereasy.domain.usecase.mesero.ObtenerCuentasPorCobrar;
import com.example.ordereasy.domain.usecase.mesero.ObtenerOrdenesListas;
import com.example.ordereasy.domain.usecase.personal.CerrarSesion;
import com.example.ordereasy.domain.usecase.personal.IniciarSesion;
import com.example.ordereasy.domain.usecase.personal.RegistrarPersonal;
import com.example.ordereasy.domain.usecase.personal.RestaurarSesion;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.domain.usecase.personal.VerOrden;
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
    private final RestauranteRepository restauranteRepository;
    private final SesionCliente sesionCliente;
    private final SesionPersonal sesionPersonal;

    // Casos de uso del cliente
    private final ConsultarMesa consultarMesa;
    private final RegistrarLlegada registrarLlegada;
    private final ObtenerMenu obtenerMenu;
    private final ConfirmarPedido confirmarPedido;
    private final SeguirOrdenes seguirOrdenes;
    private final TerminarVisita terminarVisita;
    private final ObtenerNombreRestaurante obtenerNombreRestaurante;
    private final PedirCuenta pedirCuenta;

    // Casos de uso del personal
    private final IniciarSesion iniciarSesion;
    private final RegistrarPersonal registrarPersonal;
    private final RestaurarSesion restaurarSesion;
    private final CerrarSesion cerrarSesion;
    private final VerOrden verOrden;
    private final ObtenerOrdenesActivas obtenerOrdenesActivas;
    private final IniciarPreparacion iniciarPreparacion;
    private final ActualizarTiempoEstimado actualizarTiempoEstimado;
    private final MarcarLista marcarLista;
    private final ObtenerOrdenesListas obtenerOrdenesListas;
    private final MarcarEntregada marcarEntregada;
    private final ObtenerCuentasPorCobrar obtenerCuentasPorCobrar;
    private final CobrarCuenta cobrarCuenta;

    // Casos de uso de administración
    private final ObtenerResumenDelDia obtenerResumenDelDia;
    private final GestionarProductos gestionarProductos;
    private final GestionarMesas gestionarMesas;
    private final GestionarUsuarios gestionarUsuarios;
    private final ObtenerHistorial obtenerHistorial;
    private final CargarDatosIniciales cargarDatosIniciales;
    private final GestionarRestaurante gestionarRestaurante;

    public ContenedorDependencias(Context context) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // API REST propia (AWS): los DAO de administración y registro escriben a través de ella.
        ApiEasyOrder api = ClienteApi.crear(auth);

        MesaRemote mesaRemote = new MesaRemote(db);
        MenuRemote menuRemote = new MenuRemote(db);
        VisitaRemote visitaRemote = new VisitaRemote(db);
        OrdenRemote ordenRemote = new OrdenRemote(db);

        authRepository = new AuthRepository(new AuthRemote(context, auth));
        usuarioRepository = new UsuarioRepository(new UsuarioRemote(db), new UsuarioDaoRest(api));
        mesaRepository = new MesaRepository(mesaRemote, new MesaDaoRest(api));
        menuRepository = new MenuRepository(menuRemote, new ProductoDaoRest(api));
        visitaRepository = new VisitaRepository(visitaRemote, mesaRemote, ordenRemote);
        ordenRepository = new OrdenRepository(ordenRemote, visitaRemote, mesaRemote, menuRemote);
        carritoRepository = new CarritoRepository(AppDatabase.getInstancia(context).carritoDao(),
                Ejecutores.disco(), Ejecutores.principal());
        sesionCliente = new SesionCliente(context);
        sesionPersonal = new SesionPersonal(context);
        restauranteRepository = new RestauranteRepository(new ConfiguracionRemote(db),
                new PreferenciasRestaurante(context));
        obtenerNombreRestaurante = new ObtenerNombreRestaurante(restauranteRepository);

        consultarMesa = new ConsultarMesa(authRepository, mesaRepository);
        registrarLlegada = new RegistrarLlegada(authRepository, visitaRepository, sesionCliente, carritoRepository);
        obtenerMenu = new ObtenerMenu(menuRepository);
        confirmarPedido = new ConfirmarPedido(authRepository, ordenRepository, carritoRepository, sesionCliente);
        seguirOrdenes = new SeguirOrdenes(authRepository, ordenRepository, visitaRepository, sesionCliente,
                carritoRepository);
        terminarVisita = new TerminarVisita(authRepository, ordenRepository, visitaRepository, sesionCliente,
                carritoRepository);

        pedirCuenta = new PedirCuenta(authRepository, ordenRepository, visitaRepository, sesionCliente);

        SesionDePersonal sesionDePersonal = new SesionDePersonal(authRepository, sesionPersonal);
        iniciarSesion = new IniciarSesion(authRepository, usuarioRepository, sesionPersonal);
        registrarPersonal = new RegistrarPersonal(usuarioRepository);
        restaurarSesion = new RestaurarSesion(authRepository, usuarioRepository, sesionPersonal);
        cerrarSesion = new CerrarSesion(authRepository, sesionPersonal);
        verOrden = new VerOrden(ordenRepository);
        obtenerOrdenesActivas = new ObtenerOrdenesActivas(ordenRepository);
        iniciarPreparacion = new IniciarPreparacion(ordenRepository, sesionDePersonal);
        actualizarTiempoEstimado = new ActualizarTiempoEstimado(ordenRepository, sesionDePersonal);
        marcarLista = new MarcarLista(ordenRepository, sesionDePersonal);
        obtenerOrdenesListas = new ObtenerOrdenesListas(ordenRepository);
        marcarEntregada = new MarcarEntregada(ordenRepository, sesionDePersonal);
        obtenerCuentasPorCobrar = new ObtenerCuentasPorCobrar(visitaRepository);
        cobrarCuenta = new CobrarCuenta(visitaRepository, ordenRepository, sesionDePersonal);

        ImagenRepository imagenRepository = new ImagenRepository(context.getContentResolver(),
                new CloudinaryRemote(), Ejecutores.red(), Ejecutores.principal());
        boolean esVersionDeDesarrollo =
                (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        obtenerResumenDelDia = new ObtenerResumenDelDia(ordenRepository, mesaRepository, visitaRepository, sesionPersonal);
        gestionarProductos = new GestionarProductos(menuRepository, ordenRepository, imagenRepository,
                sesionDePersonal);
        gestionarMesas = new GestionarMesas(mesaRepository, visitaRepository, ordenRepository, sesionDePersonal);
        gestionarUsuarios = new GestionarUsuarios(authRepository, usuarioRepository, sesionDePersonal);
        obtenerHistorial = new ObtenerHistorial(ordenRepository, sesionDePersonal);
        gestionarRestaurante = new GestionarRestaurante(restauranteRepository, sesionDePersonal);
        cargarDatosIniciales = new CargarDatosIniciales(new CargaInicialRepository(db), sesionDePersonal,
                esVersionDeDesarrollo);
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
    public ObtenerNombreRestaurante getObtenerNombreRestaurante() { return obtenerNombreRestaurante; }
    public PedirCuenta getPedirCuenta() { return pedirCuenta; }

    public IniciarSesion getIniciarSesion() { return iniciarSesion; }
    public RegistrarPersonal getRegistrarPersonal() { return registrarPersonal; }
    public RestaurarSesion getRestaurarSesion() { return restaurarSesion; }
    public CerrarSesion getCerrarSesion() { return cerrarSesion; }
    public VerOrden getVerOrden() { return verOrden; }
    public ObtenerOrdenesActivas getObtenerOrdenesActivas() { return obtenerOrdenesActivas; }
    public IniciarPreparacion getIniciarPreparacion() { return iniciarPreparacion; }
    public ActualizarTiempoEstimado getActualizarTiempoEstimado() { return actualizarTiempoEstimado; }
    public MarcarLista getMarcarLista() { return marcarLista; }
    public ObtenerOrdenesListas getObtenerOrdenesListas() { return obtenerOrdenesListas; }
    public MarcarEntregada getMarcarEntregada() { return marcarEntregada; }
    public ObtenerCuentasPorCobrar getObtenerCuentasPorCobrar() { return obtenerCuentasPorCobrar; }
    public CobrarCuenta getCobrarCuenta() { return cobrarCuenta; }

    public ObtenerResumenDelDia getObtenerResumenDelDia() { return obtenerResumenDelDia; }
    public GestionarProductos getGestionarProductos() { return gestionarProductos; }
    public GestionarMesas getGestionarMesas() { return gestionarMesas; }
    public GestionarUsuarios getGestionarUsuarios() { return gestionarUsuarios; }
    public ObtenerHistorial getObtenerHistorial() { return obtenerHistorial; }
    public GestionarRestaurante getGestionarRestaurante() { return gestionarRestaurante; }
    public CargarDatosIniciales getCargarDatosIniciales() { return cargarDatosIniciales; }
}
