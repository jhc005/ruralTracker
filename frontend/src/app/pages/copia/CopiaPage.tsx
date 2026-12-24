import { CopiaSeguridad } from '../../modules/copia/infrastructure/components/CopiaSeguridad'

export function CopiaPage() {
  return (
    <>
      <h2 className="mb-6 text-2xl font-semibold">Copias de seguridad</h2>
      <CopiaSeguridad />
    </>
  )
}
