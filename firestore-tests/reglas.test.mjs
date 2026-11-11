// Pruebas de firestore.rules con el emulador de Firestore.
// Ejecutar desde esta carpeta:  npm install   y luego   npm test
// (requiere Node 20+ y Java 11+ instalados en la PC).

import { readFileSync } from 'node:fs';
import { after, before, beforeEach, describe, test } from 'node:test';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import firebase from 'firebase/compat/app';
import 'firebase/compat/firestore';

const { serverTimestamp, increment } = firebase.firestore.FieldValue;
const Timestamp = firebase.firestore.Timestamp;

let env;

// ---------- Sesiones de prueba ----------
const cliente = (uid = 'cliente1') =>
  env.authenticatedContext(uid, { firebase: { sign_in_provider: 'anonymous' } }).firestore();
const empleado = (uid) =>
  env.authenticatedContext(uid, { firebase: { sign_in_provider: 'password' } }).firestore();
const sinSesion = () => env.unauthenticatedContext().firestore();

const minutosAtras = (min) => Timestamp.fromMillis(Date.now() - min * 60_000);

// ---------- Datos base (se cargan sin reglas) ----------
async function cargarDatosBase() {
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.doc('usuarios/admin1').set({ nombre: 'Carlos Ramírez', usuario: 'admin01', rol: 'ADMIN', activo: true });
    await db.doc('usuarios/cocina1').set({ nombre: 'María López', usuario: 'cocina01', rol: 'COCINA', activo: true });
    await db.doc('usuarios/mesero1').set({ nombre: 'José Hernández', usuario: 'mesero01', rol: 'MESERO', activo: true });
    await db.doc('usuarios/inactivo1').set({ nombre: 'Ana Martínez', usuario: 'cocina02', rol: 'COCINA', activo: false });

    for (const n of [4, 7]) {
      await db.doc(`mesas/${n}`).set({ numero: n, estado: 'LIBRE', visitaActivaId: null, ocupadaDesde: null, tienePedidos: false });
    }
    await db.doc('codigosMesa/4').set({ codigo: 'K7P2Q' });
    await db.doc('codigosMesa/7').set({ codigo: 'ABCDE' });

    await db.doc('categorias/bebidas').set({ nombre: 'Bebidas', orden: 4, cantidadProductos: 1 });
    await db.doc('productos/horchata').set({
      nombre: 'Horchata', descripcion: 'Horchata de morro', precioCentavos: 150,
      categoriaId: 'bebidas', categoriaNombre: 'Bebidas', fotoUrl: null, disponible: true,
    });
  });
}

/** Lo mismo que hace VisitaRepository.registrarLlegada. */
async function registrarLlegada(db, uid, mesa, codigo, visitaAnteriorId = null) {
  const visitaRef = db.collection('visitas').doc();
  await db.runTransaction(async (t) => {
    await t.get(db.doc(`mesas/${mesa}`));
    t.set(visitaRef, {
      mesaId: String(mesa), mesaNumero: mesa, clienteUid: uid, codigoUsado: codigo,
      horaEntrada: serverTimestamp(), horaSalida: null, estado: 'ACTIVA', cantidadOrdenes: 0,
    });
    t.update(db.doc(`mesas/${mesa}`), {
      estado: 'OCUPADA', visitaActivaId: visitaRef.id, ocupadaDesde: serverTimestamp(), tienePedidos: false,
    });
    if (visitaAnteriorId) {
      t.update(db.doc(`visitas/${visitaAnteriorId}`), { estado: 'CANCELADA', horaSalida: serverTimestamp() });
    }
  });
  return visitaRef.id;
}

/** Lo mismo que hace OrdenRepository.crearOrden. */
async function confirmarPedido(db, uid, visitaId, mesa, numero) {
  const ordenRef = db.collection('ordenes').doc();
  await db.runTransaction(async (t) => {
    await t.get(db.doc(`visitas/${visitaId}`));
    const mesaDoc = await t.get(db.doc(`mesas/${mesa}`));
    await t.get(db.doc('contadores/ordenes'));
    await t.get(db.doc('productos/horchata'));
    t.set(ordenRef, {
      numero, visitaId, clienteUid: uid, mesaNumero: mesa,
      items: [{ productoId: 'horchata', nombre: 'Horchata', precioCentavos: 150, cantidad: 2, subtotalCentavos: 300 }],
      totalCentavos: 300, estado: 'RECIBIDA', minutosEstimados: null, horaCreacion: serverTimestamp(),
      horaInicioPreparacion: null, horaLista: null, horaEntrega: null, cocineroUid: null, meseroUid: null,
    });
    t.set(db.doc('contadores/ordenes'), { ultimoNumero: numero });
    t.update(db.doc(`visitas/${visitaId}`), { cantidadOrdenes: increment(1) });
    if (!mesaDoc.data().tienePedidos) {
      t.update(db.doc(`mesas/${mesa}`), { tienePedidos: true });
    }
  });
  return ordenRef.id;
}

