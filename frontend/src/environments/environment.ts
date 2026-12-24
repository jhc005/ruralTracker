/** Configuración según el entorno. La URL del backend se puede cambiar con VITE_API_URL. */
export const environment = {
  // Versión para un solo ordenador (`vite --mode escritorio`): sin nube y sin inicio de sesión
  modoLocal: import.meta.env.MODE === 'escritorio',
  // Por defecto, ruta relativa: en desarrollo Vite la redirige al backend (ver vite.config.ts)
  apiUrl: (import.meta.env.VITE_API_URL as string | undefined) ?? '/api',
}
