import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router'
import { RutaPrivada } from './core/guards/RutaPrivada'
import { Layout } from './shared/components/layout/Layout'
import { ToastHost } from './shared/components/toast/ToastHost'

// Cada pantalla se descarga solo cuando se visita
const LoginPage = lazy(() => import('./pages/login/LoginPage').then((m) => ({ default: m.LoginPage })))
const PanelPage = lazy(() => import('./pages/panel/PanelPage').then((m) => ({ default: m.PanelPage })))
const PendientePage = lazy(() =>
  import('./pages/pendiente/PendientePage').then((m) => ({ default: m.PendientePage })),
)

export default function App() {
  return (
    <>
      <Suspense fallback={<p className="p-8 text-neutral-500">Cargando…</p>}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route element={<RutaPrivada />}>
            <Route element={<Layout />}>
              <Route path="/" element={<PanelPage />} />
              <Route path="/propiedades" element={<PendientePage titulo="Propiedades" />} />
              <Route path="/reservas" element={<PendientePage titulo="Reservas" />} />
              <Route path="/gastos" element={<PendientePage titulo="Gastos" />} />
            </Route>
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Suspense>
      <ToastHost />
    </>
  )
}
