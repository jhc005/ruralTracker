import { useSyncExternalStore } from 'react'
import { toastService } from '../../../core/services/toast.service'

/** Pinta los avisos de toastService en la esquina superior derecha. */
export function ToastHost() {
  const avisos = useSyncExternalStore(toastService.subscribe, toastService.obtenerAvisos)

  return (
    <div className="pointer-events-none fixed right-4 top-4 z-50 flex flex-col gap-2">
      {avisos.map((a) => (
        <div
          key={a.id}
          role={a.tipo === 'error' ? 'alert' : 'status'}
          className={`rounded-lg px-4 py-3 text-sm text-white shadow ${a.tipo === 'error' ? 'bg-red-700' : 'bg-green-800'}`}
        >
          {a.texto}
        </div>
      ))}
    </div>
  )
}
