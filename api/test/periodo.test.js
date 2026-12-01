const { test } = require('node:test');
const assert = require('node:assert/strict');
const { desde } = require('../src/util/periodo');

// El Salvador es UTC-6 todo el año: 5:00 a. m. local = 11:00 UTC.
test('hoy después de las 5:00 empieza hoy a las 5:00', () => {
  const ahora = new Date('2026-11-30T23:00:00Z'); // 5:00 p. m. del lunes 30
  assert.equal(desde('hoy', ahora).toISOString(), '2026-11-30T11:00:00.000Z');
});

test('en la madrugada todavía es la jornada de ayer', () => {
  const ahora = new Date('2026-12-01T08:30:00Z'); // 2:30 a. m. del martes 1
  assert.equal(desde('hoy', ahora).toISOString(), '2026-11-30T11:00:00.000Z');
});

test('semana empieza el lunes y mes el día 1', () => {
  const sabado = new Date('2026-11-28T18:00:00Z'); // sábado 28, 12:00 p. m.
  assert.equal(desde('semana', sabado).toISOString(), '2026-11-23T11:00:00.000Z');
  assert.equal(desde('mes', sabado).toISOString(), '2026-11-01T11:00:00.000Z');
  // 1 de diciembre a las 3:00 a. m. todavía es la jornada del 30 de noviembre → mes de noviembre
  assert.equal(desde('mes', new Date('2026-12-01T09:00:00Z')).toISOString(), '2026-11-01T11:00:00.000Z');
});
