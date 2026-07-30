/**
 * Flix stream debug harness — mirrors Anisurge app playback path.
 *
 * App flow (InfoService + WatchViewModel + LocalStreamProxy):
 *  1. Resolve public client IP (ipify / ifconfig.me / …)
 *  2. GET fec.anisurge.lol/api?action=batch_scrape&source=flix&anilistId=&episode=&ip=
 *  3. JWT in master.m3u8 is IP-bound (client_ip claim)
 *  4. Fetch playlist/segments with Referer+Origin https://flixcloud.cc/
 *  5. Local proxy rewrites .m3u8 so every segment also gets those headers
 *
 * Usage:  bun tools/flix-debug/server.ts
 * Open:   http://127.0.0.1:8787
 */

const STREAMING_URL = "https://fec.anisurge.lol/api";
const FLIX_REFERER = "https://flixcloud.cc/";
const FLIX_ORIGIN = "https://flixcloud.cc";
const FLIX_UA =
  "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36";

const IP_SERVICES = [
  "https://api.ipify.org",
  "https://ifconfig.me/ip",
  "https://icanhazip.com",
  "https://checkip.amazonaws.com",
  "https://ipinfo.io/ip",
];

const PORT = Number(process.env.FLIX_DEBUG_PORT || 8787);
const HOST = process.env.FLIX_DEBUG_HOST || "127.0.0.1";

type LogLevel = "info" | "warn" | "error" | "ok" | "net";

function isPublicIp(ip: string): boolean {
  const t = ip.trim();
  if (!t || t === "127.0.0.1" || t === "0.0.0.0") return false;
  if (t.startsWith("127.") || t.startsWith("10.") || t.startsWith("192.168.")) return false;
  for (let i = 16; i <= 31; i++) {
    if (t.startsWith(`172.${i}.`)) return false;
  }
  return true;
}

async function resolvePublicIp(): Promise<{ ip: string | null; tried: { url: string; result: string }[] }> {
  const tried: { url: string; result: string }[] = [];
  for (const url of IP_SERVICES) {
    try {
      const res = await fetch(url, { signal: AbortSignal.timeout(8000) });
      const text = (await res.text()).trim().replace(/[\r\n\t ]+/g, "");
      tried.push({ url, result: text.slice(0, 64) });
      if (res.ok && isPublicIp(text)) return { ip: text, tried };
    } catch (e) {
      tried.push({ url, result: `ERR ${e instanceof Error ? e.message : String(e)}` });
    }
  }
  return { ip: null, tried };
}

function flixHeaders(extra?: HeadersInit): Headers {
  const h = new Headers(extra);
  if (!h.has("Referer")) h.set("Referer", FLIX_REFERER);
  if (!h.has("Origin")) h.set("Origin", FLIX_ORIGIN);
  if (!h.has("User-Agent")) h.set("User-Agent", FLIX_UA);
  if (!h.has("Accept")) h.set("Accept", "*/*");
  return h;
}

function isPlaylistUrl(url: string, contentType: string): boolean {
  const path = url.split("?")[0].toLowerCase();
  if (path.endsWith(".m3u8") || path.endsWith(".m3u")) return true;
  const ct = contentType.toLowerCase();
  return (
    ct.includes("mpegurl") ||
    ct.includes("x-mpegurl") ||
    ct.includes("application/vnd.apple.mpegurl")
  );
}

function resolveAgainst(base: string, ref: string): string {
  try {
    return new URL(ref, base).toString();
  } catch {
    return ref;
  }
}

/**
 * Same as HlsPngTsStrip.zenDisguisedSegmentToTs — flix /_v7/seg-* with fake
 * extensions (png/woff/…) return XOR-masked junk; request as .ts for real MPEG-TS.
 */
function zenDisguisedSegmentToTs(url: string): string {
  const path = url.split("?")[0].split("#")[0];
  if (!path.includes("/_v7/")) return url;
  const name = path.substring(path.lastIndexOf("/") + 1);
  if (!name.startsWith("seg-")) return url;
  const dot = name.lastIndexOf(".");
  if (dot < 0) return url;
  const ext = name.slice(dot + 1).toLowerCase();
  if (!ext || ext === "ts") return url;
  const disguise = new Set([
    "png", "webp", "ico", "html", "css", "js", "txt",
    "woff", "woff2", "ttf", "otf", "eot",
  ]);
  if (!disguise.has(ext)) return url;
  const fixedPath = path.slice(0, path.length - ext.length) + "ts";
  return fixedPath + url.slice(path.length);
}

