import { useEffect, useState } from 'react'
import { api } from '../lib/api'

type Usuario = { id: string; email: string; nombre: string | null }

export default function Panel() {
  const [estado, setEstado] = useState('Conectando con el backend…')

  useEffect(() => {
    api<Usuario>('/me')
      .then((u) => setEstado(`Backend conectado como ${u.email}`))
      .catch((e: Error) => setEstado(`No se ha podido conectar con el backend (${e.message})`))
  }, [])

  const tarjeta = 'rounded-xl border border-neutral-200 bg-white p-5'
  return (
    <>
      <h2 className="text-2xl font-semibold">Panel</h2>
      <p className="mt-1 text-sm text-neutral-500">{estado}</p>
      <div className="mt-6 grid gap-4 lg:grid-cols-3">
        <section className={`${tarjeta} min-h-80 lg:col-span-2 lg:row-span-3`}>
          <h3 className="font-medium">Calendario de reservas</h3>
        </section>
        {['Facturación', 'Gastos', 'Beneficio'].map((t) => (
          <section key={t} className={tarjeta}>
            <h3 className="text-sm text-neutral-500">{t}</h3>
            <p className="mt-2 text-3xl font-semibold">— €</p>
          </section>
        ))}
      </div>
    </>
  )
}
