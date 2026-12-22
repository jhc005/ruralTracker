import type { GastoRequest, RecurrenteRequest } from '../domain/gasto'
import { GASTO_REPOSITORY } from '../infrastructure/config/gasto.token'

/** Casos de uso de los gastos. Los componentes llaman aquí, nunca a la API. */
export const gastoService = {
  findAll: (desde: string, hasta: string) => GASTO_REPOSITORY.findAll(desde, hasta),
  create: (datos: GastoRequest) => GASTO_REPOSITORY.create(datos),
  update: (id: string, datos: GastoRequest) => GASTO_REPOSITORY.update(id, datos),
  delete: (id: string) => GASTO_REPOSITORY.delete(id),
  findRecurrentes: () => GASTO_REPOSITORY.findRecurrentes(),
  createRecurrente: (datos: RecurrenteRequest) => GASTO_REPOSITORY.createRecurrente(datos),
  updateRecurrente: (id: string, datos: RecurrenteRequest) => GASTO_REPOSITORY.updateRecurrente(id, datos),
  deleteRecurrente: (id: string) => GASTO_REPOSITORY.deleteRecurrente(id),
}
