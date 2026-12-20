import type { IUsuarioRepository } from '../../domain/usuario.repository'
import { UsuarioApi } from '../persistence/api/usuario.api'

/** Qué implementación usa el módulo. Para cambiarla (p. ej. una simulada) basta con tocar esta línea. */
export const USUARIO_REPOSITORY: IUsuarioRepository = new UsuarioApi()
