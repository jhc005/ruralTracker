import { apiClient } from '../../../../../core/http/apiClient'
import type { Efectivo, Pago, PagoRequest } from '../../../domain/pago'
import type { IPagoRepository } from '../../../domain/pago.repository'

/** Implementa el repositorio llamando al backend. Único sitio con las URLs de pagos. */
export class PagoApi implements IPagoRepository {
  // Los cobros cuelgan de su reserva
  private url(reservaId: string) {
    return `/reservas/${reservaId}/pagos`
  }

  findByReserva(reservaId: string): Promise<Pago[]> {
    return apiClient.get<Pago[]>(this.url(reservaId))
  }

  create(reservaId: string, datos: PagoRequest): Promise<Pago> {
    return apiClient.post<Pago>(this.url(reservaId), datos)
  }

  efectivo(desde: string, hasta: string, propiedadId?: string): Promise<Efectivo> {
    const filtro = new URLSearchParams({ desde, hasta })
    if (propiedadId) filtro.set('propiedadId', propiedadId)
    return apiClient.get<Efectivo>(`/pagos/efectivo?${filtro}`)
  }

  delete(reservaId: string, id: string): Promise<void> {
    return apiClient.delete(`${this.url(reservaId)}/${id}`)
  }
}
