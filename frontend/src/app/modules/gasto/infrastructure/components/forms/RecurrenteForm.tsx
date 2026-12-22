import { useState, type FormEvent } from 'react'
import { toastService } from '../../../../../core/services/toast.service'
import { hoy } from '../../../../../shared/utils/fechas'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { gastoService } from '../../../application/gasto.service'
import {
  CATEGORIAS, PERIODICIDADES, type CategoriaGasto, type Periodicidad, type Recurrente, type RecurrenteRequest,
} from '../../../domain/gasto'

interface Props {
  recurrente?: Recurrente
  propiedades: Propiedad[]
  onGuardado: () => void
  onCerrar: () => void
}

export function RecurrenteForm({ recurrente, propiedades, onGuardado, onCerrar }: Props) {
  const [propiedadId, setPropiedadId] = useState(recurrente?.propiedadId ?? '')
  const [categoria, setCategoria] = useState<CategoriaGasto>(recurrente?.categoria ?? 'OTROS')
  const [concepto, setConcepto] = useState(recurrente?.concepto ?? '')
  const [importe, setImporte] = useState(recurrente ? String(recurrente.importe) : '')
  const [periodicidad, setPeriodicidad] = useState<Periodicidad>(recurrente?.periodicidad ?? 'MENSUAL')
  const [fechaInicio, setFechaInicio] = useState(recurrente?.fechaInicio ?? hoy())
  const [fechaFin, setFechaFin] = useState(recurrente?.fechaFin ?? '')
  const [activo, setActivo] = useState(recurrente?.activo ?? true)
  const [guardando, setGuardando] = useState(false)

  async function guardar(e: FormEvent) {
    e.preventDefault()
    const datos: RecurrenteRequest = {
      propiedadId: propiedadId || undefined,
      categoria, concepto, importe: Number(importe), periodicidad, fechaInicio,
      fechaFin: fechaFin || undefined, activo,
    }
    setGuardando(true)
    try {
      if (recurrente) await gastoService.updateRecurrente(recurrente.id, datos)
      else await gastoService.createRecurrente(datos)
      toastService.success('Gasto recurrente guardado.')
      onGuardado()
    } catch {
      setGuardando(false)
    }
  }

  const campo = 'mt-1 w-full rounded-lg border border-neutral-300 px-3 py-2'
  const etiqueta = 'block text-sm text-neutral-600'
  return (
    <form onSubmit={guardar} className="space-y-4">
      <h3 className="text-lg font-semibold">{recurrente ? 'Editar gasto recurrente' : 'Nuevo gasto recurrente'}</h3>
      <div className="grid grid-cols-2 gap-3">
        <label className={`${etiqueta} col-span-2`}>Concepto
          <input className={campo} required value={concepto} onChange={(e) => setConcepto(e.target.value)} /></label>
        <label className={etiqueta}>Importe (€)
          <input className={campo} type="number" min="0.01" step="0.01" required value={importe} onChange={(e) => setImporte(e.target.value)} /></label>
        <label className={etiqueta}>Se repite
          <select className={campo} value={periodicidad} onChange={(e) => setPeriodicidad(e.target.value as Periodicidad)}>
            {Object.entries(PERIODICIDADES).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
          </select></label>
        <label className={etiqueta}>Primer pago
          <input className={campo} type="date" required value={fechaInicio} onChange={(e) => setFechaInicio(e.target.value)} /></label>
        <label className={etiqueta}>Hasta (opcional)
          <input className={campo} type="date" min={fechaInicio} value={fechaFin} onChange={(e) => setFechaFin(e.target.value)} /></label>
        <label className={etiqueta}>Categoría
          <select className={campo} value={categoria} onChange={(e) => setCategoria(e.target.value as CategoriaGasto)}>
            {Object.entries(CATEGORIAS).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
          </select></label>
        <label className={etiqueta}>Casa
          <select className={campo} value={propiedadId} onChange={(e) => setPropiedadId(e.target.value)}>
            <option value="">Gasto general (todas)</option>
            {propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
          </select></label>
        <label className="col-span-2 flex items-center gap-2 text-sm text-neutral-600">
          <input type="checkbox" checked={activo} onChange={(e) => setActivo(e.target.checked)} />
          Activo (si lo desmarcas, deja de apuntarse)
        </label>
      </div>
      <p className="text-xs text-neutral-500">
        Los pagos que ya han vencido se apuntan solos. Cambiar el importe no modifica los ya apuntados.
      </p>
      <div className="flex justify-end gap-2">
        <button type="button" onClick={onCerrar} className="rounded-lg px-4 py-2 hover:bg-neutral-100">Cancelar</button>
        <button disabled={guardando} className="rounded-lg bg-green-900 px-4 py-2 text-white disabled:opacity-50">
          {guardando ? 'Guardando…' : 'Guardar'}
        </button>
      </div>
    </form>
  )
}
