import { Navigate, useSearchParams } from 'react-router'
import { PermisoForm } from '../../modules/usuario/infrastructure/components/forms/PermisoForm'

export function PermisoPage() {
  const [parametros] = useSearchParams()
  const id = parametros.get('authorization_id')
  if (!id) return <Navigate to="/" replace />

  return (
    <div className="flex min-h-screen items-center justify-center bg-neutral-50 p-4">
      <PermisoForm id={id} />
    </div>
  )
}
