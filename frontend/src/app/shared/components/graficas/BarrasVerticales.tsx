import { Bar, BarChart, CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'

export interface Serie {
  clave: string
  nombre: string
  color: string
}

interface Props {
  datos: Record<string, string | number>[]
  series: Serie[]
  formato: (valor: number) => string
  /** Las series se apilan (suman un total) en vez de ir una al lado de otra. */
  apiladas?: boolean
  lineas?: boolean
}

const eje = { fontSize: 12, fill: '#666666' }
const corto = new Intl.NumberFormat('es-ES', { notation: 'compact' })

/** Gráfica por periodos (meses o años): barras o líneas, con leyenda y detalle al pasar el ratón. */
export function BarrasVerticales({ datos, series, formato, apiladas, lineas }: Props) {
  const Grafica = lineas ? LineChart : BarChart
  return (
    <ResponsiveContainer width="100%" height={260}>
      <Grafica data={datos} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
        <CartesianGrid vertical={false} stroke="#e5e5e5" />
        <XAxis dataKey="nombre" tick={eje} tickLine={false} />
        <YAxis tick={eje} tickLine={false} axisLine={false} tickFormatter={(v: number) => corto.format(v)} />
        <Tooltip formatter={(v) => formato(Number(v))} cursor={{ fill: '#f5f5f5' }} itemStyle={{ color: '#191919' }} />
        {series.length > 1 && <Legend itemSorter={null} formatter={(texto) => <span className="text-neutral-700">{texto}</span>} />}
        {series.map((s) => lineas ? (
          <Line key={s.clave} dataKey={s.clave} name={s.nombre} stroke={s.color} strokeWidth={2} dot={{ r: 4 }} isAnimationActive={false} />
        ) : (
          <Bar key={s.clave} dataKey={s.clave} name={s.nombre} fill={s.color} stackId={apiladas ? 'total' : undefined}
            stroke="#ffffff" strokeWidth={1} maxBarSize={32} radius={apiladas ? 0 : [4, 4, 0, 0]} isAnimationActive={false} />
        ))}
      </Grafica>
    </ResponsiveContainer>
  )
}
