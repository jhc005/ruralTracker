import { supabase } from './supabase'

/** Llama al backend añadiendo el token de la sesión actual. */
export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const { data } = await supabase.auth.getSession()
  const headers = new Headers(init.headers)
  if (data.session) headers.set('Authorization', `Bearer ${data.session.access_token}`)

  const res = await fetch(`/api${path}`, { ...init, headers })
  if (!res.ok) throw new Error(`Error ${res.status}`)
  return res.json() as Promise<T>
}
