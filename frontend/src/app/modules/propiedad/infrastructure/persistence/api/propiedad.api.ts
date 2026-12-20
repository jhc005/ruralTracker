import { apiClient } from '../../../../../core/http/apiClient'
import type { Propiedad, PropiedadRequest } from '../../../domain/propiedad'
import type { IPropiedadRepository } from '../../../domain/propiedad.repository'

/** Implementa el repositorio llamando al backend. Único sitio con las URLs de propiedades. */
export class PropiedadApi implements IPropiedadRepository {
  private readonly url = '/propiedades'

  findAll(): Promise<Propiedad[]> {
    return apiClient.get<Propiedad[]>(this.url)
  }

  create(datos: PropiedadRequest): Promise<Propiedad> {
    return apiClient.post<Propiedad>(this.url, datos)
  }

  update(id: string, datos: PropiedadRequest): Promise<Propiedad> {
    return apiClient.put<Propiedad>(`${this.url}/${id}`, datos)
  }

  delete(id: string): Promise<void> {
    return apiClient.delete(`${this.url}/${id}`)
  }
}
