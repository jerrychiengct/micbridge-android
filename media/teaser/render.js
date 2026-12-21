// Renders teaser.html frame by frame through its seek(t) timeline.
//   node render.js sheet            -> out/sheet.png (contact sheet of key moments)
//   node render.js video [fps]      -> out/micbridge-teaser.mp4 (H.264, 1920x1080, silent)
//   node render.js video 30 music.m4a  -> also muxes a licensed music bed, faded in and out
// Needs Playwright with Chromium and ffmpeg on PATH.
const { chromium } = require('playwright');
const { spawn } = require('child_process');
const fs = require('fs'), path = require('path');

const dir = __dirname, out = path.join(dir, 'out');  // scratch output; move finished videos up a level
fs.mkdirSync(out, { recursive: true });
const [mode = 'sheet', fpsArg = '30', music] = process.argv.slice(2);

async function open() {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1920, height: 1080 }, deviceScaleFactor: 1 });
  await page.addInitScript(() => { window.RENDER = true; });
  await page.goto('file://' + path.join(dir, 'teaser.html'));
  await page.evaluate(() => window.ready);
  await page.evaluate(() => document.fonts.ready);
  return { browser, page, stage: await page.$('#stage') };
}

(async () => {
  const { browser, page, stage } = await open();
  const duration = await page.evaluate(() => window.DURATION);

  if (mode === 'sheet') {
    const times = [1.5, 3.4, 8.2, 11.4, 14.0, 17.6, 20.8, 23.6, 26.6, 30.5, 35.5, 40.5];
    const shots = [];
    for (const t of times) { await page.evaluate(t => window.seek(t), t); shots.push((await stage.screenshot({ type: 'jpeg', quality: 80 })).toString('base64')); }
    const sheet = await browser.newPage({ viewport: { width: 1920, height: 1160 } });
    await sheet.setContent(`<body style="margin:0;background:#222;display:grid;grid-template-columns:repeat(4,1fr);gap:8px;padding:8px;font:16px monospace;color:#aaa">${shots.map((s, i) => `<div><img style="width:100%;display:block" src="data:image/jpeg;base64,${s}"><div>${times[i]} s</div></div>`).join('')}</body>`);
    await sheet.screenshot({ path: path.join(out, 'sheet.png'), fullPage: true });
  } else {
    const fps = +fpsArg, frames = Math.round(duration * fps), file = path.join(out, 'micbridge-teaser.mp4');
    const args = ['-y', '-loglevel', 'error', '-f', 'image2pipe', '-framerate', String(fps), '-i', '-'];
    if (music) args.push('-i', music, '-filter_complex', `[1:a]atrim=0:${duration},afade=t=in:d=1.5,afade=t=out:st=${duration - 2.5}:d=2.5,volume=0.8[a]`, '-map', '0:v', '-map', '[a]', '-c:a', 'aac', '-b:a', '192k', '-shortest');
    args.push('-c:v', 'libx264', '-preset', 'slow', '-crf', '17', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', file);
    const ff = spawn('ffmpeg', args, { stdio: ['pipe', 'inherit', 'inherit'] });
    const done = new Promise((res, rej) => ff.on('close', c => c === 0 ? res() : rej(new Error('ffmpeg exited ' + c))));
    for (let f = 0; f < frames; f++) {
      await page.evaluate(t => window.seek(t), f / fps);
      const png = await stage.screenshot({ type: 'png' });
      if (!ff.stdin.write(png)) await new Promise(r => ff.stdin.once('drain', r));
      if (f % fps === 0) process.stdout.write(`\r${(f / fps).toFixed(0)} / ${duration} s`);
    }
    ff.stdin.end(); await done; console.log('\n' + file);
  }
  await browser.close();
})();
