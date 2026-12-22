import { formatoEuros } from '../../../../shared/utils/formato'
import type { Resumen } from '../../domain/estadistica'

const decimal = new Intl.NumberFormat('es-ES', { maximumFractionDigits: 1 })
const porcentaje = (v: number) => `${decimal.format(v)} %`

const INDICADORES: [keyof Resumen, string, (v: number) => string, boolean?][] = [
  // clave, título, formato, ¿subir es malo?
  ['facturacion', 'Facturación', formatoEuros],
  ['beneficio', 'Beneficio', formatoEuros],
  ['gastos', 'Gastos', formatoEuros, true],
  ['comisiones', 'Comisiones de portales', formatoEuros, true],
  ['cobrado', 'Dinero cobrado', formatoEuros],
  ['pendiente', 'Pendiente de cobro', formatoEuros, true],
  ['reservas', 'Reservas', String],
  ['noches', 'Noches ocupadas', String],
  ['ocupacion', 'Ocupación', porcentaje],
  ['precioNoche', 'Precio medio por noche', formatoEuros],
  ['estanciaMedia', 'Estancia media (noches)', (v) => decimal.format(v)],
  ['personasMedia', 'Personas por reserva', (v) => decimal.format(v)],
  ['canceladas', 'Canceladas', String, true],
  ['recomendados', 'Recomendados', String],
  ['repetidores', 'De huéspedes que repiten', String],
]

/** Cifras del periodo, cada una comparada con el mismo periodo del año anterior. */
export function Indicadores({ actual, anterior }: { actual: Resumen; anterior: Resumen }) {
  return (
    <div className="grid grid-cols-2 gap-3 md:grid-cols-3 xl:grid-cols-5">
      {INDICADORES.map(([clave, titulo, formato, subirEsMalo]) => {
        const antes = anterior[clave]
        const cambio = antes === 0 ? null : ((actual[clave] - antes) / Math.abs(antes)) * 100
        const bueno = cambio !== null && (subirEsMalo ? cambio < 0 : cambio > 0)
        return (
          <section key={clave} className="rounded-xl border border-neutral-200 bg-white p-4">
            <h3 className="text-xs text-neutral-500">{titulo}</h3>
            <p className="mt-1 text-xl font-semibold">{formato(actual[clave])}</p>
            <p className="text-xs text-neutral-500">
              {cambio === null ? 'Sin datos del año anterior' : (
                <span className={cambio === 0 ? '' : bueno ? 'text-green-800' : 'text-red-700'}>
                  {cambio > 0 ? '▲' : cambio < 0 ? '▼' : '='} {decimal.format(Math.abs(cambio))} % · antes {formato(antes)}
                </span>
              )}
            </p>
          </section>
        )
      })}
    </div>
  )
}
