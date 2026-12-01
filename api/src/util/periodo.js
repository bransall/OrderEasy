// Igual que util/Periodo.java: la jornada empieza a las 5:00 a. m. hora de El Salvador.
const cfg = require('../config');

const PERIODOS = ['hoy', 'semana', 'mes'];

/** Partes de fecha/hora de un instante en la zona del restaurante. */
function partesEnZona(fecha) {
  const f = new Intl.DateTimeFormat('en-US', {
    timeZone: cfg.ZONA_HORARIA, hourCycle: 'h23',
    year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit',
  });
  const p = Object.fromEntries(f.formatToParts(fecha).map((x) => [x.type, x.value]));
  return { anio: +p.year, mes: +p.month, dia: +p.day, hora: +p.hour, minuto: +p.minute, segundo: +p.second };
}

/** Diferencia en ms entre la hora local de la zona y UTC en ese instante. */
function desfase(fecha) {
  const p = partesEnZona(fecha);
  const comoUtc = Date.UTC(p.anio, p.mes - 1, p.dia, p.hora, p.minuto, p.segundo);
  return comoUtc - Math.floor(fecha.getTime() / 1000) * 1000;
}

/** Instante UTC de una fecha y hora locales de la zona. */
function instanteLocal(anio, mes, dia, hora) {
  const aproximado = new Date(Date.UTC(anio, mes - 1, dia, hora));
  return new Date(aproximado.getTime() - desfase(aproximado));
}

/** Inicio del periodo (hoy, semana desde el lunes, mes desde el día 1) a las 5:00 a. m. */
function desde(periodo, ahora = new Date()) {
  if (!PERIODOS.includes(periodo)) throw new Error(`Periodo no válido: ${periodo}`);
  const p = partesEnZona(ahora);
  // Día local de la jornada: antes de las 5:00 todavía es la jornada de ayer.
  let base = new Date(Date.UTC(p.anio, p.mes - 1, p.dia));
  if (p.hora < cfg.HORA_INICIO_JORNADA) base = new Date(base.getTime() - 86400000);
  if (periodo === 'semana') {
    const diasDesdeLunes = (base.getUTCDay() + 6) % 7;
    base = new Date(base.getTime() - diasDesdeLunes * 86400000);
  } else if (periodo === 'mes') {
    base = new Date(Date.UTC(base.getUTCFullYear(), base.getUTCMonth(), 1));
  }
  return instanteLocal(base.getUTCFullYear(), base.getUTCMonth() + 1, base.getUTCDate(), cfg.HORA_INICIO_JORNADA);
}

module.exports = { PERIODOS, desde };
