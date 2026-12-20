import type { Pago, PagoRequest } from './pago'

export interface IPagoRepository {
  findByReserva(reservaId: string): Promise<Pago[]>
  create(reservaId: string, datos: PagoRequest): Promise<Pago>
  delete(reservaId: string, id: string): Promise<void>
}
