import type { Usuario } from './usuario'

/** Contrato: lo que la aplicación necesita saber del usuario, venga de donde venga. */
export interface IUsuarioRepository {
  obtenerActual(): Promise<Usuario>
}
