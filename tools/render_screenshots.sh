#!/usr/bin/env bash
set -euo pipefail

# Waymark Headless Screenshot & Visual Verification Runner
# Renders real Jetpack Compose Material 3 screens headlessly on the JVM via
# Robolectric Native Graphics — zero emulator required.

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SUITE="all"
OUT_DIR="$ROOT_DIR/screenshots"
FILTER=""
BUILD_GALLERY=true

usage() {
    cat <<'EOF'
Usage: ./tools/render_screenshots.sh [options]

Headlessly renders Waymark Compose screens to crisp PNGs for promotion and
visual/accessibility verification, without booting an Android emulator.

Options:
  --suite <all|promo|verify>  Which screenshot suite to render (default: all)
  --out <directory>           Output directory (default: ./screenshots)
  --filter <substring>        Only render scenarios matching id or title
  --no-gallery                Skip generating index.html and REPORT.md
  -h, --help                  Show this help message

Examples:
  ./tools/render_screenshots.sh
  ./tools/render_screenshots.sh --suite promo
  ./tools/render_screenshots.sh --suite verify --filter font_scale
EOF
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --suite)
            SUITE="${2:-}"
            shift 2
            ;;
        --out)
            OUT_DIR="${2:-}"
            shift 2
            ;;
        --filter)
            FILTER="${2:-}"
            shift 2
            ;;
        --no-gallery)
            BUILD_GALLERY=false
            shift
            ;;
        -h|--help)
            usage
            exit 0
            ;;
        *)
            echo "Unknown option: $1" >&2
            usage >&2
            exit 2
            ;;
    esac
done

case "$SUITE" in
    all|promo|verify) ;;
    *)
        echo "Invalid --suite '$SUITE'. Expected: all, promo, or verify." >&2
        exit 2
        ;;
esac

detect_java_home() {
    if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
        echo "$JAVA_HOME"
        return 0
    fi
    local candidates=(
        "$HOME/.gradle/jdks/jetbrains_s_r_o_-21-amd64-linux.2"
        "$HOME/.gradle/jdks"/*21*
        "/snap/android-studio/current/jbr"
        "/usr/lib/jvm/java-21-openjdk-amd64"
        "/usr/lib/jvm/temurin-21-jdk-amd64"
    )
    for dir in "${candidates[@]}"; do
        if [[ -d "$dir" && -x "$dir/bin/java" ]]; then
            echo "$dir"
            return 0
        fi
    done
    if command -v java >/dev/null 2>&1; then
        dirname "$(dirname "$(readlink -f "$(command -v java)")")"
        return 0
    fi
    return 1
}

JAVA_HOME_RESOLVED="$(detect_java_home || true)"
if [[ -z "$JAVA_HOME_RESOLVED" ]]; then
    echo "Error: Could not find JDK 21. Set JAVA_HOME and retry." >&2
    exit 1
fi

mkdir -p "$OUT_DIR"
ABS_OUT_DIR="$(cd "$OUT_DIR" && pwd)"
rm -f "$ABS_OUT_DIR/manifest.json"

echo "Waymark headless renderer"
echo "  JDK:    $JAVA_HOME_RESOLVED"
echo "  Suite:  $SUITE"
echo "  Output: $ABS_OUT_DIR"
if [[ -n "$FILTER" ]]; then
    echo "  Filter: $FILTER"
fi

GRADLE_ARGS=(
    ":app:testDebugUnitTest"
    "--tests" "app.audhd.tasktracker.screenshots.WaymarkScreenshotRendererTest"
    "--rerun-tasks"
    "-Dwaymark.screenshots.enabled=true"
    "-Dwaymark.screenshots.suite=$SUITE"
    "-Dwaymark.screenshots.outDir=$ABS_OUT_DIR"
)
if [[ -n "$FILTER" ]]; then
    GRADLE_ARGS+=("-Dwaymark.screenshots.filter=$FILTER")
fi

(
    cd "$ROOT_DIR"
    JAVA_HOME="$JAVA_HOME_RESOLVED" ./gradlew "${GRADLE_ARGS[@]}"
)

if [[ "$BUILD_GALLERY" == "true" ]]; then
    python3 "$ROOT_DIR/tools/build_gallery.py" "$ABS_OUT_DIR"
fi

echo ""
echo "Done! Rendered screenshots in: $ABS_OUT_DIR"
if [[ "$BUILD_GALLERY" == "true" ]]; then
    echo "  Gallery: $ABS_OUT_DIR/index.html"
    echo "  Report:  $ABS_OUT_DIR/REPORT.md"
fi
