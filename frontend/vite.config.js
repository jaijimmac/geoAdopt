import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// Lee las variables del .env de la raíz del repositorio (un nivel por encima).
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, '..', '')
  const backendUrl = env.VITE_API_URL || 'http://localhost:8080'

  return {
    plugins: [react(), tailwindcss()],
    envDir: '..',
    server: {
      port: 5173,
      // En desarrollo, /api/... se redirige al backend Spring Boot (sin problemas de CORS)
      proxy: {
        '/api': backendUrl,
      },
    },
  }
})
