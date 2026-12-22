export const CATEGORIAS = {
  LUZ: 'Luz', AGUA: 'Agua', GAS: 'Gas', INTERNET: 'Internet', LIMPIEZA: 'Limpieza', REPARACIONES: 'Reparaciones',
  SEGURO: 'Seguro', IMPUESTOS: 'Impuestos', HIPOTECA: 'Hipoteca', SUMINISTROS: 'Suministros', OTROS: 'Otros',
} as const

export const PERIODICIDADES = {
  MENSUAL: 'Cada mes', TRIMESTRAL: 'Cada 3 meses', SEMESTRAL: 'Cada 6 meses', ANUAL: 'Cada año',
} as const

export type CategoriaGasto = keyof typeof CATEGORIAS
export type Periodicidad = keyof typeof PERIODICIDADES

export interface GastoRequest {
  /** Sin casa es un gasto general. */
  propiedadId?: string
  categoria: CategoriaGasto
  concepto: string
  importe: number
  fecha: string
  notas?: string
}

export interface Gasto {
  id: string
  propiedadId: string | null
  recurrenteId: string | null
  categoria: CategoriaGasto
  concepto: string
  importe: number
  fecha: string
  notas: string | null
}

export interface RecurrenteRequest {
  propiedadId?: string
  categoria: CategoriaGasto
  concepto: string
  importe: number
  periodicidad: Periodicidad
  fechaInicio: string
  fechaFin?: string
  activo: boolean
}

export interface Recurrente {
  id: string
  propiedadId: string | null
  categoria: CategoriaGasto
  concepto: string
  importe: number
  periodicidad: Periodicidad
  fechaInicio: string
  fechaFin: string | null
  activo: boolean
}
