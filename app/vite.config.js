import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import { VitePWA } from 'vite-plugin-pwa'

// Cor do topo do app; usada também na barra do sistema quando instalado.
const COR_TEMA = '#234f2b'

// Em desenvolvimento (npm run dev) o Vite repassa /api para a API Spring Boot.
// Assim o app e a API ficam na mesma origem, como acontece no build servido pelo Spring.
const proxy = {
  '/api': { target: process.env.VITE_API_PROXY || 'http://localhost:8080', changeOrigin: true }
}

export default defineConfig({
  plugins: [
    react(),
    VitePWA({
      // A versão nova só entra quando o usuário toca em "Atualizar" (components/AtualizacaoApp.jsx)
      registerType: 'prompt',
      includeAssets: ['icone.svg', 'favicon.ico', 'apple-touch-icon-180x180.png'],
      manifest: {
        name: 'Manutenção de Máquinas Agrícolas',
        short_name: 'Manutenção',
        description: 'Manutenções, equipamentos, peças e horas de operação da frota agrícola, também sem internet.',
        lang: 'pt-BR',
        start_url: '/',
        scope: '/',
        display: 'standalone',
        background_color: '#f5f3ee',
        theme_color: COR_TEMA,
        categories: ['business', 'productivity'],
        icons: [
          { src: 'pwa-64x64.png', sizes: '64x64', type: 'image/png' },
          { src: 'pwa-192x192.png', sizes: '192x192', type: 'image/png' },
          { src: 'pwa-512x512.png', sizes: '512x512', type: 'image/png' },
          { src: 'maskable-icon-512x512.png', sizes: '512x512', type: 'image/png', purpose: 'maskable' }
        ],
        // atalhos ao segurar o ícone do app (Android)
        shortcuts: [
          { name: 'Solicitar manutenção', url: '/manutencoes/nova', icons: [{ src: 'pwa-192x192.png', sizes: '192x192' }] },
          { name: 'Lançar horas', url: '/horas/nova', icons: [{ src: 'pwa-192x192.png', sizes: '192x192' }] }
        ]
      },
      workbox: {
        // telas do app (HTML, JS, CSS, ícones) ficam no aparelho: o app abre sem internet
        globPatterns: ['**/*.{js,css,html,svg,png,ico,webmanifest}'],
        navigateFallback: 'index.html',
        // a API e o Swagger nunca são respondidos pelo app
        navigateFallbackDenylist: [/^\/api\//, /^\/swagger-ui/, /^\/v3\/api-docs/],
        cleanupOutdatedCaches: true,
        runtimeCaching: [
          {
            // Consultas à API: busca na rede e guarda a última resposta. Sem internet
            // (ou se a rede demorar mais de 5 s), mostra os últimos dados salvos.
            urlPattern: ({ url, request }) =>
              request.method === 'GET' && url.pathname.startsWith('/api/'),
            handler: 'NetworkFirst',
            options: {
              cacheName: 'api-dados', // o "Sair" apaga este cache (context/AuthContext.jsx)
              networkTimeoutSeconds: 5,
              expiration: { maxEntries: 300, maxAgeSeconds: 7 * 24 * 60 * 60 },
              cacheableResponse: { statuses: [200] }
            }
          }
        ]
      },
      // o service worker só roda no build (servido pelo Spring ou npm run preview), não no npm run dev
      devOptions: { enabled: false }
    })
  ],
  build: {
    // O build vai direto para a pasta de arquivos estáticos do Spring Boot:
    // assim `mvnw spring-boot:run` já serve o app em http://localhost:8080, sem precisar de Node.
    outDir: '../src/main/resources/static',
    emptyOutDir: true
  },
  server: { port: 5173, host: true, proxy },
  preview: { port: 4173, host: true, proxy },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: './src/test/setup.js',
    css: false
  }
})
