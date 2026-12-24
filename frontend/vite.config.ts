import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig(({ mode }) => ({
  plugins: [react(), tailwindcss()],
  // El .env está en la raíz del proyecto. Solo se exponen las variables VITE_*.
  // La versión local (modo «escritorio») no lo lee: no debe llevar nada de la nube
  envDir: mode === 'escritorio' ? false : '..',
  // La compilación local va aparte para que el instalable nunca incluya la de la nube
  build: { outDir: mode === 'escritorio' ? 'dist-local' : 'dist' },
  server: {
    port: 5173,
    strictPort: true,
    proxy: { '/api': 'http://127.0.0.1:8080' },
  },
}))
