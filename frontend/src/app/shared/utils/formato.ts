const euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' })

export function formatoEuros(importe: number | null | undefined): string {
  return importe == null ? '—' : euros.format(importe)
}
