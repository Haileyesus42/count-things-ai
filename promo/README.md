# Promo videos

- `qotari-promo-en.mp4`: English
- `qotari-promo-am.mp4`: Amharic, with English under each line

23 s each, 1080x1920 (9:16), 30 fps, with an original soundtrack (`qotari-track.wav`). For TikTok, Telegram,
Facebook/Instagram Reels and WhatsApp Status.

The story follows the real path through the redesigned app, in fast cuts:

| Time | Scene |
|---|---|
| 0–3 s | A real rebar bundle: "How many bars?" / "Counting by hand? Slow. Easy to lose count." |
| 3–7 s | The app opens on the live camera: tap Rebar ends on the job rail, tap the shutter (flash) |
| 7–11.5 s | The model's real marks appear as a line scans the photo; the count climbs to 246 |
| 11.5–16 s | The result screen with 246; a magnifier shows a "check me" ring, it is tapped and becomes a cross: 245 |
| 16–19 s | History with the day total, tap Share day; "No internet needed" |
| 19–23 s | End card: Qotari AI, "Count with a photo", "For Android · Works offline", photo credit |

No download link yet: add one to the end card when the app is listed.

Everything shown is real: the rebar photo is from the test split of the Rebar dataset (depo-rwawy, Roboflow Universe,
CC BY 4.0; credited on the end card), the 246 marks are what the app's rebar model found on it, and the phone screens
are the app's screenshot tests rendered at full phone resolution. The History screen is the screenshot test's own
history (two real counts, 46 and 246), so its total is 292.

## Files in src/

- `flow.html`: these videos (`__L__` = en or am, `__DETS__` = the marks)
- `fastcut.html`: an older alternative style (bold colour scenes, screens in the bottom half)
- `shoot.js`: renders one frame per 1/30 s: `node shoot.js all frames flow-en.html`
- `music.py`: the soundtrack, synthesised from scratch (no samples, nothing to license)

## Making them again

Needs Node with Playwright, ffmpeg and numpy. In a work folder put `fonts.css` + `fonts/` (Noto Sans Ethiopic, Inter
and Barlow Condensed from Google Fonts, saved locally), `photo.png` (app/src/test/resources/photos/rebar-mid.png) and
`hi/` with these screens per language, recorded with `Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, useDeviceResolution = true)`
in ScreensTest (don't commit that change): `camera-<l>.png` (rebarCountedOnRealPhotos camera), `result-<l>.png`
(result_rebar_mid), `fix-<l>.png` (fix_rebar_mid), `history-<l>.png` (history_saved).
Replace `__DETS__` in the page with the `dets` of rebar-mid.png from photos/reference-rebar.json, then:

    python3 src/music.py qotari-track.wav '{"dur":23,"drums_end":21,"final":22.5,"bell":10.9,"cuts":[3,7,11.5,16,19],"clicks":[5.65],"ticks":[7.3,10.7],"pops":[4.2,14.3,17.6],"crosses":[14.45],"end":19}'
    node src/shoot.js all frames flow-en.html
    ffmpeg -framerate 30 -i frames/f%04d.png -i qotari-track.wav -map 0:v -map 1:a -c:v libx264 -crf 18 -pix_fmt yuv420p \
      -af "loudnorm=I=-14:TP=-1.5:LRA=7" -c:a aac -b:a 192k -shortest -movflags +faststart qotari-promo-en.mp4

Tap positions in the page (job chip, shutter, the fixed mark, Share day) are pixels in those 1080x2340 screenshots;
find them again if the screens change. The soundtrack is 120 BPM in A minor, with a whoosh on each scene change, a
pop on each tap, a shutter click, ticks while the marks appear, a bell on 246 and a tick on the fix.
