import type { Propiedad, PropiedadRequest } from '../domain/propiedad'
import { PROPIEDAD_REPOSITORY } from '../infrastructure/config/propiedad.token'

/** Casos de uso de las casas. Los componentes llaman aquí, nunca a la API. */
export const propiedadService = {
  findAll: (): Promise<Propiedad[]> => PROPIEDAD_REPOSITORY.findAll(),

  create: (datos: PropiedadRequest): Promise<Propiedad> => PROPIEDAD_REPOSITORY.create(datos),

  update: (id: string, datos: PropiedadRequest): Promise<Propiedad> =>
    PROPIEDAD_REPOSITORY.update(id, datos),

  delete: (id: string): Promise<void> => PROPIEDAD_REPOSITORY.delete(id),
}
