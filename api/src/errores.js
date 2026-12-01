/** Error de negocio con su código HTTP. El mensaje va en español porque la app lo muestra tal cual. */
class ApiError extends Error {
  constructor(status, codigo, mensaje, campo) {
    super(mensaje);
    this.status = status;
    this.codigo = codigo;
    this.campo = campo;
  }
}

const errores = {
  datosInvalidos: (campo) =>
    new ApiError(400, 'DATOS_INVALIDOS', `Revisa los datos ingresados: ${campo}`, campo),
  noAutenticado: () =>
    new ApiError(401, 'NO_AUTENTICADO', 'Inicia sesión para continuar'),
  sinPermiso: () =>
    new ApiError(403, 'SIN_PERMISO', 'Tu usuario no tiene acceso a esta operación'),
  usuarioInactivo: () =>
    new ApiError(403, 'USUARIO_INACTIVO', 'Tu usuario está desactivado. Contacta al administrador'),
  noEncontrado: (que) =>
    new ApiError(404, 'NO_ENCONTRADO', `${que} no existe`),
  conflicto: (codigo, mensaje) => new ApiError(409, codigo, mensaje),
};

function manejadorErrores(err, req, res, _next) {
  if (err instanceof ApiError) {
    const cuerpo = { codigo: err.codigo, mensaje: err.message };
    if (err.campo) cuerpo.campo = err.campo;
    return res.status(err.status).json({ error: cuerpo });
  }
  if (err && err.type === 'entity.parse.failed') {
    return res.status(400).json({ error: { codigo: 'JSON_INVALIDO', mensaje: 'El cuerpo no es un JSON válido' } });
  }
  console.error(err);
  return res.status(500).json({ error: { codigo: 'ERROR_INTERNO', mensaje: 'Ocurrió un error inesperado. Intenta de nuevo' } });
}

module.exports = { ApiError, errores, manejadorErrores };
