import { COPIA_REPOSITORY } from '../infrastructure/config/copia.token'

export const copiaService = {
  estado: () => COPIA_REPOSITORY.estado(),
  crear: () => COPIA_REPOSITORY.crear(),
  restaurar: (copia: Blob) => COPIA_REPOSITORY.restaurar(copia),
}
