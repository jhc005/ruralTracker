/** Configuración según el entorno. La URL del backend se puede cambiar con VITE_API_URL. */
export const environment = {
  // Por defecto, ruta relativa: en desarrollo Vite la redirige al backend (ver vite.config.ts)
  apiUrl: (import.meta.env.VITE_API_URL as string | undefined) ?? '/api',
}
