import type { Efectivo, Pago, PagoRequest } from './pago'

export interface IPagoRepository {
  findByReserva(reservaId: string): Promise<Pago[]>
  create(reservaId: string, datos: PagoRequest): Promise<Pago>
  /** `hasta` se excluye; la casa es opcional. */
  efectivo(desde: string, hasta: string, propiedadId?: string): Promise<Efectivo>
  delete(reservaId: string, id: string): Promise<void>
}
