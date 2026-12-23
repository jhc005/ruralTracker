import { Navigate, useLocation } from 'react-router'
import { useSesion } from '../../core/services/useSesion'
import { LoginForm } from '../../modules/usuario/infrastructure/components/forms/LoginForm'

export function LoginPage() {
  const { autenticado } = useSesion()
  // La pantalla a la que se iba antes de tener que iniciar sesión
  const volver: string = useLocation().state?.volver ?? '/'
  if (autenticado) return <Navigate to={volver} replace />

  return (
    <div className="flex min-h-screen items-center justify-center bg-neutral-50 p-4">
      <LoginForm />
    </div>
  )
}
