import { gastoService } from '../../gasto/application/gasto.service'
import { pagoService } from '../../pago/application/pago.service'
import { propiedadService } from '../../propiedad/application/propiedad.service'
import { reservaService } from '../../reserva/application/reserva.service'
import type { DatosEstadistica } from '../domain/estadistica'

// Rango que abarca cualquier dato
const DESDE = '2000-01-01'
const HASTA = '2100-01-01'

/** No tiene API propia: reúne los datos de los demás módulos y calcula en el navegador. */
export const estadisticaService = {
  async cargar(): Promise<DatosEstadistica> {
    const [propiedades, reservas, gastos, efectivo] = await Promise.all([
      propiedadService.findAll(),
      reservaService.findAll({}),
      gastoService.findAll(DESDE, HASTA),
      pagoService.efectivo(DESDE, HASTA),
    ])
    return { propiedades, reservas, gastos, cobros: efectivo.cobros }
  },
}
