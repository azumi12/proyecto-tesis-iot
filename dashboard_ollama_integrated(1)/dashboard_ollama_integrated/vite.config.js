import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import { viteSourceLocator } from "@metagptx/vite-plugin-source-locator";

export default defineConfig(({ command }) => {
  const isDev = command === 'serve'
  return {
    plugins: [
      ...(isDev ? [viteSourceLocator({ prefix: 'mgx' })] : []),
      react(),
    ],
    build: {
      cssCodeSplit: true,
      rollupOptions: {
        output: {
          manualChunks: {
            react: ['react', 'react-dom'],
            mui: ['@mui/material', '@emotion/react', '@emotion/styled'],
            charts: ['recharts'],
            supabase: ['@supabase/supabase-js'],
            firebase: ['firebase/app', 'firebase/auth', 'firebase/firestore', 'firebase/database', 'firebase/storage'],
          },
        },
      },
    },
  }
})
