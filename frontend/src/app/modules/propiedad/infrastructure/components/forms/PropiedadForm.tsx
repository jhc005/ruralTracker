import { useState, type FormEvent } from 'react'
import { toastService } from '../../../../../core/services/toast.service'
import { propiedadService } from '../../../application/propiedad.service'
import type { Propiedad, PropiedadRequest } from '../../../domain/propiedad'

interface Props {
  /** Casa a editar; si no se indica, el formulario crea una nueva. */
  propiedad?: Propiedad
  onGuardada: () => void
  onCancelar: () => void
}

// Un campo vacío se envía como "no indicado" para que el backend lo guarde sin valor
const opcional = (texto: string) => texto.trim() || undefined

export function PropiedadForm({ propiedad, onGuardada, onCancelar }: Props) {
  const [nombre, setNombre] = useState(propiedad?.nombre ?? '')
  const [direccion, setDireccion] = useState(propiedad?.direccion ?? '')
  const [localidad, setLocalidad] = useState(propiedad?.localidad ?? '')
  const [provincia, setProvincia] = useState(propiedad?.provincia ?? '')
  const [capacidad, setCapacidad] = useState(String(propiedad?.capacidad ?? 2))
  const [registroTurismo, setRegistroTurismo] = useState(propiedad?.registroTurismo ?? '')
  const [activa, setActiva] = useState(propiedad?.activa ?? true)
  const [guardando, setGuardando] = useState(false)

  async function enviar(e: FormEvent) {
    e.preventDefault()
    const datos: PropiedadRequest = {
      nombre: nombre.trim(),
      direccion: opcional(direccion),
      localidad: opcional(localidad),
      provincia: opcional(provincia),
      capacidad: Number(capacidad),
      registroTurismo: opcional(registroTurismo),
      activa,
    }
    setGuardando(true)
    try {
      if (propiedad) await propiedadService.update(propiedad.id, datos)
      else await propiedadService.create(datos)
      toastService.success('Casa guardada correctamente.')
      onGuardada()
    } catch {
      // apiClient ya ha avisado del error; solo hay que dejar volver a intentarlo
      setGuardando(false)
    }
  }

  const campo = 'mt-1 w-full rounded-lg border border-neutral-300 px-3 py-2'
  const etiqueta = 'block text-sm text-neutral-600'
  return (
    <form onSubmit={enviar} className="space-y-4">
      <h3 className="text-lg font-semibold">{propiedad ? 'Editar casa' : 'Nueva casa'}</h3>

      <label className={etiqueta}>
        Nombre
        <input className={campo} required value={nombre} onChange={(e) => setNombre(e.target.value)} />
      </label>
      <label className={etiqueta}>
        Dirección
        <input className={campo} value={direccion} onChange={(e) => setDireccion(e.target.value)} />
      </label>
      <div className="grid grid-cols-2 gap-4">
        <label className={etiqueta}>
          Localidad
          <input className={campo} value={localidad} onChange={(e) => setLocalidad(e.target.value)} />
        </label>
        <label className={etiqueta}>
          Provincia
          <input className={campo} value={provincia} onChange={(e) => setProvincia(e.target.value)} />
        </label>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <label className={etiqueta}>
          Capacidad (personas)
          <input className={campo} type="number" min={1} required value={capacidad}
            onChange={(e) => setCapacidad(e.target.value)} />
        </label>
        <label className={etiqueta}>
          Registro de turismo
          <input className={campo} value={registroTurismo} onChange={(e) => setRegistroTurismo(e.target.value)} />
        </label>
      </div>
      <label className="flex items-center gap-2 text-sm text-neutral-600">
        <input type="checkbox" checked={activa} onChange={(e) => setActiva(e.target.checked)} />
        Casa activa (se puede reservar)
      </label>

      <div className="flex justify-end gap-2 pt-2">
        <button type="button" onClick={onCancelar} className="rounded-lg px-4 py-2 hover:bg-neutral-100">
          Cancelar
        </button>
        <button disabled={guardando} className="rounded-lg bg-green-900 px-4 py-2 text-white disabled:opacity-50">
          {guardando ? 'Guardando…' : 'Guardar'}
        </button>
      </div>
    </form>
  )
}
