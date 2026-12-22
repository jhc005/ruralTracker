import { useCallback, useEffect, useState } from 'react'
import { Modal } from '../../../../../shared/components/modal/Modal'
import { formatoFecha } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { gastoService } from '../../../application/gasto.service'
import { PERIODICIDADES, type Recurrente } from '../../../domain/gasto'
import { RecurrenteForm } from '../forms/RecurrenteForm'

interface Props {
  propiedades: Propiedad[]
  /** Se avisa al guardar o quitar uno, porque puede haber apuntado gastos nuevos. */
  onCambio: () => void
}

/** Gastos que se repiten solos (seguro, internet...). */
export function RecurrenteList({ propiedades, onCambio }: Props) {
  const [recurrentes, setRecurrentes] = useState<Recurrente[]>([])
  const [editando, setEditando] = useState<{ recurrente?: Recurrente } | null>(null)
  const [borrando, setBorrando] = useState<string | null>(null)

  const cargar = useCallback(() => {
    gastoService.findRecurrentes().then(setRecurrentes).catch(() => setRecurrentes([]))
  }, [])

  useEffect(cargar, [cargar])

  const nombreCasa = (id: string | null) => (id ? (propiedades.find((p) => p.id === id)?.nombre ?? '—') : 'General')

  function guardado() {
    setEditando(null)
    cargar()
    onCambio()
  }

  async function eliminar(id: string) {
    try {
      await gastoService.deleteRecurrente(id)
      setBorrando(null)
      cargar()
      onCambio()
    } catch {
      setBorrando(null)
    }
  }

  return (
    <section className="mt-8 rounded-xl border border-neutral-200 bg-white p-5">
      <div className="flex items-center justify-between">
        <h3 className="font-medium">Gastos recurrentes</h3>
        <button onClick={() => setEditando({})} className="text-sm text-green-900 hover:underline">Añadir recurrente</button>
      </div>
      {recurrentes.length === 0 && <p className="mt-3 text-sm text-neutral-500">Todavía no hay ninguno.</p>}
      <ul className="mt-2 divide-y divide-neutral-100 text-sm">
        {recurrentes.map((r) => (
          <li key={r.id} className={`flex flex-wrap items-center justify-between gap-2 py-2 ${r.activo ? '' : 'text-neutral-400'}`}>
            <span>
              <strong>{r.concepto}</strong> · {PERIODICIDADES[r.periodicidad]} · {nombreCasa(r.propiedadId)}
              <span className="text-neutral-500"> · desde {formatoFecha(r.fechaInicio)}
                {r.fechaFin && ` hasta ${formatoFecha(r.fechaFin)}`}{!r.activo && ' · pausado'}</span>
            </span>
            <span className="flex items-center gap-3">
              <strong>{formatoEuros(r.importe)}</strong>
              <button onClick={() => setEditando({ recurrente: r })} className="text-green-900 hover:underline">Editar</button>
              {borrando === r.id ? (
                <span>
                  ¿Quitar? (lo ya apuntado se queda){' '}
                  <button onClick={() => eliminar(r.id)} className="cursor-pointer rounded-md border border-red-700 px-2 py-0.5 text-red-700 transition-colors hover:bg-red-700 hover:text-white">Sí</button>{' '}
                  <button onClick={() => setBorrando(null)} className="cursor-pointer rounded-md border border-neutral-300 px-2 py-0.5 transition-colors hover:bg-neutral-800 hover:text-white">No</button>
                </span>
              ) : (
                <button onClick={() => setBorrando(r.id)} className="text-red-700 hover:underline">Quitar</button>
              )}
            </span>
          </li>
        ))}
      </ul>
      {editando && (
        <Modal onCerrar={() => setEditando(null)}>
          <RecurrenteForm recurrente={editando.recurrente} propiedades={propiedades}
            onGuardado={guardado} onCerrar={() => setEditando(null)} />
        </Modal>
      )}
    </section>
  )
}
