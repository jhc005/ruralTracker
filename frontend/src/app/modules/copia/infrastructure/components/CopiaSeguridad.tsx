import { useCallback, useEffect, useRef, useState } from 'react'
import { toastService } from '../../../../core/services/toast.service'
import { copiaService } from '../../application/copia.service'
import type { EstadoCopia } from '../../domain/copia'

/** Guardar y recuperar la copia de seguridad (solo versión local). */
export function CopiaSeguridad() {
  const [estado, setEstado] = useState<EstadoCopia | null>(null)
  const [archivo, setArchivo] = useState<File | null>(null)
  const [ocupado, setOcupado] = useState(false)
  const selector = useRef<HTMLInputElement>(null)

  const cargar = useCallback(() => {
    copiaService.estado().then(setEstado).catch(() => {})
  }, [])
  useEffect(cargar, [cargar])

  async function guardar() {
    setOcupado(true)
    try {
      const { nombre, contenido } = await copiaService.crear()
      const enlace = document.createElement('a')
      enlace.href = URL.createObjectURL(contenido)
      enlace.download = nombre
      enlace.click()
      URL.revokeObjectURL(enlace.href)
      toastService.success('Copia guardada en tu carpeta de descargas.')
      cargar()
    } catch {
      // apiClient ya ha avisado
    } finally {
      setOcupado(false)
    }
  }

  function descartar() {
    setArchivo(null)
    if (selector.current) selector.current.value = ''
  }

  async function restaurar(copia: File) {
    setOcupado(true)
    try {
      await copiaService.restaurar(copia)
      toastService.success('Datos recuperados.')
      descartar()
    } catch {
      // apiClient ya ha avisado
    } finally {
      setOcupado(false)
    }
  }

  return (
    <div className="flex max-w-2xl flex-col gap-4">
      <section className="rounded-xl border border-neutral-200 bg-white p-6">
        <h3 className="mb-2 font-semibold">Guardar una copia</h3>
        <p className="mb-1 text-neutral-600">
          {!estado
            ? 'Consultando la última copia…'
            : estado.ultimaCopia
              ? `Última copia: ${new Date(estado.ultimaCopia).toLocaleString('es-ES', { dateStyle: 'long', timeStyle: 'short' })}`
              : 'Todavía no has hecho ninguna copia.'}
        </p>
        <p className="mb-4 text-sm text-neutral-500">
          Se guarda en tu carpeta de descargas. Pásala a un USB o a otro disco: si se queda solo en
          este ordenador y se estropea, se pierde con él. Contiene datos de tus huéspedes.
        </p>
        <button
          onClick={guardar}
          disabled={ocupado}
          className="cursor-pointer rounded-lg bg-green-800 px-4 py-2 text-white hover:bg-green-900 disabled:opacity-50"
        >
          Guardar copia de seguridad
        </button>
      </section>

      <section className="rounded-xl border border-neutral-200 bg-white p-6">
        <h3 className="mb-2 font-semibold">Recuperar una copia</h3>
        <p className="mb-4 text-sm text-neutral-500">
          Elige un archivo «ruraltracker-copia-….zip» guardado antes.
        </p>
        <input
          ref={selector}
          type="file"
          accept=".zip"
          disabled={ocupado}
          onChange={(e) => setArchivo(e.target.files?.[0] ?? null)}
          className="block cursor-pointer text-sm file:mr-3 file:cursor-pointer file:rounded-lg file:border file:border-neutral-300 file:bg-white file:px-3 file:py-2"
        />
        {archivo && (
          <div className="mt-4">
            <p className="mb-3">
              Se sustituirán <strong>todos los datos actuales</strong> por los de «{archivo.name}».
              Lo apuntado después de esa copia desaparecerá. ¿Continuar?
            </p>
            <div className="flex gap-2">
              <button
                onClick={() => restaurar(archivo)}
                disabled={ocupado}
                className="cursor-pointer rounded-lg border border-red-700 px-4 py-2 text-red-700 hover:bg-red-700 hover:text-white disabled:opacity-50"
              >
                Sí, recuperar
              </button>
              <button
                onClick={descartar}
                disabled={ocupado}
                className="cursor-pointer rounded-lg border border-neutral-300 px-4 py-2 hover:bg-neutral-800 hover:text-white disabled:opacity-50"
              >
                Cancelar
              </button>
            </div>
          </div>
        )}
      </section>
    </div>
  )
}
