import { useState, type FormEvent } from 'react'
import { toastService } from '../../../../../core/services/toast.service'
import { hoy } from '../../../../../shared/utils/fechas'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { gastoService } from '../../../application/gasto.service'
import { CATEGORIAS, type CategoriaGasto, type Gasto, type GastoRequest } from '../../../domain/gasto'

interface Props {
  /** Gasto a editar; si no se indica, se crea uno nuevo. */
  gasto?: Gasto
  propiedades: Propiedad[]
  onGuardado: () => void
  onCerrar: () => void
}

export function GastoForm({ gasto, propiedades, onGuardado, onCerrar }: Props) {
  const [propiedadId, setPropiedadId] = useState(gasto?.propiedadId ?? '')
  const [categoria, setCategoria] = useState<CategoriaGasto>(gasto?.categoria ?? 'OTROS')
  const [concepto, setConcepto] = useState(gasto?.concepto ?? '')
  const [importe, setImporte] = useState(gasto ? String(gasto.importe) : '')
  const [fecha, setFecha] = useState(gasto?.fecha ?? hoy())
  const [notas, setNotas] = useState(gasto?.notas ?? '')
  const [guardando, setGuardando] = useState(false)

  async function guardar(e: FormEvent) {
    e.preventDefault()
    const datos: GastoRequest = {
      propiedadId: propiedadId || undefined,
      categoria, concepto, importe: Number(importe), fecha,
      notas: notas.trim() || undefined,
    }
    setGuardando(true)
    try {
      if (gasto) await gastoService.update(gasto.id, datos)
      else await gastoService.create(datos)
      toastService.success('Gasto guardado.')
      onGuardado()
    } catch {
      setGuardando(false) // apiClient ya ha avisado
    }
  }

  const campo = 'mt-1 w-full rounded-lg border border-neutral-300 px-3 py-2'
  const etiqueta = 'block text-sm text-neutral-600'
  return (
    <form onSubmit={guardar} className="space-y-4">
      <h3 className="text-lg font-semibold">{gasto ? 'Editar gasto' : 'Nuevo gasto'}</h3>
      <div className="grid grid-cols-2 gap-3">
        <label className={`${etiqueta} col-span-2`}>Concepto
          <input className={campo} required value={concepto} onChange={(e) => setConcepto(e.target.value)} /></label>
        <label className={etiqueta}>Importe (€)
          <input className={campo} type="number" min="0.01" step="0.01" required value={importe} onChange={(e) => setImporte(e.target.value)} /></label>
        <label className={etiqueta}>Fecha
          <input className={campo} type="date" required value={fecha} onChange={(e) => setFecha(e.target.value)} /></label>
        <label className={etiqueta}>Categoría
          <select className={campo} value={categoria} onChange={(e) => setCategoria(e.target.value as CategoriaGasto)}>
            {Object.entries(CATEGORIAS).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
          </select></label>
        <label className={etiqueta}>Casa
          <select className={campo} value={propiedadId} onChange={(e) => setPropiedadId(e.target.value)}>
            <option value="">Gasto general (todas)</option>
            {propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
          </select></label>
        <label className={`${etiqueta} col-span-2`}>Notas
          <textarea className={campo} rows={2} value={notas} onChange={(e) => setNotas(e.target.value)} /></label>
      </div>
      <div className="flex justify-end gap-2">
        <button type="button" onClick={onCerrar} className="rounded-lg px-4 py-2 hover:bg-neutral-100">Cancelar</button>
        <button disabled={guardando} className="rounded-lg bg-green-900 px-4 py-2 text-white disabled:opacity-50">
          {guardando ? 'Guardando…' : 'Guardar'}
        </button>
      </div>
    </form>
  )
}
