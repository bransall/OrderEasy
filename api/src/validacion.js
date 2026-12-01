// Mismas reglas que domain/reglas/ValidacionAdmin.java y util/Credenciales.java de la app.
const cfg = require('./config');
const { errores } = require('./errores');

const PATRON_USUARIO = /^[a-z0-9._-]{3,30}$/;

const vacio = (t) => typeof t !== 'string' || t.trim() === '';
const texto = (t) => (typeof t === 'string' ? t.trim() : '');

function normalizarUsuario(usuario) {
  return typeof usuario === 'string' ? usuario.trim().toLowerCase() : '';
}

function usuarioACorreo(usuario) {
  return `${normalizarUsuario(usuario)}@${cfg.DOMINIO_CORREO_INTERNO}`;
}

/** Acepta precioCentavos (entero) o precio ("6.25", "$6,25", 6.25). Devuelve centavos. */
function validarPrecio(cuerpo) {
  let centavos = null;
  if (Number.isInteger(cuerpo.precioCentavos)) {
    centavos = cuerpo.precioCentavos;
  } else if (cuerpo.precio !== undefined && cuerpo.precio !== null) {
    const limpio = String(cuerpo.precio).trim().replace('$', '').replace(/\s/g, '').replace(',', '.');
    if (/^\d+(\.\d{1,2})?$/.test(limpio)) {
      centavos = Math.round(Number(limpio) * 100);
    }
  }
  if (centavos === null || centavos <= 0 || centavos > cfg.MAX_PRECIO_CENTAVOS) {
    throw errores.datosInvalidos('Precio');
  }
  return centavos;
}

function validarProducto(cuerpo) {
  if (!cuerpo || typeof cuerpo !== 'object') throw errores.datosInvalidos('Producto');
  if (vacio(cuerpo.nombre) || texto(cuerpo.nombre).length > cfg.MAX_LONGITUD_NOMBRE) {
    throw errores.datosInvalidos('Nombre del producto');
  }
  if (cuerpo.descripcion != null && (typeof cuerpo.descripcion !== 'string'
      || texto(cuerpo.descripcion).length > cfg.MAX_LONGITUD_DESCRIPCION)) {
    throw errores.datosInvalidos(`Descripción (máximo ${cfg.MAX_LONGITUD_DESCRIPCION} caracteres)`);
  }
  const precioCentavos = validarPrecio(cuerpo);
  if (vacio(cuerpo.categoriaId)) throw errores.datosInvalidos('Categoría');
  if (cuerpo.fotoUrl != null && (typeof cuerpo.fotoUrl !== 'string' || !/^https:\/\//.test(cuerpo.fotoUrl))) {
    throw errores.datosInvalidos('Foto (debe ser una URL https)');
  }
  if (cuerpo.disponible != null && typeof cuerpo.disponible !== 'boolean') {
    throw errores.datosInvalidos('Disponible');
  }
  return {
    nombre: texto(cuerpo.nombre),
    descripcion: texto(cuerpo.descripcion),
    precioCentavos,
    categoriaId: texto(cuerpo.categoriaId),
    fotoUrl: cuerpo.fotoUrl ?? null,
    disponible: cuerpo.disponible ?? true,
  };
}

/** Id opcional generado por el teléfono (sincronización sin conexión): 1 a 64 caracteres seguros. */
function validarIdOpcional(id) {
  if (id === undefined || id === null) return null;
  if (typeof id !== 'string' || !/^[A-Za-z0-9_-]{1,64}$/.test(id)) throw errores.datosInvalidos('Id');
  return id;
}

function validarNumeroMesa(valor) {
  const numero = Number(valor);
  if (!Number.isInteger(numero) || numero < 1 || numero > cfg.MAX_NUMERO_MESA) {
    throw errores.datosInvalidos(`Número de mesa (1 a ${cfg.MAX_NUMERO_MESA})`);
  }
  return numero;
}

function validarNombre(nombre) {
  if (vacio(nombre) || texto(nombre).length > cfg.MAX_LONGITUD_NOMBRE) throw errores.datosInvalidos('Nombre completo');
  return texto(nombre);
}

function validarRol(rol, permitidos = cfg.ROLES) {
  if (!permitidos.includes(rol)) throw errores.datosInvalidos('Rol');
  return rol;
}

function validarCredenciales(usuario, password) {
  const u = normalizarUsuario(usuario);
  if (!PATRON_USUARIO.test(u)) {
    throw errores.datosInvalidos('Usuario (3 a 30 letras minúsculas, números, punto o guion)');
  }
  if (typeof password !== 'string' || password.length < cfg.MIN_LONGITUD_PASSWORD) {
    throw errores.datosInvalidos(`Contraseña (mínimo ${cfg.MIN_LONGITUD_PASSWORD} caracteres)`);
  }
  return u;
}

function validarNombreRestaurante(nombre) {
  const largo = texto(nombre).length;
  if (largo < cfg.MIN_LONGITUD_NOMBRE_RESTAURANTE || largo > cfg.MAX_LONGITUD_NOMBRE_RESTAURANTE) {
    throw errores.datosInvalidos(`Nombre del restaurante (${cfg.MIN_LONGITUD_NOMBRE_RESTAURANTE} a ${cfg.MAX_LONGITUD_NOMBRE_RESTAURANTE} caracteres)`);
  }
  return texto(nombre);
}

function validarBooleano(valor, campo) {
  if (typeof valor !== 'boolean') throw errores.datosInvalidos(campo);
  return valor;
}

module.exports = {
  normalizarUsuario, usuarioACorreo, validarProducto, validarIdOpcional, validarNumeroMesa,
  validarNombre, validarRol, validarCredenciales, validarNombreRestaurante, validarBooleano,
};
