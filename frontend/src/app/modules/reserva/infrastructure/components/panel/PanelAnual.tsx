import { useEffect, useState } from 'react'
import { formatoFecha, hoy } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import { reservaService } from '../../../application/reserva.service'
import type { Reserva } from '../../../domain/reserva'

interface Props {
  /** Cambia cuando se ha tocado una reserva o un cobro, para volver a pedir los datos. */
  version: number
  nombreCasa: (propiedadId: string) => string
  onAbrir: (reservaId: string) => void
}

const tarjeta = 'rounded-xl border border-neutral-200 bg-white p-5'
const nombre = (r: Reserva) => r.huesped?.nombre || 'Sin nombre'

/** «Reservas del año» (las que aún no han pasado) y «Total reservas pendientes» de cobro, de todas las casas. */
export function PanelAnual({ version, nombreCasa, onAbrir }: Props) {
  const [anio, setAnio] = useState(new Date().getFullYear())
  const [reservas, setReservas] = useState<Reserva[] | null>(null)
  const [fallo, setFallo] = useState(false)
  const [abierta, setAbierta] = useState<string | null>(null)

  useEffect(() => {
    let vigente = true // si se cambia de año antes de que responda, la respuesta vieja se ignora
    setReservas(null)
    setFallo(false)
    reservaService
      .findAll({ desde: `${anio}-01-01`, hasta: `${anio + 1}-01-01` })
      .then((r) => vigente && setReservas(r))
      .catch(() => vigente && setFallo(true))
    return () => { vigente = false }
  }, [anio, version])

  // Del año: las que entran en él (igual que la facturación), sin canceladas ni bloqueos
  const delAnio = (reservas ?? [])
    .filter((r) => r.tipo === 'RESERVA' && r.estado !== 'CANCELADA' && r.fechaEntrada.startsWith(`${anio}-`))
    .sort((a, b) => a.fechaEntrada.localeCompare(b.fechaEntrada))
  const porPasar = delAnio.filter((r) => r.fechaSalida > hoy())
  const pendientes = delAnio.filter((r) => !r.pagada)
  const totalPorPasar = porPasar.reduce((s, r) => s + (r.total ?? 0), 0)
  const totalPendiente = pendientes.reduce((s, r) => s + (r.restoPorPagar ?? 0), 0)

  const estado = fallo
    ? 'No se han podido cargar las reservas.'
    : reservas === null ? 'Cargando…' : null

  return (
    <>
      <div className="mt-8 flex items-center gap-1">
        <button onClick={() => setAnio(anio - 1)} aria-label="Año anterior" className="rounded-lg px-3 py-1 hover:bg-neutral-100">‹</button>
        <strong className="w-14 text-center">{anio}</strong>
        <button onClick={() => setAnio(anio + 1)} aria-label="Año siguiente" className="rounded-lg px-3 py-1 hover:bg-neutral-100">›</button>
        <span className="ml-2 text-sm text-neutral-500">Todas las casas</span>
      </div>

      <div className="mt-2 grid gap-4 lg:grid-cols-2">
        <section className={tarjeta}>
          <h3 className="font-medium">Reservas del año ({porPasar.length})</h3>
          <p className="text-sm text-neutral-500">Aún no han pasado · Total <strong>{formatoEuros(totalPorPasar)}</strong></p>
          {estado ? <p className="mt-3 text-sm text-neutral-500">{estado}</p> : porPasar.length === 0 ? (
            <p className="mt-3 text-sm text-neutral-500">No quedan reservas en {anio}.</p>
          ) : (
            <ul className="mt-2 max-h-72 divide-y divide-neutral-100 overflow-y-auto pr-1">
              {porPasar.map((r) => (
                <li key={r.id}>
                  <button onClick={() => onAbrir(r.id)} className="flex w-full justify-between gap-3 py-2 text-left text-sm hover:bg-neutral-50">
                    <span className="min-w-0">
                      <strong className="block truncate">{nombre(r)}</strong>
                      <span className="text-neutral-500">{formatoFecha(r.fechaEntrada)} → {formatoFecha(r.fechaSalida)} · {nombreCasa(r.propiedadId)}</span>
                    </span>
                    <strong className="shrink-0">{formatoEuros(r.total)}</strong>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className={tarjeta}>
          <h3 className="font-medium">Total reservas pendientes ({pendientes.length})</h3>
          <p className="text-sm text-neutral-500">Sin pagar del todo · Falta <strong>{formatoEuros(totalPendiente)}</strong></p>
          {estado ? <p className="mt-3 text-sm text-neutral-500">{estado}</p> : pendientes.length === 0 ? (
            <p className="mt-3 text-sm text-neutral-500">No hay cobros pendientes en {anio}.</p>
          ) : (
            <ul className="mt-2 max-h-72 divide-y divide-neutral-100 overflow-y-auto pr-1">
              {pendientes.map((r) => (
                <li key={r.id}>
                  <button onClick={() => setAbierta(abierta === r.id ? null : r.id)} aria-expanded={abierta === r.id}
                    className="flex w-full justify-between gap-3 py-2 text-left text-sm hover:bg-neutral-50">
                    <strong className="truncate">{nombre(r)}</strong>
                    <span className="shrink-0">{r.total == null ? 'Sin precio' : formatoEuros(r.restoPorPagar)}</span>
                  </button>
                  {abierta === r.id && (
                    <div className="pb-3 text-sm">
                      <dl className="grid grid-cols-[auto_1fr] gap-x-3 gap-y-1 text-neutral-600">
                        <dt>Mensaje de pago</dt><dd>{formatoFecha(r.fechaMensajePago)}</dd>
                        <dt>Importe total</dt><dd>{formatoEuros(r.total)} (cobrado {formatoEuros(r.totalPagado)})</dd>
                        <dt>Fecha de pago</dt><dd>{formatoFecha(r.fechaUltimoPago)}</dd>
                        <dt>Email</dt><dd className="break-all">{r.huesped?.email || '—'}</dd>
                        <dt>Estancia</dt><dd>{formatoFecha(r.fechaEntrada)} → {formatoFecha(r.fechaSalida)} · {nombreCasa(r.propiedadId)}</dd>
                      </dl>
                      <button onClick={() => onAbrir(r.id)} className="mt-2 text-green-900 hover:underline">Abrir ficha</button>
                    </div>
                  )}
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </>
  )
}
