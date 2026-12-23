import { useEffect, useState } from 'react'
import { authService, type PeticionPermiso } from '../../../../../core/services/auth.service'

/** Pregunta al propietario si deja que una aplicación externa (su IA) use su cuenta. */
export function PermisoForm({ id }: { id: string }) {
  const [peticion, setPeticion] = useState<PeticionPermiso>()
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    authService.consultarPermiso(id).then(({ peticion, volverA, error }) => {
      if (volverA) window.location.assign(volverA)
      else if (error) setMensaje(error)
      else setPeticion(peticion)
    })
  }, [id])

  async function responder(permitir: boolean) {
    setEnviando(true)
    setMensaje('')
    const error = await authService.responderPermiso(id, permitir)
    if (error) {
      setMensaje(error)
      setEnviando(false)
    }
  }

  return (
    <div className="w-full max-w-sm space-y-4 rounded-2xl border border-neutral-200 bg-white p-8">
      <h1 className="text-2xl font-semibold text-green-900">RuralTracker</h1>
      {peticion ? (
        <>
          <p>
            <strong>{peticion.aplicacion}</strong> quiere consultar tus casas, reservas, huéspedes (con sus
            datos personales), gastos y cobros. No podrá crear, cambiar ni borrar nada.
          </p>
          <p className="break-all text-sm text-neutral-500">El acceso se entrega a: {peticion.destino}</p>
          <p className="text-sm text-neutral-500">Acepta solo si acabas de conectarla tú.</p>
          <button type="button" disabled={enviando} onClick={() => responder(true)}
            className="w-full cursor-pointer rounded-lg bg-green-900 py-2 text-white disabled:opacity-50">
            Permitir
          </button>
          <button type="button" disabled={enviando} onClick={() => responder(false)}
            className="w-full cursor-pointer rounded-lg border border-neutral-300 py-2 hover:bg-neutral-800 hover:text-white disabled:opacity-50">
            Cancelar
          </button>
        </>
      ) : (
        !mensaje && <p className="text-neutral-500">Cargando…</p>
      )}
      {mensaje && <p role="alert" className="text-sm text-amber-700">{mensaje}</p>}
    </div>
  )
}
