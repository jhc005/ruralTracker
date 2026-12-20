import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router'
import { aISO, hoy, sumarDias } from '../../../../../shared/utils/fechas'
import { propiedadService } from '../../../../propiedad/application/propiedad.service'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { reservaService } from '../../../application/reserva.service'
import type { Reserva } from '../../../domain/reserva'
import { FichaReservaModal } from '../forms/FichaReservaModal'

type Ficha = { reservaId?: string; inicial?: { propiedadId: string; fechaEntrada: string; fechaSalida: string } }

const DIAS = ['L', 'M', 'X', 'J', 'V', 'S', 'D']

/** Celdas del mes en semanas completas (lunes a domingo), con los días de los meses vecinos. */
function celdasDelMes(primerDia: Date): string[] {
  const desfase = (primerDia.getDay() + 6) % 7 // lunes = 0
  const diasMes = new Date(primerDia.getFullYear(), primerDia.getMonth() + 1, 0).getDate()
  const total = Math.ceil((desfase + diasMes) / 7) * 7
  const inicio = new Date(primerDia.getFullYear(), primerDia.getMonth(), 1 - desfase)
  return Array.from({ length: total }, (_, i) => aISO(new Date(inicio.getFullYear(), inicio.getMonth(), inicio.getDate() + i)))
}

/** Calendario mensual de una casa: las noches reservadas salen en negro; pulsar un día abre su ficha. */
export function CalendarioReservas() {
  const [propiedades, setPropiedades] = useState<Propiedad[] | null>(null)
  const [propiedadId, setPropiedadId] = useState('')
  const [mes, setMes] = useState(() => new Date(new Date().getFullYear(), new Date().getMonth(), 1))
  const [reservas, setReservas] = useState<Reserva[]>([])
  const [ficha, setFicha] = useState<Ficha | null>(null)

  const celdas = celdasDelMes(mes)
  const desde = celdas[0]
  const hasta = sumarDias(celdas[celdas.length - 1], 1) // la última celda también cuenta (hasta se excluye)

  useEffect(() => {
    propiedadService.findAll().then((lista) => {
      setPropiedades(lista)
      setPropiedadId((actual) => actual || lista.find((p) => p.activa)?.id || lista[0]?.id || '')
    }).catch(() => setPropiedades([]))
  }, [])

  const cargar = useCallback(() => {
    if (!propiedadId) return
    reservaService.findAll({ desde, hasta, propiedadId }).then(setReservas).catch(() => setReservas([]))
  }, [propiedadId, desde, hasta])

  useEffect(cargar, [cargar])

  // Una noche está ocupada desde la entrada hasta el día anterior a la salida
  const reservaDe = (dia: string) =>
    reservas.find((r) => r.estado !== 'CANCELADA' && r.fechaEntrada <= dia && dia < r.fechaSalida)

  function pulsar(dia: string) {
    const reserva = reservaDe(dia)
    if (reserva) setFicha({ reservaId: reserva.id })
    else setFicha({ inicial: { propiedadId, fechaEntrada: dia, fechaSalida: sumarDias(dia, 1) } })
  }

  function cambiarMes(delta: number) {
    setMes((m) => new Date(m.getFullYear(), m.getMonth() + delta, 1))
  }

  function cerrarFicha() {
    setFicha(null)
  }

  function guardada() {
    setFicha(null)
    cargar()
  }

  if (propiedades === null) return <p className="text-neutral-500">Cargando…</p>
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
          <button onClick={() => cambiarMes(-1)} aria-label="Mes anterior" className="rounded-lg px-3 py-1 hover:bg-neutral-100">‹</button>
          <h3 className="w-40 text-center font-medium first-letter:uppercase">{titulo}</h3>
          <button onClick={() => cambiarMes(1)} aria-label="Mes siguiente" className="rounded-lg px-3 py-1 hover:bg-neutral-100">›</button>
          <button onClick={() => setMes(new Date(new Date().getFullYear(), new Date().getMonth(), 1))}
            className="rounded-lg px-3 py-1 text-sm text-green-900 hover:bg-neutral-100">Hoy</button>
        </div>
        <select aria-label="Casa" value={propiedadId} onChange={(e) => setPropiedadId(e.target.value)}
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
            <button key={dia} onClick={() => pulsar(dia)}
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

      {ficha && (
        <FichaReservaModal reservaId={ficha.reservaId} inicial={ficha.inicial} propiedades={propiedades}
          onGuardada={guardada} onCerrar={cerrarFicha} />
      )}
    </>
  )
}
