import { useEffect, useState } from 'react'
import { environment } from '../../../../../environments/environment'
import { usuarioService } from '../../application/usuario.service'

/** Línea que indica si el backend responde y con qué cuenta. */
export function UsuarioEstado() {
  const [estado, setEstado] = useState('Conectando con el backend…')

  useEffect(() => {
    usuarioService
      .obtenerActual()
      .then((u) => setEstado(`Backend conectado como ${u.email}`))
      .catch((e: Error) => setEstado(`No se ha podido conectar con el backend (${e.message})`))
  }, [])

  // En local no hay cuentas: la línea solo aporta si algo falla
  if (environment.modoLocal && estado.startsWith('Backend conectado')) return null
  return <p className="mt-1 text-sm text-neutral-500">{estado}</p>
}
