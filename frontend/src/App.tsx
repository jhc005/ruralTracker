import { useEffect, useState } from 'react'
import { Navigate, Route, Routes } from 'react-router'
import type { Session } from '@supabase/supabase-js'
import { supabase } from './lib/supabase'
import Layout from './components/Layout'
import Login from './pages/Login'
import Panel from './pages/Panel'
import Pendiente from './pages/Pendiente'

export default function App() {
  const [session, setSession] = useState<Session | null | undefined>(undefined)

  useEffect(() => {
    const { data } = supabase.auth.onAuthStateChange((_event, s) => setSession(s))
    return () => data.subscription.unsubscribe()
  }, [])

  if (session === undefined) return <p className="p-8 text-neutral-500">Cargando…</p>
  if (!session) return <Login />

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<Panel />} />
        <Route path="/propiedades" element={<Pendiente titulo="Propiedades" />} />
        <Route path="/reservas" element={<Pendiente titulo="Reservas" />} />
        <Route path="/gastos" element={<Pendiente titulo="Gastos" />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  )
}
