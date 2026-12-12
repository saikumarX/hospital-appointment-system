import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// All API calls start with /api. Vite forwards them to the API Gateway (port 8080)
// and removes "/api", e.g. /api/doctors -> http://localhost:8080/doctors
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
