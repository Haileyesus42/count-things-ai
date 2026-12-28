# Promo videos

- `countai-promo-en.mp4`: English
- `countai-promo-am.mp4`: Amharic, with English under each line

31 s each, 1080x1920 (9:16), 30 fps, with an original soundtrack (`countai-track.wav`). For TikTok, Telegram,
Facebook/Instagram Reels and WhatsApp Status.

The story follows the real path through the app: a real rebar bundle ("How many bars?"); the welcome screen, tap
Construction; the template grid, tap Rebar ends; the camera, tap the shutter; the counting screen; the model's real
marks appearing as a line scans the photo while the count climbs to 246; the result screen, tap Fix marks; the fix
screen, tap a mark and it turns into a cross; history with "No internet needed"; the end card ("For Android · Works
offline"). No download link yet: add one to the end card when the app is listed.

Everything shown is real: the rebar photo is from the test split of the Rebar dataset (depo-rwawy, Roboflow Universe,
CC BY 4.0; credited on the end card), the 246 marks are what the app's rebar model found on it, and the phone screens
are the app's screenshot tests rendered at full phone resolution.

## Files in src/

- `flow.html`: these videos (`__L__` = en or am, `__DETS__` = the marks)
- `fastcut.html`: an alternative fast-cut style (bold colour scenes, screens in the bottom half; `__L__` = en or am)
- `shoot.js`: renders one frame per 1/30 s: `node shoot.js all frames phones-en.html`
- `music.py`: the soundtrack, synthesised from scratch (no samples, nothing to license)

## Making them again

Needs Node with Playwright, ffmpeg and numpy. In a work folder put `fonts.css` + `fonts/` (Noto Sans Ethiopic and Inter
from Google Fonts, saved locally), `photo.png` (app/src/test/resources/photos/rebar-mid.png) and `hi/` with the app's
welcome, templates (Construction), camera, counting, result, fix and history screens per language (`welcome-en.png`...), recorded with
`Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, useDeviceResolution = true)` in ScreensTest (don't commit that change).
Replace `__DETS__` in the page with the `dets` of rebar-mid.png from reference-rebar.json, then:

    python3 src/music.py countai-track.wav '{"dur":31,"drums_end":28,"final":30,"bell":18.0,"cuts":[3,13,18,27],"clicks":[9.8],"ticks":[13.3,17.3],"pops":[4.8,7.5,20.3,22.0],"crosses":[22.25],"end":27}'
    node src/shoot.js all frames flow-en.html
    ffmpeg -framerate 30 -i frames/f%04d.png -i countai-track.wav -map 0:v -map 1:a -c:v libx264 -crf 18 -pix_fmt yuv420p \
      -af "loudnorm=I=-14:TP=-1.5:LRA=7" -c:a aac -b:a 192k -shortest -movflags +faststart countai-promo-en.mp4

The soundtrack is 120 BPM in A minor, with a whoosh on each scene change, a pop on each tap, a shutter click, ticks while the marks appear and a bell on 246.
