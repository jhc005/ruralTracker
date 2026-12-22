import { useEffect, useRef, useState, type FormEvent } from 'react'
import { toastService } from '../../../../../core/services/toast.service'
import { nochesEntre } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import type { Huesped, HuespedRequest } from '../../../../huesped/domain/huesped'
import { HuespedCampos } from '../../../../huesped/infrastructure/components/HuespedCampos'
import { PagosReserva } from '../../../../pago/infrastructure/components/PagosReserva'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { reservaService } from '../../../application/reserva.service'
import {
  ESTADOS, ORIGENES, type EstadoReserva, type Origen, type Reserva, type ReservaRequest, type TipoReserva,
} from '../../../domain/reserva'

interface Props {
  /** Reserva a editar; si no se indica, la ficha crea una nueva con los datos de `inicial`. */
  reservaId?: string
  inicial?: { propiedadId?: string; fechaEntrada: string; fechaSalida: string }
  propiedades: Propiedad[]
  onGuardada: () => void
  onCerrar: () => void
}

// Todos los campos del formulario son texto; se convierten al enviar
interface Ficha {
  propiedadId: string
  origen: Origen | ''
  tipo: TipoReserva
  estado: EstadoReserva
  fechaEntrada: string
  fechaSalida: string
  numAdultos: string
  numNinos: string
  precioNoche: string
  suplemento: string
  importeTotal: string
  comision: string
  fianza: string
  fechaMensajePago: string
  comoNosConocio: string
  recomendado: boolean
  notas: string
}

const texto = (n: number | null | undefined) => (n == null ? '' : String(n))
const numero = (s: string) => (s.trim() === '' ? undefined : Number(s))
const opcional = (s: string) => s.trim() || undefined
const hayDatos = (h: HuespedRequest) => Object.values(h).some((v) => (v ?? '').trim() !== '')

function fichaVacia(inicial: Props['inicial'], propiedades: Propiedad[]): Ficha {
  return {
    propiedadId: inicial?.propiedadId ?? propiedades[0]?.id ?? '',
    origen: '', tipo: 'RESERVA', estado: 'CONFIRMADA',
    fechaEntrada: inicial?.fechaEntrada ?? '', fechaSalida: inicial?.fechaSalida ?? '',
    numAdultos: '', numNinos: '', precioNoche: '', suplemento: '', importeTotal: '', comision: '',
    fianza: '', fechaMensajePago: '', comoNosConocio: '', recomendado: false, notas: '',
  }
}

function fichaDe(r: Reserva): Ficha {
  return {
    propiedadId: r.propiedadId, origen: r.origen ?? '', tipo: r.tipo, estado: r.estado,
    fechaEntrada: r.fechaEntrada, fechaSalida: r.fechaSalida,
    numAdultos: texto(r.numAdultos), numNinos: texto(r.numNinos), precioNoche: texto(r.precioNoche),
    suplemento: r.suplemento ? texto(r.suplemento) : '', importeTotal: texto(r.importeTotal),
    comision: r.comision ? texto(r.comision) : '', fianza: texto(r.fianza),
    fechaMensajePago: r.fechaMensajePago ?? '', comoNosConocio: r.comoNosConocio ?? '',
    recomendado: r.recomendado, notas: r.notas ?? '',
  }
}

const huespedDe = (h: Huesped | null): HuespedRequest => ({
  nombre: h?.nombre ?? '', dni: h?.dni ?? '', email: h?.email ?? '', telefono: h?.telefono ?? '',
  localidad: h?.localidad ?? '', provincia: h?.provincia ?? '', pais: h?.pais ?? '',
})

