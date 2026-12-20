import type { Huesped } from './huesped'

export interface IHuespedRepository {
  /** Huéspedes cuyo nombre, email o DNI contienen el texto (vacío = todos). */
  buscar(texto: string): Promise<Huesped[]>
}
