// Las fechas viajan como texto "AAAA-MM-DD" (igual que en el backend). Se opera con
// el calendario local para evitar saltos de día por la zona horaria.

const dosDigitos = (n: number) => String(n).padStart(2, '0')

export function aISO(fecha: Date): string {
  return `${fecha.getFullYear()}-${dosDigitos(fecha.getMonth() + 1)}-${dosDigitos(fecha.getDate())}`
}

export function deISO(iso: string): Date {
  const [a, m, d] = iso.split('-').map(Number)
  return new Date(a, m - 1, d)
}

export const hoy = () => aISO(new Date())

export function sumarDias(iso: string, dias: number): string {
  const fecha = deISO(iso)
  fecha.setDate(fecha.getDate() + dias)
  return aISO(fecha)
}

/** Noches entre dos fechas; 0 si alguna falta o la salida no es posterior. */
export function nochesEntre(entrada: string, salida: string): number {
  if (!entrada || !salida) return 0
  const dias = Math.round((deISO(salida).getTime() - deISO(entrada).getTime()) / 86_400_000)
  return Math.max(dias, 0)
}

/** 2027-06-05 -> 05/06/2027 */
export function formatoFecha(iso: string | null): string {
  if (!iso) return '—'
  const [a, m, d] = iso.split('-')
  return `${d}/${m}/${a}`
}

/** Celdas de un mes en semanas completas (lunes a domingo), con días de los meses vecinos. */
export function celdasDelMes(primerDia: Date): string[] {
  const desfase = (primerDia.getDay() + 6) % 7 // lunes = 0
  const diasMes = new Date(primerDia.getFullYear(), primerDia.getMonth() + 1, 0).getDate()
  const total = Math.ceil((desfase + diasMes) / 7) * 7
  const inicio = new Date(primerDia.getFullYear(), primerDia.getMonth(), 1 - desfase)
  return Array.from({ length: total }, (_, i) => aISO(new Date(inicio.getFullYear(), inicio.getMonth(), inicio.getDate() + i)))
}
