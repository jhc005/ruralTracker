import type { FiltroReservas, Reserva, ReservaRequest } from '../domain/reserva'
import { RESERVA_REPOSITORY } from '../infrastructure/config/reserva.token'

/** Casos de uso de las reservas. Los componentes llaman aquí, nunca a la API. */
export const reservaService = {
  findAll: (filtro: FiltroReservas = {}): Promise<Reserva[]> => RESERVA_REPOSITORY.findAll(filtro),
  findById: (id: string): Promise<Reserva> => RESERVA_REPOSITORY.findById(id),
  create: (datos: ReservaRequest): Promise<Reserva> => RESERVA_REPOSITORY.create(datos),
  update: (id: string, datos: ReservaRequest): Promise<Reserva> => RESERVA_REPOSITORY.update(id, datos),
  delete: (id: string): Promise<void> => RESERVA_REPOSITORY.delete(id),
}
