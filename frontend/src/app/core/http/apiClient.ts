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
async function peticion<T>(metodo: string, ruta: string, cuerpo?: unknown): Promise<T> {
  const cabeceras = new Headers()
  const token = await authService.obtenerToken()
  if (token) cabeceras.set('Authorization', `Bearer ${token}`)
  if (cuerpo !== undefined) cabeceras.set('Content-Type', 'application/json')

  let respuesta: Response
  try {
    respuesta = await fetch(`${environment.apiUrl}${ruta}`, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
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

  if (respuesta.status === 204) return undefined as T
  return (await respuesta.json()) as T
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
}