/** Lo mismo que hace OrdenRepository.cambiarEstado(ENTREGADA): entrega y suma al consumo. */
async function entregar(db, meseroUid, ordenId, visitaId, total = 300) {
  await db.runTransaction(async (t) => {
    await t.get(db.doc(`ordenes/${ordenId}`));
    await t.get(db.doc(`visitas/${visitaId}`));
    t.update(db.doc(`ordenes/${ordenId}`), { estado: 'ENTREGADA', horaEntrega: serverTimestamp(), meseroUid });
    t.update(db.doc(`visitas/${visitaId}`), { consumoCentavos: increment(total) });
  });
}

/** Lleva una orden de RECIBIDA a LISTA sin reglas (para preparar las pruebas de cobro). */
async function dejarLista(ordenId) {
  await env.withSecurityRulesDisabled((ctx) =>
    ctx.firestore().doc(`ordenes/${ordenId}`).update({ estado: 'LISTA' }));
}

/** Lo mismo que hace VisitaRepository.cobrar. */
async function cobrar(db, empleadoUid, visitaId, mesa, total, formaPago = 'EFECTIVO') {
  await db.runTransaction(async (t) => {
    await t.get(db.doc(`visitas/${visitaId}`));
    await t.get(db.doc(`mesas/${mesa}`));
    t.update(db.doc(`visitas/${visitaId}`), {
      estado: 'CERRADA', horaSalida: serverTimestamp(), formaPago, totalCobradoCentavos: total, cobradoPor: empleadoUid,
    });
    t.update(db.doc(`mesas/${mesa}`), { estado: 'LIBRE', visitaActivaId: null, ocupadaDesde: null, tienePedidos: false });
  });
}

/** Lo mismo que hace OrdenRepository.crearOrden con un pedido dividido por tiempos. */
async function confirmarPorTiempos(db, uid, visitaId, mesa, ultimo, tiempos) {
  await db.runTransaction(async (t) => {
    await t.get(db.doc(`visitas/${visitaId}`));
    const mesaDoc = await t.get(db.doc(`mesas/${mesa}`));
    await t.get(db.doc('contadores/ordenes'));
    tiempos.forEach((tiempo, i) => {
      t.set(db.collection('ordenes').doc(), {
        numero: ultimo + i + 1, visitaId, clienteUid: uid, mesaNumero: mesa, tiempo,
        items: [{ productoId: 'horchata', nombre: 'Horchata', precioCentavos: 150, cantidad: 1, subtotalCentavos: 150,
                  categoriaId: 'bebidas', categoriaNombre: 'Bebidas' }],
        totalCentavos: 150, estado: 'RECIBIDA', minutosEstimados: null, horaCreacion: serverTimestamp(),
        horaInicioPreparacion: null, horaLista: null, horaEntrega: null, cocineroUid: null, meseroUid: null,
      });
    });
    t.set(db.doc('contadores/ordenes'), { ultimoNumero: ultimo + tiempos.length });
    t.update(db.doc(`visitas/${visitaId}`), { cantidadOrdenes: increment(tiempos.length) });
    if (!mesaDoc.data().tienePedidos) {
      t.update(db.doc(`mesas/${mesa}`), { tienePedidos: true });
    }
  });
}

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-ordereasy',
    firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8') },
  });
});

after(async () => {
  await env.cleanup();
});

beforeEach(async () => {
  await env.clearFirestore();
  await cargarDatosBase();
});

