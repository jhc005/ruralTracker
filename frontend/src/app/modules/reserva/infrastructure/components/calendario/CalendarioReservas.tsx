import { Link } from 'react-router'
import { aISO, celdasDelMes, hoy } from '../../../../../shared/utils/fechas'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import type { Reserva } from '../../../domain/reserva'

const DIAS = ['L', 'M', 'X', 'J', 'V', 'S', 'D']

interface Props {
  propiedades: Propiedad[]
  propiedadId: string
  onPropiedad: (id: string) => void
  mes: Date
  onMes: (delta: number | 'hoy') => void
  reservas: Reserva[]
  onPulsarDia: (dia: string, reserva?: Reserva) => void
}

/** Calendario mensual de una casa: las noches reservadas salen en negro. Solo pinta; los datos los pone el panel. */
export function CalendarioReservas({ propiedades, propiedadId, onPropiedad, mes, onMes, reservas, onPulsarDia }: Props) {
  const celdas = celdasDelMes(mes)
  const desde = celdas[0]

  // Una noche está ocupada desde la entrada hasta el día anterior a la salida
  const reservaDe = (dia: string) =>
    reservas.find((r) => r.estado !== 'CANCELADA' && r.fechaEntrada <= dia && dia < r.fechaSalida)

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
          {propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
        </select>
      </div>

      <div className="mt-4 grid grid-cols-7 gap-1 text-center text-xs text-neutral-500">
        {DIAS.map((d) => <span key={d}>{d}</span>)}
      </div>
      <div className="mt-1 grid grid-cols-7 gap-1">
        {celdas.map((dia) => {
          const reserva = reservaDe(dia)
          const delMes = dia.slice(0, 7) === aISO(mes).slice(0, 7)
          const empieza = reserva?.fechaEntrada === dia || (reserva && dia === desde)
          const nombre = reserva?.tipo === 'BLOQUEO' ? 'Bloqueo' : reserva?.huesped?.nombre || 'Reservada'
          return (
            <button key={dia} onClick={() => onPulsarDia(dia, reserva)}
              aria-label={`${dia}${reserva ? ' reservado' : ' libre'}`}
              className={`h-16 rounded-lg p-1 text-left text-xs transition ${
                reserva
                  ? `${reserva.tipo === 'BLOQUEO' ? 'bg-neutral-500' : 'bg-black'} text-white ${delMes ? '' : 'opacity-60'}`
                  : `border border-neutral-200 hover:bg-green-50 ${delMes ? '' : 'text-neutral-400'}`
              } ${dia === hoyISO ? 'ring-2 ring-green-700' : ''}`}>
              <span>{Number(dia.slice(8))}</span>
              {empieza && <span className="mt-1 block truncate text-[11px] opacity-90">{nombre}</span>}
            </button>
          )
        })}
      </div>
      <p className="mt-3 text-xs text-neutral-500">Negro: noche reservada · Gris: bloqueo · Pulsa un día libre para crear una reserva.</p>
    </>
  )
}
