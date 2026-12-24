import { apiClient } from '../../../../../core/http/apiClient'
import type { EstadoCopia } from '../../../domain/copia'
import type { ICopiaRepository } from '../../../domain/copia.repository'

export class CopiaApi implements ICopiaRepository {
  estado() {
    return apiClient.get<EstadoCopia>('/copias')
  }

  crear() {
    return apiClient.descargar('/copias')
  }

  restaurar(copia: Blob) {
    return apiClient.subir('/copias/restaurar', copia, 'application/zip')
  }
}
