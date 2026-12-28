# count-things-ai

Qotari AI is an AI photo-counting app for Android, built for workers in Ethiopia. You take a photo, the AI decides what to count, marks every item and gives a total. You fix any wrong marks, then save or share the count.

This repository holds the **debug build**: all 9 screens from the design, in English and Amharic, running on demo data. There's no real camera, AI or payment yet.

- Project blueprint: https://claude.ai/artifact/44Qaes5qFCsjRz95sWb6rK
- Design canvas: https://claude.ai/artifact/Ncg9SaGPxDGj7nAZi7p1UP

## Screens

| # | Route | Screen |
|---|---|---|
| 1 | `welcome` | Language and job category. Tapping a category opens its templates |
| 2 | `templates` | Grid of templates for the chosen category, with Auto (AI decides) first |
| 3 | `camera` | Camera. The pill at the top shows the template; tap it to change. Long-press the shutter to simulate a blurry photo |
| 4 | `counting` | Counting progress (moves on to Result after about 3 s) |
| 5 | `result` | Result with marks, total and second-guess chip |
| 6 | `fix` | Fix marks (tap a mark to remove it, tap empty space to add one, undo) |
| 7 | `blurry` | Too blurry to count |
| 8 | `manual` | Manual tap counter (free, offline) |
| 9 | `history` | Saved counts, with Ethiopian local time in Amharic |
| 10 | `credits` | Credit packs, Telebirr and Chapa (local only, no payment) |

The app opens on a debug list of all screens, with an English/አማርኛ switch.

### Category templates

| Category | Templates (after Auto) |
|---|---|
| Construction | Rebar ends, pipes, concrete blocks, bricks, corrugated sheets, poles and timber, cement sacks |
| Poultry and eggs | Eggs, egg trays, chickens, chicks, feed sacks |
| Pharmacy | Tablets, capsules, blister packs, medicine boxes, bottles and vials |
| Warehouse | Cartons, sacks, pallets, crates, bottles, cans |
| Farm | Seedlings, fruit, sheep and goats, cattle, coffee sacks |
| Other | People, bottles, chairs, tyres, logs |

Templates live in `data/Templates.kt`. To add one, add a line to its category's list, with English and Amharic names and a pictogram shape. Open a category's grid directly with `countai://screen/templates?cat=<0-5>`, in the order of the table above.

## Build

You need JDK 17 or newer and the Android SDK (platform 35). Create `local.properties` with `sdk.dir=/path/to/Android/Sdk`, or set `ANDROID_HOME`. Then:

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install and open screens with adb

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -a android.intent.action.VIEW -d countai://screen/result
```

To screenshot every screen into `~/countai-shots`:

```bash
mkdir -p ~/countai-shots && for s in welcome templates camera counting result fix blurry manual history credits; do adb shell am start -a android.intent.action.VIEW -d countai://screen/$s >/dev/null; sleep 2; adb exec-out screencap -p > ~/countai-shots/$s.png; done
```

## Screenshot tests

[Paparazzi](https://github.com/cashapp/paparazzi) renders every screen in both languages on the JVM, with no device needed:

```bash
./gradlew recordPaparazziDebug   # write reference images to app/src/test/snapshots
./gradlew verifyPaparazziDebug   # fail if a screen changed
```

`screenshots/` holds contact sheets of all screens.

## Code map

- `app/src/main/java/com/countai/app/ui/theme/Theme.kt`: design tokens (colours, spacing, radii, 48dp touch target)
- `i18n/Strings.kt`: every string, in English and Amharic. The Amharic is a draft that still needs a native-speaker review.
- `data/Demo.kt`: demo rebar bundle, history and credits
- `ui/Components.kt`: buttons, chips, tabs, the photo and its marks
- `ui/screens/`: `LightScreens.kt` (Welcome, History, Credits) and `DarkScreens.kt` (photo screens)
- `nav/AppNav.kt`: routes, deep links (`countai://screen/<route>`) and the debug index
