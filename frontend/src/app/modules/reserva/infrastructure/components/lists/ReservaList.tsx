import { useCallback, useEffect, useState } from 'react'
import { formatoFecha, hoy, sumarDias } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import { propiedadService } from '../../../../propiedad/application/propiedad.service'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { reservaService } from '../../../application/reserva.service'
import { ESTADOS, ORIGENES, type Reserva } from '../../../domain/reserva'
import { FichaReservaModal } from '../forms/FichaReservaModal'

type Ficha = { reservaId?: string; inicial?: { fechaEntrada: string; fechaSalida: string } }

/** Reservas de un año, de todas las casas o de una, con acceso a la ficha de cada una. */
export function ReservaList() {
  const [propiedades, setPropiedades] = useState<Propiedad[]>([])
  const [reservas, setReservas] = useState<Reserva[]>([])
  const [anio, setAnio] = useState(new Date().getFullYear())
  const [propiedadId, setPropiedadId] = useState('')
  const [cargando, setCargando] = useState(true)
  const [fallo, setFallo] = useState(false)
  const [ficha, setFicha] = useState<Ficha | null>(null)

  useEffect(() => {
    propiedadService.findAll().then(setPropiedades).catch(() => setPropiedades([]))
  }, [])

  const cargar = useCallback(() => {
    setCargando(true)
    setFallo(false)
    reservaService
      .findAll({ desde: `${anio}-01-01`, hasta: `${anio + 1}-01-01`, propiedadId: propiedadId || undefined })
      .then(setReservas)
      .catch(() => setFallo(true))
      .finally(() => setCargando(false))
  }, [anio, propiedadId])

  useEffect(cargar, [cargar])

  const nombreCasa = (id: string) => propiedades.find((p) => p.id === id)?.nombre ?? '—'
  const totalAnio = reservas.filter((r) => r.estado !== 'CANCELADA').reduce((suma, r) => suma + (r.total ?? 0), 0)

  function guardada() {
    setFicha(null)
    cargar()
  }

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-2xl font-semibold">Reservas</h2>
        <button disabled={propiedades.length === 0}
          onClick={() => setFicha({ inicial: { fechaEntrada: hoy(), fechaSalida: sumarDias(hoy(), 1) } })}
          className="rounded-lg bg-green-900 px-4 py-2 text-white disabled:opacity-50">
          Nueva reserva
        </button>
      </div>

      <div className="mt-4 flex flex-wrap items-center gap-3">
        <div className="flex items-center gap-1">
          <button onClick={() => setAnio(anio - 1)} aria-label="Año anterior" className="rounded-lg px-3 py-1 hover:bg-neutral-100">‹</button>
          <strong className="w-14 text-center">{anio}</strong>
          <button onClick={() => setAnio(anio + 1)} aria-label="Año siguiente" className="rounded-lg px-3 py-1 hover:bg-neutral-100">›</button>
        </div>
        <select aria-label="Casa" value={propiedadId} onChange={(e) => setPropiedadId(e.target.value)}
          className="rounded-lg border border-neutral-300 px-3 py-1.5 text-sm">
          <option value="">Todas las casas</option>
          {propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
        </select>
        <p className="text-sm text-neutral-600">Total del año (sin canceladas): <strong>{formatoEuros(totalAnio)}</strong></p>
      </div>

      {cargando && <p className="mt-6 text-neutral-500">Cargando…</p>}
      {fallo && (
        <p role="alert" className="mt-6 text-amber-700">
          No se han podido cargar las reservas. <button onClick={cargar} className="underline">Reintentar</button>
        </p>
      )}
      {!cargando && !fallo && reservas.length === 0 && <p className="mt-6 text-neutral-500">No hay reservas en {anio}.</p>}

      {reservas.length > 0 && (
        <div className="mt-6 overflow-x-auto rounded-xl border border-neutral-200 bg-white">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-neutral-200 text-neutral-500">
              <tr>
                <th className="p-3 font-normal">Fechas</th><th className="p-3 font-normal">Casa</th>
                <th className="p-3 font-normal">Huésped</th><th className="p-3 font-normal">Portal</th>
                <th className="p-3 text-right font-normal">Total</th><th className="p-3 text-right font-normal">Falta</th>
                <th className="p-3 font-normal">Estado</th>
              </tr>
            </thead>
            <tbody>
              {reservas.map((r) => (
                <tr key={r.id} onClick={() => setFicha({ reservaId: r.id })}
                  className={`cursor-pointer border-b border-neutral-100 last:border-0 hover:bg-neutral-50 ${r.estado === 'CANCELADA' ? 'text-neutral-400 line-through' : ''}`}>
                  <td className="p-3">{formatoFecha(r.fechaEntrada)} → {formatoFecha(r.fechaSalida)} <span className="text-neutral-500">({r.noches} n.)</span></td>
                  <td className="p-3">{nombreCasa(r.propiedadId)}</td>
                  <td className="p-3">{r.tipo === 'BLOQUEO' ? 'Bloqueo' : r.huesped?.nombre || 'Sin nombre'}{r.repite && ' · repite'}</td>
                  <td className="p-3">{r.origen ? ORIGENES[r.origen] : '—'}</td>
                  <td className="p-3 text-right">{formatoEuros(r.total)}</td>
                  <td className="p-3 text-right">{r.pagada ? <span className="text-green-800">Pagada</span> : formatoEuros(r.restoPorPagar)}</td>
                  <td className="p-3">{ESTADOS[r.estado]}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {ficha && (
        <FichaReservaModal reservaId={ficha.reservaId} inicial={ficha.inicial} propiedades={propiedades}
          onGuardada={guardada} onCerrar={() => setFicha(null)} />
      )}
    </>
  )
}
