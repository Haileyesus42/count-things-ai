# Promo videos

- `qotari-promo-en.mp4`: English
- `qotari-promo-am.mp4`: Amharic, with English under each line

30 s each, 1080x1920 (9:16), 30 fps, with an original soundtrack (`qotari-track.wav`). For TikTok, Telegram,
Facebook/Instagram Reels and WhatsApp Status.

The story follows the real path through the redesigned app, in fast cuts:

| Time | Scene |
|---|---|
| 0–3 s | A real rebar bundle: "How many bars?" / "Counting by hand? Slow. Easy to lose count." |
| 3–5 s | The app opens on the camera; tap the job chip (Construction) |
| 5–11 s | The picker: Construction's templates, then Poultry & eggs, Pharmacy and Warehouse, back to Construction, tap Rebar ends |
| 11–14 s | The camera with Rebar ends chosen; tap the shutter (flash) |
| 14–18.5 s | The model's real marks appear as a line scans the photo; the count climbs to 246 |
| 18.5–23 s | The result screen with 246; a magnifier shows a "check me" ring, it is tapped and becomes a cross: 245 |
| 23–26 s | History with the day total, tap Share day; "No internet needed" |
| 26–30 s | End card: Qotari AI, "Count with a photo", "For Android · Works offline", photo credit |

Only rebar is counted on screen, because it is the only thing the app counts today. Add pipe and screw scenes once
their models are in the app, with their real counts.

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
`hi/` with these screens per language: `camera0-<l>.png` (startScreens camera_empty), `pick0..3-<l>.png`
(templateGridForEveryCategory cat0..3), and, recorded with `Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, useDeviceResolution = true)`
in ScreensTest (don't commit that change): `camera-<l>.png` (rebarCountedOnRealPhotos camera), `result-<l>.png`
(result_rebar_mid), `fix-<l>.png` (fix_rebar_mid), `history-<l>.png` (history_saved).
Replace `__DETS__` in the page with the `dets` of rebar-mid.png from photos/reference-rebar.json, then:

    python3 src/music.py qotari-track.wav '{"dur":30,"drums_end":28,"final":29.5,"bell":17.9,"cuts":[3,5,11.2,14,18.5,23,26],"clicks":[12.65],"ticks":[14.3,17.7],"pops":[4.2,6.1,7.3,8.5,9.5,10.7,21.3,24.6],"crosses":[21.45],"end":26}'
    node src/shoot.js all frames flow-en.html
    ffmpeg -framerate 30 -i frames/f%04d.png -i qotari-track.wav -map 0:v -map 1:a -c:v libx264 -crf 18 -pix_fmt yuv420p \
      -af "loudnorm=I=-14:TP=-1.5:LRA=7" -c:a aac -b:a 192k -shortest -movflags +faststart qotari-promo-en.mp4

Tap positions in the page (job chip, picker chips, Rebar ends row, shutter, the fixed mark, Share day) are pixels in those 1080x2340 screenshots;
find them again if the screens change. The soundtrack is 120 BPM in A minor, with a whoosh on each scene change, a
pop on each tap, a shutter click, ticks while the marks appear, a bell on 246 and a tick on the fix.
