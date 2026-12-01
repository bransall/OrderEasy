/**
 * API REST de EasyOrder (v1). Recibe sus dependencias para poder probarla sin Firebase:
 *   daos           → implementación de los DAO (Firestore en producción, memoria en las pruebas)
 *   verificarToken → función que valida el idToken de Firebase y devuelve { uid, firebase }
 */
const express = require('express');
const helmet = require('helmet');
const morgan = require('morgan');
const rateLimit = require('express-rate-limit');

const { manejadorErrores, errores } = require('./errores');
const { crearAutenticacion } = require('./middleware/autenticacion');
const v = require('./validacion');
const periodo = require('./util/periodo');
const { generarCodigoMesa } = require('./util/codigo');
const cfg = require('./config');

const envolver = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);

function crearApp({ daos, verificarToken, registrarPeticiones = true, limiteRegistro = 10 }) {
  const app = express();
  app.disable('x-powered-by');
  app.set('trust proxy', 1); // detrás de Caddy (HTTPS)
  app.use(helmet());
  app.use(express.json({ limit: '50kb' }));
  if (registrarPeticiones) app.use(morgan('combined'));

  const { autenticado, conRol, soloAdmin } = crearAutenticacion({ verificarToken, usuarios: daos.usuarios });
  const personal = conRol('COCINA', 'MESERO');
  const r = express.Router();

  // ------------------------------------------------------------ Estado del servicio
  r.get('/salud', (_req, res) => res.json({ estado: 'ok', servicio: 'ordereasy-api', hora: new Date().toISOString() }));

  // ------------------------------------------------------------ Restaurante
  r.get('/restaurante', envolver(async (_req, res) => res.json(await daos.restaurante.obtener())));
  r.put('/restaurante', soloAdmin, envolver(async (req, res) => {
    const nombre = v.validarNombreRestaurante(req.body?.nombre);
    res.json(await daos.restaurante.guardar(nombre));
  }));

  // ------------------------------------------------------------ Menú: categorías y productos
  r.get('/categorias', autenticado, envolver(async (_req, res) => res.json(await daos.categorias.listar())));

  r.get('/productos', autenticado, envolver(async (req, res) => {
    const categoriaId = typeof req.query.categoriaId === 'string' ? req.query.categoriaId : undefined;
    res.json(await daos.productos.listar({ categoriaId }));
  }));

  r.get('/productos/:id', autenticado, envolver(async (req, res) => {
    const producto = await daos.productos.obtener(req.params.id);
    if (!producto) throw errores.noEncontrado('El producto');
    res.json(producto);
  }));

  r.post('/productos', soloAdmin, envolver(async (req, res) => {
    const id = v.validarIdOpcional(req.body?.id);
    const datos = v.validarProducto(req.body);
    const { producto, creado } = await daos.productos.crear(datos, id);
    res.status(creado ? 201 : 200).location(`/api/v1/productos/${producto.id}`).json(producto);
  }));

  r.put('/productos/:id', soloAdmin, envolver(async (req, res) => {
    const datos = v.validarProducto(req.body);
    res.json(await daos.productos.actualizar(req.params.id, datos));
  }));

  r.patch('/productos/:id/disponibilidad', soloAdmin, envolver(async (req, res) => {
    const disponible = v.validarBooleano(req.body?.disponible, 'Disponible');
    res.json(await daos.productos.cambiarDisponibilidad(req.params.id, disponible));
  }));

  r.delete('/productos/:id', soloAdmin, envolver(async (req, res) => {
    await daos.productos.eliminar(req.params.id); // idempotente: borrar dos veces no es error
    res.status(204).end();
  }));

  // ------------------------------------------------------------ Mesas
  r.get('/mesas', personal, envolver(async (_req, res) => res.json(await daos.mesas.listar())));

  r.get('/mesas/:numero', personal, envolver(async (req, res) => {
    const mesa = await daos.mesas.obtener(v.validarNumeroMesa(req.params.numero));
    if (!mesa) throw errores.noEncontrado(`La mesa ${req.params.numero}`);
    res.json(mesa);
  }));

  r.get('/mesas/:numero/codigo', soloAdmin, envolver(async (req, res) => {
    const numero = v.validarNumeroMesa(req.params.numero);
    const codigo = await daos.mesas.obtenerCodigo(numero);
    if (!codigo) throw errores.noEncontrado(`La mesa ${numero}`);
    res.json({ numero, codigo });
  }));

  r.post('/mesas', soloAdmin, envolver(async (req, res) => {
    const numero = v.validarNumeroMesa(req.body?.numero);
    const codigo = generarCodigoMesa();
    const mesa = await daos.mesas.crear(numero, codigo);
    res.status(201).location(`/api/v1/mesas/${numero}`).json({ ...mesa, codigo });
  }));

  r.post('/mesas/:numero/codigo', soloAdmin, envolver(async (req, res) => {
    const numero = v.validarNumeroMesa(req.params.numero);
    const codigo = generarCodigoMesa();
    await daos.mesas.cambiarCodigo(numero, codigo);
    res.json({ numero, codigo });
  }));

  r.delete('/mesas/:numero', soloAdmin, envolver(async (req, res) => {
    await daos.mesas.eliminar(v.validarNumeroMesa(req.params.numero));
    res.status(204).end();
  }));

  // ------------------------------------------------------------ Registro de personal (público)
  const limitador = rateLimit({
    windowMs: 15 * 60 * 1000, limit: limiteRegistro, standardHeaders: 'draft-7', legacyHeaders: false,
    message: { error: { codigo: 'DEMASIADOS_INTENTOS', mensaje: 'Demasiados intentos. Espera unos minutos' } },
  });

  /** Un empleado crea su cuenta; queda pendiente (inactiva) hasta que el admin la apruebe. */
  r.post('/registro', limitador, envolver(async (req, res) => {
    const b = req.body || {};
    const nombre = v.validarNombre(b.nombre);
    const usuario = v.validarCredenciales(b.usuario, b.password);
    const rol = v.validarRol(b.rol, cfg.ROLES_REGISTRO);
    if (await daos.usuarios.existeUsuario(usuario)) {
      throw errores.conflicto('USUARIO_DUPLICADO', `El usuario ${usuario} ya existe`);
    }
    const perfil = await daos.usuarios.crear({
      nombre, usuario, correo: v.usuarioACorreo(usuario), password: b.password, rol, activo: false, pendiente: true,
    });
    res.status(201).json({ ...perfil, mensaje: 'Cuenta creada. Un administrador debe aprobarla antes de iniciar sesión' });
  }));

  // ------------------------------------------------------------ Usuarios (admin)
  r.get('/usuarios', soloAdmin, envolver(async (req, res) => {
    res.json(await daos.usuarios.listar({ pendientes: req.query.pendientes === 'true' }));
  }));

  r.get('/usuarios/:uid', soloAdmin, envolver(async (req, res) => {
    const u = await daos.usuarios.obtener(req.params.uid);
    if (!u) throw errores.noEncontrado('El usuario');
    res.json(u);
  }));

  r.post('/usuarios', soloAdmin, envolver(async (req, res) => {
    const b = req.body || {};
    const nombre = v.validarNombre(b.nombre);
    const usuario = v.validarCredenciales(b.usuario, b.password);
    const rol = v.validarRol(b.rol);
    if (await daos.usuarios.existeUsuario(usuario)) {
      throw errores.conflicto('USUARIO_DUPLICADO', `El usuario ${usuario} ya existe`);
    }
    const perfil = await daos.usuarios.crear({
      nombre, usuario, correo: v.usuarioACorreo(usuario), password: b.password, rol, activo: true, pendiente: false,
    });
    res.status(201).location(`/api/v1/usuarios/${perfil.id}`).json(perfil);
  }));

  const noSobreSiMismo = (req, nuevoRol, activo) => {
    if (req.params.uid !== req.uid) return;
    if ((nuevoRol && nuevoRol !== 'ADMIN') || activo === false) {
      throw errores.conflicto('NO_PUEDE_MODIFICARSE', 'No puedes quitarte el rol de administrador ni desactivarte');
    }
  };

  r.put('/usuarios/:uid', soloAdmin, envolver(async (req, res) => {
    const nombre = v.validarNombre(req.body?.nombre);
    const rol = v.validarRol(req.body?.rol);
    noSobreSiMismo(req, rol, undefined);
    res.json(await daos.usuarios.actualizar(req.params.uid, { nombre, rol }));
  }));

  /** Activar/desactivar. Activar a un usuario pendiente es "aprobar su registro". */
  r.patch('/usuarios/:uid/activo', soloAdmin, envolver(async (req, res) => {
    const activo = v.validarBooleano(req.body?.activo, 'Activo');
    noSobreSiMismo(req, undefined, activo);
    const campos = activo ? { activo, pendiente: false } : { activo };
    res.json(await daos.usuarios.actualizar(req.params.uid, campos));
  }));

  r.delete('/usuarios/:uid', soloAdmin, envolver(async (req, res) => {
    if (req.params.uid === req.uid) {
      throw errores.conflicto('NO_PUEDE_MODIFICARSE', 'No puedes eliminar tu propio usuario');
    }
    await daos.usuarios.eliminar(req.params.uid);
    res.status(204).end();
  }));

  // ------------------------------------------------------------ Reportes e historial (admin)
  const leerPeriodo = (q) => {
    const p = q.periodo ?? 'hoy';
    if (!periodo.PERIODOS.includes(p)) throw errores.datosInvalidos('Periodo (hoy, semana o mes)');
    return p;
  };

  r.get('/reportes/resumen', soloAdmin, envolver(async (req, res) => {
    const p = leerPeriodo(req.query);
    const desde = periodo.desde(p);
    res.json({ periodo: p, desde: desde.toISOString(), ...(await daos.reportes.resumen(desde)) });
  }));

  r.get('/ordenes', soloAdmin, envolver(async (req, res) => {
    const p = leerPeriodo(req.query);
    const limite = Math.min(Math.max(parseInt(req.query.limite ?? '20', 10) || 20, 1), 100);
    const despues = typeof req.query.despues === 'string' ? req.query.despues : null;
    const desde = periodo.desde(p);
    res.json({ periodo: p, desde: desde.toISOString(), ...(await daos.reportes.historial(desde, limite, despues)) });
  }));

  app.use('/api/v1', r);
  app.use((_req, res) => res.status(404).json({ error: { codigo: 'RUTA_NO_EXISTE', mensaje: 'La ruta no existe' } }));
  app.use(manejadorErrores);
  return app;
}

module.exports = { crearApp };
