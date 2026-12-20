/** Marcador de las secciones que aún no existen. */
export function PendientePage({ titulo }: { titulo: string }) {
  return (
    <>
      <h2 className="text-2xl font-semibold">{titulo}</h2>
      <p className="mt-2 text-neutral-500">Pendiente de desarrollar.</p>
    </>
  )
}
