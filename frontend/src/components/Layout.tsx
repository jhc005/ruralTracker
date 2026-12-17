import { NavLink, Outlet } from 'react-router'
import { supabase } from '../lib/supabase'

const enlaces = [
  ['/', 'Panel'],
  ['/propiedades', 'Propiedades'],
  ['/reservas', 'Reservas'],
  ['/gastos', 'Gastos'],
]

export default function Layout() {
  return (
    <div className="flex min-h-screen bg-neutral-50 text-neutral-900">
      <aside className="flex w-56 flex-col bg-green-900 p-4 text-white">
        <h1 className="mb-8 px-3 text-xl font-semibold">RuralTracker</h1>
        <nav className="flex flex-1 flex-col gap-1">
          {enlaces.map(([to, texto]) => (
            <NavLink
              key={to}
              to={to}
              end
              className={({ isActive }) =>
                `rounded-lg px-3 py-2 ${isActive ? 'bg-white/15' : 'hover:bg-white/10'}`
              }
            >
              {texto}
            </NavLink>
          ))}
        </nav>
        <button
          onClick={() => supabase.auth.signOut()}
          className="rounded-lg px-3 py-2 text-left hover:bg-white/10"
        >
          Cerrar sesión
        </button>
      </aside>
      <main className="flex-1 p-8">
        <Outlet />
      </main>
    </div>
  )
}
