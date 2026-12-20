import { createClient } from '@supabase/supabase-js'

// El cliente de Supabase solo se usa aquí: el resto de la app pide la sesión a este servicio
const supabase = createClient(
  import.meta.env.VITE_SUPABASE_URL,
  import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY,
)

/** Sesión del usuario. Cada método devuelve el texto del error, o null si todo ha ido bien. */
export const authService = {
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
