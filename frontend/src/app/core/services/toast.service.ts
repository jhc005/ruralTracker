export interface Aviso {
  id: number
  tipo: 'ok' | 'error'
  texto: string
}

const DURACION_MS = 3500
let avisos: Aviso[] = []
let siguienteId = 1
const oyentes = new Set<() => void>()

function cambiar(nuevos: Aviso[]) {
  avisos = nuevos
  oyentes.forEach((avisar) => avisar())
}

function mostrar(tipo: Aviso['tipo'], texto: string) {
  if (avisos.some((a) => a.texto === texto)) return // sin avisos repetidos
  const id = siguienteId++
  cambiar([...avisos, { id, tipo, texto }])
  setTimeout(() => cambiar(avisos.filter((a) => a.id !== id)), DURACION_MS)
}

/** Avisos al usuario. Los pinta ToastHost (shared/components/toast). */
export const toastService = {
  success: (texto: string) => mostrar('ok', texto),
  error: (texto: string) => mostrar('error', texto),

  // Para useSyncExternalStore
  subscribe(oyente: () => void) {
    oyentes.add(oyente)
    return () => {
      oyentes.delete(oyente)
    }
  },
  obtenerAvisos: () => avisos,
}
