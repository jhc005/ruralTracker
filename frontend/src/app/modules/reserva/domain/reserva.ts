import type { Huesped, HuespedRequest } from '../../huesped/domain/huesped'

export type Origen = 'DIRECTA' | 'AIRBNB' | 'BOOKING' | 'TUSCASASRURALES' | 'OTRA'
export type TipoReserva = 'RESERVA' | 'BLOQUEO'
export type EstadoReserva = 'PENDIENTE' | 'CONFIRMADA' | 'CANCELADA'

/** Ficha de una reserva con lo calculado por el backend (`ReservaDTO.Response`). */
export interface Reserva {
  id: string
  propiedadId: string
  origen: Origen | null
  tipo: TipoReserva
  estado: EstadoReserva
  fechaEntrada: string
  fechaSalida: string
  noches: number
  huesped: Huesped | null
  /** El huésped tiene más de una reserva. */
  repite: boolean
  numAdultos: number | null
  numNinos: number | null
  comoNosConocio: string | null
  recomendado: boolean
  precioNoche: number | null
  suplemento: number
  importeTotal: number | null
  comision: number
  fianza: number | null
  fechaMensajePago: string | null
  notas: string | null
  /** Importe a cobrar; null si aún no se sabe. */
  total: number | null
  totalPagado: number
  restoPorPagar: number | null
  pagada: boolean
  fechaUltimoPago: string | null
  fianzaRetenida: number
}

/** Datos de la ficha al guardar (`ReservaDTO.Request`). Solo la casa y las fechas son obligatorias. */
export interface ReservaRequest {
  propiedadId: string
  origen?: Origen
  tipo?: TipoReserva
  estado?: EstadoReserva
  fechaEntrada: string
  fechaSalida: string
  /** Huésped ya existente. Si además se envía `huesped`, sus datos se actualizan. */
  huespedId?: string
  huesped?: HuespedRequest
  numAdultos?: number
  numNinos?: number
  comoNosConocio?: string
  recomendado?: boolean
  precioNoche?: number
  suplemento?: number
  importeTotal?: number
  comision?: number
  fianza?: number
  fechaMensajePago?: string
  notas?: string
}

export interface FiltroReservas {
  /** Incluido. */
  desde?: string
  /** Excluido. */
  hasta?: string
  propiedadId?: string
}

export const ORIGENES: Record<Origen, string> = {
  DIRECTA: 'Directa',
  AIRBNB: 'Airbnb',
  BOOKING: 'Booking',
  TUSCASASRURALES: 'TusCasasRurales',
  OTRA: 'Otra',
}

export const ESTADOS: Record<EstadoReserva, string> = {
  PENDIENTE: 'Pendiente',
  CONFIRMADA: 'Confirmada',
  CANCELADA: 'Cancelada',
}
