import { aISO, nochesEntre } from '../../../shared/utils/fechas'
import { CATEGORIAS } from '../../gasto/domain/gasto'
import { METODOS } from '../../pago/domain/pago'
import { ORIGENES, type Reserva } from '../../reserva/domain/reserva'
import type { DatosEstadistica, Filtro, Puesto, Resumen } from '../domain/estadistica'

// Mismos criterios que el Panel: la facturación cuenta en el mes en que ENTRA la reserva,
// sin canceladas ni bloqueos; el dinero cobrado, por fecha de cobro.

/** Primer día incluido y primero excluido del periodo. */
function periodo({ anio, mes }: Filtro): [string, string] {
  return mes === null
    ? [aISO(new Date(anio, 0, 1)), aISO(new Date(anio + 1, 0, 1))]
    : [aISO(new Date(anio, mes, 1)), aISO(new Date(anio, mes + 1, 1))]
}

const dentro = (fecha: string, [desde, hasta]: [string, string]) => fecha >= desde && fecha < hasta
const deLaCasa = (r: Reserva, f: Filtro) => !f.propiedadId || r.propiedadId === f.propiedadId
const valida = (r: Reserva) => r.tipo === 'RESERVA' && r.estado !== 'CANCELADA'
const suma = <T>(lista: T[], valor: (x: T) => number) => lista.reduce((s, x) => s + valor(x), 0)
const media = (total: number, n: number) => (n === 0 ? 0 : total / n)

function reservasDe(datos: DatosEstadistica, f: Filtro): Reserva[] {
  const p = periodo(f)
  return datos.reservas.filter((r) => valida(r) && deLaCasa(r, f) && dentro(r.fechaEntrada, p))
}

/** Gastos del periodo. Con una casa elegida cuentan los suyos y los generales, como en el Panel. */
function gastosDe(datos: DatosEstadistica, f: Filtro) {
  const p = periodo(f)
  return datos.gastos.filter((g) => dentro(g.fecha, p) && (!f.propiedadId || !g.propiedadId || g.propiedadId === f.propiedadId))
}

function cobrosDe(datos: DatosEstadistica, f: Filtro) {
  const p = periodo(f)
  const casaDe = new Map(datos.reservas.map((r) => [r.id, r.propiedadId]))
  return datos.cobros.filter((c) => dentro(c.fecha, p) && (!f.propiedadId || casaDe.get(c.reservaId) === f.propiedadId))
}

/** Noches que caen dentro del periodo (una estancia a caballo se reparte entre los dos meses). */
function nochesOcupadas(datos: DatosEstadistica, f: Filtro): number {
  const [desde, hasta] = periodo(f)
  return suma(datos.reservas.filter((r) => valida(r) && deLaCasa(r, f)), (r) =>
    nochesEntre(r.fechaEntrada > desde ? r.fechaEntrada : desde, r.fechaSalida < hasta ? r.fechaSalida : hasta))
}

export function resumen(datos: DatosEstadistica, f: Filtro): Resumen {
  const reservas = reservasDe(datos, f)
  const p = periodo(f)
  const todas = datos.reservas.filter((r) => r.tipo === 'RESERVA' && deLaCasa(r, f) && dentro(r.fechaEntrada, p))
  const casas = f.propiedadId ? 1 : datos.propiedades.length
  const facturacion = suma(reservas, (r) => r.total ?? 0)
  const comisiones = suma(reservas, (r) => r.comision ?? 0)
  const gastos = suma(gastosDe(datos, f), (g) => g.importe)
  const noches = nochesOcupadas(datos, f)
  const conPrecio = reservas.filter((r) => r.total != null)
  const conPersonas = reservas.filter((r) => r.numAdultos != null)
  return {
    facturacion,
    comisiones,
    gastos,
    beneficio: facturacion - comisiones - gastos,
    cobrado: suma(cobrosDe(datos, f), (c) => c.importe),
    pendiente: suma(reservas, (r) => r.restoPorPagar ?? 0),
    reservas: reservas.length,
    noches,
    ocupacion: media(noches * 100, nochesEntre(...p) * casas),
    precioNoche: media(suma(conPrecio, (r) => r.total ?? 0), suma(conPrecio, (r) => r.noches)),
    estanciaMedia: media(suma(reservas, (r) => r.noches), reservas.length),
    personasMedia: media(suma(conPersonas, (r) => (r.numAdultos ?? 0) + (r.numNinos ?? 0)), conPersonas.length),
    canceladas: todas.filter((r) => r.estado === 'CANCELADA').length,
    recomendados: reservas.filter((r) => r.recomendado).length,
    repetidores: reservas.filter((r) => r.repite).length,
  }
}

/** El resumen de cada uno de los doce meses del año. */
export function porMeses(datos: DatosEstadistica, f: Filtro): Resumen[] {
  return Array.from({ length: 12 }, (_, mes) => resumen(datos, { ...f, mes }))
}

/** Años en los que hay algo apuntado, más el actual. */
export function aniosConDatos(datos: DatosEstadistica): number[] {
  const fechas = [
    ...datos.reservas.map((r) => r.fechaEntrada),
    ...datos.gastos.map((g) => g.fecha),
    ...datos.cobros.map((c) => c.fecha),
  ]
  const anios = new Set([new Date().getFullYear(), ...fechas.map((d) => Number(d.slice(0, 4)))])
  return [...anios].sort((a, b) => a - b)
}

/** Agrupa y ordena de más a menos (por número de veces y, a igualdad, por importe). */
function clasificar<T>(
  lista: T[], nombre: (x: T) => string, importe: (x: T) => number, comision: (x: T) => number = () => 0,
): Puesto[] {
  const puestos = new Map<string, Puesto>()
  for (const x of lista) {
    const clave = nombre(x)
    const puesto = puestos.get(clave) ?? { nombre: clave, cantidad: 0, importe: 0, comisiones: 0 }
    puesto.cantidad += 1
    puesto.importe += importe(x)
    puesto.comisiones += comision(x)
    puestos.set(clave, puesto)
  }
  return [...puestos.values()].sort((a, b) => b.cantidad - a.cantidad || b.importe - a.importe)
}

export function clasificaciones(datos: DatosEstadistica, f: Filtro) {
  const reservas = reservasDe(datos, f)
  const total = (r: Reserva) => r.total ?? 0
  const limpio = (t: string | null | undefined) => t?.trim() || 'Sin indicar'
  return {
    portales: clasificar(reservas, (r) => (r.origen ? ORIGENES[r.origen] : 'Sin indicar'), total, (r) => r.comision ?? 0),
    comoNosConocio: clasificar(reservas, (r) => limpio(r.comoNosConocio), total),
    provincias: clasificar(reservas, (r) => limpio(r.huesped?.provincia || r.huesped?.pais), total),
    gastos: clasificar(gastosDe(datos, f), (g) => CATEGORIAS[g.categoria], (g) => g.importe)
      .sort((a, b) => b.importe - a.importe),
    metodos: clasificar(cobrosDe(datos, f), (c) => (c.metodo ? METODOS[c.metodo] : 'Sin indicar'), (c) => c.importe)
      .sort((a, b) => b.importe - a.importe),
  }
}
