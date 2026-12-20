import type { IReservaRepository } from '../../domain/reserva.repository'
import { ReservaApi } from '../persistence/api/reserva.api'

/** Qué implementación usa el módulo. Para cambiarla basta con tocar esta línea. */
export const RESERVA_REPOSITORY: IReservaRepository = new ReservaApi()
