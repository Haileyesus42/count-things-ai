# Promo videos

- `countai-promo-en.mp4`: English
- `countai-promo-am.mp4`: Amharic

23 s each, 1080x1920 (9:16), 30 fps, with an original soundtrack (`countai-track.wav`). For TikTok, Telegram, Facebook/Instagram Reels and WhatsApp Status.
Fast cuts on bold colour backgrounds, with the real app screens in the bottom half.

Everything shown is real: the rebar photo is from the test split of the Rebar dataset (depo-rwawy, Roboflow Universe,
CC BY 4.0; credited on the end card), the 246 marks and the count are what the app's rebar model found on it, and the
phone screens are the app's screenshot tests rendered at full phone resolution.

## Making them again

Needs Node with Playwright and ffmpeg. In a work folder put:
- `fonts.css` and `fonts/`: Noto Sans Ethiopic and Inter from Google Fonts, saved locally
- `photo.png`: app/src/test/resources/photos/rebar-mid.png
- `hi/`: result, fix, history and camera screens for `en` and `am` (`camera-en.png`...), recorded with
  `Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, useDeviceResolution = true)` in ScreensTest (don't commit that change)
- `index-en.html` / `index-am.html`: `src/promo.html` with `__L__` set to the language and `__DETS__` set to the
  `dets` of rebar-mid.png from reference-rebar.json

Then for each language:

    node src/shoot.js all frames index-en.html
    ffmpeg -framerate 30 -i frames/f%04d.png -c:v libx264 -crf 18 -pix_fmt yuv420p -movflags +faststart countai-promo-en.mp4

## Soundtrack

`countai-track.wav` is original, made by `src/music.py` (synthesised, no samples): 120 BPM in A minor, every scene
cut on a beat, a shutter click when the photo is taken, ticks while the marks appear, a bell on "246", a pop and a
cross sound on the fix tap. It's yours to use anywhere, with no copyright claims. Mixed into the videos at -14 LUFS:

    python3 src/music.py countai-track.wav     # needs numpy
    ffmpeg -framerate 30 -i frames/f%04d.png -i countai-track.wav -map 0:v -map 1:a -c:v libx264 -crf 18 -pix_fmt yuv420p \
      -af "loudnorm=I=-14:TP=-1.5:LRA=7" -c:a aac -b:a 192k -shortest -movflags +faststart countai-promo-en.mp4
