import { useCallback, useEffect, useState } from 'react'
import { toastService } from '../../../../../core/services/toast.service'
import { propiedadService } from '../../../application/propiedad.service'
import type { Propiedad } from '../../../domain/propiedad'
import { PropiedadForm } from '../forms/PropiedadForm'

/** Listado de casas del propietario, con alta y edición en una ventana. */
export function PropiedadList() {
  const [propiedades, setPropiedades] = useState<Propiedad[]>([])
  const [cargando, setCargando] = useState(true)
  const [fallo, setFallo] = useState(false)
  // undefined = ventana cerrada; null = nueva casa; una casa = editarla
  const [formulario, setFormulario] = useState<Propiedad | null | undefined>(undefined)

  const [aEliminar, setAEliminar] = useState<Propiedad | null>(null)
  const [eliminando, setEliminando] = useState(false)

  const cargar = useCallback(() => {
    setCargando(true)
    setFallo(false)
    propiedadService
      .findAll()
      .then(setPropiedades)
      .catch(() => setFallo(true))
      .finally(() => setCargando(false))
  }, [])

  useEffect(cargar, [cargar])

  function guardada() {
    setFormulario(undefined)
    cargar()
  }

  async function eliminar() {
    if (!aEliminar) return
    setEliminando(true)
    try {
      await propiedadService.delete(aEliminar.id)
      toastService.success('Casa eliminada.')
      setAEliminar(null)
      cargar()
    } catch {
      // apiClient ya ha avisado del error
    } finally {
      setEliminando(false)
    }
  }

  return (
    <>
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-semibold">Propiedades</h2>
        <button onClick={() => setFormulario(null)} className="rounded-lg bg-green-900 px-4 py-2 text-white">
          Nueva casa
        </button>
      </div>

      {cargando && <p className="mt-6 text-neutral-500">Cargando…</p>}
      {fallo && (
        <p role="alert" className="mt-6 text-amber-700">
          No se han podido cargar las casas.{' '}
          <button onClick={cargar} className="underline">Reintentar</button>
        </p>
      )}
      {!cargando && !fallo && propiedades.length === 0 && (
        <p className="mt-6 text-neutral-500">Todavía no has añadido ninguna casa.</p>
      )}

      <ul className="mt-6 grid gap-4 md:grid-cols-2">
        {propiedades.map((p) => (
          <li key={p.id} className="rounded-xl border border-neutral-200 bg-white p-5">
            <div className="flex items-start justify-between gap-2">
              <h3 className="font-medium">{p.nombre}</h3>
              <span className={`rounded-full px-2 py-0.5 text-xs ${p.activa ? 'bg-green-100 text-green-900' : 'bg-neutral-200 text-neutral-600'}`}>
                {p.activa ? 'Activa' : 'Inactiva'}
              </span>
            </div>
            <p className="mt-1 text-sm text-neutral-500">
              {[p.localidad, p.provincia].filter(Boolean).join(', ') || 'Sin localidad'}
            </p>
            <p className="mt-3 text-sm">Capacidad: {p.capacidad} personas</p>
            {p.registroTurismo && <p className="text-sm text-neutral-500">Registro: {p.registroTurismo}</p>}
            <div className="mt-4 flex gap-4 text-sm">
              <button onClick={() => setFormulario(p)} className="text-green-900 hover:underline">
                Editar
              </button>
              <button onClick={() => setAEliminar(p)} className="text-red-700 hover:underline">
                Eliminar
              </button>
            </div>
          </li>
        ))}
      </ul>

      {aEliminar && (
        <div className="fixed inset-0 z-40 flex items-center justify-center bg-black/40 p-4">
          <div role="alertdialog" className="w-full max-w-md space-y-4 rounded-2xl bg-white p-6">
            <h3 className="text-lg font-semibold">¿Eliminar «{aEliminar.nombre}»?</h3>
            <p className="text-sm text-neutral-600">
              Se borrarán también <strong>todas sus reservas, cobros, gastos y conexiones</strong>.
              No se puede deshacer. Si solo quieres dejar de usarla, desactívala desde Editar.
            </p>
            <div className="flex justify-end gap-2">
              <button onClick={() => setAEliminar(null)} className="cursor-pointer rounded-lg border border-neutral-300 px-4 py-2 transition-colors hover:bg-neutral-800 hover:text-white">
                Cancelar
              </button>
              <button
                onClick={eliminar}
                disabled={eliminando}
                className="cursor-pointer rounded-lg border border-red-700 px-4 py-2 text-red-700 transition-colors hover:bg-red-700 hover:text-white disabled:opacity-50"
              >
                {eliminando ? 'Eliminando…' : 'Eliminar'}
              </button>
            </div>
          </div>
        </div>
      )}

      {formulario !== undefined && (
        <div className="fixed inset-0 z-40 flex items-center justify-center bg-black/40 p-4">
          <div className="max-h-full w-full max-w-lg overflow-y-auto rounded-2xl bg-white p-6">
            <PropiedadForm
              propiedad={formulario ?? undefined}
              onGuardada={guardada}
              onCancelar={() => setFormulario(undefined)}
            />
          </div>
        </div>
      )}
    </>
  )
}
