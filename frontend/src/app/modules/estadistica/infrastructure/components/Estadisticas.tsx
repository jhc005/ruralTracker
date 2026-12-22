import { useCallback, useEffect, useState } from 'react'
import { BarrasHorizontales } from '../../../../shared/components/graficas/BarrasHorizontales'
import { BarrasVerticales } from '../../../../shared/components/graficas/BarrasVerticales'
import { CASAS, GASTOS, INGRESOS } from '../../../../shared/components/graficas/colores'
import { Tarjeta } from '../../../../shared/components/graficas/Tarjeta'
import { formatoEuros } from '../../../../shared/utils/formato'
import { aniosConDatos, clasificaciones, porMeses, resumen } from '../../application/calculos'
import { estadisticaService } from '../../application/estadistica.service'
import type { DatosEstadistica, Filtro, Puesto } from '../../domain/estadistica'
import { Indicadores } from './Indicadores'

const MESES = Array.from({ length: 12 }, (_, m) => new Date(2000, m, 1).toLocaleDateString('es-ES', { month: 'short' }))
const MESES_LARGOS = Array.from({ length: 12 }, (_, m) => new Date(2000, m, 1).toLocaleDateString('es-ES', { month: 'long' }))
const entero = (v: number) => String(Math.round(v))
const porcentaje = (v: number) => `${Math.round(v)} %`
const barras = (puestos: Puesto[], campo: 'cantidad' | 'importe') =>
  puestos.slice(0, 10).map((p) => ({ nombre: p.nombre, valor: p[campo] }))

