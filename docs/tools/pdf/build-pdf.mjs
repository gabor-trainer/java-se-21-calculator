// Builds the user manual PDF from the Markdown chapters listed in docs/kezikonyv/kezikonyv.json.
//
// Steps: Markdown -> one HTML book (cover, table of contents, numbered chapters and appendices)
// -> Paged.js pagination (running headers, page numbers, page numbers in the table of contents)
// -> PDF printed by a locally installed Chromium-based browser (Microsoft Edge or Google Chrome).
//
// Usage (from docs/tools/pdf):  npm install  &&  npm run build
// Output:                       docs/build/<output name from kezikonyv.json>
// Browser override:             set BROWSER_PATH to the browser executable.

import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname, join, relative, resolve, basename } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { marked } from 'marked';
import { chromium } from 'playwright-core';

const here = dirname(fileURLToPath(import.meta.url));
const docsDir = resolve(here, '..', '..');
const manualDir = join(docsDir, 'kezikonyv');
const buildDir = join(docsDir, 'build');
const manifest = JSON.parse(readFileSync(join(manualDir, 'kezikonyv.json'), 'utf8'));

marked.setOptions({ gfm: true });

/** Turns heading text into an ASCII anchor: "Normálalak (tudományos jelölés)" -> "normalalak-tudomanyos-jeloles". */
function slugify(text) {
  return decodeEntities(text.replace(/<[^>]+>/g, ''))
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9\s-]/g, '')
    .trim()
    .replace(/\s+/g, '-')
    .replace(/-+/g, '-');
}

function decodeEntities(text) {
  return text
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'");
}

function escapeHtml(text) {
  return text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}

const usedIds = new Set();

function uniqueId(slug) {
  let id = slug || 'szakasz';
  for (let n = 2; usedIds.has(id); n++) {
    id = `${slug}-${n}`;
  }
  usedIds.add(id);
  return id;
}

let figureNumber = 0;

/** Converts one Markdown file into an HTML section and records its anchors. */
function renderPart(file, label, kind) {
  const path = join(manualDir, file);
  const markdown = readFileSync(path, 'utf8');
  let html = marked.parse(markdown);
  const anchors = {};
  const toc = [];
  let title = '';

  html = html.replace(/<h([1-3])>([\s\S]*?)<\/h\1>/g, (match, level, inner) => {
    const slug = slugify(inner);
    const id = uniqueId(slug);
    anchors[slug] = id;
    if (level === '1') {
      title = inner;
      anchors[''] = id;
      toc.push({ level: 1, id, text: inner, label });
      return `<header class="chapter-head"><div class="chapter-label">${label}</div>`
        + `<h1 id="${id}" data-title="${escapeHtml(decodeEntities(inner.replace(/<[^>]+>/g, '')))}">${inner}</h1></header>`;
    }
    if (level === '2') {
      toc.push({ level: 2, id, text: inner });
    }
    return `<h${level} id="${id}">${inner}</h${level}>`;
  });

  // A paragraph holding only an image becomes a numbered figure; image paths become relative to the build directory.
  html = html.replace(/<p><img src="([^"]+)" alt="([^"]*)"\s*\/?><\/p>/g, (match, src, alt) => {
    figureNumber++;
    const target = relative(buildDir, resolve(dirname(path), decodeURI(src))).split('\\').join('/');
    return `<figure><img src="${encodeURI(target)}" alt="${alt}"><figcaption>`
      + `<span class="figure-number">${figureNumber}. ábra</span> ${alt}</figcaption></figure>`;
  });

  // Callout boxes: blockquotes starting with "Tipp:", "Megjegyzés:" or "Fontos:".
  html = html.replace(/<blockquote>\s*<p><strong>(Tipp|Megjegyzés|Fontos):<\/strong>/g, (match, kindText) => {
    const cssClass = { Tipp: 'tip', Megjegyzés: 'note', Fontos: 'warning' }[kindText];
    return `<blockquote class="callout ${cssClass}"><p><strong>${kindText}:</strong>`;
  });

  return { file, kind, html, anchors, toc, title };
}

const parts = [
  ...manifest.chapters.map((file, i) => renderPart(file, `${i + 1}. fejezet`, 'chapter')),
  ...manifest.appendices.map((file, i) =>
    renderPart(file, `${String.fromCharCode(65 + i)}. függelék`, 'appendix')),
];

