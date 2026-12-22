import type { Gasto } from '../../gasto/domain/gasto'
import type { Pago } from '../../pago/domain/pago'
import type { Propiedad } from '../../propiedad/domain/propiedad'
import type { Reserva } from '../../reserva/domain/reserva'

/** Todo lo que hace falta para calcular las estadísticas. */
export interface DatosEstadistica {
  propiedades: Propiedad[]
  reservas: Reserva[]
  gastos: Gasto[]
  cobros: Pago[]
}

export interface Filtro {
  anio: number
  /** 0 = enero; null = todo el año. */
  mes: number | null
  /** '' = todas las casas. */
  propiedadId: string
}

export interface Resumen {
  facturacion: number
  comisiones: number
  gastos: number
  beneficio: number
  cobrado: number
  pendiente: number
  reservas: number
  noches: number
  /** Porcentaje de noches ocupadas sobre las disponibles. */
  ocupacion: number
  precioNoche: number
  estanciaMedia: number
  personasMedia: number
  canceladas: number
  recomendados: number
  repetidores: number
}

/** Una línea de una clasificación (portales, categorías, provincias…). */
export interface Puesto {
  nombre: string
  cantidad: number
  importe: number
  comisiones: number
}
