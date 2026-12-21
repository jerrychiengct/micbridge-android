// Renders the GitHub page graphics from the real app renders in this folder:
// node render.js  ->  hero.png, screens.png, social-preview.png
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
const dir = __dirname;
const img = f => 'data:image/png;base64,' + fs.readFileSync(path.join(dir, 'renders', f)).toString('base64');
const mark = fs.readFileSync(path.join(dir, '../../../branding/glass/micbridge-glass-mark.svg'), 'utf8').replace(/width="\d+" height="\d+"/, 'width="100%" height="100%"');
const base = `
  *{margin:0;box-sizing:border-box} body{font-family:Inter,'Helvetica Neue',Arial,sans-serif;color:#F5F5F7;-webkit-font-smoothing:antialiased}
  .stage{position:relative;overflow:hidden;background:radial-gradient(120% 90% at 12% 0%,#24242a 0%,#0b0b0d 45%,#000 100%)}
  .grain{position:absolute;inset:0;background:linear-gradient(180deg,rgba(255,255,255,.05),rgba(255,255,255,0) 35%)}
  .phone{position:relative;border-radius:58px;padding:12px;background:linear-gradient(160deg,#3a3a40,#121214 40%,#0a0a0b 70%,#2a2a2f);box-shadow:0 40px 90px rgba(0,0,0,.7),0 0 0 1px rgba(255,255,255,.08) inset}
  .phone img{display:block;width:100%;border-radius:47px}
  .phone::after{content:"";position:absolute;inset:12px;border-radius:47px;background:linear-gradient(125deg,rgba(255,255,255,.10),rgba(255,255,255,0) 30%);pointer-events:none}
  .eyebrow{font-size:15px;letter-spacing:.28em;text-transform:uppercase;color:#9A9AA1;font-weight:500}
  .chip{display:inline-block;padding:10px 18px;border-radius:999px;border:1px solid rgba(255,255,255,.16);background:linear-gradient(180deg,rgba(255,255,255,.09),rgba(255,255,255,.03));font-size:16px;color:#D8D8DD;margin-right:10px}
  .live{color:#FF453A}`;
const pages = {
  'hero.png': [1600, 760, `
  <div class="stage" style="width:1600px;height:760px"><div class="grain"></div>
    <div style="position:absolute;left:110px;top:150px;width:700px">
      <div style="display:flex;align-items:center;gap:18px;margin-bottom:46px"><div style="width:84px;height:52px">${mark}</div><div style="font-size:34px;font-weight:500;letter-spacing:-.01em">MicBridge</div></div>
      <div class="eyebrow">Live voice · on your phone</div>
      <div style="font-size:86px;font-weight:300;letter-spacing:-.035em;line-height:1.02;margin:18px 0 26px">Your voice,<br>amplified<span class="live">.</span></div>
      <div style="font-size:23px;line-height:1.5;color:#B4B4BB;max-width:580px">Turn your Android phone and the speaker you already own into a live speech setup for lessons, workshops and talks.</div>
      <div style="margin-top:38px"><span class="chip">Version 1.0</span><span class="chip">Free</span><span class="chip">Android 8+</span><span class="chip">Processed on device</span></div>
    </div>
    <div class="phone" style="position:absolute;right:300px;top:110px;width:330px;transform:rotate(-4deg)"><img src="${img('black-muted.png')}"></div>
    <div class="phone" style="position:absolute;right:70px;top:60px;width:350px;transform:rotate(3deg)"><img src="${img('black-live.png')}"></div>
  </div>`],
  'screens.png': [1600, 900, `
  <div class="stage" style="width:1600px;height:900px;display:flex;gap:48px;justify-content:center;padding-top:70px"><div class="grain"></div>
    ${[['black-live.png','Live','Your voice is reaching the speaker. The ring traces your level.'],
       ['black-guard.png','Clean sound','Hum filter and Feedback guard, on from the start.'],
       ['black-effects.png','Effects','17 original voices for speaking and performance.'],
       ['light-live.png','Light glass','Four themes. Black glass is the default.']].map(([f,t,s])=>`
      <div style="width:320px;position:relative"><div class="phone"><img src="${img(f)}"></div>
      <div style="margin-top:28px;font-size:22px;font-weight:500">${t}</div><div style="margin-top:6px;font-size:16px;line-height:1.45;color:#9A9AA1">${s}</div></div>`).join('')}
  </div>`],
  'social-preview.png': [1280, 640, `
  <div class="stage" style="width:1280px;height:640px"><div class="grain"></div>
    <div style="position:absolute;left:90px;top:120px;width:640px">
      <div style="display:flex;align-items:center;gap:16px;margin-bottom:40px"><div style="width:74px;height:46px">${mark}</div><div style="font-size:30px;font-weight:500">MicBridge</div></div>
      <div style="font-size:76px;font-weight:300;letter-spacing:-.035em;line-height:1.03">Your voice,<br>amplified<span class="live">.</span></div>
      <div style="font-size:22px;line-height:1.5;color:#B4B4BB;margin-top:24px;max-width:520px">Phone mic in, your speaker out. A free Android app.</div>
    </div>
    <div class="phone" style="position:absolute;right:110px;top:70px;width:300px;transform:rotate(3deg)"><img src="${img('black-live.png')}"></div>
  </div>`],
};
(async () => {
  const browser = await chromium.launch();
  for (const [file, [w, h, body]] of Object.entries(pages)) {
    const page = await browser.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: 2 });
    await page.setContent(`<html><head><style>${base}</style></head><body>${body}</body></html>`);
    await page.screenshot({ path: path.join(dir, file) });
    await page.close();
  }
  await browser.close();
})();
