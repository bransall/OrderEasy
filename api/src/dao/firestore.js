/**
 * Implementación de los DAO sobre Cloud Firestore (Firebase Admin SDK).
 * Cada DAO escribe los documentos con los mismos campos que la app Android, así los dos
 * pueden trabajar sobre la misma base. Las rutas solo conocen las interfaces de estos objetos;
 * las pruebas usan una implementación en memoria con los mismos métodos (test/memoria.js).
 */
const { FieldValue, Timestamp } = require('firebase-admin/firestore');
const cfg = require('../config');
const { errores } = require('../errores');

/** Documento → objeto JSON (con id y fechas en ISO 8601). */
function aJson(doc) {
  if (!doc.exists) return null;
  return limpiar({ id: doc.id, ...doc.data() });
}

function limpiar(valor) {
  if (valor instanceof Timestamp) return valor.toDate().toISOString();
  if (Array.isArray(valor)) return valor.map(limpiar);
  if (valor && typeof valor === 'object') {
    return Object.fromEntries(Object.entries(valor).map(([k, v]) => [k, limpiar(v)]));
  }
  return valor;
}

const porTexto = (campo) => (a, b) => String(a[campo] ?? '').localeCompare(String(b[campo] ?? ''), 'es');

// ---------------------------------------------------------------- Categorías

class CategoriaDaoFirestore {
  constructor(db) { this.col = db.collection(cfg.COL_CATEGORIAS); }

  async listar() {
    const snap = await this.col.orderBy('orden').get();
    return snap.docs.map(aJson);
  }
}

// ---------------------------------------------------------------- Productos

class ProductoDaoFirestore {
  constructor(db) {
    this.db = db;
    this.col = db.collection(cfg.COL_PRODUCTOS);
    this.categorias = db.collection(cfg.COL_CATEGORIAS);
  }

  async listar({ categoriaId } = {}) {
    const consulta = categoriaId ? this.col.where('categoriaId', '==', categoriaId) : this.col;
    const snap = await consulta.get();
    return snap.docs.map(aJson)
      .sort((a, b) => porTexto('categoriaNombre')(a, b) || porTexto('nombre')(a, b));
  }

  async obtener(id) {
    return aJson(await this.col.doc(id).get());
  }

  /**
   * Crea el producto y suma 1 al contador de su categoría, en una transacción (como la app).
   * Si llega un id que ya existe (reintento desde un teléfono que estaba sin conexión), no lo
   * duplica: devuelve el que ya estaba con creado = false.
   */
  async crear(datos, id = null) {
    const ref = id ? this.col.doc(id) : this.col.doc();
    const categoriaRef = this.categorias.doc(datos.categoriaId);
    return this.db.runTransaction(async (t) => {
      const existente = await t.get(ref);
      if (existente.exists) return { producto: aJson(existente), creado: false };
      const categoria = await t.get(categoriaRef);
      if (!categoria.exists) throw errores.datosInvalidos('Categoría');
      const doc = { ...datos, categoriaNombre: categoria.get('nombre') };
      t.set(ref, doc);
      t.update(categoriaRef, { cantidadProductos: FieldValue.increment(1) });
      return { producto: { id: ref.id, ...doc }, creado: true };
    });
  }

  /** Actualiza; si cambia de categoría mueve el contador. fotoUrl null conserva la foto anterior. */
  async actualizar(id, datos) {
    const ref = this.col.doc(id);
    const nuevaCategoriaRef = this.categorias.doc(datos.categoriaId);
    return this.db.runTransaction(async (t) => {
      const actualDoc = await t.get(ref);
      if (!actualDoc.exists) throw errores.noEncontrado('El producto');
      const categoria = await t.get(nuevaCategoriaRef);
      if (!categoria.exists) throw errores.datosInvalidos('Categoría');
      const actual = actualDoc.data();
      const campos = {
        ...datos,
        categoriaNombre: categoria.get('nombre'),
        fotoUrl: datos.fotoUrl ?? actual.fotoUrl ?? null,
      };
      t.update(ref, campos);
      if (actual.categoriaId !== datos.categoriaId) {
        if (actual.categoriaId) {
          t.update(this.categorias.doc(actual.categoriaId), { cantidadProductos: FieldValue.increment(-1) });
        }
        t.update(nuevaCategoriaRef, { cantidadProductos: FieldValue.increment(1) });
      }
      return { id, ...campos };
    });
  }

