# CountAI: notes for Claude

- Android app: Kotlin, Jetpack Compose, Material 3, Navigation Compose. minSdk 26, targetSdk 35. Debug app id: `com.countai.app.debug`.
- Build: `./gradlew assembleDebug`. Screenshot tests: `./gradlew recordPaparazziDebug` / `verifyPaparazziDebug`.
- Every screen opens by deep link: `adb shell am start -a android.intent.action.VIEW -d countai://screen/<route>`. Routes: welcome templates camera counting result fix blurry manual history credits. Templates takes `?cat=<0-5>`.
- The user's phone is usually connected over adb. After a change: build, `adb install -r`, open the changed screen, take a screenshot with `adb exec-out screencap -p > file.png` and look at it. Check `adb logcat` for `FATAL EXCEPTION` in com.countai.app.debug.
- Every user-facing string goes in `i18n/Strings.kt`, in both `En` and `Am`. Amharic rules: line height 1.6, no all-caps, small text at least 14sp (the `txt()` helper handles this), Western digits, Ethiopian local time.
- Category templates live in `data/Templates.kt`. Each category starts with Auto, so counting still works without choosing; draw tile icons with `TemplateIcon` shapes, never emoji.
- Use colours and spacing from `ui/theme/Theme.kt` only. Marks: filled amber = sure, hollow white ring = check me, cross = removed.
- Counting is real and runs on the phone: `count/` holds the RF-DETR pipeline (`Detector.kt`: prep, decode, tiling, model registry; `OrtEngine.kt`: ONNX Runtime; `Session.kt`: photo in, detections and corrections out). Models live in `assets/models/`; `Models.byTemplate` says which model and classes count each template. A template with no model shows "Can't count X yet", never a made-up number.
- Shipped model: the user's RF-DETR Base rebar model (int8, `rebar-rfdetr-base-int8.onnx`), for Construction → Rebar ends and Auto in Construction. Every other template has no model yet and says so. Accuracy and limits are in training/README.md.
- Tests use real rebar photos only (`app/src/test/resources/photos`, sources in SOURCES.md). `CounterTest` checks the Kotlin pipeline against RF-DETR's Python output and the real bar counts; `ScreensTest` renders screens from real counts. Never add drawn or invented photos or counts, and never test with things the app doesn't count. Keep ONNX Runtime in the app at the same version as the Python used for references.
- The product blueprint, including the API contract and pipeline, is linked in README.md.
