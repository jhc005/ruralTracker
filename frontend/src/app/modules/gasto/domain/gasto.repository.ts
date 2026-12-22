import type { Gasto, GastoRequest, Recurrente, RecurrenteRequest } from './gasto'

export interface IGastoRepository {
  /** `hasta` se excluye. */
  findAll(desde: string, hasta: string): Promise<Gasto[]>
  create(datos: GastoRequest): Promise<Gasto>
  update(id: string, datos: GastoRequest): Promise<Gasto>
  delete(id: string): Promise<void>
  findRecurrentes(): Promise<Recurrente[]>
  createRecurrente(datos: RecurrenteRequest): Promise<Recurrente>
  updateRecurrente(id: string, datos: RecurrenteRequest): Promise<Recurrente>
  deleteRecurrente(id: string): Promise<void>
}
