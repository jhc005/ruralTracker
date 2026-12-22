import { useEffect, useState } from 'react'
import { aISO, formatoFecha } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import { pagoService } from '../../../../pago/application/pago.service'
import { CONCEPTOS, METODOS, type Efectivo } from '../../../../pago/domain/pago'
import { reservaService } from '../../../application/reserva.service'
import type { Reserva } from '../../../domain/reserva'
import { TODAS } from '../calendario/CalendarioReservas'

interface Props {
  mes: Date
  propiedadId: string
  nombreCasa: string
  version: number
  onAbrir: (reservaId: string) => void
}

/** «Apartado Efectivo»: cada cobro del mes (por fecha de cobro), de dónde viene. Es el detalle de «Dinero útil». */
export function DetalleEfectivo({ mes, propiedadId, nombreCasa, version, onAbrir }: Props) {
  const [datos, setDatos] = useState<{ efectivo: Efectivo; reservas: Map<string, Reserva> } | null>(null)
  const [fallo, setFallo] = useState(false)

  useEffect(() => {
    if (!propiedadId) return
    let vigente = true
    const casa = propiedadId === TODAS ? undefined : propiedadId
    setDatos(null)
    setFallo(false)
    Promise.all([
      pagoService.efectivo(aISO(mes), aISO(new Date(mes.getFullYear(), mes.getMonth() + 1, 1)), casa),
      // Sin filtro de fechas: un cobro puede ser de una estancia de cualquier mes
      reservaService.findAll({ propiedadId: casa }),
    ])
      .then(([efectivo, reservas]) => vigente && setDatos({ efectivo, reservas: new Map(reservas.map((r) => [r.id, r])) }))
      .catch(() => vigente && setFallo(true))
    return () => { vigente = false }
  }, [mes, propiedadId, version])

  const nombreMes = mes.toLocaleDateString('es-ES', { month: 'long', year: 'numeric' })

  return (
    <section className="mt-4 rounded-xl border border-neutral-200 bg-white p-5">
      <h3 className="font-medium">Apartado Efectivo · {nombreMes}</h3>
      <p className="text-sm text-neutral-500">
        {nombreCasa} · cobrado este mes, sin fianzas <strong>{datos ? formatoEuros(datos.efectivo.total) : '—'}</strong>
      </p>
      {fallo ? (
        <p className="mt-3 text-sm text-amber-700">No se han podido cargar los cobros.</p>
      ) : !datos ? (
        <p className="mt-3 text-sm text-neutral-500">{propiedadId ? 'Cargando…' : 'Añade una casa para ver sus cobros.'}</p>
      ) : datos.efectivo.cobros.length === 0 ? (
        <p className="mt-3 text-sm text-neutral-500">No hay cobros este mes.</p>
      ) : (
        <div className="mt-2 max-h-72 overflow-auto">
          <table className="w-full text-left text-sm">
            <thead className="text-neutral-500">
              <tr>
                <th className="py-2 pr-3 font-normal">Cobrado</th><th className="py-2 pr-3 font-normal">Huésped</th>
                <th className="py-2 pr-3 font-normal">Estancia</th><th className="py-2 pr-3 font-normal">Concepto</th>
                <th className="py-2 pr-3 font-normal">Método</th><th className="py-2 text-right font-normal">Importe</th>
              </tr>
            </thead>
            <tbody>
              {datos.efectivo.cobros.map((c) => {
                const r = datos.reservas.get(c.reservaId)
                return (
                  <tr key={c.id} onClick={() => onAbrir(c.reservaId)} className="cursor-pointer border-t border-neutral-100 hover:bg-neutral-50">
                    <td className="py-2 pr-3">{formatoFecha(c.fecha)}</td>
                    <td className="py-2 pr-3">{r?.huesped?.nombre || 'Sin nombre'}</td>
                    <td className="py-2 pr-3">{r ? `${formatoFecha(r.fechaEntrada)} → ${formatoFecha(r.fechaSalida)}` : '—'}</td>
                    <td className="py-2 pr-3">{CONCEPTOS[c.concepto]}</td>
                    <td className="py-2 pr-3">{c.metodo ? METODOS[c.metodo] : '—'}</td>
                    <td className="py-2 text-right">{formatoEuros(c.importe)}</td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
