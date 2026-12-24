import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router'
import { environment } from '../environments/environment'
import { RutaPrivada } from './core/guards/RutaPrivada'
import { Layout } from './shared/components/layout/Layout'
import { ToastHost } from './shared/components/toast/ToastHost'

// Cada pantalla se descarga solo cuando se visita
const LoginPage = lazy(() => import('./pages/login/LoginPage').then((m) => ({ default: m.LoginPage })))
const PermisoPage = lazy(() =>
  import('./pages/permiso/PermisoPage').then((m) => ({ default: m.PermisoPage })),
)
const PanelPage = lazy(() => import('./pages/panel/PanelPage').then((m) => ({ default: m.PanelPage })))
const PropiedadPage = lazy(() =>
  import('./pages/propiedad/PropiedadPage').then((m) => ({ default: m.PropiedadPage })),
)
const ReservaPage = lazy(() =>
  import('./pages/reserva/ReservaPage').then((m) => ({ default: m.ReservaPage })),
)
const GastoPage = lazy(() =>
  import('./pages/gasto/GastoPage').then((m) => ({ default: m.GastoPage })),
)

const EstadisticaPage = lazy(() =>
  import('./pages/estadistica/EstadisticaPage').then((m) => ({ default: m.EstadisticaPage })),
)

const CopiaPage = lazy(() => import('./pages/copia/CopiaPage').then((m) => ({ default: m.CopiaPage })))

export default function App() {
  return (
    <>
      <Suspense fallback={<p className="p-8 text-neutral-500">Cargando…</p>}>
        <Routes>
          {/* En modo local no hay inicio de sesión ni permisos para IA: van al Panel */}
          {!environment.modoLocal && <Route path="/login" element={<LoginPage />} />}
          <Route element={<RutaPrivada />}>
            {/* Dirección que se configura en Supabase (OAuth Server) */}
            {!environment.modoLocal && <Route path="/oauth/consent" element={<PermisoPage />} />}
            <Route element={<Layout />}>
              <Route path="/" element={<PanelPage />} />
              <Route path="/propiedades" element={<PropiedadPage />} />
              <Route path="/reservas" element={<ReservaPage />} />
              <Route path="/gastos" element={<GastoPage />} />
              <Route path="/estadisticas" element={<EstadisticaPage />} />
              {environment.modoLocal && <Route path="/copias" element={<CopiaPage />} />}
            </Route>
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Suspense>
      <ToastHost />
    </>
  )
}