// =============================================================================
describe('Registro de mesa', () => {
  test('con el código correcto el cliente ocupa la mesa', async () => {
    await assertSucceeds(registrarLlegada(cliente(), 'cliente1', 4, 'K7P2Q'));
  });

  test('con un código incorrecto se rechaza', async () => {
    await assertFails(registrarLlegada(cliente(), 'cliente1', 4, 'ZZZZZ'));
  });

  test('con el código de otra mesa se rechaza', async () => {
    await assertFails(registrarLlegada(cliente(), 'cliente1', 4, 'ABCDE'));
  });

  test('una mesa ocupada recientemente no se puede tomar', async () => {
    await registrarLlegada(cliente('cliente1'), 'cliente1', 4, 'K7P2Q');
    await assertFails(registrarLlegada(cliente('cliente2'), 'cliente2', 4, 'K7P2Q'));
  });

  test('una mesa abandonada (15 min sin pedidos) se puede tomar y la visita anterior se cancela', async () => {
    const anterior = await registrarLlegada(cliente('cliente1'), 'cliente1', 4, 'K7P2Q');
    await env.withSecurityRulesDisabled((ctx) =>
      ctx.firestore().doc('mesas/4').update({ ocupadaDesde: minutosAtras(20) }));
    await assertSucceeds(registrarLlegada(cliente('cliente2'), 'cliente2', 4, 'K7P2Q', anterior));
  });

  test('una mesa con pedidos nunca se considera abandonada', async () => {
    const anterior = await registrarLlegada(cliente('cliente1'), 'cliente1', 4, 'K7P2Q');
    await env.withSecurityRulesDisabled((ctx) =>
      ctx.firestore().doc('mesas/4').update({ ocupadaDesde: minutosAtras(60), tienePedidos: true }));
    await assertFails(registrarLlegada(cliente('cliente2'), 'cliente2', 4, 'K7P2Q', anterior));
  });

  test('el cliente puede ver si una mesa está libre, pero no su código', async () => {
    await assertSucceeds(cliente().doc('mesas/4').get());
    await assertFails(cliente().doc('codigosMesa/4').get());
  });

  test('sin sesión no se puede leer nada', async () => {
    await assertFails(sinSesion().doc('mesas/4').get());
    await assertFails(sinSesion().doc('productos/horchata').get());
  });
});

// =============================================================================
describe('Pedidos del cliente', () => {
  test('el cliente confirma un pedido en su visita y obtiene el número siguiente', async () => {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    await assertSucceeds(confirmarPedido(db, 'cliente1', visita, 4, 1));
    await assertSucceeds(confirmarPedido(db, 'cliente1', visita, 4, 2));
  });

  test('no se puede saltar el número de orden', async () => {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    await assertFails(confirmarPedido(db, 'cliente1', visita, 4, 5));
  });

  test('un pedido se divide por tiempos: varias órdenes con números seguidos', async () => {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    await assertSucceeds(confirmarPorTiempos(db, 'cliente1', visita, 4, 0, ['PRIMERO', 'FUERTE', 'POSTRE']));
    await assertSucceeds(confirmarPorTiempos(db, 'cliente1', visita, 4, 3, ['PRIMERO']));
  });

  test('no más de 3 órdenes por pedido ni tiempos inventados', async () => {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    await assertFails(confirmarPorTiempos(db, 'cliente1', visita, 4, 0, ['PRIMERO', 'FUERTE', 'POSTRE', 'POSTRE']));
    await assertFails(confirmarPorTiempos(db, 'cliente1', visita, 4, 0, ['CENA']));
  });

  test('no se puede pedir en la visita de otro cliente', async () => {
    const visita = await registrarLlegada(cliente('cliente1'), 'cliente1', 4, 'K7P2Q');
    await assertFails(confirmarPedido(cliente('cliente2'), 'cliente2', visita, 4, 1));
  });

  test('el cliente solo ve sus propias órdenes', async () => {
    const db1 = cliente('cliente1');
    const visita = await registrarLlegada(db1, 'cliente1', 4, 'K7P2Q');
    await confirmarPedido(db1, 'cliente1', visita, 4, 1);
    await assertSucceeds(db1.collection('ordenes').where('visitaId', '==', visita).where('clienteUid', '==', 'cliente1').get());
    await assertFails(cliente('cliente2').collection('ordenes').where('visitaId', '==', visita).get());
  });

  test('el cliente no puede cambiar el menú', async () => {
    await assertFails(cliente().doc('productos/horchata').update({ precioCentavos: 1 }));
  });
});

