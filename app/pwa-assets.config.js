// Gera os ícones PNG do PWA a partir de public/icone.svg: `npm run icones`.
// Os arquivos gerados ficam em public/ e já estão no repositório; só é preciso rodar de novo se o SVG mudar.
import { defineConfig, minimal2023Preset as preset } from '@vite-pwa/assets-generator/config'

const FUNDO = '#2f6b3a'

export default defineConfig({
  preset: {
    ...preset,
    // no ícone "maskable" (Android) e no do iPhone o fundo é verde, sem cantos brancos
    maskable: { ...preset.maskable, resizeOptions: { background: FUNDO } },
    apple: { ...preset.apple, resizeOptions: { background: FUNDO } }
  },
  images: ['public/icone.svg']
})
