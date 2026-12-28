# Qotari AI website

A one-page landing site for Qotari AI: `index.html` plus the app screenshots in `img/`. It uses the app's own colours (`ui/theme/Theme.kt`) and needs no build step. To refresh the screenshots, run `./gradlew recordPaparazziDebug` and convert the new snapshots to WebP into `img/`.

- **Preview:** open `index.html` in a browser.
- **Host it:** GitHub Pages serves only the repository root or `/docs`, so for Pages copy `index.html` and `img/` into `docs/`. Netlify or Cloudflare Pages can serve the `website/` folder as it is.

The Google Play button says "Coming soon" and has no link yet. Once the app is on Play, replace the "Google Play · coming soon" label in `index.html` with a link. The Amharic text is a draft that needs a native speaker to check it.