// Links between Markdown files ("07-memoria.md", "../fuggelekek/a-muszaki-adatok.md#x") become in-document links.
const anchorsByFile = new Map(parts.map((part) => [basename(part.file), part.anchors]));
const missing = [];
for (const part of parts) {
  part.html = part.html.replace(/href="([^"#]*\.md)(?:#([^"]*))?"/g, (match, file, fragment = '') => {
    const anchors = anchorsByFile.get(basename(file));
    const id = anchors?.[decodeURIComponent(fragment)];
    if (!id) {
      missing.push(`${part.file}: ${file}#${fragment}`);
      return match;
    }
    return `href="#${id}"`;
  });
}
if (missing.length > 0) {
  console.error(`Broken links:\n  ${missing.join('\n  ')}`);
  process.exit(1);
}

const tocHtml = parts
  .flatMap((part) => part.toc)
  .map((entry) => entry.level === 1
    ? `<li class="toc-chapter"><a href="#${entry.id}"><span class="toc-label">${entry.label}</span>`
      + `<span class="toc-text">${entry.text}</span><span class="toc-dots"></span></a></li>`
    : `<li class="toc-section"><a href="#${entry.id}"><span class="toc-text">${entry.text}</span>`
      + `<span class="toc-dots"></span></a></li>`)
  .join('\n');

const pagedPolyfill = relative(buildDir, join(here, 'node_modules', 'pagedjs', 'dist', 'paged.polyfill.js'))
  .split('\\').join('/');
const stylesheet = relative(buildDir, join(here, 'kezikonyv.css')).split('\\').join('/');

const document = `<!DOCTYPE html>
<html lang="${manifest.language}">
<head>
<meta charset="utf-8">
<title>${escapeHtml(manifest.title)} – ${escapeHtml(manifest.subtitle)}</title>
<link rel="stylesheet" href="${stylesheet}">
<script>
  window.PagedConfig = { auto: true, after: () => { window.pagedDone = true; } };
</script>
<script src="${pagedPolyfill}"></script>
</head>
<body>
<section class="cover">
  <div class="cover-band"></div>
  <div class="cover-text">
    <p class="cover-product">${escapeHtml(manifest.title)}</p>
    <h1 class="cover-title">${escapeHtml(manifest.subtitle)}</h1>
    <p class="cover-description">${escapeHtml(manifest.description)}</p>
  </div>
  <img class="cover-image" src="${relative(buildDir, join(manualDir, 'kepek', 'kezdokepernyo.png')).split('\\').join('/')}" alt="">
  <div class="cover-meta">
    <p>Verzió: ${escapeHtml(manifest.version)}</p>
    <p>${escapeHtml(manifest.date)}</p>
  </div>
</section>
<nav class="toc">
  <h2 class="toc-title">Tartalomjegyzék</h2>
  <ul>
${tocHtml}
  </ul>
</nav>
${parts.map((part) => `<section class="${part.kind}">\n${part.html}\n</section>`).join('\n')}
</body>
</html>
`;

mkdirSync(buildDir, { recursive: true });
const htmlPath = join(buildDir, 'kezikonyv.html');
writeFileSync(htmlPath, document, 'utf8');
console.log(`HTML: ${htmlPath}`);

function browserOptions() {
  if (process.env.BROWSER_PATH) {
    return { executablePath: process.env.BROWSER_PATH };
  }
  const candidates = [
    'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
    'C:/Program Files/Microsoft/Edge/Application/msedge.exe',
    'C:/Program Files/Google/Chrome/Application/chrome.exe',
    '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
    '/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge',
    '/usr/bin/google-chrome',
    '/usr/bin/chromium',
    '/usr/bin/microsoft-edge',
  ];
  const found = candidates.find((candidate) => existsSync(candidate));
  if (!found) {
    console.error('No Chromium-based browser found. Set BROWSER_PATH to the browser executable.');
    process.exit(1);
  }
  return { executablePath: found };
}

const browser = await chromium.launch({ ...browserOptions(), args: ['--allow-file-access-from-files'] });
try {
  const page = await browser.newPage();
  page.on('pageerror', (error) => console.error(`Page error: ${error.message}`));
  await page.goto(pathToFileURL(htmlPath).href, { waitUntil: 'load' });
  await page.waitForFunction(() => window.pagedDone === true, null, { timeout: 120_000 });
  const pageCount = await page.locator('.pagedjs_page').count();
  const pdfPath = join(buildDir, manifest.output);
  await page.pdf({
    path: pdfPath,
    preferCSSPageSize: true,
    printBackground: true,
    outline: true,
    tagged: true,
  });
  console.log(`PDF:  ${pdfPath} (${pageCount} oldal)`);
} finally {
  await browser.close();
}
