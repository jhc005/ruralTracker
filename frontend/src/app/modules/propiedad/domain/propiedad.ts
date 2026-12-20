/** Casa rural. Mismos campos que `PropiedadDTO.Response` del backend. */
export interface Propiedad {
  id: string
  nombre: string
  direccion: string | null
  localidad: string | null
  provincia: string | null
  capacidad: number
  registroTurismo: string | null
  activa: boolean
}

/** Datos para crear o editar una casa (`PropiedadDTO.Request`). */
export interface PropiedadRequest {
  nombre: string
  direccion?: string
  localidad?: string
  provincia?: string
  capacidad: number
  registroTurismo?: string
  activa: boolean
}