function rewritePlaylist(body: string, baseUrl: string, proxyBase: string): string {
  return body
    .split("\n")
    .map((line) => {
      const raw = line.trimEnd();
      if (!raw || raw.startsWith("#")) {
        // Rewrite URI="..." inside tags (AUDIO / SUBTITLES / media playlists)
        if (raw.includes("URI=")) {
          return raw.replace(/URI="([^"]+)"/g, (_m, uri: string) => {
            const abs = zenDisguisedSegmentToTs(resolveAgainst(baseUrl, uri));
            return `URI="${proxyBase}${encodeURIComponent(abs)}"`;
          });
        }
        return raw;
      }
      const abs = zenDisguisedSegmentToTs(resolveAgainst(baseUrl, raw.trim()));
      return `${proxyBase}${encodeURIComponent(abs)}`;
    })
    .join("\n");
}

const HTML = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Flix stream debug — Anisurge</title>
  <script src="https://cdn.jsdelivr.net/npm/hls.js@1.5.17/dist/hls.min.js"></script>
  <style>
    :root {
      --bg: #0b0d12;
      --panel: #12161f;
      --border: #243044;
      --text: #e8eef8;
      --muted: #8b9bb4;
      --accent: #6ea8fe;
      --ok: #3dd68c;
      --warn: #f5c542;
      --err: #ff6b7a;
      --net: #9b8cff;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      font-family: ui-sans-serif, system-ui, -apple-system, Segoe UI, Roboto, sans-serif;
      background: radial-gradient(1200px 600px at 10% -10%, #1a2740 0%, transparent 50%), var(--bg);
      color: var(--text);
      min-height: 100vh;
    }
    header {
      padding: 16px 20px;
      border-bottom: 1px solid var(--border);
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      align-items: center;
      justify-content: space-between;
    }
    header h1 { font-size: 16px; margin: 0; font-weight: 650; letter-spacing: 0.02em; }
    header p { margin: 0; color: var(--muted); font-size: 13px; }
    main {
      display: grid;
      grid-template-columns: minmax(320px, 1fr) minmax(340px, 1fr);
      gap: 16px;
      padding: 16px;
      max-width: 1400px;
      margin: 0 auto;
    }
    @media (max-width: 960px) { main { grid-template-columns: 1fr; } }
    .card {
      background: color-mix(in srgb, var(--panel) 92%, black);
      border: 1px solid var(--border);
      border-radius: 12px;
      padding: 14px;
    }
    .card h2 {
      margin: 0 0 12px;
      font-size: 13px;
      text-transform: uppercase;
      letter-spacing: 0.08em;
      color: var(--muted);
      font-weight: 600;
    }
    label { display: block; font-size: 12px; color: var(--muted); margin-bottom: 4px; }
    .row { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 10px; margin-bottom: 10px; }
    @media (max-width: 640px) { .row { grid-template-columns: 1fr 1fr; } }
    input, select, button, textarea {
      width: 100%;
      border-radius: 8px;
      border: 1px solid var(--border);
      background: #0e121a;
      color: var(--text);
      padding: 9px 10px;
      font: inherit;
      font-size: 14px;
    }
    button {
      cursor: pointer;
      background: linear-gradient(180deg, #3b6fd4, #2a56ad);
      border-color: #4a7ee0;
      font-weight: 600;
    }
    button.secondary { background: #1a2230; border-color: var(--border); font-weight: 500; }
    button:disabled { opacity: 0.5; cursor: not-allowed; }
    .actions { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 8px; }
    .actions button { width: auto; min-width: 120px; }
    video {
      width: 100%;
      aspect-ratio: 16/9;
      background: #000;
      border-radius: 10px;
      border: 1px solid var(--border);
    }
    #status {
      margin-top: 8px;
      font-size: 13px;
      color: var(--muted);
      word-break: break-all;
    }
    #logs {
      height: min(70vh, 720px);
      overflow: auto;
      font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
      font-size: 12px;
      line-height: 1.45;
      background: #080a0f;
      border-radius: 8px;
      border: 1px solid var(--border);
      padding: 10px;
      white-space: pre-wrap;
      word-break: break-word;
    }
    .log { margin: 0 0 4px; }
    .log .t { color: #5a6a84; }
    .log.info { color: var(--text); }
    .log.ok { color: var(--ok); }
    .log.warn { color: var(--warn); }
    .log.error { color: var(--err); }
    .log.net { color: var(--net); }
    #streams { margin-top: 10px; font-size: 12px; }
    #streams button {
      display: block;
      width: 100%;
      text-align: left;
      margin-bottom: 6px;
      background: #151b28;
      border-color: var(--border);
      font-weight: 500;
      font-size: 12px;
    }
    #streams button.active { border-color: var(--accent); box-shadow: 0 0 0 1px var(--accent) inset; }
    .pill {
      display: inline-block;
      padding: 2px 8px;
      border-radius: 999px;
      font-size: 11px;
      border: 1px solid var(--border);
      color: var(--muted);
      margin-right: 6px;
    }
    .pill.ok { color: var(--ok); border-color: color-mix(in srgb, var(--ok) 40%, var(--border)); }
    .pill.err { color: var(--err); border-color: color-mix(in srgb, var(--err) 40%, var(--border)); }
    details { margin-top: 10px; }
    summary { cursor: pointer; color: var(--muted); font-size: 12px; }
    pre.json {
      max-height: 240px;
      overflow: auto;
      background: #080a0f;
      border: 1px solid var(--border);
      border-radius: 8px;
      padding: 8px;
      font-size: 11px;
      color: #b8c6de;
    }
  </style>
</head>
<body>
  <header>
    <div>
      <h1>Flix stream debug</h1>
      <p>Mirrors app: public IP → batch_scrape(source=flix) → local proxy (Referer/Origin) → hls.js</p>
    </div>
    <div>
      <span class="pill" id="ipPill">IP: …</span>
      <span class="pill" id="proxyPill">proxy ready</span>
    </div>
  </header>
  <main>
    <section class="card">
      <h2>Load</h2>
      <div class="row">
        <div>
          <label>AniList ID</label>
          <input id="anilistId" type="number" value="21" min="1" />
        </div>
        <div>
          <label>Episode</label>
          <input id="episode" type="number" value="1" min="1" />
        </div>
        <div>
          <label>Lang</label>
          <select id="lang">
            <option value="sub">sub</option>
            <option value="dub">dub</option>
          </select>
        </div>
      </div>
      <div class="row">
        <div>
          <label>Source</label>
          <select id="source">
            <option value="flix">flix (native / MPV path)</option>
            <option value="flix-if">flix-if (webview id → still scrapes as flix)</option>
          </select>
        </div>
        <div>
          <label>Override client IP (optional)</label>
          <input id="ipOverride" type="text" placeholder="auto" />
        </div>
        <div>
          <label>Mode</label>
          <select id="mode">
            <option value="proxy">proxied (like app LocalStreamProxy)</option>
            <option value="direct">direct (browser Origin — usually 403)</option>
            <option value="embed">embed iframe (flix-if style)</option>
          </select>
        </div>
      </div>
      <div class="actions">
        <button id="btnLoad">Scrape + play</button>
        <button id="btnIp" class="secondary">Refresh IP</button>
        <button id="btnClear" class="secondary">Clear logs</button>
        <button id="btnProbe" class="secondary">Probe m3u8 only</button>
      </div>
      <video id="video" controls playsinline></video>
      <div id="status">Idle</div>
      <div id="streams"></div>
      <details>
        <summary>Raw batch_scrape JSON</summary>
        <pre class="json" id="rawJson">{}</pre>
      </details>
    </section>
    <section class="card">
      <h2>Logs</h2>
      <div id="logs"></div>
    </section>
  </main>
  <script>
    const logsEl = document.getElementById('logs');
    const statusEl = document.getElementById('status');
    const video = document.getElementById('video');
    const streamsEl = document.getElementById('streams');
    const rawJsonEl = document.getElementById('rawJson');
    const ipPill = document.getElementById('ipPill');
    let hls = null;
    let lastStreams = [];
    let clientIp = null;

    function ts() {
      return new Date().toISOString().slice(11, 23);
    }
    function log(msg, level = 'info') {
      const line = document.createElement('div');
      line.className = 'log ' + level;
      line.innerHTML = '<span class="t">[' + ts() + ']</span> ' + escapeHtml(String(msg));
      logsEl.appendChild(line);
      logsEl.scrollTop = logsEl.scrollHeight;
      console[level === 'error' ? 'error' : level === 'warn' ? 'warn' : 'log'](msg);
    }
    function escapeHtml(s) {
      return s.replace(/[&<>"']/g, (c) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
    }
    function setStatus(s) { statusEl.textContent = s; }

    async function refreshIp() {
      log('Resolving public IP (same services as InfoService.resolveFlixClientIp)…', 'net');
      const res = await fetch('/api/ip');
      const data = await res.json();
      (data.tried || []).forEach((t) => log('  IP service ' + t.url + ' → ' + t.result, 'net'));
      clientIp = data.ip;
      if (clientIp) {
        ipPill.textContent = 'IP: ' + clientIp;
        ipPill.className = 'pill ok';
        log('Public IP = ' + clientIp, 'ok');
      } else {
        ipPill.textContent = 'IP: FAILED';
        ipPill.className = 'pill err';
        log('Failed to resolve public IP — flix tokens will be wrong (app uses 0.0.0.0 fallback)', 'error');
      }
      return clientIp;
    }

    function destroyPlayer() {
      if (hls) { try { hls.destroy(); } catch (_) {} hls = null; }
      video.removeAttribute('src');
      video.load();
    }

    function playUrl(url, label) {
      destroyPlayer();
      setStatus('Playing ' + label + ' → ' + url.slice(0, 120) + (url.length > 120 ? '…' : ''));
      log('Player start: ' + label, 'info');
      log('  url = ' + url, 'net');

      if (url.includes('flixcloud.cc/e/') || document.getElementById('mode').value === 'embed') {
        log('Embed mode: opening iframe URL in new tab (cross-origin player)', 'warn');
        window.open(url, '_blank');
        return;
      }

      if (video.canPlayType('application/vnd.apple.mpegurl') && !window.Hls?.isSupported()) {
        video.src = url;
        video.play().catch((e) => log('video.play error: ' + e.message, 'error'));
        return;
      }
      if (!window.Hls || !Hls.isSupported()) {
        log('hls.js not supported in this browser', 'error');
        video.src = url;
        return;
      }
      hls = new Hls({
        enableWorker: true,
        lowLatencyMode: false,
        xhrSetup: (xhr, reqUrl) => {
          log('HLS XHR → ' + reqUrl.slice(0, 160), 'net');
        },
      });
      hls.on(Hls.Events.MANIFEST_PARSED, (_e, data) => {
        log('MANIFEST_PARSED levels=' + (data.levels?.length ?? 0) + ' audio=' + (data.audioTracks?.length ?? 0), 'ok');
        video.play().catch((e) => log('video.play: ' + e.message, 'warn'));
      });
      hls.on(Hls.Events.LEVEL_LOADED, (_e, data) => {
        log('LEVEL_LOADED id=' + data.level + ' fragments=' + (data.details?.fragments?.length ?? '?'), 'net');
      });
      hls.on(Hls.Events.ERROR, (_e, data) => {
        const msg = 'HLS ERROR type=' + data.type + ' details=' + data.details +
          ' fatal=' + data.fatal + (data.response ? ' status=' + data.response.code : '') +
          (data.url ? ' url=' + String(data.url).slice(0, 100) : '');
        log(msg, data.fatal ? 'error' : 'warn');
        if (data.response && data.response.data) {
          const snip = String(data.response.data).slice(0, 200);
          if (snip) log('  response snip: ' + snip.replace(/\\s+/g, ' '), 'warn');
        }
        if (data.fatal) {
          if (data.type === Hls.ErrorTypes.NETWORK_ERROR) {
            log('Attempting hls.startLoad() recovery…', 'warn');
            hls.startLoad();
          } else if (data.type === Hls.ErrorTypes.MEDIA_ERROR) {
            log('Attempting hls.recoverMediaError()…', 'warn');
            hls.recoverMediaError();
          }
        }
      });
      hls.loadSource(url);
      hls.attachMedia(video);
    }

    function renderStreams(section, mode) {
      streamsEl.innerHTML = '';
      lastStreams = section?.streams || [];
      if (!lastStreams.length) {
        streamsEl.innerHTML = '<div style="color:var(--err)">No streams in section</div>';
        return;
      }
      lastStreams.forEach((s, i) => {
        const btn = document.createElement('button');
        const q = s.quality || ('stream ' + (i + 1));
        const headers = s.headers || {};
        btn.textContent = q + ' — ' + (s.url || '').split('?')[0].slice(-60);
        btn.title = s.url;
        btn.onclick = () => {
          [...streamsEl.querySelectorAll('button')].forEach((b) => b.classList.remove('active'));
          btn.classList.add('active');
          log('Selected quality: ' + q, 'info');
          log('  headers from API: ' + JSON.stringify(headers), 'net');
          if (s.embedUrl) log('  embedUrl: ' + s.embedUrl, 'net');
          if (s.subtitles?.length) {
            log('  subtitles: ' + s.subtitles.map((x) => x.label || x.url).join(' | '), 'info');
          }
          let play = s.url;
          if (mode === 'proxy') {
            play = '/proxy?url=' + encodeURIComponent(s.url);
            log('Using local proxy (injects Referer/Origin like LocalStreamProxy)', 'ok');
          } else if (mode === 'direct') {
            log('Direct mode: browser cannot set Referer/Origin → flixcloud often returns 403 Cloudflare HTML', 'warn');
          } else if (mode === 'embed' && s.embedUrl) {
            play = s.embedUrl + (s.embedUrl.includes('?') ? '&' : '?') + 'a=0&autoplay=true';
          }
          playUrl(play, q);
        };
        streamsEl.appendChild(btn);
        if (i === 0) btn.click();
      });
    }

    async function scrapeAndPlay() {
      destroyPlayer();
      const anilistId = Number(document.getElementById('anilistId').value);
      const episode = Number(document.getElementById('episode').value);
      const lang = document.getElementById('lang').value;
      const source = document.getElementById('source').value;
      const mode = document.getElementById('mode').value;
      const ipOverride = document.getElementById('ipOverride').value.trim();
      const apiSource = source === 'flix-if' ? 'flix' : source;

      log('── scrape start ──', 'info');
      log('anilistId=' + anilistId + ' episode=' + episode + ' source=' + source +
        ' (api source=' + apiSource + ') lang=' + lang + ' mode=' + mode, 'info');

      if (!clientIp && !ipOverride) await refreshIp();
      const ip = ipOverride || clientIp || '0.0.0.0';
      log('Using client IP for flix JWT binding: ' + ip, ip === '0.0.0.0' ? 'error' : 'ok');

      setStatus('batch_scrape…');
      const q = new URLSearchParams({
        anilistId: String(anilistId),
        episode: String(episode),
        source: apiSource,
        ip,
      });
      const t0 = performance.now();
      let data;
      try {
        const res = await fetch('/api/scrape?' + q.toString());
        data = await res.json();
        log('batch_scrape HTTP ' + res.status + ' in ' + Math.round(performance.now() - t0) + 'ms', res.ok ? 'ok' : 'error');
      } catch (e) {
        log('scrape fetch failed: ' + e.message, 'error');
        setStatus('Scrape failed');
        return;
      }
      rawJsonEl.textContent = JSON.stringify(data, null, 2);
      if (data._meta) {
        log('server meta: ' + JSON.stringify(data._meta), 'net');
      }
      const body = data.response || data;
      const section = body[lang] || body.sub || body.dub;
      if (section?.error || section?.message) {
        log('section error/message: ' + (section.message || section.error), 'error');
      }
      const subN = body.sub?.streams?.length ?? 0;
      const dubN = body.dub?.streams?.length ?? 0;
      log('streams: sub=' + subN + ' dub=' + dubN + ' (app log: [WatchVM] flix response)', 'info');
      if (!section?.streams?.length) {
        setStatus('No streams');
        log('No playable streams — check IP param / episode / anime mapping', 'error');
        return;
      }
      renderStreams(section, mode);
    }

    async function probeOnly() {
      const first = lastStreams[0];
      if (!first?.url) {
        log('No stream selected — scrape first', 'warn');
        return;
      }
      log('Probing m3u8 with proxy headers…', 'net');
      const res = await fetch('/api/probe?url=' + encodeURIComponent(first.url));
      const data = await res.json();
      log('probe status=' + data.status + ' content-type=' + data.contentType + ' bytes=' + data.bytes, data.ok ? 'ok' : 'error');
      log('body starts with: ' + JSON.stringify((data.preview || '').slice(0, 180)), data.ok ? 'ok' : 'error');
      if (data.headers) log('response headers: ' + JSON.stringify(data.headers), 'net');
    }

    document.getElementById('btnLoad').onclick = () => scrapeAndPlay().catch((e) => log(String(e), 'error'));
    document.getElementById('btnIp').onclick = () => refreshIp().catch((e) => log(String(e), 'error'));
    document.getElementById('btnClear').onclick = () => { logsEl.innerHTML = ''; };
    document.getElementById('btnProbe').onclick = () => probeOnly().catch((e) => log(String(e), 'error'));

    video.addEventListener('playing', () => log('video event: playing t=' + video.currentTime.toFixed(2), 'ok'));
    video.addEventListener('waiting', () => log('video event: waiting (buffering)', 'warn'));
    video.addEventListener('error', () => log('video element error: ' + (video.error?.message || video.error?.code || '?'), 'error'));
    video.addEventListener('stalled', () => log('video event: stalled', 'warn'));

    log('Flix debug page ready. Server proxies CDN with Referer/Origin like the Android LocalStreamProxy.', 'ok');
    log('Common app failure: wrong/missing public IP → JWT client_ip mismatch → 403 or HTML instead of #EXTM3U', 'warn');
    refreshIp().catch((e) => log(String(e), 'error'));
  </script>
</body>
</html>
`;

const server = Bun.serve({
  hostname: HOST,
  port: PORT,
  async fetch(req) {
    const url = new URL(req.url);
    const path = url.pathname;

    if (path === "/" || path === "/index.html") {
      return new Response(HTML, {
        headers: {
          "content-type": "text/html; charset=utf-8",
          "cache-control": "no-store",
        },
      });
    }

    if (path === "/api/ip") {
      const result = await resolvePublicIp();
      return Response.json(result);
    }

    if (path === "/api/scrape") {
      const anilistId = url.searchParams.get("anilistId") || "21";
      const episode = url.searchParams.get("episode") || "1";
      let source = (url.searchParams.get("source") || "flix").toLowerCase();
      if (source === "flix-if") source = "flix";
      const ip = url.searchParams.get("ip") || "0.0.0.0";
      const scrapeUrl = new URL(STREAMING_URL);
      scrapeUrl.searchParams.set("action", "batch_scrape");
      scrapeUrl.searchParams.set("anilistId", anilistId);
      scrapeUrl.searchParams.set("episode", episode);
      scrapeUrl.searchParams.set("source", source);
      scrapeUrl.searchParams.set("ip", ip);
      const t0 = performance.now();
      try {
        const res = await fetch(scrapeUrl.toString(), {
          headers: { Accept: "application/json" },
          signal: AbortSignal.timeout(25_000),
        });
        const text = await res.text();
        let body: unknown;
        try {
          body = JSON.parse(text);
        } catch {
          body = { parseError: true, raw: text.slice(0, 2000) };
        }
        return Response.json({
          response: body,
          _meta: {
            status: res.status,
            ms: Math.round(performance.now() - t0),
            scrapeUrl: scrapeUrl.toString().replace(ip, ip),
            source,
            ip,
          },
        });
      } catch (e) {
        return Response.json(
          {
            response: null,
            _meta: {
              error: e instanceof Error ? e.message : String(e),
              ms: Math.round(performance.now() - t0),
              source,
              ip,
            },
          },
          { status: 502 },
        );
      }
    }

    if (path === "/api/probe") {
      const target = url.searchParams.get("url");
      if (!target) return Response.json({ error: "url required" }, { status: 400 });
      try {
        const res = await fetch(target, {
          headers: flixHeaders(),
          signal: AbortSignal.timeout(20_000),
          redirect: "follow",
        });
        const buf = new Uint8Array(await res.arrayBuffer());
        const preview = new TextDecoder().decode(buf.slice(0, 400));
        const ok = res.ok && preview.trimStart().startsWith("#EXTM3U");
        const headers: Record<string, string> = {};
        res.headers.forEach((v, k) => {
          if (["content-type", "content-length", "server", "cf-ray", "access-control-allow-origin"].includes(k)) {
            headers[k] = v;
          }
        });
        return Response.json({
          ok,
          status: res.status,
          contentType: res.headers.get("content-type"),
          bytes: buf.byteLength,
          preview,
          headers,
        });
      } catch (e) {
        return Response.json({ ok: false, error: e instanceof Error ? e.message : String(e) }, { status: 502 });
      }
    }

    if (path === "/proxy") {
      const target = url.searchParams.get("url");
      if (!target) return new Response("url required", { status: 400 });
      let decoded: string;
      try {
        decoded = decodeURIComponent(target);
      } catch {
        decoded = target;
      }
      // Un-disguise flix /_v7/seg-*.{png,woff,…} → .ts before upstream fetch.
      const fetchUrl = zenDisguisedSegmentToTs(decoded);
      try {
        const upstream = await fetch(fetchUrl, {
          headers: flixHeaders(req.headers.get("range") ? { Range: req.headers.get("range")! } : undefined),
          signal: AbortSignal.timeout(45_000),
          redirect: "follow",
        });
        const contentType = upstream.headers.get("content-type") || "";
        const finalUrl = upstream.url || fetchUrl;
        const buf = new Uint8Array(await upstream.arrayBuffer());

        if (upstream.status >= 400) {
          return new Response(buf, {
            status: upstream.status,
            headers: {
              "content-type": contentType || "text/plain",
              "access-control-allow-origin": "*",
              "cache-control": "no-store",
              "x-flix-debug-upstream": String(upstream.status),
              "x-flix-debug-url": finalUrl.slice(0, 200),
            },
          });
        }

        const textPreview = new TextDecoder().decode(buf.slice(0, 16));
        const looksPlaylist =
          isPlaylistUrl(finalUrl, contentType) || textPreview.trimStart().startsWith("#EXT");

        if (looksPlaylist) {
          const body = new TextDecoder().decode(buf);
          if (!body.trimStart().startsWith("#EXTM3U")) {
            // Same guard as LocalStreamProxyCore: IP mismatch often returns HTML with 200
            return new Response(body, {
              status: 502,
              headers: {
                "content-type": "text/plain; charset=utf-8",
                "access-control-allow-origin": "*",
                "x-flix-debug": "not-m3u8",
              },
            });
          }
          const proxyBase = `http://${HOST}:${PORT}/proxy?url=`;
          const rewritten = rewritePlaylist(body, finalUrl, proxyBase);
          return new Response(rewritten, {
            status: 200,
            headers: {
              "content-type": "application/vnd.apple.mpegurl",
              "access-control-allow-origin": "*",
              "cache-control": "no-store",
              "x-flix-debug-rewritten": "1",
            },
          });
        }

        const outHeaders = new Headers({
          "content-type": contentType || "application/octet-stream",
          "access-control-allow-origin": "*",
          "cache-control": "no-store",
        });
        const cl = upstream.headers.get("content-length");
        if (cl) outHeaders.set("content-length", cl);
        const ar = upstream.headers.get("accept-ranges");
        if (ar) outHeaders.set("accept-ranges", ar);
        const cr = upstream.headers.get("content-range");
        if (cr) outHeaders.set("content-range", cr);

        return new Response(buf, { status: upstream.status, headers: outHeaders });
      } catch (e) {
        return new Response(`proxy error: ${e instanceof Error ? e.message : String(e)}`, {
          status: 502,
          headers: { "content-type": "text/plain", "access-control-allow-origin": "*" },
        });
      }
    }

    return new Response("Not found", { status: 404 });
  },
});

console.log(`[flix-debug] listening on http://${HOST}:${PORT}`);
console.log(`[flix-debug] open that URL to scrape + play flix with logs`);
console.log(`[flix-debug] streaming API: ${STREAMING_URL}`);
