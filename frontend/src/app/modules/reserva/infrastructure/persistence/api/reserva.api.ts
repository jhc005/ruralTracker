import { apiClient } from '../../../../../core/http/apiClient'
import type { FiltroReservas, Reserva, ReservaRequest } from '../../../domain/reserva'
import type { IReservaRepository } from '../../../domain/reserva.repository'

/** Implementa el repositorio llamando al backend. Único sitio con las URLs de reservas. */
export class ReservaApi implements IReservaRepository {
  private readonly url = '/reservas'

  findAll(filtro: FiltroReservas): Promise<Reserva[]> {
    const parametros = new URLSearchParams()
    if (filtro.desde) parametros.set('desde', filtro.desde)
    if (filtro.hasta) parametros.set('hasta', filtro.hasta)
    if (filtro.propiedadId) parametros.set('propiedadId', filtro.propiedadId)
    const consulta = parametros.toString()
    return apiClient.get<Reserva[]>(consulta ? `${this.url}?${consulta}` : this.url)
  }

  findById(id: string): Promise<Reserva> {
    return apiClient.get<Reserva>(`${this.url}/${id}`)
  }

  create(datos: ReservaRequest): Promise<Reserva> {
    return apiClient.post<Reserva>(this.url, datos)
  }

  update(id: string, datos: ReservaRequest): Promise<Reserva> {
    return apiClient.put<Reserva>(`${this.url}/${id}`, datos)
  }

  delete(id: string): Promise<void> {
    return apiClient.delete(`${this.url}/${id}`)
  }
}
