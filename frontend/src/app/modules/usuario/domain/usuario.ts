/** Propietario autenticado. Mismos campos que `UsuarioDTO.Response` del backend. */
export interface Usuario {
  id: string
  email: string
  nombre: string | null
}
