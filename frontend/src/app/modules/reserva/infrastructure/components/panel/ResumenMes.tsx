import { formatoFecha } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import { ESTADOS, ORIGENES, type Reserva } from '../../../domain/reserva'

interface Props {
  reservas: Reserva[]
  onAbrir: (reservaId: string) => void
  /** Solo en la vista general, para decir de qué casa es cada reserva. */
  nombreCasa?: (propiedadId: string) => string
}

/** Reservas que tocan el mes elegido, en una lista con scroll. */
export function ResumenMes({ reservas, onAbrir, nombreCasa }: Props) {
  if (reservas.length === 0) return <p className="text-sm text-neutral-500">No hay reservas este mes.</p>
  return (
    <ul className="max-h-72 divide-y divide-neutral-100 overflow-y-auto pr-1">
      {reservas.map((r) => (
        <li key={r.id}>
          <button onClick={() => onAbrir(r.id)}
            className={`flex w-full items-center justify-between gap-3 py-2 text-left text-sm hover:bg-neutral-50 ${r.estado === 'CANCELADA' ? 'text-neutral-400 line-through' : ''}`}>
            <span className="min-w-0">
              <strong className="block truncate">{r.tipo === 'BLOQUEO' ? 'Bloqueo' : r.huesped?.nombre || 'Sin nombre'}</strong>
              <span className="text-neutral-500">
                {formatoFecha(r.fechaEntrada)} → {formatoFecha(r.fechaSalida)} · {r.noches} n.
                {nombreCasa && ` · ${nombreCasa(r.propiedadId)}`}
                {r.origen && ` · ${ORIGENES[r.origen]}`}
                {r.estado !== 'CONFIRMADA' && ` · ${ESTADOS[r.estado]}`}
              </span>
            </span>
            <span className="shrink-0 text-right">
              <strong className="block">{formatoEuros(r.total)}</strong>
              <span className={r.pagada ? 'text-green-800' : 'text-neutral-500'}>
                {r.pagada ? 'Pagada' : `Falta ${formatoEuros(r.restoPorPagar)}`}
              </span>
            </span>
          </button>
        </li>
      ))}
    </ul>
  )
}
