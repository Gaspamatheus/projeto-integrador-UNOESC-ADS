// Ícones em SVG inline (sem biblioteca), desenhados em grade 24x24; herdam a cor do texto.
const caminhos = {
  casa: 'M3 11l9-8 9 8M5 10v10h5v-6h4v6h5V10',
  chave: 'M15 3a5 5 0 0 0-4.6 6.9L3 17.3V21h3.7l7.4-7.4A5 5 0 0 0 21 9l-3 3-3-3 3-3a5 5 0 0 0-3-3z',
  trator: 'M3 17a3 3 0 1 0 6 0 3 3 0 1 0-6 0M15 18a2 2 0 1 0 4 0 2 2 0 1 0-4 0M5 14V8h6l2 5h6v5M8 8V5h3',
  caixa: 'M21 8l-9-5-9 5v8l9 5 9-5zM3 8l9 5 9-5M12 13v8',
  relogio: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18zM12 7v5l3 2',
  pessoas: 'M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM2 21v-1a6 6 0 0 1 12 0v1M16 3.5a4 4 0 0 1 0 7M22 21v-1a6 6 0 0 0-4-5.6',
  sino: 'M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.7 21a2 2 0 0 1-3.4 0',
  grafico: 'M3 3v18h18M7 15v2M11 11v6M15 7v10M19 12v5',
  menu: 'M4 6h16M4 12h16M4 18h16',
  sair: 'M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3M10 17l5-5-5-5M15 12H3',
  mais: 'M12 5v14M5 12h14',
  voltar: 'M15 18l-6-6 6-6',
  avancar: 'M9 18l6-6-6-6',
  busca: 'M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14zM21 21l-4.3-4.3',
  alerta: 'M12 9v4M12 17h.01M10.3 3.9L1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0z',
  editar: 'M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4z',
  lixo: 'M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6',
  nuvem: 'M1 1l22 22M16.7 16.7A5 5 0 0 1 18 21H6a4 4 0 0 1-1.8-7.6M9 5.2A7 7 0 0 1 19.4 10H20a3 3 0 0 1 1.3 5.7',
  baixar: 'M12 3v12M7 10l5 5 5-5M5 21h14',
  atualizar: 'M21 12a9 9 0 1 1-3-6.7L21 8M21 3v5h-5',
  fechar: 'M18 6L6 18M6 6l12 12',
  enviar: 'M22 2L11 13M22 2l-7 20-4-9-9-4z',
  check: 'M20 6L9 17l-5-5',
  play: 'M7 4l13 8-13 8z',
  energia: 'M18.4 6.6a9 9 0 1 1-12.8 0M12 2v10',
  impressora: 'M6 9V2h12v7M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2M6 14h12v8H6z',
  documento: 'M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8zM14 2v6h6M8 13h8M8 17h8',
  mao: 'M18 11V6a2 2 0 0 0-4 0v5M14 10V4a2 2 0 0 0-4 0v6M10 10.5V6a2 2 0 0 0-4 0v8a8 8 0 0 0 16 0v-3a2 2 0 0 0-4 0'
}

export default function Icone({ nome, tamanho = 22, titulo }) {
  return (
    <svg
      width={tamanho}
      height={tamanho}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden={titulo ? undefined : true}
      role={titulo ? 'img' : undefined}
    >
      {titulo && <title>{titulo}</title>}
      <path d={caminhos[nome]} />
    </svg>
  )
}
