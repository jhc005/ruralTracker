import { useCallback, useEffect, useState } from 'react'
import { celdasDelMes, sumarDias, aISO } from '../../../../../shared/utils/fechas'
import { formatoEuros } from '../../../../../shared/utils/formato'
import { gastoService } from '../../../../gasto/application/gasto.service'
import type { Gasto } from '../../../../gasto/domain/gasto'
import { pagoService } from '../../../../pago/application/pago.service'
import { propiedadService } from '../../../../propiedad/application/propiedad.service'
import type { Propiedad } from '../../../../propiedad/domain/propiedad'
import { reservaService } from '../../../application/reserva.service'
import type { Reserva } from '../../../domain/reserva'
import { CalendarioReservas, TODAS } from '../calendario/CalendarioReservas'
import { FichaReservaModal } from '../forms/FichaReservaModal'
import { DetalleEfectivo } from './DetalleEfectivo'
import { PanelAnual } from './PanelAnual'
import { ResumenMes } from './ResumenMes'

type Ficha = { reservaId?: string; inicial?: { propiedadId: string; fechaEntrada: string; fechaSalida: string } }

const tarjeta = 'rounded-xl border border-neutral-200 bg-white p-5'

/** Panel: calendario, resumen del mes y cajas de la casa elegida; debajo, los paneles del año y el efectivo. */
export function PanelReservas() {
  const [propiedades, setPropiedades] = useState<Propiedad[]>([])
  const [propiedadId, setPropiedadId] = useState('')
  const [mes, setMes] = useState(() => new Date(new Date().getFullYear(), new Date().getMonth(), 1))
  const [reservas, setReservas] = useState<Reserva[]>([])
  const [dineroUtil, setDineroUtil] = useState<number | null>(null)
  const [gastos, setGastos] = useState<Gasto[] | null>(null)
  const [version, setVersion] = useState(0) // sube al cerrar una ficha para refrescar todo
  const [ficha, setFicha] = useState<Ficha | null>(null)

  const casa = propiedadId === TODAS ? undefined : propiedadId // sin casa = todas
  const celdas = celdasDelMes(mes)
  const desde = celdas[0]
  const hasta = sumarDias(celdas[celdas.length - 1], 1) // hasta se excluye

  useEffect(() => {
    propiedadService.findAll().then((lista) => {
      setPropiedades(lista)
      setPropiedadId((actual) => actual || (lista.length > 1 ? TODAS : (lista[0]?.id ?? '')))
    }).catch(() => setPropiedades([]))
  }, [])

  const cargar = useCallback(() => {
    if (!propiedadId) return
    reservaService.findAll({ desde, hasta, propiedadId: casa }).then(setReservas).catch(() => setReservas([]))
    // El dinero útil se cuenta por fecha de cobro: puede venir de reservas de otros meses
    const inicioMes = aISO(mes)
    const inicioSiguiente = aISO(new Date(mes.getFullYear(), mes.getMonth() + 1, 1))
    setDineroUtil(null) // mientras carga, o si falla, no se enseña un 0 que parezca real
    pagoService.efectivo(inicioMes, inicioSiguiente, casa).then((e) => setDineroUtil(e.total)).catch(() => setDineroUtil(null))
    setGastos(null)
    gastoService.findAll(inicioMes, inicioSiguiente).then(setGastos).catch(() => setGastos(null))
  }, [propiedadId, casa, desde, hasta, mes])

  useEffect(cargar, [cargar, version])

  // Reservas con alguna noche dentro del mes elegido (no las de los días sobrantes de la cuadrícula)
  const primerDia = aISO(mes)
  const primeroSiguiente = aISO(new Date(mes.getFullYear(), mes.getMonth() + 1, 1))
  const delMes = reservas
    .filter((r) => r.fechaEntrada < primeroSiguiente && r.fechaSalida > primerDia)
    .sort((a, b) => a.fechaEntrada.localeCompare(b.fechaEntrada))

  // Facturación: reservas que empiezan este mes (así una estancia a caballo de dos meses no cuenta dos veces)
  const validas = delMes.filter((r) => r.tipo === 'RESERVA' && r.estado !== 'CANCELADA' && r.fechaEntrada >= primerDia)
  const facturacion = validas.reduce((suma, r) => suma + (r.total ?? 0), 0)
  const comisiones = validas.reduce((suma, r) => suma + (r.comision ?? 0), 0)
  // En la vista general, todos. En la de una casa, los suyos más los generales (sin casa)
  const gastosCasa = gastos?.filter((g) => !casa || !g.propiedadId || g.propiedadId === casa)
  const totalGastos = gastosCasa?.reduce((suma, g) => suma + g.importe, 0) ?? null
  const generales = gastosCasa?.filter((g) => !g.propiedadId).reduce((suma, g) => suma + g.importe, 0) ?? 0
  const beneficio = totalGastos === null ? null : facturacion - comisiones - totalGastos

  function cambiarMes(cambio: number | 'hoy') {
    const ahora = new Date()
    setMes((m) => (cambio === 'hoy' ? new Date(ahora.getFullYear(), ahora.getMonth(), 1) : new Date(m.getFullYear(), m.getMonth() + cambio, 1)))
  }

  function pulsarDia(dia: string, casaDelDia: string, reserva?: Reserva) {
    setFicha(reserva
      ? { reservaId: reserva.id }
      : { inicial: { propiedadId: casaDelDia, fechaEntrada: dia, fechaSalida: sumarDias(dia, 1) } })
  }

  // También al cancelar: los cobros se guardan al momento, aunque la ficha no se guarde
  function cerrarFicha() {
    setFicha(null)
    setVersion((v) => v + 1)
  }

  const nombreCasa = (id: string) =>
    id === TODAS ? 'Todas las casas' : (propiedades.find((p) => p.id === id)?.nombre ?? '—')

  const nombreMes = mes.toLocaleDateString('es-ES', { month: 'long' })
  const cajas = [
    { titulo: 'Facturación', valor: formatoEuros(facturacion), nota: `Reservas que empiezan en ${nombreMes}` },
    {
      titulo: 'Gastos',
      valor: totalGastos === null ? '— €' : formatoEuros(totalGastos),
      nota: generales > 0 ? `Incluye ${formatoEuros(generales)} de gastos generales` : `Apuntados en ${nombreMes}`,
    },
    { titulo: 'Beneficio', valor: beneficio === null ? '— €' : formatoEuros(beneficio), nota: 'Facturación menos comisiones y gastos' },
    { titulo: 'Dinero útil', valor: dineroUtil === null ? '— €' : formatoEuros(dineroUtil), nota: `Cobrado en ${nombreMes}, sea cual sea la fecha de la estancia (sin fianzas)` },
  ]

  return (
    <>
    <div className="mt-6 grid gap-4 lg:grid-cols-3">
      <div className="space-y-4 lg:col-span-2">
        <section className={`${tarjeta} min-h-80`}>
          <CalendarioReservas propiedades={propiedades} propiedadId={propiedadId} onPropiedad={setPropiedadId}
            mes={mes} onMes={cambiarMes} reservas={reservas} onPulsarDia={pulsarDia} />
        </section>
        <section className={tarjeta}>
          <h3 className="mb-2 font-medium">Reservas de <span className="capitalize">{nombreMes}</span> ({delMes.length})</h3>
          <ResumenMes reservas={delMes} nombreCasa={casa ? undefined : nombreCasa} onAbrir={(id) => setFicha({ reservaId: id })} />
        </section>
      </div>
      <div className="space-y-4">
        {cajas.map((c) => (
          <section key={c.titulo} className={tarjeta}>
            <h3 className="text-sm text-neutral-500">{c.titulo}</h3>
            <p className="mt-2 text-3xl font-semibold">{c.valor}</p>
            <p className="mt-1 text-xs text-neutral-500">{c.nota}</p>
          </section>
        ))}
      </div>
    </div>

    <DetalleEfectivo mes={mes} propiedadId={propiedadId} nombreCasa={nombreCasa(propiedadId)} version={version}
      onAbrir={(id) => setFicha({ reservaId: id })} />
    <PanelAnual version={version} nombreCasa={nombreCasa} onAbrir={(id) => setFicha({ reservaId: id })} />

    {ficha && (
      <FichaReservaModal reservaId={ficha.reservaId} inicial={ficha.inicial} propiedades={propiedades}
        onGuardada={cerrarFicha} onCerrar={cerrarFicha} />
    )}
    </>
  )
}
