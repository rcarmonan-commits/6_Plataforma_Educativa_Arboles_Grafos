// Genera docs/img/clases.svg: diagrama de clases UML del proyecto.
// Uso: node docs/diagrama-clases.js
// Las clases, atributos y metodos se escriben a mano a partir del codigo fuente;
// si el codigo cambia, se actualiza aqui y se vuelve a ejecutar.
const fs = require('fs');
const path = require('path');

const LETRA = 7.2;          // ancho de un caracter de la fuente monoespaciada a 12px
const LINEA = 16;           // alto de cada linea de miembro
const MARGEN_CAJA = 10;

// ---------------------------------------------------------------- clases
const C = {
  Main: { estereotipo: null, metodos: ['+main(args: String[])$'] },
  DatosIniciales: { metodos: ['+crearPlataforma(): PlataformaEducativa$'] },

  MenuPlataforma: {
    atributos: ['-plataforma: PlataformaEducativa', '-consola: Consola'],
    metodos: ['+iniciar()', '-registrarElemento()', '-eliminarElemento(...)', '-recorridoBfs(codigo)',
      '-recorridoDfs(codigo)', '-registrarPrerrequisito()', '... 25 opciones'],
  },
  Consola: { metodos: ['+leer(pregunta): String', '+leerEntero(pregunta): int', '+confirmar(pregunta): boolean',
    '+escribir(texto)'] },

  PlataformaEducativa: {
    atributos: ['-estructura: Tree<ElementoAcademico>', '-prerrequisitos: Graph<Asignatura>'],
    metodos: ['+registrarElemento(codigoPadre, ElementoAcademico)', '+buscar(codigo): Optional',
      '+modificarElemento(codigo, nombre, dato)', '+eliminarElemento(codigo): ResultadoEliminacion',
      '+moverElemento(codigo, codigoNuevoPadre)', '+hijos(codigo) / padre(codigo)', '+nivel(codigo) / altura()',
      '+recorridoPreorden() / Postorden() / PorNiveles()', '+registrarPrerrequisito(pre, asig): Optional<String>',
      '+eliminarPrerrequisito(pre, asig): boolean', '+esPrerrequisitoDirecto(a, b): boolean',
      '+gradoEntrada(codigo) / gradoSalida(codigo)', '+recorridoBfs(codigo) / recorridoDfs(codigo)',
      '+cadenaMasCorta(desde, hasta): List<Asignatura>', '+prerrequisitosAcumulados(codigo)',
      '+verificarPlan(): VerificacionPlan', '+semestreDe(Asignatura) / programaDe(Asignatura)'],
  },
  ResultadoEliminacion: { estereotipo: 'record', atributos: ['elementos: List<ElementoAcademico>',
    'asignaturasRetiradas: List<Asignatura>', 'prerrequisitos: int'] },
  VerificacionPlan: { estereotipo: 'record', atributos: ['ciclo: List<Asignatura>', 'ordenSugerido: List<Asignatura>'],
    metodos: ['+esValido(): boolean'] },
  PrerrequisitoCircularException: { atributos: ['-ciclo: List<Asignatura>'] },
  ExportadorDiagramas: { metodos: ['+arbolMermaid(p): String$', '+grafoMermaid(p): String$'] },
  DibujoSvg: { metodos: ['+arbol(p): String$', '+grafo(p): String$'] },

  ElementoAcademico: { estereotipo: 'abstract', atributos: ['-codigo: String {final}', '-nombre: String'],
    metodos: ['+getCodigo(): String', '+getNombre() / setNombre()', '+getNivel(): NivelAcademico*', '+detalle(): String*'] },
  Facultad: { atributos: ['-sede: String'] },
  Programa: { atributos: ['-modalidad: String'] },
  Semestre: { atributos: ['-numero: int'] },
  Asignatura: { atributos: ['-creditos: int'] },
  UnidadAcademica: { atributos: ['-temas: String'] },
  NivelAcademico: { estereotipo: 'enumeration', atributos: ['FACULTAD', 'PROGRAMA', 'SEMESTRE', 'ASIGNATURA', 'UNIDAD'],
    metodos: ['+nivelHijo(): NivelAcademico', '+admiteHijo(nivel): boolean'] },

  Identificable: { estereotipo: 'interface', metodos: ['+getCodigo(): String'] },
  'Tree<T>': {
    atributos: ['-root: TreeNode<T>', '-size: int'],
    metodos: ['+insert(parentCode, data)', '+find(code): Optional', '+remove(code): List<T>', '+move(code, newParent)',
      '+children(code) / parent(code)', '+level(code): int', '+height(): int', '+preorder() / postorder()',
      '+levelOrder(): List<List<T>>'],
  },
  'TreeNode<T>': { atributos: ['-data: T', '-parent: TreeNode<T>', '-children: List<TreeNode<T>>'],
    metodos: ['+isRoot() / isLeaf(): boolean'] },
  'TreeVisit<T>': { estereotipo: 'record', atributos: ['data: T', 'level: int'] },
  TreePrinter: { metodos: ['+print(tree, label): String$'] },

  'Graph<T>': {
    atributos: ['-adjacency: Map<T, List<T>>', '-edgeCount: int'],
    metodos: ['+addVertex(v) / removeVertex(v)', '+addEdge(a, b) / removeEdge(a, b)', '+hasEdge(a, b): boolean',
      '+successors(v) / predecessors(v)', '+inDegree(v) / outDegree(v)', '+bfs(start): List<GraphVisit>',
      '+dfs(start): List<GraphVisit>', '+shortestPath(a, b): List<T>', '+findCycle() / cycleIfAdded(a, b)',
      '+topologicalOrder(): List<T>', '+ancestorsByLevel(v)', '+weaklyConnectedComponents()'],
  },
  'GraphVisit<T>': { estereotipo: 'record', atributos: ['vertex: T', 'depth: int', 'from: T'] },
};

