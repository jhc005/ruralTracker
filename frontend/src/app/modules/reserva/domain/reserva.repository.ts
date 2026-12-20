import type { FiltroReservas, Reserva, ReservaRequest } from './reserva'

export interface IReservaRepository {
  findAll(filtro: FiltroReservas): Promise<Reserva[]>
  findById(id: string): Promise<Reserva>
  create(datos: ReservaRequest): Promise<Reserva>
  update(id: string, datos: ReservaRequest): Promise<Reserva>
  delete(id: string): Promise<void>
}
