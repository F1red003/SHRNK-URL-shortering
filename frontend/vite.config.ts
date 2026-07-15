import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // The backend has no CORS config; in dev the SPA calls same-origin /api
    // (VITE_API_URL is empty) and Vite forwards to the backend.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
