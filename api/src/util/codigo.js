// Igual que util/GeneradorCodigo.java: 5 caracteres sin letras ni números que se confunden (O/0, I/1).
const crypto = require('node:crypto');
const cfg = require('../config');

function generarCodigoMesa(longitud = cfg.LONGITUD_CODIGO_MESA) {
  let codigo = '';
  for (let i = 0; i < longitud; i++) {
    codigo += cfg.ALFABETO_CODIGO[crypto.randomInt(cfg.ALFABETO_CODIGO.length)];
  }
  return codigo;
}

module.exports = { generarCodigoMesa };
