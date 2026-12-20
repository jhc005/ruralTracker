import type { IHuespedRepository } from '../../domain/huesped.repository'
import { HuespedApi } from '../persistence/api/huesped.api'

/** Qué implementación usa el módulo. Para cambiarla basta con tocar esta línea. */
export const HUESPED_REPOSITORY: IHuespedRepository = new HuespedApi()
