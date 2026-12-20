import type { Huesped } from '../domain/huesped'
import { HUESPED_REPOSITORY } from '../infrastructure/config/huesped.token'

/** Casos de uso de los huéspedes. Los componentes llaman aquí, nunca a la API. */
export const huespedService = {
  buscar: (texto: string): Promise<Huesped[]> => HUESPED_REPOSITORY.buscar(texto.trim()),
}
