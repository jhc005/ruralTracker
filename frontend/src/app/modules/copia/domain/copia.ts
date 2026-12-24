export interface EstadoCopia {
  /** Fecha y hora ISO de la última copia hecha en este ordenador, o null si nunca. */
  ultimaCopia: string | null
}

export interface ArchivoCopia {
  nombre: string
  contenido: Blob
}
