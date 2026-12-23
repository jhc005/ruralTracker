import { Navigate, Outlet, useLocation } from 'react-router'
import { useSesion } from '../services/useSesion'

/** Protege las rutas que cuelgan de ella: sin sesión, manda a /login. */
export function RutaPrivada() {
  const { cargando, autenticado } = useSesion()
  const { pathname, search } = useLocation()

  if (cargando) return <p className="p-8 text-neutral-500">Cargando…</p>
  return autenticado ? <Outlet /> : <Navigate to="/login" replace state={{ volver: pathname + search }} />
}
