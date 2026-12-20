import type { IPagoRepository } from '../../domain/pago.repository'
import { PagoApi } from '../persistence/api/pago.api'

/** Qué implementación usa el módulo. Para cambiarla basta con tocar esta línea. */
export const PAGO_REPOSITORY: IPagoRepository = new PagoApi()
