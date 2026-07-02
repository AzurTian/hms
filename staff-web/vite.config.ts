import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  const apiBase = env.VITE_API_BASE || '/api';
  const wsBase = env.VITE_WS_BASE || '/ws';

  return {
    plugins: [react()],
    server: {
      port: Number(env.VITE_DEV_PORT || 5174),
      proxy: {
        [apiBase]: env.VITE_DEV_API_TARGET || 'http://localhost:8080',
        [wsBase]: { target: env.VITE_DEV_WS_TARGET || 'ws://localhost:8080', ws: true }
      }
    }
  };
});
