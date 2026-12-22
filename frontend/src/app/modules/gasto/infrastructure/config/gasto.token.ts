import type { IGastoRepository } from '../../domain/gasto.repository'
import { GastoApi } from '../persistence/api/gasto.api'

export const GASTO_REPOSITORY: IGastoRepository = new GastoApi()
