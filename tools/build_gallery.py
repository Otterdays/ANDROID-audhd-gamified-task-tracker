#!/usr/bin/env python3
"""
Builds an offline Quiet Wayfinder HTML visual review gallery (index.html) and
Markdown verification report (REPORT.md) from manifest.json + rendered PNGs.
Uses Python standard library only.
"""

from __future__ import annotations

import html
import json
import struct
import sys
from pathlib import Path


def read_png_dimensions(path: Path) -> tuple[int, int] | None:
    try:
        with path.open("rb") as f:
            header = f.read(24)
        if len(header) < 24 or header[:8] != b"\x89PNG\r\n\x1a\n":
            return None
        width, height = struct.unpack(">II", header[16:24])
        return width, height
    except OSError:
        return None


def main() -> int:
    if len(sys.argv) < 2:
        print("Usage: build_gallery.py <screenshots_dir>", file=sys.stderr)
        return 2

    out_dir = Path(sys.argv[1]).resolve()
    manifest_path = out_dir / "manifest.json"
    if not manifest_path.exists():
        print(f"Error: manifest not found at {manifest_path}", file=sys.stderr)
        return 1

    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    records = manifest.get("records", [])

    # Verify each PNG on disk
    enriched = []
    for rec in records:
        img_path = out_dir / rec["relativePath"]
        size_kb = round(img_path.stat().st_size / 1024, 1) if img_path.exists() else 0.0
        dims = read_png_dimensions(img_path) if img_path.exists() else None
        warnings = list(rec.get("warnings", []))
        status = rec.get("status", "PASS")
        if dims is None:
            warnings.append("Missing or invalid PNG file on disk.")
            status = "FAIL"
        enriched.append({
            **rec,
            "sizeKb": size_kb,
            "verifiedDims": dims,
            "warnings": warnings,
            "status": status,
        })

    write_markdown_report(out_dir / "REPORT.md", manifest, enriched)
    write_html_gallery(out_dir / "index.html", manifest, enriched)
    return 0


def write_markdown_report(report_path: Path, manifest: dict, records: list[dict]) -> None:
    lines = [
        "# Waymark Headless Screenshot & Verification Report",
        "",
        f"- **Suite:** `{manifest.get('generatedSuite', 'all')}`",
        f"- **Rendered:** {len(records)} screens",
        f"- **Pass:** {sum(1 for r in records if r['status'] == 'PASS')} · "
        f"**Warn:** {sum(1 for r in records if r['status'] == 'WARN')} · "
        f"**Fail:** {sum(1 for r in records if r['status'] == 'FAIL')}",
        "",
        "| Suite | ID | Title | Theme | Font | Dir | Size (px) | File (KB) | Status | Notes |",
        "|---|---|---|---|---|---|---|---|---|---|",
    ]
    for r in records:
        notes = "; ".join(r["warnings"]) if r["warnings"] else "OK"
        lines.append(
            f"| `{r['suite']}` | `{r['id']}` | {r['title']} | {r['theme']} | "
            f"{r['fontScale']:.1f}x | {r['layoutDirection']} | "
            f"{r['widthPx']}x{r['heightPx']} | {r['sizeKb']} | **{r['status']}** | {notes} |"
        )
    lines.append("")
    report_path.write_text("\n".join(lines), encoding="utf-8")