// =============================================================================
describe('Cocina y mesero', () => {
  async function ordenRecibida() {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    return confirmarPedido(db, 'cliente1', visita, 4, 1);
  }

  test('flujo completo: cocina inicia y marca lista, el mesero entrega', async () => {
    const id = await ordenRecibida();
    await assertSucceeds(empleado('cocina1').doc(`ordenes/${id}`).update({
      estado: 'COCINANDO', minutosEstimados: 15, horaInicioPreparacion: serverTimestamp(), cocineroUid: 'cocina1',
    }));
    await assertSucceeds(empleado('cocina1').doc(`ordenes/${id}`).update({ minutosEstimados: 20 }));
    await assertSucceeds(empleado('cocina1').doc(`ordenes/${id}`).update({ estado: 'LISTA', horaLista: serverTimestamp() }));
    const visita = (await empleado('mesero1').doc(`ordenes/${id}`).get()).data().visitaId;
    await assertSucceeds(entregar(empleado('mesero1'), 'mesero1', id, visita));
  });

  test('al entregar hay que sumar el total exacto al consumo de la visita', async () => {
    const id = await ordenRecibida();
    await dejarLista(id);
    const visita = (await empleado('mesero1').doc(`ordenes/${id}`).get()).data().visitaId;
    // Sin tocar la visita: rechazado.
    await assertFails(empleado('mesero1').doc(`ordenes/${id}`).update({
      estado: 'ENTREGADA', horaEntrega: serverTimestamp(), meseroUid: 'mesero1',
    }));
    // Sumando otra cantidad: rechazado.
    await assertFails(entregar(empleado('mesero1'), 'mesero1', id, visita, 1));
    await assertSucceeds(entregar(empleado('mesero1'), 'mesero1', id, visita, 300));
  });

  test('iniciar preparación exige minutos válidos', async () => {
    const id = await ordenRecibida();
    await assertFails(empleado('cocina1').doc(`ordenes/${id}`).update({
      estado: 'COCINANDO', minutosEstimados: 0, horaInicioPreparacion: serverTimestamp(), cocineroUid: 'cocina1',
    }));
  });

  test('el mesero no puede hacer cambios de cocina ni saltar estados', async () => {
    const id = await ordenRecibida();
    await assertFails(empleado('mesero1').doc(`ordenes/${id}`).update({
      estado: 'COCINANDO', minutosEstimados: 10, horaInicioPreparacion: serverTimestamp(), cocineroUid: 'mesero1',
    }));
    await assertFails(empleado('mesero1').doc(`ordenes/${id}`).update({
      estado: 'ENTREGADA', horaEntrega: serverTimestamp(), meseroUid: 'mesero1',
    }));
  });

  test('el cliente no puede avanzar su propia orden', async () => {
    const id = await ordenRecibida();
    await assertFails(cliente().doc(`ordenes/${id}`).update({
      estado: 'COCINANDO', minutosEstimados: 1, horaInicioPreparacion: serverTimestamp(), cocineroUid: 'cliente1',
    }));
  });

  test('un empleado desactivado no puede leer ni modificar órdenes', async () => {
    const id = await ordenRecibida();
    await assertFails(empleado('inactivo1').doc(`ordenes/${id}`).get());
    await assertFails(empleado('inactivo1').doc(`ordenes/${id}`).update({
      estado: 'COCINANDO', minutosEstimados: 10, horaInicioPreparacion: serverTimestamp(), cocineroUid: 'inactivo1',
    }));
  });
});

