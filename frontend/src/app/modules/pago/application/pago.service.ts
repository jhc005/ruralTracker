import type { Efectivo, Pago, PagoRequest } from '../domain/pago'
import { PAGO_REPOSITORY } from '../infrastructure/config/pago.token'

/** Casos de uso de los cobros. Los componentes llaman aquí, nunca a la API. */
export const pagoService = {
  findByReserva: (reservaId: string): Promise<Pago[]> => PAGO_REPOSITORY.findByReserva(reservaId),
  create: (reservaId: string, datos: PagoRequest): Promise<Pago> => PAGO_REPOSITORY.create(reservaId, datos),
  efectivo: (desde: string, hasta: string, propiedadId?: string): Promise<Efectivo> =>
    PAGO_REPOSITORY.efectivo(desde, hasta, propiedadId),
  delete: (reservaId: string, id: string): Promise<void> => PAGO_REPOSITORY.delete(reservaId, id),
}