// ---------------------------------------------------------------- paquetes (columnas de cajas)
const PAQUETES = [
  { nombre: 'ui', color: '#fdf4e7', borde: '#c07a12', columnas: [['MenuPlataforma', 'Consola']] },
  { nombre: '(raiz) + data', color: '#f3f3f3', borde: '#7f7f7f', columnas: [['Main', 'DatosIniciales']] },
  { nombre: 'service', color: '#f4eefb', borde: '#7a4fb0',
    columnas: [['PlataformaEducativa'], ['ResultadoEliminacion', 'VerificacionPlan', 'PrerrequisitoCircularException',
      'ExportadorDiagramas', 'DibujoSvg']] },
  { nombre: 'model', color: '#eef8ee', borde: '#3a8a3a', fila: 2,
    filas: [['NivelAcademico', 'ElementoAcademico'], ['Facultad', 'Programa', 'Semestre', 'Asignatura', 'UnidadAcademica']] },
  { nombre: 'tree', color: '#eef5fc', borde: '#2e75b6', fila: 2, extraDerecha: 96,
    columnas: [['Tree<T>', 'Identificable'], ['TreeNode<T>', 'TreeVisit<T>', 'TreePrinter']] },
  { nombre: 'graph', color: '#fdeeee', borde: '#b04f4f', fila: 2, columnas: [['Graph<T>', 'GraphVisit<T>']] },
];

