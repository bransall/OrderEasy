// Valores compartidos con la app (util/Constantes.java). Si cambian allá, cambiarlos aquí.
module.exports = {
  ZONA_HORARIA: 'America/El_Salvador',
  HORA_INICIO_JORNADA: 5,
  DOMINIO_CORREO_INTERNO: 'ordereasy.app',

  COL_USUARIOS: 'usuarios',
  COL_MESAS: 'mesas',
  COL_CODIGOS_MESA: 'codigosMesa',
  COL_CATEGORIAS: 'categorias',
  COL_PRODUCTOS: 'productos',
  COL_VISITAS: 'visitas',
  COL_ORDENES: 'ordenes',
  COL_CONFIGURACION: 'configuracion',
  DOC_RESTAURANTE: 'restaurante',

  LONGITUD_CODIGO_MESA: 5,
  ALFABETO_CODIGO: 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789',
  MAX_NUMERO_MESA: 999,
  MAX_LONGITUD_NOMBRE: 60,
  MAX_LONGITUD_DESCRIPCION: 300,
  MIN_LONGITUD_PASSWORD: 6,
  MIN_LONGITUD_NOMBRE_RESTAURANTE: 2,
  MAX_LONGITUD_NOMBRE_RESTAURANTE: 60,
  MAX_PRECIO_CENTAVOS: 100000, // $1,000.00

  ROLES: ['COCINA', 'MESERO', 'ADMIN'],
  ROLES_REGISTRO: ['COCINA', 'MESERO'],
};
