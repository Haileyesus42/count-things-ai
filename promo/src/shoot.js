const { chromium } = require('playwright');
(async () => {
  const [mode, out] = [process.argv[2], process.argv[3]];
  const b = await chromium.launch(); const p = await b.newPage({ viewport: { width: 1080, height: 1920 }, deviceScaleFactor: 1 });
  await p.goto('file://' + process.cwd() + '/index.html'); await p.evaluate(() => document.fonts.ready);
  const fs = require('fs');
  if (mode === 'check') {
    for (const t of [2, 4.5, 7.5, 10.8, 13, 16.5, 20.5, 24.5]) { await p.evaluate(t => render(t), t); await p.screenshot({ path: `${out}/t${t}.png` }); }
  } else {
    const fps = 30, dur = await p.evaluate(() => DUR);
    for (let i = 0; i < dur * fps; i++) { await p.evaluate(t => render(t), i / fps); await p.screenshot({ path: `${out}/f${String(i).padStart(4, '0')}.png` }); }
  }
  await b.close();
})();