// ---------------------------------------------------------------- relaciones
// tipo: herencia | realiza | compone | agrega | asocia | depende
// ruta: 'recta' (por defecto) | 'horizontal' (a la altura y indicada) | 'codo' (entre bandas, por el carril indicado)
const RELACIONES = [
  ['Main', 'MenuPlataforma', 'depende'],
  ['Main', 'DatosIniciales', 'depende'],
  ['MenuPlataforma', 'Consola', 'asocia'],
  ['MenuPlataforma', 'PlataformaEducativa', 'asocia', null, { ruta: 'horizontal', y: () => (caja.Main.y + caja.Main.h + caja.DatosIniciales.y) / 2 }],
  ['DatosIniciales', 'PlataformaEducativa', 'depende', 'crea'],
  ['PlataformaEducativa', 'Tree<T>', 'compone', 'estructura', { ruta: 'codo', carril: 0 }],
  ['PlataformaEducativa', 'Graph<T>', 'compone', 'prerrequisitos', { ruta: 'codo', carril: 1 }],
  ['PlataformaEducativa', 'ResultadoEliminacion', 'depende'],
  ['PlataformaEducativa', 'VerificacionPlan', 'depende'],
  ['PlataformaEducativa', 'PrerrequisitoCircularException', 'depende', 'lanza'],
  ['ExportadorDiagramas', 'PlataformaEducativa', 'depende'],
  ['DibujoSvg', 'PlataformaEducativa', 'depende'],
  ['ElementoAcademico', 'NivelAcademico', 'asocia'],
  ['ElementoAcademico', 'Identificable', 'realiza'],
  ['Tree<T>', 'Identificable', 'depende', 'T extends'],
  ['Tree<T>', 'TreeNode<T>', 'compone', 'root'],
  ['Tree<T>', 'TreeVisit<T>', 'depende'],
  ['TreePrinter', 'Tree<T>', 'depende'],
  ['Graph<T>', 'GraphVisit<T>', 'depende'],
];
// Herencia dibujada como bus: las subclases suben a una linea comun y una sola flecha llega a la superclase.
const HERENCIAS = [{ padre: 'ElementoAcademico', hijos: ['Facultad', 'Programa', 'Semestre', 'Asignatura', 'UnidadAcademica'] }];

// ---------------------------------------------------------------- medidas
function medir(nombre) {
  const c = C[nombre];
  const lineas = [nombre, ...(c.atributos || []), ...(c.metodos || [])];
  if (c.estereotipo) lineas.push(`<<${c.estereotipo}>>`);
  const ancho = Math.ceil(Math.max(...lineas.map(l => l.replace(/\$$|\*$/, '').length)) * LETRA) + 2 * MARGEN_CAJA;
  const cabeza = c.estereotipo ? 40 : 26;
  const alto = cabeza + 8 + (c.atributos || []).length * LINEA + 8 + (c.metodos || []).length * LINEA + 6;
  return { ancho: Math.max(ancho, 120), alto, cabeza };
}

const caja = {};
const GAP_X = 40, GAP_Y = 28, PAD = 18, TITULO = 26, GAP_PAQ = 36, MARGEN = 24, GAP_BANDAS = 90;
const filasBanda = { 1: [], 2: [] };
for (const p of PAQUETES) filasBanda[p.fila || 1].push(p);

// Ubica las cajas de un paquete por columnas (apiladas) o por filas (en linea, centradas).
function ubicarPaquete(p, x, y) {
  let ancho = 0, alto = 0;
  if (p.columnas) {
    let cx = x + PAD;
    for (const col of p.columnas) {
      const anchoCol = Math.max(...col.map(n => medir(n).ancho));
      let cy = y + TITULO + PAD;
      for (const n of col) {
        const m = medir(n);
        caja[n] = { x: cx, y: cy, w: m.ancho, h: m.alto, cabeza: m.cabeza };
        cy += m.alto + GAP_Y;
      }
      alto = Math.max(alto, cy - GAP_Y - y + PAD);
      cx += anchoCol + GAP_X;
    }
    ancho = cx - GAP_X + PAD - x;
  } else {
    const anchos = p.filas.map(f => f.reduce((s, n) => s + medir(n).ancho, 0) + (f.length - 1) * GAP_X);
    const anchoInterior = Math.max(...anchos);
    let cy = y + TITULO + PAD;
    p.filas.forEach((f, i) => {
      let cx = x + PAD + (anchoInterior - anchos[i]) / 2;
      const altoFila = Math.max(...f.map(n => medir(n).alto));
      for (const n of f) {
        const m = medir(n);
        caja[n] = { x: cx, y: cy, w: m.ancho, h: m.alto, cabeza: m.cabeza };
        cx += m.ancho + GAP_X;
      }
      cy += altoFila + 56;
    });
    ancho = anchoInterior + 2 * PAD;
    alto = cy - 56 - y + PAD;
  }
  p.rect = { x, y, w: ancho + (p.extraDerecha || 0), h: alto };
}

