import { useCallback, useEffect, useState } from 'react'
import { toastService } from '../../../../core/services/toast.service'
import { formatoEuros } from '../../../../shared/utils/formato'
import { formatoFecha, hoy } from '../../../../shared/utils/fechas'
import { pagoService } from '../../application/pago.service'
import { CONCEPTOS, METODOS, type ConceptoPago, type MetodoPago, type Pago } from '../../domain/pago'

interface Props {
  reservaId: string
  /** Se avisa tras añadir o quitar un cobro, para que la ficha recalcule lo que falta por pagar. */
  onCambio: () => void
}

/** Cobros de una reserva: lista, alta y baja. */
export function PagosReserva({ reservaId, onCambio }: Props) {
  const [pagos, setPagos] = useState<Pago[]>([])
  const [concepto, setConcepto] = useState<ConceptoPago>('SENAL')
  const [importe, setImporte] = useState('')
  const [fecha, setFecha] = useState(hoy())
  const [metodo, setMetodo] = useState<MetodoPago | ''>('')
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(() => {
    pagoService.findByReserva(reservaId).then(setPagos).catch(() => setPagos([]))
  }, [reservaId])

  useEffect(cargar, [cargar])

  // No es un <form>: esta sección va dentro de la ficha, que ya lo es, y no se pueden anidar
  async function anadir() {
    if (!(Number(importe) > 0) || !fecha) {
      toastService.error('Indica un importe mayor que 0 y la fecha del cobro.')
      return
    }
    setGuardando(true)
    try {
      await pagoService.create(reservaId, { concepto, importe: Number(importe), fecha, metodo: metodo || undefined })
      setImporte('')
      cargar()
      onCambio()
    } catch {
      // apiClient ya ha avisado del error
    } finally {
      setGuardando(false)
    }
  }

  async function quitar(id: string) {
    try {
      await pagoService.delete(reservaId, id)
      cargar()
      onCambio()
    } catch {
      // apiClient ya ha avisado del error
    }
  }

  const campo = 'rounded-lg border border-neutral-300 px-2 py-1.5 text-sm'
  return (
    <section className="space-y-3">
      <h4 className="font-medium">Cobros</h4>
      {pagos.length === 0 ? (
        <p className="text-sm text-neutral-500">Todavía no hay cobros.</p>
      ) : (
        <ul className="divide-y divide-neutral-100 text-sm">
          {pagos.map((p) => (
            <li key={p.id} className="flex items-center justify-between py-1.5">
              <span>
                {formatoFecha(p.fecha)} · {CONCEPTOS[p.concepto]}
                {p.metodo && <span className="text-neutral-500"> · {METODOS[p.metodo]}</span>}
              </span>
              <span className="flex items-center gap-3">
                <strong>{formatoEuros(p.importe)}</strong>
                <button type="button" onClick={() => quitar(p.id)} className="text-red-700 hover:underline">Quitar</button>
              </span>
            </li>
          ))}
        </ul>
      )}

      <div className="flex flex-wrap items-end gap-2">
        <select className={campo} value={concepto} onChange={(e) => setConcepto(e.target.value as ConceptoPago)}>
          {Object.entries(CONCEPTOS).map(([valor, texto]) => <option key={valor} value={valor}>{texto}</option>)}
        </select>
        <input className={`${campo} w-28`} type="number" min="0.01" step="0.01" placeholder="Importe"
          value={importe} onChange={(e) => setImporte(e.target.value)} />
        <input className={campo} type="date" value={fecha} onChange={(e) => setFecha(e.target.value)} />
        <select className={campo} value={metodo} onChange={(e) => setMetodo(e.target.value as MetodoPago | '')}>
          <option value="">Método</option>
          {Object.entries(METODOS).map(([valor, texto]) => <option key={valor} value={valor}>{texto}</option>)}
        </select>
        <button type="button" onClick={anadir} disabled={guardando}
          className="rounded-lg bg-green-900 px-3 py-1.5 text-sm text-white disabled:opacity-50">
          Añadir cobro
        </button>
      </div>
    </section>
  )
}
