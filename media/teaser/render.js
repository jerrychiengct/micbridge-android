// Renders a teaser page frame by frame through its seek(t) timeline.
//   node render.js sheet [page] [query]                 -> out/sheet.png, a contact sheet of 12 frames
//   node render.js video [page] [query] [fps] [music]   -> out/<page><query>.mp4 (H.264, silent unless music given)
// Examples:
//   node render.js video teaser.html
//   node render.js video teaser-users.html r=916        (9:16, 1080x1920)
//   node render.js video teaser-users.html "" 30 music.m4a
// Needs Playwright with Chromium and ffmpeg on PATH. A music file must be licensed; it is trimmed and faded.
const { chromium } = require('playwright');
const { spawn } = require('child_process');
const fs = require('fs'), path = require('path');

const dir = __dirname, out = path.join(dir, 'out');  // scratch output; move finished videos up a level
fs.mkdirSync(out, { recursive: true });
const [mode = 'sheet', pageFile = 'teaser.html', query = '', fpsArg = '30', music] = process.argv.slice(2);

(async () => {
  const browser = await chromium.launch();
  const probe = await browser.newPage();
  await probe.addInitScript(() => { window.RENDER = true; });
  const url = 'file://' + path.join(dir, pageFile) + (query ? '?' + query : '');
  await probe.goto(url);
  const [w, h] = await probe.evaluate(() => window.SIZE || [1920, 1080]);
  await probe.close();
  const page = await browser.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: 1 });
  await page.addInitScript(() => { window.RENDER = true; });
  await page.goto(url);
  await page.evaluate(() => window.ready);
  await page.evaluate(() => document.fonts.ready);
  const stage = await page.$('#stage');
  const duration = await page.evaluate(() => window.DURATION);

  if (mode === 'sheet') {
    const times = Array.from({ length: 12 }, (_, i) => +(duration * (i + .5) / 12).toFixed(2));
    const shots = [];
    for (const t of times) { await page.evaluate(t => window.seek(t), t); shots.push((await stage.screenshot({ type: 'jpeg', quality: 80 })).toString('base64')); }
    const cols = w > h ? 4 : 6;
    const sheet = await browser.newPage({ viewport: { width: 1920, height: 1200 } });
    await sheet.setContent(`<body style="margin:0;background:#222;display:grid;grid-template-columns:repeat(${cols},1fr);gap:8px;padding:8px;font:16px monospace;color:#aaa">${shots.map((s, i) => `<div><img style="width:100%;display:block" src="data:image/jpeg;base64,${s}"><div>${times[i]} s</div></div>`).join('')}</body>`);
    await sheet.screenshot({ path: path.join(out, 'sheet.png'), fullPage: true });
    console.log(path.join(out, 'sheet.png'));
  } else {
    const fps = +fpsArg, frames = Math.round(duration * fps);
    const file = path.join(out, pageFile.replace('.html', '') + (query ? '-' + query.replace(/\W/g, '') : '') + '.mp4');
    const args = ['-y', '-loglevel', 'error', '-f', 'image2pipe', '-framerate', String(fps), '-i', '-'];
    if (music) args.push('-i', music, '-filter_complex', `[1:a]atrim=0:${duration},afade=t=in:d=1.5,afade=t=out:st=${duration - 2.5}:d=2.5,volume=0.8[a]`, '-map', '0:v', '-map', '[a]', '-c:a', 'aac', '-b:a', '192k', '-shortest');
    args.push('-c:v', 'libx264', '-preset', 'slow', '-crf', '17', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', file);
    const ff = spawn('ffmpeg', args, { stdio: ['pipe', 'inherit', 'inherit'] });
    const done = new Promise((res, rej) => ff.on('close', c => c === 0 ? res() : rej(new Error('ffmpeg exited ' + c))));
    for (let f = 0; f < frames; f++) {
      await page.evaluate(t => window.seek(t), f / fps);
      const png = await stage.screenshot({ type: 'png' });
      if (!ff.stdin.write(png)) await new Promise(r => ff.stdin.once('drain', r));
      if (f % (fps * 5) === 0) process.stdout.write(`${(f / fps).toFixed(0)}s `);
    }
    ff.stdin.end(); await done; console.log('\n' + file);
  }
  await browser.close();
})();
