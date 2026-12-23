# CountAI: notes for Claude

- Android app: Kotlin, Jetpack Compose, Material 3, Navigation Compose. minSdk 26, targetSdk 35. Debug app id: `com.countai.app.debug`.
- Build: `./gradlew assembleDebug`. Screenshot tests: `./gradlew recordPaparazziDebug` / `verifyPaparazziDebug`.
- Every screen opens by deep link: `adb shell am start -a android.intent.action.VIEW -d countai://screen/<route>`. Routes: welcome templates camera counting result fix blurry manual history credits. Templates takes `?cat=<0-5>`.
- The user's phone is usually connected over adb. After a change: build, `adb install -r`, open the changed screen, take a screenshot with `adb exec-out screencap -p > file.png` and look at it. Check `adb logcat` for `FATAL EXCEPTION` in com.countai.app.debug.
- Every user-facing string goes in `i18n/Strings.kt`, in both `En` and `Am`. Amharic rules: line height 1.6, no all-caps, small text at least 14sp (the `txt()` helper handles this), Western digits, Ethiopian local time.
- Category templates live in `data/Templates.kt`. Each category starts with Auto, so counting still works without choosing; draw tile icons with `TemplateIcon` shapes, never emoji.
- Use colours and spacing from `ui/theme/Theme.kt` only. Marks: filled amber = sure, hollow white ring = check me, cross = removed.
- This is demo data only. The product blueprint, including the API contract and pipeline, is linked in README.md.
