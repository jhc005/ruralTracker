export type ConceptoPago = 'SENAL' | 'RESTO' | 'FIANZA' | 'DEVOLUCION' | 'OTRO'
export type MetodoPago = 'EFECTIVO' | 'TRANSFERENCIA' | 'TARJETA' | 'BIZUM' | 'PLATAFORMA'

/** Cobro (o devolución) de una reserva. Mismos campos que `PagoDTO.Response`. */
export interface Pago {
  id: string
  reservaId: string
  concepto: ConceptoPago
  importe: number
  /** Día en que se cobró (no el de la estancia). */
  fecha: string
  metodo: MetodoPago | null
}

export interface PagoRequest {
  concepto: ConceptoPago
  importe: number
  fecha: string
  metodo?: MetodoPago
}

export const CONCEPTOS: Record<ConceptoPago, string> = {
  SENAL: 'Señal',
  RESTO: 'Resto',
  FIANZA: 'Fianza',
  DEVOLUCION: 'Devolución de fianza',
  OTRO: 'Otro',
}

export const METODOS: Record<MetodoPago, string> = {
  EFECTIVO: 'Efectivo',
  TRANSFERENCIA: 'Transferencia',
  TARJETA: 'Tarjeta',
  BIZUM: 'Bizum',
  PLATAFORMA: 'Plataforma',
}

/** Dinero cobrado en un periodo (sin fianzas), por fecha de cobro. */
export interface Efectivo {
  total: number
  cobros: Pago[]
}