// =============================================================================
describe('Terminar visita', () => {
  test('el cliente cancela lo recibido, cierra su visita y libera la mesa', async () => {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    const orden = await confirmarPedido(db, 'cliente1', visita, 4, 1);
    await assertSucceeds(db.runTransaction(async (t) => {
      await t.get(db.doc(`visitas/${visita}`));
      await t.get(db.doc('mesas/4'));
      await t.get(db.doc(`ordenes/${orden}`));
      t.update(db.doc(`ordenes/${orden}`), { estado: 'CANCELADA' });
      t.update(db.doc(`visitas/${visita}`), { estado: 'CANCELADA', horaSalida: serverTimestamp() });
      t.update(db.doc('mesas/4'), { estado: 'LIBRE', visitaActivaId: null, ocupadaDesde: null, tienePedidos: false });
    }));
  });

  test('con consumo el cliente ya no puede terminar la visita: tiene que pedir la cuenta', async () => {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    const orden = await confirmarPedido(db, 'cliente1', visita, 4, 1);
    await dejarLista(orden);
    await entregar(empleado('mesero1'), 'mesero1', orden, visita);
    await assertFails(db.runTransaction(async (t) => {
      await t.get(db.doc(`visitas/${visita}`));
      t.update(db.doc(`visitas/${visita}`), { estado: 'CANCELADA', horaSalida: serverTimestamp() });
      t.update(db.doc('mesas/4'), { estado: 'LIBRE', visitaActivaId: null, ocupadaDesde: null, tienePedidos: false });
    }));
  });

  test('otro cliente no puede liberar una mesa ajena', async () => {
    await registrarLlegada(cliente('cliente1'), 'cliente1', 4, 'K7P2Q');
    await assertFails(cliente('cliente2').doc('mesas/4').update({
      estado: 'LIBRE', visitaActivaId: null, ocupadaDesde: null, tienePedidos: false,
    }));
  });
});

// =============================================================================
describe('Administración', () => {
  test('el admin crea productos válidos; la cocina no puede', async () => {
    const producto = {
      nombre: 'Café de palo', descripcion: 'Café de la casa', precioCentavos: 100,
      categoriaId: 'bebidas', categoriaNombre: 'Bebidas', fotoUrl: null, disponible: true,
    };
    await assertSucceeds(empleado('admin1').doc('productos/cafe').set(producto));
    await assertFails(empleado('cocina1').doc('productos/cafe2').set(producto));
    await assertFails(empleado('admin1').doc('productos/cafe3').set({ ...producto, precioCentavos: 0 }));
  });

  test('solo se aceptan fotos de la cuenta de Cloudinary del restaurante', async () => {
    const producto = {
      nombre: 'Horchata', descripcion: '', precioCentavos: 150, categoriaId: 'bebidas',
      categoriaNombre: 'Bebidas', disponible: true,
    };
    await assertSucceeds(empleado('admin1').doc('productos/h2').set({
      ...producto, fotoUrl: 'https://res.cloudinary.com/itr47zfh/image/upload/v1/foto.jpg',
    }));
    await assertFails(empleado('admin1').doc('productos/h3').set({ ...producto, fotoUrl: 'https://otro-sitio.com/foto.jpg' }));
    await assertFails(empleado('admin1').doc('productos/h4').set({
      ...producto, fotoUrl: 'https://res.cloudinary.com/otra-cuenta/image/upload/v1/foto.jpg',
    }));
  });

  test('el admin lee el código de la mesa; la cocina no', async () => {
    await assertSucceeds(empleado('admin1').doc('codigosMesa/4').get());
    await assertFails(empleado('cocina1').doc('codigosMesa/4').get());
  });

  test('el admin crea y desactiva usuarios, pero no puede desactivarse ni quitarse el rol', async () => {
    const admin = empleado('admin1');
    await assertSucceeds(admin.doc('usuarios/nuevo1').set({ nombre: 'Luis Torres', usuario: 'ltorres', rol: 'MESERO', activo: true }));
    await assertSucceeds(admin.doc('usuarios/nuevo1').update({ activo: false }));
    await assertFails(admin.doc('usuarios/admin1').update({ activo: false }));
    await assertFails(admin.doc('usuarios/admin1').update({ rol: 'COCINA' }));
  });

  test('un empleado puede leer su perfil, pero no el de otros ni modificarlo', async () => {
    await assertSucceeds(empleado('cocina1').doc('usuarios/cocina1').get());
    await assertFails(empleado('cocina1').doc('usuarios/mesero1').get());
    await assertFails(empleado('cocina1').doc('usuarios/cocina1').update({ rol: 'ADMIN' }));
  });

  test('no se puede borrar una mesa ocupada', async () => {
    await registrarLlegada(cliente(), 'cliente1', 4, 'K7P2Q');
    await assertFails(empleado('admin1').doc('mesas/4').delete());
    await assertSucceeds(empleado('admin1').doc('mesas/7').delete());
  });
});

