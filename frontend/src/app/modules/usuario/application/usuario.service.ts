import type { Usuario } from '../domain/usuario'
import { USUARIO_REPOSITORY } from '../infrastructure/config/usuario.token'

/** Casos de uso del usuario. Los componentes llaman aquí, nunca a la API. */
export const usuarioService = {
  obtenerActual: (): Promise<Usuario> => USUARIO_REPOSITORY.obtenerActual(),
}