let y = MARGEN;
let anchoTotal = 0;
const bandas = {};
for (const f of [1, 2]) {
  let x = MARGEN;
  let altoFila = 0;
  for (const p of filasBanda[f]) {
    ubicarPaquete(p, x, y);
    x += p.rect.w + GAP_PAQ;
    altoFila = Math.max(altoFila, p.rect.h);
  }
  anchoTotal = Math.max(anchoTotal, x - GAP_PAQ + MARGEN);
  for (const p of filasBanda[f]) p.rect.h = altoFila;
  bandas[f] = { y, h: altoFila };
  y += altoFila + GAP_BANDAS;
}
const ALTO_LEYENDA = 46;
const altoTotal = y - GAP_BANDAS + 16 + ALTO_LEYENDA + MARGEN;

// ---------------------------------------------------------------- dibujo
const esc = s => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
const FUENTE = 'font-family="Segoe UI, Arial, sans-serif"';
const ESTILO = {
  herencia: 'stroke="#333" stroke-width="1.4" marker-end="url(#triangulo)"',
  realiza: 'stroke="#333" stroke-width="1.4" stroke-dasharray="6 4" marker-end="url(#triangulo)"',
  compone: 'stroke="#333" stroke-width="1.6" marker-start="url(#rombo)" marker-end="url(#flecha)"',
  asocia: 'stroke="#333" stroke-width="1.4" marker-end="url(#flecha)"',
  depende: 'stroke="#555" stroke-width="1.3" stroke-dasharray="5 4" marker-end="url(#flecha)"',
};
const out = [];
out.push(`<svg xmlns="http://www.w3.org/2000/svg" width="${anchoTotal}" height="${altoTotal}" viewBox="0 0 ${anchoTotal} ${altoTotal}">`);
out.push(`<defs>
<marker id="triangulo" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="12" markerHeight="12" orient="auto"><path d="M0 0 L12 6 L0 12 z" fill="#fff" stroke="#333"/></marker>
<marker id="flecha" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="8" markerHeight="8" orient="auto"><path d="M0 0 L10 5 L0 10" fill="none" stroke="#333" stroke-width="1.5"/></marker>
<marker id="rombo" viewBox="0 0 16 10" refX="1" refY="5" markerWidth="16" markerHeight="10" orient="auto"><path d="M0 5 L8 0 L16 5 L8 10 z" fill="#333"/></marker>
</defs>`);
out.push(`<rect width="${anchoTotal}" height="${altoTotal}" fill="#fff"/>`);

for (const p of PAQUETES) {
  const r = p.rect;
  out.push(`<rect x="${r.x}" y="${r.y}" width="${r.w}" height="${r.h}" rx="8" fill="${p.color}" stroke="${p.borde}" stroke-width="1.5"/>`);
  out.push(`<text x="${r.x + 12}" y="${r.y + 19}" ${FUENTE} font-size="14" font-weight="bold" fill="${p.borde}">paquete ${esc(p.nombre)}</text>`);
}

function etiqueta(x, y, texto, anchor = 'middle') {
  out.push(`<text x="${x.toFixed(1)}" y="${y.toFixed(1)}" ${FUENTE} font-size="12" fill="#333" text-anchor="${anchor}" paint-order="stroke" stroke="#fff" stroke-width="4">${esc(texto)}</text>`);
}

