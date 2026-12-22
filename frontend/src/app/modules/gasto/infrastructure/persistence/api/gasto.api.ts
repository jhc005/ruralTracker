import { apiClient } from '../../../../../core/http/apiClient'
import type { Gasto, GastoRequest, Recurrente, RecurrenteRequest } from '../../../domain/gasto'
import type { IGastoRepository } from '../../../domain/gasto.repository'

/** Implementa el repositorio llamando al backend. Único sitio con las URLs de gastos. */
export class GastoApi implements IGastoRepository {
  private url = '/gastos'
  private urlRecurrentes = '/gastos/recurrentes'

  findAll(desde: string, hasta: string): Promise<Gasto[]> {
    return apiClient.get<Gasto[]>(`${this.url}?${new URLSearchParams({ desde, hasta })}`)
  }

  create(datos: GastoRequest): Promise<Gasto> {
    return apiClient.post<Gasto>(this.url, datos)
  }

  update(id: string, datos: GastoRequest): Promise<Gasto> {
    return apiClient.put<Gasto>(`${this.url}/${id}`, datos)
  }

  delete(id: string): Promise<void> {
    return apiClient.delete(`${this.url}/${id}`)
  }

  findRecurrentes(): Promise<Recurrente[]> {
    return apiClient.get<Recurrente[]>(this.urlRecurrentes)
  }

  createRecurrente(datos: RecurrenteRequest): Promise<Recurrente> {
    return apiClient.post<Recurrente>(this.urlRecurrentes, datos)
  }

  updateRecurrente(id: string, datos: RecurrenteRequest): Promise<Recurrente> {
    return apiClient.put<Recurrente>(`${this.urlRecurrentes}/${id}`, datos)
  }

  deleteRecurrente(id: string): Promise<void> {
    return apiClient.delete(`${this.urlRecurrentes}/${id}`)
  }
}
