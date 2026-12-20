import { apiClient } from '../../../../../core/http/apiClient'
import type { Usuario } from '../../../domain/usuario'
import type { IUsuarioRepository } from '../../../domain/usuario.repository'

/** Implementa el repositorio llamando al backend. Único sitio con las URLs del usuario. */
export class UsuarioApi implements IUsuarioRepository {
  private readonly url = '/me'

  obtenerActual(): Promise<Usuario> {
    return apiClient.get<Usuario>(this.url)
  }
}