// Punto del borde de una caja en la direccion de otro punto.
function borde(b, tx, ty) {
  const cx = b.x + b.w / 2, cy = b.y + b.h / 2;
  const dx = tx - cx, dy = ty - cy;
  const sx = dx === 0 ? Infinity : (b.w / 2) / Math.abs(dx);
  const sy = dy === 0 ? Infinity : (b.h / 2) / Math.abs(dy);
  const s = Math.min(sx, sy);
  return [cx + dx * s, cy + dy * s];
}

const finBanda1 = bandas[1].y + bandas[1].h;
for (const [a, b, tipo, texto, opciones = {}] of RELACIONES) {
  const A = caja[a], B = caja[b];
  if (opciones.ruta === 'horizontal') {
    const yy = opciones.y();
    out.push(`<line x1="${A.x + A.w}" y1="${yy}" x2="${B.x}" y2="${yy}" ${ESTILO[tipo]}/>`);
    if (texto) etiqueta((A.x + A.w + B.x) / 2, yy - 5, texto);
  } else if (opciones.ruta === 'codo') {
    // Baja desde la caja de arriba hasta un carril entre las dos bandas, avanza y baja a la de abajo.
    const carril = finBanda1 + 30 + opciones.carril * 28;
    const xa = A.x + A.w * (0.35 + 0.3 * opciones.carril);
    const xb = B.x + B.w / 2;
    out.push(`<path d="M${xa.toFixed(1)} ${A.y + A.h} V${carril} H${xb.toFixed(1)} V${B.y}" fill="none" ${ESTILO[tipo]}/>`);
    if (texto) etiqueta(xb + 8, B.y - 12, texto, 'start');
  } else {
    const [x1, y1] = borde(A, B.x + B.w / 2, B.y + B.h / 2);
    const [x2, y2] = borde(B, A.x + A.w / 2, A.y + A.h / 2);
    out.push(`<line x1="${x1.toFixed(1)}" y1="${y1.toFixed(1)}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" ${ESTILO[tipo]}/>`);
    if (texto) etiqueta((x1 + x2) / 2, (y1 + y2) / 2 - 5, texto);
  }
}

for (const h of HERENCIAS) {
  const P = caja[h.padre];
  const hijos = h.hijos.map(n => caja[n]);
  const yBus = Math.min(...hijos.map(c => c.y)) - 26;
  const xs = hijos.map(c => c.x + c.w / 2);
  const xp = P.x + P.w / 2;
  for (const c of hijos) {
    out.push(`<line x1="${c.x + c.w / 2}" y1="${c.y}" x2="${c.x + c.w / 2}" y2="${yBus}" stroke="#333" stroke-width="1.4"/>`);
  }
  out.push(`<line x1="${Math.min(...xs, xp)}" y1="${yBus}" x2="${Math.max(...xs, xp)}" y2="${yBus}" stroke="#333" stroke-width="1.4"/>`);
  out.push(`<line x1="${xp}" y1="${yBus}" x2="${xp}" y2="${P.y + P.h}" ${ESTILO.herencia}/>`);
}

// Autorrelacion de TreeNode: cada nodo agrega 0..* hijos TreeNode.
{
  const t = caja['TreeNode<T>'];
  const x0 = t.x + t.w, ya = t.y + 30, yb = t.y + t.h - 16;
  out.push(`<path d="M${x0 + 16} ${ya} H${x0 + 40} V${yb} H${x0 + 2}" fill="none" stroke="#333" stroke-width="1.4" marker-end="url(#flecha)"/>`);
  out.push(`<path d="M${x0} ${ya} l8 -4 l8 4 l-8 4 z" fill="#fff" stroke="#333"/>`);
  etiqueta(x0 + 46, (ya + yb) / 2 - 2, 'children', 'start');
  etiqueta(x0 + 46, (ya + yb) / 2 + 12, '0..*', 'start');
}