def write_html_gallery(html_path: Path, manifest: dict, records: list[dict]) -> None:
    promo = [r for r in records if r["suite"] == "promo"]
    verify = [r for r in records if r["suite"] == "verify"]

    def render_cards(items: list[dict]) -> str:
        cards = []
        for r in items:
            badge_class = {
                "PASS": "badge-pass",
                "WARN": "badge-warn",
                "FAIL": "badge-fail",
            }.get(r["status"], "badge-pass")
            warn_html = ""
            if r["warnings"]:
                warn_items = "".join(
                    f"<li>{html.escape(w)}</li>" for w in r["warnings"]
                )
                warn_html = f'<ul class="warnings">{warn_items}</ul>'
            cards.append(
                f"""
                <article class="card">
                  <div class="card-head">
                    <h3>{html.escape(r['title'])}</h3>
                    <span class="badge {badge_class}">{html.escape(r['status'])}</span>
                  </div>
                  <div class="meta">
                    <span>{html.escape(r['theme'])}</span>
                    <span>{r['fontScale']:.1f}x font</span>
                    <span>{html.escape(r['layoutDirection'])}</span>
                    <span>{r['widthPx']}×{r['heightPx']} px ({r['sizeKb']} KB)</span>
                  </div>
                  <a href="{html.escape(r['relativePath'])}" target="_blank" rel="noopener">
                    <img src="{html.escape(r['relativePath'])}" alt="{html.escape(r['title'])}" loading="lazy" />
                  </a>
                  {warn_html}
                </article>
                """
            )
        return "\n".join(cards)

    sections = []
    if promo:
        sections.append(
            f'<section><h2>Promotion Captures ({len(promo)})</h2><div class="grid">{render_cards(promo)}</div></section>'
        )
    if verify:
        sections.append(
            f'<section><h2>Visual &amp; Accessibility Verification ({len(verify)})</h2><div class="grid">{render_cards(verify)}</div></section>'
        )

    doc = f"""<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Waymark — Headless Screenshot Gallery</title>
  <style>
    :root {{
      --bg: #F5F4EE;
      --card: #FCFBF7;
      --rail: #E9E8DF;
      --ink: #1B211F;
      --muted: #47524D;
      --border: #DCDCD1;
      --pine: #1E5A46;
      --pine-bg: #CFE5D9;
      --ochre: #854D0E;
      --ochre-bg: #F4E4CB;
      --clay: #9E3B2E;
      --clay-bg: #F7E0DD;
    }}
    * {{ box-sizing: border-box; }}
    body {{
      margin: 0;
      padding: 24px;
      background: var(--bg);
      color: var(--ink);
      font-family: system-ui, -apple-system, sans-serif;
      line-height: 1.45;
    }}
    header {{
      max-width: 1400px;
      margin: 0 auto 28px;
      padding-bottom: 16px;
      border-bottom: 1px solid var(--border);
    }}
    h1 {{ margin: 0 0 6px; font-size: 1.5rem; }}
    h2 {{ margin: 24px 0 14px; font-size: 1.15rem; color: var(--pine); }}
    section {{ max-width: 1400px; margin: 0 auto 32px; }}
    .summary {{ color: var(--muted); font-size: 0.95rem; margin: 0; }}
    .grid {{
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(290px, 1fr));
      gap: 18px;
    }}
    .card {{
      background: var(--card);
      border: 1px solid var(--border);
      border-radius: 14px;
      padding: 14px;
      display: flex;
      flex-direction: column;
      gap: 10px;
    }}
    .card-head {{
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 8px;
    }}
    .card-head h3 {{ margin: 0; font-size: 0.98rem; }}
    .meta {{
      display: flex;
      flex-wrap: wrap;
      gap: 6px;
      font-size: 0.78rem;
      color: var(--muted);
    }}
    .meta span {{
      background: var(--rail);
      padding: 2px 7px;
      border-radius: 6px;
    }}
    .badge {{
      font-size: 0.74rem;
      font-weight: 700;
      padding: 2px 8px;
      border-radius: 6px;
      flex-shrink: 0;
    }}
    .badge-pass {{ background: var(--pine-bg); color: var(--pine); }}
    .badge-warn {{ background: var(--ochre-bg); color: var(--ochre); }}
    .badge-fail {{ background: var(--clay-bg); color: var(--clay); }}
    img {{
      width: 100%;
      height: auto;
      display: block;
      border: 1px solid var(--border);
      border-radius: 10px;
      background: #fff;
    }}
    .warnings {{
      margin: 0;
      padding-left: 18px;
      color: var(--ochre);
      font-size: 0.82rem;
    }}
  </style>
</head>
<body>
  <header>
    <h1>Waymark — Headless Screenshot &amp; Verification Gallery</h1>
    <p class="summary">
      Suite: <strong>{html.escape(str(manifest.get('generatedSuite', 'all')))}</strong> ·
      Total: <strong>{len(records)}</strong> ·
      Pass: <strong>{sum(1 for r in records if r['status'] == 'PASS')}</strong> ·
      Warn: <strong>{sum(1 for r in records if r['status'] == 'WARN')}</strong> ·
      Fail: <strong>{sum(1 for r in records if r['status'] == 'FAIL')}</strong>
    </p>
  </header>
  {''.join(sections)}
</body>
</html>
"""
    html_path.write_text(doc, encoding="utf-8")


if __name__ == "__main__":
    raise SystemExit(main())