// =============================================================================
describe('Cuenta y cobro', () => {
  /** Cliente en la mesa 4 con una orden de $3.00 ya entregada. */
  async function visitaConConsumo() {
    const db = cliente();
    const visita = await registrarLlegada(db, 'cliente1', 4, 'K7P2Q');
    const orden = await confirmarPedido(db, 'cliente1', visita, 4, 1);
    await dejarLista(orden);
    await entregar(empleado('mesero1'), 'mesero1', orden, visita);
    return visita;
  }

  const pedirCuenta = (db, visita) =>
    db.doc(`visitas/${visita}`).update({ estado: 'CUENTA_PEDIDA', horaCuenta: serverTimestamp() });

  test('con consumo el cliente pide la cuenta y ya no puede pedir más', async () => {
    const visita = await visitaConConsumo();
    await assertSucceeds(pedirCuenta(cliente(), visita));
    await assertFails(confirmarPedido(cliente(), 'cliente1', visita, 4, 2));
  });

  test('sin consumo no se puede pedir la cuenta', async () => {
    const visita = await registrarLlegada(cliente(), 'cliente1', 4, 'K7P2Q');
    await assertFails(pedirCuenta(cliente(), visita));
  });

  test('el mesero cobra exactamente el consumo y la mesa queda libre', async () => {
    const visita = await visitaConConsumo();
    await pedirCuenta(cliente(), visita);
    await assertFails(cobrar(empleado('mesero1'), 'mesero1', visita, 4, 100));
    await assertFails(cobrar(empleado('mesero1'), 'mesero1', visita, 4, 300, 'BITCOIN'));
    await assertSucceeds(cobrar(empleado('mesero1'), 'mesero1', visita, 4, 300, 'TARJETA'));
    const mesa = (await cliente().doc('mesas/4').get()).data();
    if (mesa.estado !== 'LIBRE') throw new Error('La mesa debía quedar libre');
  });

  test('el mesero no cobra una visita que no pidió la cuenta; el admin sí', async () => {
    const visita = await visitaConConsumo();
    await assertFails(cobrar(empleado('mesero1'), 'mesero1', visita, 4, 300));
    await assertSucceeds(cobrar(empleado('admin1'), 'admin1', visita, 4, 300));
  });

  test('ni la cocina ni el cliente pueden cobrar', async () => {
    const visita = await visitaConConsumo();
    await pedirCuenta(cliente(), visita);
    await assertFails(cobrar(empleado('cocina1'), 'cocina1', visita, 4, 300));
    await assertFails(cobrar(cliente(), 'cliente1', visita, 4, 300));
  });

  test('el mesero ve las cuentas pedidas; la cocina no', async () => {
    const visita = await visitaConConsumo();
    await pedirCuenta(cliente(), visita);
    await assertSucceeds(empleado('mesero1').collection('visitas').where('estado', '==', 'CUENTA_PEDIDA').get());
    await assertFails(empleado('cocina1').collection('visitas').where('estado', '==', 'CUENTA_PEDIDA').get());
  });
});

// =============================================================================
describe('Nombre del restaurante', () => {
  test('cualquiera lo lee, incluso sin sesión (se muestra antes de escanear el QR)', async () => {
    await env.withSecurityRulesDisabled((ctx) =>
      ctx.firestore().doc('configuracion/restaurante').set({ nombre: 'Pupusería La Ceiba' }));
    await assertSucceeds(sinSesion().doc('configuracion/restaurante').get());
    await assertSucceeds(cliente().doc('configuracion/restaurante').get());
  });

  test('solo el admin lo cambia, con un nombre válido', async () => {
    await assertSucceeds(empleado('admin1').doc('configuracion/restaurante').set({ nombre: 'Pupusería La Ceiba' }));
    await assertFails(empleado('admin1').doc('configuracion/restaurante').set({ nombre: ' ' }));
    await assertFails(empleado('admin1').doc('configuracion/restaurante').set({ nombre: 'X', extra: true }));
    await assertFails(empleado('mesero1').doc('configuracion/restaurante').set({ nombre: 'Otro nombre' }));
    await assertFails(cliente().doc('configuracion/restaurante').set({ nombre: 'Otro nombre' }));
  });

  test('no se pueden crear otros documentos de configuración', async () => {
    await assertFails(empleado('admin1').doc('configuracion/otra').set({ nombre: 'Algo' }));
    await assertFails(sinSesion().doc('configuracion/otra').get());
  });
});

