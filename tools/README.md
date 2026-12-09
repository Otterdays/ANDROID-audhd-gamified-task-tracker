# Waymark Tools

Lightweight, headless tools for rendering real Jetpack Compose screens to PNGs for promotion and visual/accessibility verification—without booting an Android emulator.

## Headless Screenshot & Visual Verification Renderer

```bash
./tools/render_screenshots.sh
```

### How it works

1. Auto-detects JDK 21 (`$JAVA_HOME`, `~/.gradle/jdks/`, Android Studio JBR, or system JDK).
2. Runs [WaymarkScreenshotRendererTest.kt](../app/src/test/java/app/audhd/tasktracker/screenshots/WaymarkScreenshotRendererTest.kt) on the JVM using **Robolectric Native Graphics** (`@GraphicsMode(GraphicsMode.Mode.NATIVE)`) + **Jetpack Compose UI Test** against our actual Material 3 screens and bundled `Atkinson Hyperlegible Next` font.
3. Captures crisp PNGs into `screenshots/promo/` and `screenshots/verify/` plus a structured `screenshots/manifest.json`.
4. Runs automated checks on every rendered screen:
   - Non-blank visual bitmap check.
   - Banned shame-copy semantics check (`overdue`, `failed`, `lazy`, `you're behind`, `streak broken`).
   - Minimum `48dp` interactive touch-target check on clickable nodes.
5. Generates an offline Quiet Wayfinder contact sheet (`screenshots/index.html`) and Markdown summary (`screenshots/REPORT.md`) via [build_gallery.py](build_gallery.py).

### Options

```bash
# Render promotion screenshots only (Light, Dark, One-Thing, Detail, Routines, Progress, Rest Day, Settings)
./tools/render_screenshots.sh --suite promo

# Render visual & accessibility verification suite only (High-Contrast, Calm Mode, 1.5x/2.0x font scale, RTL, Sheets, Tablet Rail)
./tools/render_screenshots.sh --suite verify

# Render only matching scenarios (fast single-screen check)
./tools/render_screenshots.sh --filter font_scale

# Custom output folder
./tools/render_screenshots.sh --out ./captures/review
```

### Limits & evidence humility

Headless JVM captures catch layout truncation, font-scale overflow, theme contrast tokens, RTL mirroring, and touch-target regressions quickly, and produce clean promotional PNGs. They do **not** replace manual testing on a physical Android device or emulator with TalkBack, Switch Access, Voice Access, hardware keyboard, and Android Accessibility Scanner (`docs/04-accessibility-and-sensory-design.md`, `docs/08-open-questions-and-validation.md`).
