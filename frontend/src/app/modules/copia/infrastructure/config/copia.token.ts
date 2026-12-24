import type { ICopiaRepository } from '../../domain/copia.repository'
import { CopiaApi } from '../persistence/api/copia.api'

export const COPIA_REPOSITORY: ICopiaRepository = new CopiaApi()
