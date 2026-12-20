import type { IPropiedadRepository } from '../../domain/propiedad.repository'
import { PropiedadApi } from '../persistence/api/propiedad.api'

/** Qué implementación usa el módulo. Para cambiarla basta con tocar esta línea. */
export const PROPIEDAD_REPOSITORY: IPropiedadRepository = new PropiedadApi()