  async cambiarDisponibilidad(id, disponible) {
    const ref = this.col.doc(id);
    if (!(await ref.get()).exists) throw errores.noEncontrado('El producto');
    await ref.update({ disponible });
    return { id, disponible };
  }

  /** Borra y resta 1 al contador de su categoría. Devuelve false si no existía. */
  async eliminar(id) {
    const ref = this.col.doc(id);
    return this.db.runTransaction(async (t) => {
      const doc = await t.get(ref);
      if (!doc.exists) return false;
      const categoriaId = doc.get('categoriaId');
      t.delete(ref);
      if (categoriaId) {
        t.update(this.categorias.doc(categoriaId), { cantidadProductos: FieldValue.increment(-1) });
      }
      return true;
    });
  }
}

// ---------------------------------------------------------------- Mesas

class MesaDaoFirestore {
  constructor(db) {
    this.db = db;
    this.col = db.collection(cfg.COL_MESAS);
    this.codigos = db.collection(cfg.COL_CODIGOS_MESA);
  }

  async listar() {
    const snap = await this.col.get();
    return snap.docs.map(aJson).sort((a, b) => a.numero - b.numero);
  }

  async obtener(numero) {
    return aJson(await this.col.doc(String(numero)).get());
  }

  async obtenerCodigo(numero) {
    const doc = await this.codigos.doc(String(numero)).get();
    return doc.exists ? doc.get('codigo') : null;
  }

  /** Crea la mesa LIBRE y su código secreto. Rechaza números repetidos. */
  async crear(numero, codigo) {
    const ref = this.col.doc(String(numero));
    const codigoRef = this.codigos.doc(String(numero));
    return this.db.runTransaction(async (t) => {
      if ((await t.get(ref)).exists) {
        throw errores.conflicto('MESA_DUPLICADA', `Ya existe la mesa ${numero}`);
      }
      const mesa = { numero, estado: 'LIBRE', visitaActivaId: null, ocupadaDesde: null, tienePedidos: false };
      t.set(ref, mesa);
      t.set(codigoRef, { codigo });
      return { id: ref.id, ...mesa };
    });
  }

  async cambiarCodigo(numero, codigo) {
    if (!(await this.col.doc(String(numero)).get()).exists) throw errores.noEncontrado(`La mesa ${numero}`);
    await this.codigos.doc(String(numero)).set({ codigo });
  }

  /** Borra la mesa y su código, solo si está libre. Devuelve false si no existía. */
  async eliminar(numero) {
    const ref = this.col.doc(String(numero));
    const codigoRef = this.codigos.doc(String(numero));
    return this.db.runTransaction(async (t) => {
      const doc = await t.get(ref);
      if (!doc.exists) return false;
      if (doc.get('estado') !== 'LIBRE') {
        throw errores.conflicto('MESA_CON_VISITA_ACTIVA', 'La mesa tiene una visita activa. Libérala o cóbrala primero');
      }
      t.delete(ref);
      t.delete(codigoRef);
      return true;
    });
  }
}

// ---------------------------------------------------------------- Usuarios (perfil + cuenta)

class UsuarioDaoFirestore {
  constructor(db, auth) {
    this.col = db.collection(cfg.COL_USUARIOS);
    this.auth = auth;
  }

  async listar({ pendientes } = {}) {
    const consulta = pendientes ? this.col.where('pendiente', '==', true) : this.col;
    const snap = await consulta.get();
    return snap.docs.map(aJson).sort(porTexto('nombre'));
  }

  async obtener(uid) {
    return aJson(await this.col.doc(uid).get());
  }

  async existeUsuario(usuario) {
    const snap = await this.col.where('usuario', '==', usuario).limit(1).get();
    return !snap.empty;
  }

  /** Crea la cuenta de Firebase Authentication y su perfil. Devuelve el perfil con su uid. */
  async crear({ nombre, usuario, correo, password, rol, activo, pendiente }) {
    let cuenta;
    try {
      cuenta = await this.auth.createUser({ email: correo, password, displayName: nombre });
    } catch (e) {
      if (e.code === 'auth/email-already-exists') {
        throw errores.conflicto('USUARIO_DUPLICADO', `El usuario ${usuario} ya existe`);
      }
      throw e;
    }
    const perfil = { nombre, usuario, rol, activo, pendiente, creadoEn: FieldValue.serverTimestamp() };
    try {
      await this.col.doc(cuenta.uid).set(perfil);
    } catch (e) {
      await this.auth.deleteUser(cuenta.uid).catch(() => {});
      throw e;
    }
    return { id: cuenta.uid, nombre, usuario, rol, activo, pendiente };
  }

