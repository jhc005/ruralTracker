import { createClient } from '@supabase/supabase-js'
import { environment } from '../../../environments/environment'

// El cliente de Supabase solo se usa aquí: el resto de la app pide la sesión a este servicio
// En modo local no se crea: no hay nube ni claves
const supabase = environment.modoLocal
  ? null!
  : createClient(import.meta.env.VITE_SUPABASE_URL, import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY)

/** Petición de una aplicación externa (p. ej. una IA) para usar la cuenta. */
export interface PeticionPermiso {
  /** Nombre que la aplicación dice tener. */
  aplicacion: string
  /** Dirección a la que se entrega el acceso. */
  destino: string
}

const sesionSupabase = {
  async iniciarSesion(email: string, password: string): Promise<string | null> {
    const { error } = await supabase.auth.signInWithPassword({ email, password })
    return error?.message ?? null
  },

  async registrar(email: string, password: string): Promise<string | null> {
    const { data, error } = await supabase.auth.signUp({
      email,
      password,
      options: { emailRedirectTo: window.location.origin },
    })
    if (error) return error.message
    return data.session ? null : 'Revisa tu correo para confirmar la cuenta.'
  },

  async cerrarSesion(): Promise<void> {
    await supabase.auth.signOut()
  },

  /** `volverA` trae la dirección a la que ir si el permiso ya estaba concedido. */
  async consultarPermiso(
    id: string,
  ): Promise<{ peticion?: PeticionPermiso; volverA?: string; error?: string }> {
    const { data, error } = await supabase.auth.oauth.getAuthorizationDetails(id)
    if (error) return { error: error.message }
    if (!('authorization_id' in data)) return { volverA: data.redirect_url }
    return { peticion: { aplicacion: data.client.name, destino: data.redirect_uri } }
  },

  /** Si va bien, Supabase devuelve el navegador a la aplicación que pidió el permiso. */
  async responderPermiso(id: string, permitir: boolean): Promise<string | null> {
    const { error } = permitir
      ? await supabase.auth.oauth.approveAuthorization(id)
      : await supabase.auth.oauth.denyAuthorization(id)
    return error?.message ?? null
  },

  /** Token que el backend valida. Lo añade apiClient a cada petición. */
  async obtenerToken(): Promise<string | null> {
    const { data } = await supabase.auth.getSession()
    return data.session?.access_token ?? null
  },

  /** Avisa de si hay sesión, ahora y en cada cambio. Devuelve la función para dejar de escuchar. */
  alCambiarSesion(callback: (autenticado: boolean) => void): () => void {
    const { data } = supabase.auth.onAuthStateChange((_evento, sesion) => callback(!!sesion))
    return () => data.subscription.unsubscribe()
  },
}

const NO_DISPONIBLE = 'No disponible en la versión local.'

/** Modo local: el único propietario está siempre dentro y no hay token que enviar. */
const sesionLocal: typeof sesionSupabase = {
  iniciarSesion: async () => NO_DISPONIBLE,
  registrar: async () => NO_DISPONIBLE,
  cerrarSesion: async () => {},
  consultarPermiso: async () => ({ error: NO_DISPONIBLE }),
  responderPermiso: async () => NO_DISPONIBLE,
  obtenerToken: async () => null,
  alCambiarSesion: (callback) => {
    callback(true)
    return () => {}
  },
}

/** Sesión del usuario. Cada método devuelve el texto del error, o null si todo ha ido bien. */
export const authService = environment.modoLocal ? sesionLocal : sesionSupabase
