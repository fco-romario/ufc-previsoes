// Hook pós-edição: formata com Prettier os arquivos do frontend editados pela IA.
// Escrito em JS compatível com Node antigo (o Node global da máquina é o 10);
// o Prettier roda com o Node 22 do nvm, se existir. Nunca bloqueia a edição.
var cp = require('child_process');
var fs = require('fs');
var path = require('path');

var input = '';
process.stdin.on('data', function (d) { input += d; });
process.stdin.on('end', function () {
  try {
    var evento = JSON.parse(input || '{}');
    var file = ((evento.tool_input || {}).file_path || '').replace(/\\/g, '/');
    if (!/\/frontend\/src\/.+\.(ts|html|scss|css|json)$/.test(file)) return;
    var root = file.slice(0, file.indexOf('/frontend/') + '/frontend'.length);
    var prettier = path.join(root, 'node_modules', 'prettier', 'bin', 'prettier.cjs');
    var node22 = path.join(process.env.APPDATA || '', 'nvm', 'v22.23.1', 'node.exe');
    var node = fs.existsSync(node22) ? node22 : process.execPath;
    if (!fs.existsSync(prettier)) return;
    cp.execFileSync(node, [prettier, '--write', file], { stdio: 'ignore' });
  } catch (e) {
    // formatação nunca bloqueia a edição
  }
});
