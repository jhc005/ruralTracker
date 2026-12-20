import { useEffect, useState } from 'react'
import { huespedService } from '../../application/huesped.service'
import type { Huesped, HuespedRequest } from '../../domain/huesped'

interface Props {
  valor: HuespedRequest
  onCambio: (valor: HuespedRequest) => void
  /** Huésped que ya existe y está elegido para esta reserva; null si es una persona nueva. */
  huespedId: string | null
  /** Con un huésped existente, los datos solo se tocan si se ha pulsado "Editar huésped". */
  editando: boolean
  onElegir: (huesped: Huesped) => void
  onOtraPersona: () => void
  onEditar: () => void
}

const CAMPOS: [keyof HuespedRequest, string][] = [
  ['nombre', 'Nombre'],
  ['dni', 'DNI'],
  ['email', 'Email'],
  ['telefono', 'Teléfono'],
  ['localidad', 'Localidad'],
  ['provincia', 'Provincia'],
  ['pais', 'País'],
]

/**
 * Datos del huésped dentro de la ficha. Un huésped existente es compartido por todas sus
 * reservas, así que sus datos no se tocan por accidente: hay que pedir editarlos, y para
 * otra persona distinta se empieza de cero.
 */
export function HuespedCampos({ valor, onCambio, huespedId, editando, onElegir, onOtraPersona, onEditar }: Props) {
  const [busqueda, setBusqueda] = useState('')
  const [resultados, setResultados] = useState<Huesped[]>([])

  useEffect(() => {
    if (busqueda.trim().length < 2) {
      setResultados([])
      return
    }
    // Espera a que se deje de teclear antes de preguntar al backend
    const espera = setTimeout(() => {
      huespedService.buscar(busqueda).then((h) => setResultados(h.slice(0, 5))).catch(() => setResultados([]))
    }, 300)
    return () => clearTimeout(espera)
  }, [busqueda])

  const bloqueado = huespedId !== null && !editando
  const campo = 'mt-1 w-full rounded-lg border border-neutral-300 px-3 py-2 disabled:bg-neutral-100 disabled:text-neutral-600'

  return (
    <fieldset className="space-y-3">
      <legend className="font-medium">Huésped</legend>

      {huespedId === null && (
        <div className="relative">
          <input className={campo} placeholder="Buscar un huésped que ya conoces (nombre, email o DNI)"
            value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
          {resultados.length > 0 && (
            <ul className="absolute z-10 mt-1 w-full rounded-lg border border-neutral-200 bg-white shadow">
              {resultados.map((h) => (
                <li key={h.id}>
                  <button type="button" className="w-full px-3 py-2 text-left text-sm hover:bg-neutral-100"
                    onClick={() => { onElegir(h); setBusqueda(''); setResultados([]) }}>
                    {h.nombre || 'Sin nombre'} <span className="text-neutral-500">{h.email ?? h.telefono ?? ''}</span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      <div className="grid grid-cols-2 gap-3">
        {CAMPOS.map(([clave, etiqueta]) => (
          <label key={clave} className="block text-sm text-neutral-600">
            {etiqueta}
            <input className={campo} disabled={bloqueado} value={valor[clave] ?? ''}
              onChange={(e) => onCambio({ ...valor, [clave]: e.target.value })} />
          </label>
        ))}
      </div>

      {huespedId !== null && (
        <div className="space-y-2 text-sm">
          {editando && (
            <p className="rounded-lg bg-amber-50 p-2 text-amber-800">
              Los cambios se aplicarán a este huésped en <strong>todas sus reservas</strong>.
            </p>
          )}
          <div className="flex gap-4">
            {!editando && (
              <button type="button" onClick={onEditar} className="text-green-900 hover:underline">
                Editar huésped
              </button>
            )}
            <button type="button" onClick={onOtraPersona} className="text-green-900 hover:underline">
              Es otra persona
            </button>
          </div>
        </div>
      )}
    </fieldset>
  )
}
