/** Persona que se aloja. Mismos campos que `HuespedDTO.Response` del backend. */
export interface Huesped {
  id: string
  nombre: string | null
  dni: string | null
  email: string | null
  telefono: string | null
  localidad: string | null
  provincia: string | null
  pais: string | null
}

/** Datos del huésped al guardar una ficha. Todos opcionales. */
export interface HuespedRequest {
  nombre?: string
  dni?: string
  email?: string
  telefono?: string
  localidad?: string
  provincia?: string
  pais?: string
}
