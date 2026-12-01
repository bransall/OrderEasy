// Implementación en memoria de los DAO, con los mismos métodos que src/dao/firestore.js.
const crypto = require('node:crypto');
const { errores } = require('../src/errores');

function crearDaosMemoria() {
  const categorias = new Map();
  const productos = new Map();
  const mesas = new Map();
  const codigos = new Map();
  const usuarios = new Map();
  const restaurante = { nombre: null };
  const nuevoId = () => crypto.randomBytes(10).toString('hex');

  return {
    _datos: { categorias, productos, mesas, codigos, usuarios, restaurante },
    categorias: {
      async listar() { return [...categorias.values()].sort((a, b) => a.orden - b.orden); },
    },
    productos: {
      async listar({ categoriaId } = {}) {
        return [...productos.values()].filter((p) => !categoriaId || p.categoriaId === categoriaId);
      },
      async obtener(id) { return productos.get(id) ?? null; },
      async crear(datos, id) {
        if (id && productos.has(id)) return { producto: productos.get(id), creado: false };
        const cat = categorias.get(datos.categoriaId);
        if (!cat) throw errores.datosInvalidos('Categoría');
        const p = { id: id ?? nuevoId(), ...datos, categoriaNombre: cat.nombre };
        productos.set(p.id, p);
        cat.cantidadProductos += 1;
        return { producto: p, creado: true };
      },
      async actualizar(id, datos) {
        const actual = productos.get(id);
        if (!actual) throw errores.noEncontrado('El producto');
        const cat = categorias.get(datos.categoriaId);
        if (!cat) throw errores.datosInvalidos('Categoría');
        if (actual.categoriaId !== datos.categoriaId) {
          categorias.get(actual.categoriaId).cantidadProductos -= 1;
          cat.cantidadProductos += 1;
        }
        const p = { ...actual, ...datos, categoriaNombre: cat.nombre, fotoUrl: datos.fotoUrl ?? actual.fotoUrl };
        productos.set(id, p);
        return p;
      },
      async cambiarDisponibilidad(id, disponible) {
        const p = productos.get(id);
        if (!p) throw errores.noEncontrado('El producto');
        p.disponible = disponible;
        return { id, disponible };
      },
      async eliminar(id) {
        const p = productos.get(id);
        if (!p) return false;
        productos.delete(id);
        categorias.get(p.categoriaId).cantidadProductos -= 1;
        return true;
      },
    },
    mesas: {
      async listar() { return [...mesas.values()].sort((a, b) => a.numero - b.numero); },
      async obtener(n) { return mesas.get(n) ?? null; },
      async obtenerCodigo(n) { return codigos.get(n) ?? null; },
      async crear(n, codigo) {
        if (mesas.has(n)) throw errores.conflicto('MESA_DUPLICADA', `Ya existe la mesa ${n}`);
        const m = { id: String(n), numero: n, estado: 'LIBRE', visitaActivaId: null, ocupadaDesde: null, tienePedidos: false };
        mesas.set(n, m);
        codigos.set(n, codigo);
        return m;
      },
      async cambiarCodigo(n, codigo) {
        if (!mesas.has(n)) throw errores.noEncontrado(`La mesa ${n}`);
        codigos.set(n, codigo);
      },
      async eliminar(n) {
        const m = mesas.get(n);
        if (!m) return false;
        if (m.estado !== 'LIBRE') throw errores.conflicto('MESA_CON_VISITA_ACTIVA', 'La mesa tiene una visita activa');
        mesas.delete(n);
        codigos.delete(n);
        return true;
      },
    },
    usuarios: {
      async listar({ pendientes } = {}) {
        return [...usuarios.values()].filter((u) => !pendientes || u.pendiente);
      },
      async obtener(uid) { return usuarios.get(uid) ?? null; },
      async existeUsuario(usuario) { return [...usuarios.values()].some((u) => u.usuario === usuario); },
      async crear({ nombre, usuario, rol, activo, pendiente }) {
        const u = { id: nuevoId(), nombre, usuario, rol, activo, pendiente };
        usuarios.set(u.id, u);
        return u;
      },
      async actualizar(uid, campos) {
        const u = usuarios.get(uid);
        if (!u) throw errores.noEncontrado('El usuario');
        Object.assign(u, campos);
        return u;
      },
      async eliminar(uid) { return usuarios.delete(uid); },
    },
    restaurante: {
      async obtener() { return { nombre: restaurante.nombre }; },
      async guardar(nombre) { restaurante.nombre = nombre; return { nombre }; },
    },
    reportes: {
      async resumen() {
        return { ordenes: 3, ingresosCentavos: 950, cobradoEfectivoCentavos: 950, cobradoTarjetaCentavos: 0,
          mesasOcupadas: [...mesas.values()].filter((m) => m.estado === 'OCUPADA').length, mesasTotales: mesas.size };
      },
      async historial(_desde, limite) { return { ordenes: [], siguiente: null, limite }; },
    },
  };
}

module.exports = { crearDaosMemoria };