/** Ficha de cliente: datos de la estancia, del huésped y sus cobros. Solo casa y fechas son obligatorias. */
export function ReservaForm({ reservaId, inicial, propiedades, onGuardada, onCerrar }: Props) {
  const [reserva, setReserva] = useState<Reserva | null>(null)
  const [cargando, setCargando] = useState(!!reservaId)
  const [f, setF] = useState<Ficha>(() => fichaVacia(inicial, propiedades))
  const [huespedId, setHuespedId] = useState<string | null>(null)
  const [huesped, setHuesped] = useState<HuespedRequest>(huespedDe(null))
  const [editandoHuesped, setEditandoHuesped] = useState(false)
  const [guardando, setGuardando] = useState(false)
  const [confirmarBorrado, setConfirmarBorrado] = useState(false)
  // Si cambia la función de cerrar no hay que volver a pedir la ficha (se perdería lo escrito)
  const cerrar = useRef(onCerrar)
  cerrar.current = onCerrar

  useEffect(() => {
    if (!reservaId) return
    reservaService.findById(reservaId)
      .then((r) => {
        setReserva(r)
        setF(fichaDe(r))
        setHuespedId(r.huesped?.id ?? null)
        setHuesped(huespedDe(r.huesped))
      })
      .catch(() => cerrar.current())
      .finally(() => setCargando(false))
  }, [reservaId])

  // Tras añadir o quitar un cobro se recalculan cobrado y resto sin tocar lo que se está editando
  function recargarCalculos() {
    if (reservaId) reservaService.findById(reservaId).then(setReserva).catch(() => undefined)
  }

  const poner = <K extends keyof Ficha>(campo: K, valor: Ficha[K]) => setF((anterior) => ({ ...anterior, [campo]: valor }))

  async function guardar(e: FormEvent) {
    e.preventDefault()
    if (reserva?.huesped && huespedId === null && !hayDatos(huesped)) {
      toastService.error('Escribe los datos de la otra persona, o cancela el cambio de huésped.')
      return
    }
    const datos: ReservaRequest = {
      propiedadId: f.propiedadId,
      origen: f.origen || undefined, tipo: f.tipo, estado: f.estado,
      fechaEntrada: f.fechaEntrada, fechaSalida: f.fechaSalida,
      numAdultos: numero(f.numAdultos), numNinos: numero(f.numNinos),
      precioNoche: numero(f.precioNoche), suplemento: numero(f.suplemento),
      importeTotal: numero(f.importeTotal), comision: numero(f.comision), fianza: numero(f.fianza),
      fechaMensajePago: opcional(f.fechaMensajePago), comoNosConocio: opcional(f.comoNosConocio),
      recomendado: f.recomendado, notas: opcional(f.notas),
    }
    // Un huésped existente solo se modifica si se ha pedido editarlo; si no, solo se enlaza
    if (huespedId) {
      datos.huespedId = huespedId
      if (editandoHuesped) datos.huesped = huesped
    } else if (hayDatos(huesped)) {
      datos.huesped = huesped
    }

    setGuardando(true)
    try {
      if (reservaId) await reservaService.update(reservaId, datos)
      else await reservaService.create(datos)
      toastService.success('Reserva guardada correctamente.')
      onGuardada()
    } catch {
      setGuardando(false) // apiClient ya ha avisado (p. ej. fechas que se solapan)
    }
  }

  async function eliminar() {
    if (!reservaId) return
    try {
      await reservaService.delete(reservaId)
      toastService.success('Reserva eliminada.')
      onGuardada()
    } catch {
      setConfirmarBorrado(false)
    }
  }

  function elegirHuesped(h: Huesped) {
    setHuespedId(h.id)
    setHuesped(huespedDe(h))
    setEditandoHuesped(false)
  }

  function otraPersona() {
    setHuespedId(null)
    setHuesped(huespedDe(null))
    setEditandoHuesped(false)
  }

  // Resumen en vivo mientras se escribe; lo cobrado viene del backend
  const noches = nochesEntre(f.fechaEntrada, f.fechaSalida)
  const total = numero(f.importeTotal) ?? (numero(f.precioNoche) == null ? null : numero(f.precioNoche)! * noches + (numero(f.suplemento) ?? 0))
  const cobrado = reserva?.totalPagado ?? 0
  const resto = total == null ? null : Math.max(total - cobrado, 0)

  if (cargando) return <p className="text-neutral-500">Cargando ficha…</p>

  const campo = 'mt-1 w-full rounded-lg border border-neutral-300 px-3 py-2'
  const etiqueta = 'block text-sm text-neutral-600'
  return (
    <form onSubmit={guardar} className="space-y-6">
      <div className="flex items-start justify-between">
        <h3 className="text-lg font-semibold">{reservaId ? 'Ficha de reserva' : 'Nueva reserva'}</h3>
        {reserva?.repite && <span className="rounded-full bg-green-100 px-2 py-0.5 text-xs text-green-900">Repite</span>}
      </div>

      <fieldset className="grid grid-cols-2 gap-3 md:grid-cols-3">
        <label className={`${etiqueta} md:col-span-3`}>
          Casa
          <select className={campo} required value={f.propiedadId} onChange={(e) => poner('propiedadId', e.target.value)}>
            {propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
          </select>
        </label>
        <label className={etiqueta}>
          Entrada
          <input className={campo} type="date" required value={f.fechaEntrada} onChange={(e) => poner('fechaEntrada', e.target.value)} />
        </label>
        <label className={etiqueta}>
          Salida
          <input className={campo} type="date" required value={f.fechaSalida} onChange={(e) => poner('fechaSalida', e.target.value)} />
        </label>
        <p className="self-end pb-2 text-sm text-neutral-600">{noches} {noches === 1 ? 'noche' : 'noches'}</p>
        <label className={etiqueta}>
          Portal
          <select className={campo} value={f.origen} onChange={(e) => poner('origen', e.target.value as Origen | '')}>
            <option value="">Sin indicar</option>
            {Object.entries(ORIGENES).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
          </select>
        </label>
        <label className={etiqueta}>
          Estado
          <select className={campo} value={f.estado} onChange={(e) => poner('estado', e.target.value as EstadoReserva)}>
            {Object.entries(ESTADOS).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
          </select>
        </label>
        <label className={etiqueta}>
          Tipo
          <select className={campo} value={f.tipo} onChange={(e) => poner('tipo', e.target.value as TipoReserva)}>
            <option value="RESERVA">Reserva</option>
            <option value="BLOQUEO">Bloqueo de fechas</option>
          </select>
        </label>
      </fieldset>

      <HuespedCampos valor={huesped} onCambio={setHuesped} huespedId={huespedId} editando={editandoHuesped}
        onElegir={elegirHuesped} onOtraPersona={otraPersona} onEditar={() => setEditandoHuesped(true)} />

      <fieldset className="grid grid-cols-2 gap-3 md:grid-cols-4">
        <legend className="mb-1 font-medium">Estancia y precio</legend>
        <label className={etiqueta}>Adultos
          <input className={campo} type="number" min="0" value={f.numAdultos} onChange={(e) => poner('numAdultos', e.target.value)} /></label>
        <label className={etiqueta}>Niños
          <input className={campo} type="number" min="0" value={f.numNinos} onChange={(e) => poner('numNinos', e.target.value)} /></label>
        <label className={etiqueta}>Precio por noche (€)
          <input className={campo} type="number" min="0" step="0.01" value={f.precioNoche} onChange={(e) => poner('precioNoche', e.target.value)} /></label>
        <label className={etiqueta}>Suplemento (€)
          <input className={campo} type="number" min="0" step="0.01" value={f.suplemento} onChange={(e) => poner('suplemento', e.target.value)} /></label>
        <label className={etiqueta}>Total fijado (€)
          <input className={campo} type="number" min="0" step="0.01" placeholder="Si se deja vacío, se calcula"
            value={f.importeTotal} onChange={(e) => poner('importeTotal', e.target.value)} /></label>
        <label className={etiqueta}>Comisión del portal (€)
          <input className={campo} type="number" min="0" step="0.01" value={f.comision} onChange={(e) => poner('comision', e.target.value)} /></label>
        <label className={etiqueta}>Fianza pedida (€)
          <input className={campo} type="number" min="0" step="0.01" value={f.fianza} onChange={(e) => poner('fianza', e.target.value)} /></label>
        <label className={etiqueta}>Mensaje de pago enviado
          <input className={campo} type="date" value={f.fechaMensajePago} onChange={(e) => poner('fechaMensajePago', e.target.value)} /></label>
      </fieldset>

      <fieldset className="grid grid-cols-2 gap-3">
        <label className={etiqueta}>Cómo nos conoció
          <input className={campo} placeholder="Google, Instagram, boca a boca…" value={f.comoNosConocio}
            onChange={(e) => poner('comoNosConocio', e.target.value)} /></label>
        <label className="flex items-end gap-2 pb-2 text-sm text-neutral-600">
          <input type="checkbox" checked={f.recomendado} onChange={(e) => poner('recomendado', e.target.checked)} />
          Recomendado
        </label>
        <label className={`${etiqueta} col-span-2`}>Observaciones
          <textarea className={campo} rows={3} value={f.notas} onChange={(e) => poner('notas', e.target.value)} /></label>
      </fieldset>

      <section className="grid grid-cols-2 gap-3 rounded-xl bg-neutral-50 p-4 text-sm md:grid-cols-4">
        <p><span className="block text-neutral-500">Total</span><strong>{formatoEuros(total)}</strong></p>
        <p><span className="block text-neutral-500">Cobrado</span><strong>{formatoEuros(cobrado)}</strong></p>
        <p><span className="block text-neutral-500">Resto por pagar</span><strong>{formatoEuros(resto)}</strong></p>
        <p><span className="block text-neutral-500">Estado de pago</span>
          <strong>{total != null && cobrado >= total ? 'Pagada' : 'Pendiente'}</strong></p>
        {reserva && reserva.fianzaRetenida > 0 && (
          <p className="col-span-2 text-neutral-600">Fianza retenida: <strong>{formatoEuros(reserva.fianzaRetenida)}</strong></p>
        )}
      </section>

      {reservaId
        ? <PagosReserva reservaId={reservaId} onCambio={recargarCalculos} />
        : <p className="text-sm text-neutral-500">Podrás registrar los cobros cuando guardes la reserva.</p>}

      <div className="flex items-center justify-between gap-2 border-t border-neutral-100 pt-4">
        <div>
          {reservaId && !confirmarBorrado && (
            <button type="button" onClick={() => setConfirmarBorrado(true)} className="text-sm text-red-700 hover:underline">
              Eliminar reserva
            </button>
          )}
          {confirmarBorrado && (
            <span className="text-sm">
              ¿Borrarla con sus cobros?{' '}
              <button type="button" onClick={eliminar} className="cursor-pointer rounded-md border border-red-700 px-2 py-0.5 text-red-700 transition-colors hover:bg-red-700 hover:text-white">Sí, eliminar</button>{' '}
              <button type="button" onClick={() => setConfirmarBorrado(false)} className="cursor-pointer rounded-md border border-neutral-300 px-2 py-0.5 transition-colors hover:bg-neutral-800 hover:text-white">No</button>
            </span>
          )}
        </div>
        <div className="flex gap-2">
          <button type="button" onClick={onCerrar} className="rounded-lg px-4 py-2 hover:bg-neutral-100">Cancelar</button>
          <button disabled={guardando} className="rounded-lg bg-green-900 px-4 py-2 text-white disabled:opacity-50">
            {guardando ? 'Guardando…' : 'Guardar'}
          </button>
        </div>
      </div>
    </form>
  )
}
