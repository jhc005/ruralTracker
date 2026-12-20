import { apiClient } from '../../../../../core/http/apiClient'
import type { Huesped } from '../../../domain/huesped'
import type { IHuespedRepository } from '../../../domain/huesped.repository'

/** Implementa el repositorio llamando al backend. Único sitio con las URLs de huéspedes. */
export class HuespedApi implements IHuespedRepository {
  private readonly url = '/huespedes'

  buscar(texto: string): Promise<Huesped[]> {
    return apiClient.get<Huesped[]>(`${this.url}?q=${encodeURIComponent(texto)}`)
  }
}