for (const [nombre, b] of Object.entries(caja)) {
  const c = C[nombre];
  const g = [];
  g.push(`<rect x="${b.x}" y="${b.y}" width="${b.w}" height="${b.h}" fill="#fffef6" stroke="#333" stroke-width="1.3"/>`);
  let ty = b.y + 18;
  if (c.estereotipo) {
    g.push(`<text x="${b.x + b.w / 2}" y="${ty}" font-family="Consolas, monospace" font-size="12" text-anchor="middle" fill="#555">${esc('«' + c.estereotipo + '»')}</text>`);
    ty += 14;
  }
  const cursiva = c.estereotipo === 'abstract' || c.estereotipo === 'interface' ? ' font-style="italic"' : '';
  g.push(`<text x="${b.x + b.w / 2}" y="${ty + 2}" font-family="Consolas, monospace" font-size="13" font-weight="bold" text-anchor="middle"${cursiva}>${esc(nombre)}</text>`);
  let ly = b.y + b.cabeza;
  g.push(`<line x1="${b.x}" y1="${ly}" x2="${b.x + b.w}" y2="${ly}" stroke="#333"/>`);
  ly += 4;
  for (const a of c.atributos || []) {
    ly += LINEA;
    g.push(`<text x="${b.x + MARGEN_CAJA}" y="${ly - 3}" font-family="Consolas, monospace" font-size="12">${esc(a)}</text>`);
  }
  ly += 8;
  g.push(`<line x1="${b.x}" y1="${ly - 2}" x2="${b.x + b.w}" y2="${ly - 2}" stroke="#333"/>`);
  for (const m of c.metodos || []) {
    ly += LINEA;
    const estatico = m.endsWith('$');
    const abstracto = m.endsWith('*');
    const texto = m.replace(/[$*]$/, '');
    g.push(`<text x="${b.x + MARGEN_CAJA}" y="${ly - 3}" font-family="Consolas, monospace" font-size="12"${estatico ? ' text-decoration="underline"' : ''}${abstracto ? ' font-style="italic"' : ''}>${esc(texto)}</text>`);
  }
  out.push(g.join('\n'));
}

// Leyenda en una sola linea al pie.
{
  const ly = altoTotal - MARGEN - ALTO_LEYENDA + 8;
  const items = [['herencia', 'hereda de'], ['realiza', 'implementa'], ['compone', 'contiene (composición)'],
    ['asocia', 'usa (asociación)'], ['depende', 'depende de / crea'], [null, 'subrayado = estático, cursiva = abstracto']];
  out.push(`<rect x="${MARGEN}" y="${ly}" width="${anchoTotal - 2 * MARGEN}" height="${ALTO_LEYENDA - 8}" rx="6" fill="#fff" stroke="#999"/>`);
  let x = MARGEN + 14;
  out.push(`<text x="${x}" y="${ly + 24}" ${FUENTE} font-size="13" font-weight="bold">Relaciones:</text>`);
  x += 92;
  for (const [tipo, texto] of items) {
    if (tipo) {
      out.push(`<line x1="${x}" y1="${ly + 19}" x2="${x + 60}" y2="${ly + 19}" ${ESTILO[tipo]}/>`);
      x += 70;
    }
    out.push(`<text x="${x}" y="${ly + 24}" ${FUENTE} font-size="12">${esc(texto)}</text>`);
    x += texto.length * 6.6 + 30;
  }
}

out.push('</svg>');
const destino = path.join(__dirname, 'img', 'clases.svg');
fs.mkdirSync(path.dirname(destino), { recursive: true });
fs.writeFileSync(destino, out.join('\n'), 'utf8');
console.log(`Generado ${destino} (${anchoTotal}x${altoTotal})`);
