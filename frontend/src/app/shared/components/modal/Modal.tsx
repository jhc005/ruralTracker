import { useEffect, type ReactNode } from 'react'

interface Props {
  onCerrar: () => void
  children: ReactNode
  /** Clases de ancho máximo, p. ej. `max-w-3xl`. */
  ancho?: string
}

/** Ventana encima de la pantalla. Se cierra con Escape o pulsando fuera. */
export function Modal({ onCerrar, children, ancho = 'max-w-lg' }: Props) {
  useEffect(() => {
    const alTeclear = (e: KeyboardEvent) => e.key === 'Escape' && onCerrar()
    window.addEventListener('keydown', alTeclear)
    return () => window.removeEventListener('keydown', alTeclear)
  }, [onCerrar])

  return (
    <div className="fixed inset-0 z-40 flex items-start justify-center overflow-y-auto bg-black/40 p-4"
      onMouseDown={(e) => e.target === e.currentTarget && onCerrar()}>
      <div role="dialog" className={`my-8 w-full ${ancho} rounded-2xl bg-white p-6`}>{children}</div>
    </div>
  )
}
