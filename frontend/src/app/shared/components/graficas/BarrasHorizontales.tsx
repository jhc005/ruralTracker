import { Bar, BarChart, LabelList, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { UNICO } from './colores'

interface Props {
  datos: { nombre: string; valor: number }[]
  /** Qué mide la barra, para el detalle al pasar el ratón. */
  medida: string
  formato: (valor: number) => string
}

/** Clasificación de más a menos, con el valor escrito al final de cada barra. */
export function BarrasHorizontales({ datos, medida, formato }: Props) {
  if (datos.length === 0) return <p className="text-sm text-neutral-500">No hay datos en este periodo.</p>
  return (
    <ResponsiveContainer width="100%" height={datos.length * 36 + 8}>
      <BarChart data={datos} layout="vertical" margin={{ top: 0, right: 80, left: 0, bottom: 0 }}>
        <XAxis type="number" hide />
        <YAxis type="category" dataKey="nombre" width={130} tick={{ fontSize: 12, fill: '#404040' }} tickLine={false} axisLine={false} />
        <Tooltip formatter={(v) => formato(Number(v))} cursor={{ fill: '#f5f5f5' }} itemStyle={{ color: '#191919' }} />
        <Bar dataKey="valor" name={medida} fill={UNICO} radius={[0, 4, 4, 0]} maxBarSize={20} isAnimationActive={false}>
          <LabelList dataKey="valor" position="right" formatter={(v) => formato(Number(v))} style={{ fontSize: 12, fill: '#404040' }} />
        </Bar>
      </BarChart>
    </ResponsiveContainer>
  )
}
