import { CalendarioReservas } from '../../modules/reserva/infrastructure/components/calendario/CalendarioReservas'
import { UsuarioEstado } from '../../modules/usuario/infrastructure/components/UsuarioEstado'

const tarjeta = 'rounded-xl border border-neutral-200 bg-white p-5'

export function PanelPage() {
  return (
    <>
      <h2 className="text-2xl font-semibold">Panel</h2>
      <UsuarioEstado />
      <div className="mt-6 grid gap-4 lg:grid-cols-3">
        <section className={`${tarjeta} min-h-80 lg:col-span-2 lg:row-span-3`}>
          <CalendarioReservas />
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
