import type { Propiedad, PropiedadRequest } from './propiedad'

/** Contrato: lo que la aplicación necesita de las casas, venga de donde venga. */
export interface IPropiedadRepository {
  findAll(): Promise<Propiedad[]>
  create(datos: PropiedadRequest): Promise<Propiedad>
  update(id: string, datos: PropiedadRequest): Promise<Propiedad>
  delete(id: string): Promise<void>
}
