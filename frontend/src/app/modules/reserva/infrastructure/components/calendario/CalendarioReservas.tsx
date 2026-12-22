import { Link } from 'react-router'
import { aISO, celdasDelMes, hoy } from '../../../../../shared/utils/fechas'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import type { Reserva } from '../../../domain/reserva'

const DIAS = ['L', 'M', 'X', 'J', 'V', 'S', 'D']

/** Valor del selector para ver a la vez todas las casas. */
export const TODAS = 'todas'

interface Props {
  propiedades: Propiedad[]
  propiedadId: string
  onPropiedad: (id: string) => void
  mes: Date
  onMes: (delta: number | 'hoy') => void
  reservas: Reserva[]
  onPulsarDia: (dia: string, propiedadId: string, reserva?: Reserva) => void
}

/**
 * Calendario mensual de una casa, o de todas (una franja por casa en cada día): las noches
 * reservadas salen en negro. Solo pinta; los datos los pone el panel.
 */
export function CalendarioReservas({ propiedades, propiedadId, onPropiedad, mes, onMes, reservas, onPulsarDia }: Props) {
  const celdas = celdasDelMes(mes)
  const desde = celdas[0]

  // Una noche está ocupada desde la entrada hasta el día anterior a la salida
  const reservaDe = (dia: string, casaId: string) =>
    reservas.find((r) => r.propiedadId === casaId && r.estado !== 'CANCELADA' && r.fechaEntrada <= dia && dia < r.fechaSalida)

  const todas = propiedadId === TODAS
  const nombreDe = (r: Reserva) => (r.tipo === 'BLOQUEO' ? 'Bloqueo' : r.huesped?.nombre || 'Reservada')
  const empiezaEn = (r: Reserva, dia: string) => r.fechaEntrada === dia || dia === desde
  const fondo = (r: Reserva) => (r.tipo === 'BLOQUEO' ? 'bg-neutral-500' : 'bg-black')

  if (propiedades.length === 0) {
    return (
      <p className="text-sm text-neutral-600">
        Para ver el calendario, primero añade una casa en <Link to="/propiedades" className="text-green-900 underline">Propiedades</Link>.
      </p>
    )
  }

  const titulo = mes.toLocaleDateString('es-ES', { month: 'long', year: 'numeric' })
  const hoyISO = hoy()
  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <button onClick={() => onMes(-1)} aria-label="Mes anterior" className="rounded-lg px-3 py-1 hover:bg-neutral-100">‹</button>
          <h3 className="w-40 text-center font-medium first-letter:uppercase">{titulo}</h3>
          <button onClick={() => onMes(1)} aria-label="Mes siguiente" className="rounded-lg px-3 py-1 hover:bg-neutral-100">›</button>
          <button onClick={() => onMes('hoy')} className="rounded-lg px-3 py-1 text-sm text-green-900 hover:bg-neutral-100">Hoy</button>
        </div>
        <select aria-label="Casa" value={propiedadId} onChange={(e) => onPropiedad(e.target.value)}
          className="rounded-lg border border-neutral-300 px-3 py-1.5 text-sm">
          {propiedades.length > 1 && <option value={TODAS}>General (todas las casas)</option>}
          {propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
        </select>
      </div>

      <div className="mt-4 grid grid-cols-7 gap-1 text-center text-xs text-neutral-500">
        {DIAS.map((d) => <span key={d}>{d}</span>)}
      </div>
      <div className="mt-1 grid grid-cols-7 gap-1">
        {celdas.map((dia) => {
          const delMes = dia.slice(0, 7) === aISO(mes).slice(0, 7)
          if (todas) {
            return (
              <div key={dia} className={`flex min-h-20 flex-col gap-0.5 rounded-lg border border-neutral-200 p-1 text-xs ${dia === hoyISO ? 'ring-2 ring-green-700' : ''}`}>
                <span className={delMes ? '' : 'text-neutral-400'}>{Number(dia.slice(8))}</span>
                {propiedades.map((casa, i) => {
                  const reserva = reservaDe(dia, casa.id)
                  return (
                    <button key={casa.id} onClick={() => onPulsarDia(dia, casa.id, reserva)}
                      title={`${casa.nombre}: ${reserva ? nombreDe(reserva) : 'libre'}`}
                      aria-label={`${dia} ${casa.nombre} ${reserva ? 'reservado' : 'libre'}`}
                      className={`flex-1 truncate rounded px-1 py-0.5 text-left text-[11px] ${
                        reserva
                          ? `${fondo(reserva)} text-white ${delMes ? '' : 'opacity-60'}`
                          : 'bg-neutral-100 text-neutral-400 hover:bg-green-100'
                      }`}>
                      {i + 1}{reserva && empiezaEn(reserva, dia) && ` ${nombreDe(reserva)}`}
                    </button>
                  )
                })}
              </div>
            )
          }
          const reserva = reservaDe(dia, propiedadId)
          return (
            <button key={dia} onClick={() => onPulsarDia(dia, propiedadId, reserva)}
              aria-label={`${dia}${reserva ? ' reservado' : ' libre'}`}
              className={`h-16 rounded-lg p-1 text-left text-xs transition ${
                reserva
                  ? `${fondo(reserva)} text-white ${delMes ? '' : 'opacity-60'}`
                  : `border border-neutral-200 hover:bg-green-50 ${delMes ? '' : 'text-neutral-400'}`
              } ${dia === hoyISO ? 'ring-2 ring-green-700' : ''}`}>
              <span>{Number(dia.slice(8))}</span>
              {reserva && empiezaEn(reserva, dia) && <span className="mt-1 block truncate text-[11px] opacity-90">{nombreDe(reserva)}</span>}
            </button>
          )
        })}
      </div>
      {todas && (
        <p className="mt-3 text-xs text-neutral-600">{propiedades.map((c, i) => `${i + 1} = ${c.nombre}`).join(' · ')}</p>
      )}
      <p className="mt-1 text-xs text-neutral-500">Negro: noche reservada · Gris: bloqueo · Pulsa un día libre para crear una reserva.</p>
    </>
  )
}
