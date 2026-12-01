const { test, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const request = require('supertest');
const { crearApp } = require('../src/app');
const { crearDaosMemoria } = require('./memoria');

// Tokens de prueba → usuario que "inició sesión" en Firebase.
const TOKENS = {
  'tok-admin': { uid: 'admin1', firebase: { sign_in_provider: 'password' } },
  'tok-cocina': { uid: 'coc1', firebase: { sign_in_provider: 'password' } },
  'tok-inactivo': { uid: 'ina1', firebase: { sign_in_provider: 'password' } },
  'tok-cliente': { uid: 'anon1', firebase: { sign_in_provider: 'anonymous' } },
};
const verificarToken = async (t) => {
  if (!TOKENS[t]) throw new Error('token inválido');
  return TOKENS[t];
};

let daos;
let app;
beforeEach(() => {
  daos = crearDaosMemoria();
  const d = daos._datos;
  d.usuarios.set('admin1', { id: 'admin1', nombre: 'Brayan Ramirez', usuario: 'admin01', rol: 'ADMIN', activo: true });
  d.usuarios.set('coc1', { id: 'coc1', nombre: 'Marta López', usuario: 'mlopez', rol: 'COCINA', activo: true });
  d.usuarios.set('ina1', { id: 'ina1', nombre: 'Ana Martínez', usuario: 'amartinez', rol: 'COCINA', activo: false });
  d.categorias.set('beb', { id: 'beb', nombre: 'Bebidas', orden: 4, cantidadProductos: 0 });
  d.categorias.set('ent', { id: 'ent', nombre: 'Entradas', orden: 1, cantidadProductos: 0 });
  app = crearApp({ daos, verificarToken, registrarPeticiones: false, limiteRegistro: 3 });
});

const como = (token) => ({ Authorization: `Bearer ${token}` });

test('salud responde sin autenticación', async () => {
  const r = await request(app).get('/api/v1/salud');
  assert.equal(r.status, 200);
  assert.equal(r.body.estado, 'ok');
});

test('sin token o con token falso → 401', async () => {
  assert.equal((await request(app).get('/api/v1/categorias')).status, 401);
  const r = await request(app).get('/api/v1/categorias').set(como('falso'));
  assert.equal(r.status, 401);
  assert.equal(r.body.error.codigo, 'NO_AUTENTICADO');
});

test('el cliente anónimo lee el menú pero no puede crear productos', async () => {
  const cats = await request(app).get('/api/v1/categorias').set(como('tok-cliente'));
  assert.equal(cats.status, 200);
  assert.deepEqual(cats.body.map((c) => c.nombre), ['Entradas', 'Bebidas']);
  const r = await request(app).post('/api/v1/productos').set(como('tok-cliente'))
    .send({ nombre: 'Cafe', precio: '1.50', categoriaId: 'beb' });
  assert.equal(r.status, 403);
});

test('cocina no puede crear productos; un usuario desactivado tampoco', async () => {
  const body = { nombre: 'Cafe', precio: '1.50', categoriaId: 'beb' };
  assert.equal((await request(app).post('/api/v1/productos').set(como('tok-cocina')).send(body)).status, 403);
  const r = await request(app).post('/api/v1/productos').set(como('tok-inactivo')).send(body);
  assert.equal(r.status, 403);
  assert.equal(r.body.error.codigo, 'USUARIO_INACTIVO');
});

test('CRUD completo de productos con el contador de la categoría', async () => {
  const creado = await request(app).post('/api/v1/productos').set(como('tok-admin'))
    .send({ nombre: '  Cafe ', descripcion: 'De olla', precio: '$1,50', categoriaId: 'beb' });
  assert.equal(creado.status, 201);
  assert.equal(creado.body.nombre, 'Cafe');
  assert.equal(creado.body.precioCentavos, 150);
  assert.equal(creado.body.categoriaNombre, 'Bebidas');
  assert.equal(daos._datos.categorias.get('beb').cantidadProductos, 1);
  const id = creado.body.id;

  const leido = await request(app).get(`/api/v1/productos/${id}`).set(como('tok-cliente'));
  assert.equal(leido.body.nombre, 'Cafe');

  const editado = await request(app).put(`/api/v1/productos/${id}`).set(como('tok-admin'))
    .send({ nombre: 'Cafe', precioCentavos: 175, categoriaId: 'ent' });
  assert.equal(editado.status, 200);
  assert.equal(editado.body.precioCentavos, 175);
  assert.equal(daos._datos.categorias.get('beb').cantidadProductos, 0);
  assert.equal(daos._datos.categorias.get('ent').cantidadProductos, 1);

  const agotado = await request(app).patch(`/api/v1/productos/${id}/disponibilidad`).set(como('tok-admin'))
    .send({ disponible: false });
  assert.deepEqual(agotado.body, { id, disponible: false });

  assert.equal((await request(app).delete(`/api/v1/productos/${id}`).set(como('tok-admin'))).status, 204);
  assert.equal((await request(app).get(`/api/v1/productos/${id}`).set(como('tok-admin'))).status, 404);
  assert.equal(daos._datos.categorias.get('ent').cantidadProductos, 0);
  // borrar otra vez no es error (la cola de sincronización puede reintentar)
  assert.equal((await request(app).delete(`/api/v1/productos/${id}`).set(como('tok-admin'))).status, 204);
});

test('crear con el mismo id dos veces no duplica (reintento sin conexión)', async () => {
  const body = { id: 'tel-abc123', nombre: 'Jugo', precio: 2, categoriaId: 'beb' };
  const a = await request(app).post('/api/v1/productos').set(como('tok-admin')).send(body);
  const b = await request(app).post('/api/v1/productos').set(como('tok-admin')).send(body);
  assert.equal(a.status, 201);
  assert.equal(b.status, 200);
  assert.equal(daos._datos.productos.size, 1);
  assert.equal(daos._datos.categorias.get('beb').cantidadProductos, 1);
});

test('validaciones de producto como en la app', async () => {
  const casos = [
    [{ nombre: '', precio: '1', categoriaId: 'beb' }, 'Nombre del producto'],
    [{ nombre: 'X', precio: '0', categoriaId: 'beb' }, 'Precio'],
    [{ nombre: 'X', precio: 'abc', categoriaId: 'beb' }, 'Precio'],
    [{ nombre: 'X', precio: '1.999', categoriaId: 'beb' }, 'Precio'],
    [{ nombre: 'X', precio: '1' }, 'Categoría'],
    [{ nombre: 'X', precio: '1', categoriaId: 'noexiste' }, 'Categoría'],
    [{ nombre: 'X', precio: '1', categoriaId: 'beb', fotoUrl: 'http://inseguro' }, 'Foto (debe ser una URL https)'],
  ];
  for (const [body, campo] of casos) {
    const r = await request(app).post('/api/v1/productos').set(como('tok-admin')).send(body);
    assert.equal(r.status, 400, JSON.stringify(body));
    assert.equal(r.body.error.campo, campo);
    assert.match(r.body.error.mensaje, /^Revisa los datos ingresados/);
  }
});

test('mesas: crear con código, duplicado, ver y regenerar código, eliminar', async () => {
  const c = await request(app).post('/api/v1/mesas').set(como('tok-admin')).send({ numero: 12 });
  assert.equal(c.status, 201);
  assert.equal(c.body.estado, 'LIBRE');
  assert.match(c.body.codigo, /^[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{5}$/);
  assert.equal((await request(app).post('/api/v1/mesas').set(como('tok-admin')).send({ numero: 12 })).status, 409);
  assert.equal((await request(app).post('/api/v1/mesas').set(como('tok-admin')).send({ numero: 1000 })).status, 400);

  // cocina ve las mesas pero no el código secreto
  assert.equal((await request(app).get('/api/v1/mesas').set(como('tok-cocina'))).status, 200);
  assert.equal((await request(app).get('/api/v1/mesas/12/codigo').set(como('tok-cocina'))).status, 403);
  const cod = await request(app).get('/api/v1/mesas/12/codigo').set(como('tok-admin'));
  assert.equal(cod.body.codigo, c.body.codigo);

  const nuevo = await request(app).post('/api/v1/mesas/12/codigo').set(como('tok-admin'));
  assert.equal(nuevo.status, 200);
  assert.equal(daos._datos.codigos.get(12), nuevo.body.codigo);

  daos._datos.mesas.get(12).estado = 'OCUPADA';
  const ocupada = await request(app).delete('/api/v1/mesas/12').set(como('tok-admin'));
  assert.equal(ocupada.status, 409);
  assert.equal(ocupada.body.error.codigo, 'MESA_CON_VISITA_ACTIVA');
  daos._datos.mesas.get(12).estado = 'LIBRE';
  assert.equal((await request(app).delete('/api/v1/mesas/12').set(como('tok-admin'))).status, 204);
});

test('registro de personal: queda pendiente y el admin lo aprueba', async () => {
  const r = await request(app).post('/api/v1/registro')
    .send({ nombre: 'Luis Torres', usuario: ' LTorres2 ', password: 'Secreta1', rol: 'MESERO' });
  assert.equal(r.status, 201);
  assert.equal(r.body.usuario, 'ltorres2');
  assert.equal(r.body.activo, false);
  assert.equal(r.body.pendiente, true);
  assert.equal(r.body.password, undefined);

  const dup = await request(app).post('/api/v1/registro')
    .send({ nombre: 'Otro', usuario: 'ltorres2', password: 'Secreta1', rol: 'MESERO' });
  assert.equal(dup.status, 409);

  // nadie puede registrarse como ADMIN
  const admin = await request(app).post('/api/v1/registro')
    .send({ nombre: 'Intruso', usuario: 'intruso', password: 'Secreta1', rol: 'ADMIN' });
  assert.equal(admin.status, 400);

  const pendientes = await request(app).get('/api/v1/usuarios?pendientes=true').set(como('tok-admin'));
  assert.deepEqual(pendientes.body.map((u) => u.usuario), ['ltorres2']);

  const aprobado = await request(app).patch(`/api/v1/usuarios/${r.body.id}/activo`).set(como('tok-admin'))
    .send({ activo: true });
  assert.equal(aprobado.body.activo, true);
  assert.equal(aprobado.body.pendiente, false);
});

test('registro: contraseña corta y usuario inválido', async () => {
  const corta = await request(app).post('/api/v1/registro')
    .send({ nombre: 'A B', usuario: 'abc', password: '123', rol: 'COCINA' });
  assert.equal(corta.status, 400);
  assert.match(corta.body.error.campo, /^Contraseña/);
  const malo = await request(app).post('/api/v1/registro')
    .send({ nombre: 'A B', usuario: 'a b!', password: '123456', rol: 'COCINA' });
  assert.match(malo.body.error.campo, /^Usuario/);
});

test('registro limitado por IP (fuerza bruta)', async () => {
  const body = { nombre: 'A', usuario: 'x', password: '1', rol: 'COCINA' };
  for (let i = 0; i < 3; i++) await request(app).post('/api/v1/registro').send(body);
  const r = await request(app).post('/api/v1/registro').send(body);
  assert.equal(r.status, 429);
});

test('usuarios: el admin crea, edita, desactiva y elimina; no puede degradarse ni borrarse', async () => {
  const c = await request(app).post('/api/v1/usuarios').set(como('tok-admin'))
    .send({ nombre: 'Pedro Pérez', usuario: 'pperez', password: 'Prueba123', rol: 'COCINA' });
  assert.equal(c.status, 201);
  assert.equal(c.body.activo, true);
  const e = await request(app).put(`/api/v1/usuarios/${c.body.id}`).set(como('tok-admin'))
    .send({ nombre: 'Pedro Pérez', rol: 'MESERO' });
  assert.equal(e.body.rol, 'MESERO');
  const d = await request(app).patch(`/api/v1/usuarios/${c.body.id}/activo`).set(como('tok-admin')).send({ activo: false });
  assert.equal(d.body.activo, false);
  assert.equal((await request(app).delete(`/api/v1/usuarios/${c.body.id}`).set(como('tok-admin'))).status, 204);

  assert.equal((await request(app).put('/api/v1/usuarios/admin1').set(como('tok-admin'))
    .send({ nombre: 'Yo', rol: 'COCINA' })).status, 409);
  assert.equal((await request(app).patch('/api/v1/usuarios/admin1/activo').set(como('tok-admin'))
    .send({ activo: false })).status, 409);
  assert.equal((await request(app).delete('/api/v1/usuarios/admin1').set(como('tok-admin'))).status, 409);
  assert.equal((await request(app).get('/api/v1/usuarios').set(como('tok-cocina'))).status, 403);
});

test('restaurante: lectura pública, cambio solo admin con validación', async () => {
  assert.equal((await request(app).put('/api/v1/restaurante').set(como('tok-admin')).send({ nombre: 'A' })).status, 400);
  const ok = await request(app).put('/api/v1/restaurante').set(como('tok-admin')).send({ nombre: 'Restaurante DAM' });
  assert.equal(ok.status, 200);
  const r = await request(app).get('/api/v1/restaurante');
  assert.equal(r.body.nombre, 'Restaurante DAM');
});

test('reportes e historial: solo admin y periodo válido', async () => {
  const r = await request(app).get('/api/v1/reportes/resumen?periodo=semana').set(como('tok-admin'));
  assert.equal(r.status, 200);
  assert.equal(r.body.periodo, 'semana');
  assert.ok(r.body.desde);
  assert.equal((await request(app).get('/api/v1/reportes/resumen?periodo=anio').set(como('tok-admin'))).status, 400);
  assert.equal((await request(app).get('/api/v1/ordenes').set(como('tok-cocina'))).status, 403);
  const h = await request(app).get('/api/v1/ordenes?limite=500').set(como('tok-admin'));
  assert.equal(h.body.limite, 100);
});

test('JSON mal formado y ruta inexistente', async () => {
  const r = await request(app).post('/api/v1/registro').set('Content-Type', 'application/json').send('{malo');
  assert.equal(r.status, 400);
  assert.equal(r.body.error.codigo, 'JSON_INVALIDO');
  assert.equal((await request(app).get('/api/v1/nada')).status, 404);
});
