import { environment } from '../../../environments/environment'
import { authService } from '../services/auth.service'
import { toastService } from '../services/toast.service'

/** Error de una llamada al backend. `status` 0 significa que no hubo respuesta. */
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

/**
 * Único punto de salida hacia el backend (hace de interceptor):
 *  - añade el token de la sesión a cada petición,
 *  - convierte los fallos HTTP en avisos para el usuario,
 *  - y vuelve a lanzar el error para que quien llama quite su "cargando".
 */
async function enviar(metodo: string, ruta: string, cuerpo?: BodyInit, tipo?: string): Promise<Response> {
  const cabeceras = new Headers()
  const token = await authService.obtenerToken()
  if (token) cabeceras.set('Authorization', `Bearer ${token}`)
  if (tipo) cabeceras.set('Content-Type', tipo)

  let respuesta: Response
  try {
    respuesta = await fetch(`${environment.apiUrl}${ruta}`, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo,
    })
  } catch {
    toastService.error('No se puede conectar con el servidor.')
    throw new ApiError(0, 'Sin conexión con el servidor')
  }

  if (!respuesta.ok) {
    const mensaje = await mensajeDeError(respuesta)
    if (respuesta.status === 401) {
      toastService.error('Sesión expirada. Inicia sesión de nuevo.')
      await authService.cerrarSesion()
    } else if (respuesta.status === 403) {
      toastService.error('No tienes permisos para esta acción.')
    } else {
      toastService.error(mensaje)
    }
    throw new ApiError(respuesta.status, mensaje)
  }

  return respuesta
}

async function peticion<T>(metodo: string, ruta: string, cuerpo?: unknown): Promise<T> {
  const respuesta =
    cuerpo === undefined
      ? await enviar(metodo, ruta)
      : await enviar(metodo, ruta, JSON.stringify(cuerpo), 'application/json')
  if (respuesta.status === 204) return undefined as T
  return (await respuesta.json()) as T
}

/** Pide un archivo. El nombre es el que propone el backend. */
async function descargar(ruta: string): Promise<{ nombre: string; contenido: Blob }> {
  const respuesta = await enviar('POST', ruta)
  const nombre = respuesta.headers.get('Content-Disposition')?.match(/filename="?([^";]+)/)?.[1]
  return { nombre: nombre ?? 'archivo', contenido: await respuesta.blob() }
}

async function mensajeDeError(respuesta: Response): Promise<string> {
  try {
    const datos = await respuesta.json()
    return datos.message ?? datos.error ?? 'Ha ocurrido un error inesperado'
  } catch {
    return 'Ha ocurrido un error inesperado'
  }
}

export const apiClient = {
  get: <T>(ruta: string) => peticion<T>('GET', ruta),
  post: <T>(ruta: string, cuerpo: unknown) => peticion<T>('POST', ruta, cuerpo),
  put: <T>(ruta: string, cuerpo: unknown) => peticion<T>('PUT', ruta, cuerpo),
  delete: <T = void>(ruta: string) => peticion<T>('DELETE', ruta),
  descargar,
  subir: async (ruta: string, archivo: Blob, tipo: string) => {
    await enviar('POST', ruta, archivo, tipo)
  },
}
