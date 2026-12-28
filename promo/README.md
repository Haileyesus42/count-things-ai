# Promo video

`countai-promo-am.mp4`: 26 s, 1080x1920 (9:16), no sound. For TikTok, Telegram, Facebook/Instagram Reels and WhatsApp Status.
Amharic captions with English underneath.

Everything in it is real: the rebar photo is from the test split of the Rebar dataset (depo-rwawy, Roboflow Universe,
CC BY 4.0; the credit is on the end card), the 246 marks are what the app's rebar model found on it, and the phone
screens are the app's screenshot tests.

To make it again (needs Node with Playwright and ffmpeg): copy `src/` to a folder with `fonts.css` + `fonts/`
(Noto Sans Ethiopic and Inter from Google Fonts), the app screenshots it names (result-am.png, fix-am.png,
history-am.png), `photo.png` (app/src/test/resources/photos/rebar-mid.png) and write `index.html` from
`promo.html` with `__DETS__` replaced by that photo's `dets` from reference-rebar.json. Then:

    node shoot.js all frames
    ffmpeg -framerate 30 -i frames/f%04d.png -c:v libx264 -crf 18 -pix_fmt yuv420p -movflags +faststart countai-promo-am.mp4
