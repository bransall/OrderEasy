/**
 * Seguridad: cada petición trae el token de Firebase Authentication de la app
 * (cabecera "Authorization: Bearer <idToken>"). La API lo verifica con Firebase Admin y, para
 * las operaciones del personal, revisa en Firestore que el usuario esté activo y tenga el rol.
 */
const { errores } = require('../errores');

function crearAutenticacion({ verificarToken, usuarios }) {
  /** Exige un token válido (sirve también la sesión anónima del cliente). */
  async function autenticado(req, _res, next) {
    try {
      const cabecera = req.get('authorization') || '';
      const [tipo, token] = cabecera.split(' ');
      if (tipo !== 'Bearer' || !token) throw errores.noAutenticado();
      let decodificado;
      try {
        decodificado = await verificarToken(token);
      } catch {
        throw errores.noAutenticado();
      }
      req.uid = decodificado.uid;
      req.anonimo = decodificado.firebase?.sign_in_provider === 'anonymous';
      next();
    } catch (e) {
      next(e);
    }
  }

  /** Exige un empleado activo con alguno de los roles. ADMIN puede operar como cualquier rol (Rol.puedeOperarComo). */
  function conRol(...roles) {
    return [autenticado, async (req, _res, next) => {
      try {
        if (req.anonimo) throw errores.sinPermiso();
        const perfil = await usuarios.obtener(req.uid);
        if (!perfil) throw errores.sinPermiso();
        if (!perfil.activo) throw errores.usuarioInactivo();
        if (perfil.rol !== 'ADMIN' && !roles.includes(perfil.rol)) throw errores.sinPermiso();
        req.perfil = perfil;
        next();
      } catch (e) {
        next(e);
      }
    }];
  }

  return { autenticado, conRol, soloAdmin: conRol('ADMIN') };
}

module.exports = { crearAutenticacion };