  async actualizar(uid, campos) {
    const ref = this.col.doc(uid);
    if (!(await ref.get()).exists) throw errores.noEncontrado('El usuario');
    await ref.update(campos);
    return this.obtener(uid);
  }

  /** Borra el perfil y la cuenta de Authentication. Devuelve false si no existía. */
  async eliminar(uid) {
    const ref = this.col.doc(uid);
    const existia = (await ref.get()).exists;
    await ref.delete();
    try {
      await this.auth.deleteUser(uid);
    } catch (e) {
      if (e.code !== 'auth/user-not-found') throw e;
    }
    return existia;
  }
}

// ---------------------------------------------------------------- Restaurante

class RestauranteDaoFirestore {
  constructor(db) { this.ref = db.collection(cfg.COL_CONFIGURACION).doc(cfg.DOC_RESTAURANTE); }

  async obtener() {
    const doc = await this.ref.get();
    return { nombre: doc.exists ? (doc.get('nombre') ?? null) : null };
  }

  async guardar(nombre) {
    await this.ref.set({ nombre }, { merge: true });
    return { nombre };
  }
}

// ---------------------------------------------------------------- Reportes e historial

class ReporteDaoFirestore {
  constructor(db) {
    this.ordenes = db.collection(cfg.COL_ORDENES);
    this.visitas = db.collection(cfg.COL_VISITAS);
    this.mesas = db.collection(cfg.COL_MESAS);
  }

  /** Totales desde una fecha: órdenes creadas, ingresos entregados, cobros por forma de pago y mesas. */
  async resumen(desde) {
    const ts = Timestamp.fromDate(desde);
    // Consultas simples (sin agregaciones del servidor) para no depender de índices ni del tipo de
    // los campos: el volumen de un día/semana/mes de un restaurante es pequeño.
    const [ordenes, visitas, mesas] = await Promise.all([
      this.ordenes.where('horaCreacion', '>=', ts).get(),
      this.visitas.where('horaSalida', '>=', ts).get(),
      this.mesas.get(),
    ]);
    // Igual que el panel de la app: ingresos = órdenes del periodo que ya se entregaron.
    let ingresos = 0;
    for (const o of ordenes.docs) {
      if (o.get('estado') === 'ENTREGADA') ingresos += Number(o.get('totalCentavos') || 0);
    }
    let efectivo = 0;
    let tarjeta = 0;
    for (const v of visitas.docs) {
      const d = v.data();
      if (d.estado !== 'CERRADA' || d.totalCobradoCentavos == null || !d.formaPago) continue;
      const monto = Number(d.totalCobradoCentavos);
      if (d.formaPago === 'EFECTIVO') efectivo += monto; else tarjeta += monto;
    }
    return {
      ordenes: ordenes.size,
      ingresosCentavos: ingresos,
      cobradoEfectivoCentavos: efectivo,
      cobradoTarjetaCentavos: tarjeta,
      mesasOcupadas: mesas.docs.filter((m) => m.get('estado') === 'OCUPADA').length,
      mesasTotales: mesas.size,
    };
  }

  /** Órdenes desde una fecha, de la más reciente a la más antigua, por páginas. */
  async historial(desde, limite, despuesDeId) {
    let consulta = this.ordenes.where('horaCreacion', '>=', Timestamp.fromDate(desde))
      .orderBy('horaCreacion', 'desc');
    if (despuesDeId) {
      const cursor = await this.ordenes.doc(despuesDeId).get();
      if (cursor.exists) consulta = consulta.startAfter(cursor);
    }
    const snap = await consulta.limit(limite + 1).get();
    const docs = snap.docs.slice(0, limite);
    return {
      ordenes: docs.map(aJson),
      siguiente: snap.size > limite ? docs[docs.length - 1].id : null,
    };
  }
}

function crearDaosFirestore(db, auth) {
  return {
    categorias: new CategoriaDaoFirestore(db),
    productos: new ProductoDaoFirestore(db),
    mesas: new MesaDaoFirestore(db),
    usuarios: new UsuarioDaoFirestore(db, auth),
    restaurante: new RestauranteDaoFirestore(db),
    reportes: new ReporteDaoFirestore(db),
  };
}

module.exports = { crearDaosFirestore, aJson };
