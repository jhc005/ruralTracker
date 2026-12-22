import type { ReactNode } from 'react'

export function Tarjeta({ titulo, nota, children }: { titulo: string; nota?: string; children: ReactNode }) {
  return (
    <section className="min-w-0 rounded-xl border border-neutral-200 bg-white p-5">
      <h3 className="font-medium">{titulo}</h3>
      {nota && <p className="text-xs text-neutral-500">{nota}</p>}
      <div className="mt-3">{children}</div>
    </section>
  )
}
