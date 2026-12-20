import { useState, type FormEvent } from 'react'
import { authService } from '../../../../../core/services/auth.service'

/** Formulario de entrada y de alta de cuenta. */
export function LoginForm() {
  const [registro, setRegistro] = useState(false)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function enviar(e: FormEvent) {
    e.preventDefault()
    setEnviando(true)
    setMensaje('')
    const error = registro
      ? await authService.registrar(email, password)
      : await authService.iniciarSesion(email, password)
    if (error) setMensaje(error)
    setEnviando(false)
  }

  const campo = 'w-full rounded-lg border border-neutral-300 px-3 py-2'
  return (
    <form onSubmit={enviar} className="w-full max-w-sm space-y-4 rounded-2xl border border-neutral-200 bg-white p-8">
      <div>
        <h1 className="text-2xl font-semibold text-green-900">RuralTracker</h1>
        <p className="mt-1 text-sm text-neutral-500">{registro ? 'Crea tu cuenta' : 'Entra en tu cuenta'}</p>
      </div>
      <input className={campo} type="email" placeholder="Email" autoComplete="email" required
        value={email} onChange={(e) => setEmail(e.target.value)} />
      <input className={campo} type="password" placeholder="Contraseña" required minLength={6}
        autoComplete={registro ? 'new-password' : 'current-password'}
        value={password} onChange={(e) => setPassword(e.target.value)} />
      {mensaje && <p role="alert" className="text-sm text-amber-700">{mensaje}</p>}
      <button disabled={enviando} className="w-full rounded-lg bg-green-900 py-2 text-white disabled:opacity-50">
        {registro ? 'Crear cuenta' : 'Entrar'}
      </button>
      <button type="button" onClick={() => { setRegistro(!registro); setMensaje('') }}
        className="w-full text-sm text-neutral-600 hover:underline">
        {registro ? 'Ya tengo cuenta' : 'No tengo cuenta'}
      </button>
    </form>
  )
}
