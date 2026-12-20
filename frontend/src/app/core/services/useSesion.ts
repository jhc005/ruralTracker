import { useEffect, useState } from 'react'
import { authService } from './auth.service'

/** Estado de la sesión para los componentes: `cargando` hasta saber si hay sesión. */
export function useSesion() {
  const [estado, setEstado] = useState({ cargando: true, autenticado: false })

  useEffect(
    () => authService.alCambiarSesion((autenticado) => setEstado({ cargando: false, autenticado })),
    [],
  )

  return estado
}
