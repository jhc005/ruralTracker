import { useCallback, useEffect, useState } from 'react'
import { Modal } from '../../../../../shared/components/modal/Modal'
import { aISO, formatoFecha } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import { propiedadService } from '../../../../propiedad/application/propiedad.service'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { gastoService } from '../../../application/gasto.service'
import { CATEGORIAS, type Gasto } from '../../../domain/gasto'
import { GastoForm } from '../forms/GastoForm'
import { RecurrenteList } from './RecurrenteList'

const GENERAL = 'general'

/** Gastos de un mes, filtrables por casa, con sus recurrentes debajo. */
export function GastoList() {
  const [propiedades, setPropiedades] = useState<Propiedad[]>([])
  const [mes, setMes] = useState(() => new Date(new Date().getFullYear(), new Date().getMonth(), 1))
  const [casa, setCasa] = useState('')
  const [gastos, setGastos] = useState<Gasto[]>([])
  const [cargando, setCargando] = useState(true)
  const [fallo, setFallo] = useState(false)
  const [editando, setEditando] = useState<{ gasto?: Gasto } | null>(null)
  const [borrando, setBorrando] = useState<string | null>(null)

  useEffect(() => {
    propiedadService.findAll().then(setPropiedades).catch(() => setPropiedades([]))
  }, [])

  const cargar = useCallback(() => {
    setCargando(true)
    setFallo(false)
    gastoService
      .findAll(aISO(mes), aISO(new Date(mes.getFullYear(), mes.getMonth() + 1, 1)))
      .then(setGastos)
      .catch(() => setFallo(true))
      .finally(() => setCargando(false))
  }, [mes])

  useEffect(cargar, [cargar])

  const visibles = gastos.filter((g) => !casa || (casa === GENERAL ? !g.propiedadId : g.propiedadId === casa))
  const total = visibles.reduce((suma, g) => suma + g.importe, 0)
  const nombreCasa = (id: string | null) => (id ? (propiedades.find((p) => p.id === id)?.nombre ?? '—') : 'General')
  const cambiarMes = (delta: number) => setMes((m) => new Date(m.getFullYear(), m.getMonth() + delta, 1))

  function guardado() {
    setEditando(null)
    cargar()
  }

  async function eliminar(id: string) {
    try {
      await gastoService.delete(id)
      cargar()
    } finally {
      setBorrando(null)
    }
  }

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-2xl font-semibold">Gastos</h2>
        <button onClick={() => setEditando({})} className="rounded-lg bg-green-900 px-4 py-2 text-white">Nuevo gasto</button>
      </div>

      <div className="mt-4 flex flex-wrap items-center gap-3">
        <div className="flex items-center gap-1">
          <button onClick={() => cambiarMes(-1)} aria-label="Mes anterior" className="rounded-lg px-3 py-1 hover:bg-neutral-100">‹</button>
          <strong className="w-40 text-center first-letter:uppercase">
            {mes.toLocaleDateString('es-ES', { month: 'long', year: 'numeric' })}
          </strong>
          <button onClick={() => cambiarMes(1)} aria-label="Mes siguiente" className="rounded-lg px-3 py-1 hover:bg-neutral-100">›</button>
        </div>
        <select aria-label="Casa" value={casa} onChange={(e) => setCasa(e.target.value)}
          className="rounded-lg border border-neutral-300 px-3 py-1.5 text-sm">
          <option value="">Todos los gastos</option>
          <option value={GENERAL}>Solo generales</option>
          {propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
        </select>
        <p className="text-sm text-neutral-600">Total: <strong>{formatoEuros(total)}</strong></p>
      </div>

      {cargando && <p className="mt-6 text-neutral-500">Cargando…</p>}
      {fallo && (
        <p role="alert" className="mt-6 text-amber-700">
          No se han podido cargar los gastos. <button onClick={cargar} className="underline">Reintentar</button>
        </p>
      )}
      {!cargando && !fallo && visibles.length === 0 && <p className="mt-6 text-neutral-500">No hay gastos este mes.</p>}

      {!cargando && !fallo && visibles.length > 0 && (
        <div className="mt-6 overflow-x-auto rounded-xl border border-neutral-200 bg-white">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-neutral-200 text-neutral-500">
              <tr>
                <th className="p-3 font-normal">Fecha</th><th className="p-3 font-normal">Concepto</th>
                <th className="p-3 font-normal">Categoría</th><th className="p-3 font-normal">Casa</th>
                <th className="p-3 text-right font-normal">Importe</th><th className="p-3" />
              </tr>
            </thead>
            <tbody>
              {visibles.map((g) => (
                <tr key={g.id} className="border-b border-neutral-100 last:border-0">
                  <td className="p-3">{formatoFecha(g.fecha)}</td>
                  <td className="p-3">
                    {g.concepto}{g.recurrenteId && <span className="text-neutral-500"> · recurrente</span>}
                    {g.notas && <span className="block text-xs text-neutral-500">{g.notas}</span>}
                  </td>
                  <td className="p-3">{CATEGORIAS[g.categoria]}</td>
                  <td className="p-3">{nombreCasa(g.propiedadId)}</td>
                  <td className="p-3 text-right">{formatoEuros(g.importe)}</td>
                  <td className="p-3 text-right whitespace-nowrap">
                    {borrando === g.id ? (
                      <>
                        {g.recurrenteId && (
                          <span role="alert" className="block whitespace-normal text-xs text-amber-700">
                            Este pago no volverá a apuntarse.
                          </span>
                        )}
                        ¿Borrar?{' '}
                        <button onClick={() => eliminar(g.id)} className="cursor-pointer rounded-md border border-red-700 px-2 py-0.5 text-red-700 transition-colors hover:bg-red-700 hover:text-white">Sí</button>{' '}
                        <button onClick={() => setBorrando(null)} className="cursor-pointer rounded-md border border-neutral-300 px-2 py-0.5 transition-colors hover:bg-neutral-800 hover:text-white">No</button>
                      </>
                    ) : (
                      <>
                        <button onClick={() => setEditando({ gasto: g })} className="text-green-900 hover:underline">Editar</button>{' '}
                        <button onClick={() => setBorrando(g.id)} className="ml-2 text-red-700 hover:underline">Borrar</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <RecurrenteList propiedades={propiedades} onCambio={cargar} />

      {editando && (
        <Modal onCerrar={() => setEditando(null)}>
          <GastoForm gasto={editando.gasto} propiedades={propiedades} onGuardado={guardado} onCerrar={() => setEditando(null)} />
        </Modal>
      )}
    </>
  )
}