/** Análisis anual y mensual de reservas, dinero, portales, gastos y huéspedes. */
export function Estadisticas() {
  const [datos, setDatos] = useState<DatosEstadistica | null>(null)
  const [fallo, setFallo] = useState(false)
  const [filtro, setFiltro] = useState<Filtro>({ anio: new Date().getFullYear(), mes: null, propiedadId: '' })

  const cargar = useCallback(() => {
    setFallo(false)
    estadisticaService.cargar().then(setDatos).catch(() => setFallo(true))
  }, [])
  useEffect(cargar, [cargar])

  const titulo = <h2 className="text-2xl font-semibold">Estadísticas</h2>
  if (fallo) {
    return <>{titulo}<p role="alert" className="mt-6 text-amber-700">No se han podido cargar los datos. <button onClick={cargar} className="underline">Reintentar</button></p></>
  }
  if (!datos) return <>{titulo}<p className="mt-6 text-neutral-500">Cargando…</p></>

  const casas = datos.propiedades.map((p, i) => ({ clave: p.id, nombre: p.nombre, color: CASAS[i % CASAS.length] }))
  const casasVisibles = casas.filter((c) => !filtro.propiedadId || c.clave === filtro.propiedadId)
  const anios = aniosConDatos(datos)
  const periodo = filtro.mes === null ? String(filtro.anio) : `${MESES_LARGOS[filtro.mes]} de ${filtro.anio}`

  const actual = resumen(datos, filtro)
  const anterior = resumen(datos, { ...filtro, anio: filtro.anio - 1 })
  const meses = porMeses(datos, filtro)
  const listas = clasificaciones(datos, filtro)

  // Facturación por casa: siempre las dos, para comparar, con el total conjunto en la tabla
  const anual = anios.map((anio) => {
    const fila: Record<string, string | number> = { nombre: String(anio) }
    for (const c of casas) fila[c.clave] = resumen(datos, { anio, mes: null, propiedadId: c.clave }).facturacion
    fila.total = casas.reduce((s, c) => s + Number(fila[c.clave]), 0)
    return fila
  })
  const porCasa = casasVisibles.map((c) => ({ ...c, meses: porMeses(datos, { ...filtro, propiedadId: c.clave }) }))
  const mensualPorCasa = (valor: 'facturacion' | 'ocupacion') =>
    MESES.map((nombre, i) => ({ nombre, ...Object.fromEntries(porCasa.map((c) => [c.clave, c.meses[i][valor]])) }))

  const selector = 'rounded-lg border border-neutral-300 bg-white px-3 py-1.5 text-sm'
  const celda = 'px-3 py-2 text-right whitespace-nowrap'
  return (
    <>
      {titulo}
      <div className="mt-4 flex flex-wrap items-center gap-3">
        <select aria-label="Año" className={selector} value={filtro.anio} onChange={(e) => setFiltro({ ...filtro, anio: Number(e.target.value) })}>
          {anios.map((a) => <option key={a} value={a}>{a}</option>)}
        </select>
        <select aria-label="Mes" className={selector} value={filtro.mes ?? ''}
          onChange={(e) => setFiltro({ ...filtro, mes: e.target.value === '' ? null : Number(e.target.value) })}>
          <option value="">Todo el año</option>
          {MESES_LARGOS.map((m, i) => <option key={m} value={i}>{m}</option>)}
        </select>
        <select aria-label="Casa" className={selector} value={filtro.propiedadId} onChange={(e) => setFiltro({ ...filtro, propiedadId: e.target.value })}>
          <option value="">Todas las casas</option>
          {datos.propiedades.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
        </select>
      </div>

      <h3 className="mt-6 mb-2 font-medium">Resumen de {periodo}</h3>
      <Indicadores actual={actual} anterior={anterior} />

      <div className="mt-4 grid gap-4 xl:grid-cols-2">
        <Tarjeta titulo="Facturación anual" nota="Las casas por separado; la altura de la barra es el total conjunto">
          <BarrasVerticales datos={anual} series={casas} formato={formatoEuros} apiladas />
          <table className="mt-2 w-full text-sm">
            <thead className="text-neutral-500">
              <tr><th className="px-3 py-1 text-left font-normal">Año</th>
                {casas.map((c) => <th key={c.clave} className="px-3 py-1 text-right font-normal">{c.nombre}</th>)}
                <th className="px-3 py-1 text-right font-normal">Total</th></tr>
            </thead>
            <tbody>
              {anual.map((f) => (
                <tr key={f.nombre} className="border-t border-neutral-100">
                  <td className="px-3 py-1">{f.nombre}</td>
                  {casas.map((c) => <td key={c.clave} className="px-3 py-1 text-right">{formatoEuros(Number(f[c.clave]))}</td>)}
                  <td className="px-3 py-1 text-right font-semibold">{formatoEuros(Number(f.total))}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Tarjeta>

        <Tarjeta titulo={`Facturación por mes · ${filtro.anio}`}>
          <BarrasVerticales datos={mensualPorCasa('facturacion')} series={casasVisibles} formato={formatoEuros} apiladas />
        </Tarjeta>

        <Tarjeta titulo={`Ingresos y gastos · ${filtro.anio}`} nota="Facturación frente a gastos de cada mes">
          <BarrasVerticales formato={formatoEuros}
            datos={MESES.map((nombre, i) => ({ nombre, facturacion: meses[i].facturacion, gastos: meses[i].gastos }))}
            series={[{ clave: 'facturacion', nombre: 'Facturación', color: INGRESOS }, { clave: 'gastos', nombre: 'Gastos', color: GASTOS }]} />
        </Tarjeta>

        <Tarjeta titulo={`Ocupación por mes · ${filtro.anio}`} nota="Porcentaje de noches ocupadas">
          <BarrasVerticales datos={mensualPorCasa('ocupacion')} series={casasVisibles} formato={porcentaje} lineas />
        </Tarjeta>

        <Tarjeta titulo={`Portales con más reservas · ${periodo}`} nota="De más a menos">
          <BarrasHorizontales datos={barras(listas.portales, 'cantidad')} medida="Reservas" formato={entero} />
          {listas.portales.length > 0 && (
            <table className="mt-2 w-full text-sm">
              <thead className="text-neutral-500">
                <tr><th className="px-3 py-1 text-left font-normal">Portal</th><th className="px-3 py-1 text-right font-normal">Facturado</th>
                  <th className="px-3 py-1 text-right font-normal">Comisiones</th><th className="px-3 py-1 text-right font-normal">Neto</th></tr>
              </thead>
              <tbody>
                {listas.portales.map((p) => (
                  <tr key={p.nombre} className="border-t border-neutral-100">
                    <td className="px-3 py-1">{p.nombre}</td>
                    <td className="px-3 py-1 text-right">{formatoEuros(p.importe)}</td>
                    <td className="px-3 py-1 text-right">{formatoEuros(p.comisiones)}</td>
                    <td className="px-3 py-1 text-right">{formatoEuros(p.importe - p.comisiones)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </Tarjeta>

        <Tarjeta titulo={`Gastos por categoría · ${periodo}`} nota={filtro.propiedadId ? 'Incluye los gastos generales' : undefined}>
          <BarrasHorizontales datos={barras(listas.gastos, 'importe')} medida="Gastado" formato={formatoEuros} />
        </Tarjeta>

        <Tarjeta titulo={`Cómo os conocieron · ${periodo}`} nota="Número de reservas">
          <BarrasHorizontales datos={barras(listas.comoNosConocio, 'cantidad')} medida="Reservas" formato={entero} />
        </Tarjeta>

        <Tarjeta titulo={`De dónde vienen los huéspedes · ${periodo}`} nota="Provincia (o país), número de reservas; las 10 primeras">
          <BarrasHorizontales datos={barras(listas.provincias, 'cantidad')} medida="Reservas" formato={entero} />
        </Tarjeta>

        <Tarjeta titulo={`Cómo os pagan · ${periodo}`} nota="Dinero cobrado por método, sin fianzas">
          <BarrasHorizontales datos={barras(listas.metodos, 'importe')} medida="Cobrado" formato={formatoEuros} />
        </Tarjeta>
      </div>

      <div className="mt-4">
        <Tarjeta titulo={`Detalle mes a mes · ${filtro.anio}`}>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="text-neutral-500">
                <tr>
                  <th className="px-3 py-2 text-left font-normal">Mes</th>
                  {['Reservas', 'Noches', 'Ocupación', 'Precio/noche', 'Facturación', 'Comisiones', 'Gastos', 'Beneficio', 'Cobrado', 'Pendiente']
                    .map((t) => <th key={t} className="px-3 py-2 text-right font-normal">{t}</th>)}
                </tr>
              </thead>
              <tbody>
                {[...meses, resumen(datos, { ...filtro, mes: null })].map((m, i) => (
                  <tr key={i} className={`border-t border-neutral-100 ${i === 12 ? 'font-semibold' : ''}`}>
                    <td className="px-3 py-2 capitalize">{i === 12 ? 'Total' : MESES_LARGOS[i]}</td>
                    <td className={celda}>{m.reservas}</td><td className={celda}>{m.noches}</td>
                    <td className={celda}>{porcentaje(m.ocupacion)}</td><td className={celda}>{formatoEuros(m.precioNoche)}</td>
                    <td className={celda}>{formatoEuros(m.facturacion)}</td><td className={celda}>{formatoEuros(m.comisiones)}</td>
                    <td className={celda}>{formatoEuros(m.gastos)}</td><td className={celda}>{formatoEuros(m.beneficio)}</td>
                    <td className={celda}>{formatoEuros(m.cobrado)}</td><td className={celda}>{formatoEuros(m.pendiente)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Tarjeta>
      </div>
    </>
  )
}
