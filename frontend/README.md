# Frontend · UFC Previsões

Angular 22 (standalone, signals, OnPush). Veja o README da raiz para rodar o projeto inteiro.

```bash
export PATH="$APPDATA/nvm/v22.23.1:$PATH"   # Node 22 só nesta sessão do Git Bash
npm install
npm start      # http://localhost:4300 (proxy de /api para http://localhost:8080)
npm test       # Vitest
npm run build
```

Estrutura: `src/app/core` (modelos, API, cupom, formatação), `src/app/features/<tela>`,
`src/app/shared` (foto, botão de apostar, tabela de opções). Estilos globais copiados do protótipo
em `src/styles.scss`.
