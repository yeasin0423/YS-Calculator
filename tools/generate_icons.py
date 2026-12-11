#!/usr/bin/env python3
"""Regenerates every launcher icon from assets/icon-source.png.

The source artwork is a single 1024x1024 image: three shapes (plus, minus, equals)
on a soft grey-blue gradient disc. Adaptive icons need two layers and a safe zone,
so this script:

  1. separates the shapes from the background with a luminance/chroma mask,
  2. rebuilds the background as a smooth surface fitted to the area around the shapes,
  3. writes adaptive foreground/background/monochrome layers plus legacy PNGs.

Run from the repository root:  python3 tools/generate_icons.py
"""

from __future__ import annotations

import pathlib

import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from scipy import ndimage

ROOT = pathlib.Path(__file__).resolve().parent.parent
SOURCE = ROOT / "assets" / "icon-source.png"
RES = ROOT / "app" / "src" / "main" / "res"

# Adaptive icons are authored on a 108dp canvas; only the middle 72dp is guaranteed visible.
ADAPTIVE_SIZES = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
LEGACY_SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}

# How much of the 108dp canvas the artwork disc occupies in the adaptive foreground.
ARTWORK_SCALE = 80.0 / 108.0
SQUIRCLE_RADIUS = 0.26

# The source artwork sits on a fairly dark grey-blue disc, which reads as a dark blob on a home
# screen next to the system icons. The fitted surface is lifted almost all the way to pure white so
# the card reads as white rather than grey. It is still a blend, not a flat fill, so the faint
# top-left highlight survives: at a full 1.0 the surface goes dead flat and the shapes lose the
# shadow that seats them on it. 0.90 lands the card at ~253 at the top-left and ~244 at the
# bottom-right - white to the eye, but with enough falloff to keep the tile feeling lit.
BACKGROUND_TARGET = np.array([255.0, 255.0, 255.0], dtype=np.float32)
BACKGROUND_LIFT = 0.90


def load_layers() -> tuple[np.ndarray, np.ndarray]:
    """Returns (background_rgb, shape_alpha) at the source resolution."""
    rgb = np.asarray(Image.open(SOURCE).convert("RGB"), dtype=np.float32)
    h, w, _ = rgb.shape

    yy, xx = np.mgrid[0:h, 0:w]
    radius = np.hypot(xx - w / 2 + 0.5, yy - h / 2 + 0.5) / (w / 2)

    luminance = rgb.mean(axis=2)
    dark = luminance < 140
    green = (rgb[:, :, 1] - rgb[:, :, 0] > 25) & (rgb[:, :, 1] > 60)
    mask = ndimage.binary_fill_holes(ndimage.binary_opening(dark | green, np.ones((3, 3))))

    # Drop the thin arc the disc rim leaves behind: keep only the large, central blobs.
    labels, count = ndimage.label(mask)
    keep = np.zeros(count + 1, dtype=bool)
    for index in range(1, count + 1):
        blob = labels == index
        if blob.sum() < 20000:
            continue
        ys, xs = np.nonzero(blob)
        if xs.min() < w * 0.1 or xs.max() > w * 0.9 or ys.max() > h * 0.9:
            continue
        keep[index] = True
    mask = keep[labels]

    # Fit a quadratic surface to the background, ignoring the shapes and their shadows.
    ring = (radius > 0.62) & (radius < 0.97) & ~ndimage.binary_dilation(mask, np.ones((25, 25)))
    nx = (xx - w / 2) / (w / 2)
    ny = (yy - h / 2) / (h / 2)
    design = np.stack([np.ones_like(nx), nx, ny, nx * nx, nx * ny, ny * ny], axis=-1)

    background = np.zeros_like(rgb)
    for channel in range(3):
        sample = ring
        for _ in range(4):
            coef, *_ = np.linalg.lstsq(design[sample], rgb[:, :, channel][sample], rcond=None)
            predicted = design @ coef
            residual = np.abs(rgb[:, :, channel] - predicted)
            sample = ring & (residual < max(3.0, np.percentile(residual[ring], 80)))
        background[:, :, channel] = predicted

    # The surface is smooth, so evaluating it past the disc keeps the gradient seamless instead of
    # leaving the rim of the original artwork visible as a ring.

    # Lift the surface toward white. Blending (rather than replacing it with a flat colour) keeps the
    # top-left to bottom-right falloff, just far brighter than the stock artwork.
    background = background + (BACKGROUND_TARGET - background) * BACKGROUND_LIFT

    alpha = ndimage.gaussian_filter(mask.astype(np.float32), 1.0)
    alpha = np.clip((alpha - 0.35) / 0.4, 0.0, 1.0)
    return background, alpha


def shape_layer(rgb: np.ndarray, alpha: np.ndarray) -> Image.Image:
    """Shapes on transparency, with a soft shadow so they still lift off the background."""
    h, w = alpha.shape
    shadow = ndimage.gaussian_filter(np.roll(alpha, int(h * 0.012), axis=0), h * 0.014) * 0.28

    layer = np.zeros((h, w, 4), dtype=np.float32)
    layer[:, :, :3] = rgb
    layer[:, :, 3] = alpha * 255
    shadow_layer = np.zeros((h, w, 4), dtype=np.float32)
    shadow_layer[:, :, 3] = np.clip(shadow, 0, 1) * 255

    base = Image.fromarray(shadow_layer.astype(np.uint8), "RGBA")
    base.alpha_composite(Image.fromarray(layer.astype(np.uint8), "RGBA"))
    return base


def squircle_mask(size: int, radius: float = SQUIRCLE_RADIUS) -> Image.Image:
    scale = 4
    big = Image.new("L", (size * scale, size * scale), 0)
    ImageDraw.Draw(big).rounded_rectangle(
        [0, 0, size * scale - 1, size * scale - 1], radius=int(size * scale * radius), fill=255
    )
    return big.resize((size, size), Image.LANCZOS)


def circle_mask(size: int) -> Image.Image:
    scale = 4
    big = Image.new("L", (size * scale, size * scale), 0)
    ImageDraw.Draw(big).ellipse([0, 0, size * scale - 1, size * scale - 1], fill=255)
    return big.resize((size, size), Image.LANCZOS)


def glyph_mask(rgb: np.ndarray, alpha: np.ndarray) -> np.ndarray:
    """The white plus/minus/equals strokes, used for the Android 13 themed icon."""
    luminance = rgb.mean(axis=2)
    strokes = (luminance > 195) & (alpha > 0.5)
    strokes = ndimage.binary_opening(strokes, np.ones((3, 3)))
    return ndimage.gaussian_filter(strokes.astype(np.float32), 1.2)


def main() -> None:
    background, alpha = load_layers()
    rgb = np.asarray(Image.open(SOURCE).convert("RGB"), dtype=np.float32)
    shapes = shape_layer(rgb, alpha)
    source_size = shapes.width

    bg_image = Image.fromarray(np.clip(background, 0, 255).astype(np.uint8), "RGB")
    glyphs = glyph_mask(rgb, alpha)
    glyph_image = Image.fromarray(
        np.dstack([np.full_like(glyphs, 255)] * 3 + [glyphs * 255]).astype(np.uint8), "RGBA"
    )

    for density, px in ADAPTIVE_SIZES.items():
        folder = RES / f"mipmap-{density}"
        folder.mkdir(parents=True, exist_ok=True)

        bg_image.resize((px, px), Image.LANCZOS).save(folder / "ic_launcher_background.png")

        art = int(round(px * ARTWORK_SCALE))
        canvas = Image.new("RGBA", (px, px), (0, 0, 0, 0))
        scaled = shapes.resize((art, art), Image.LANCZOS)
        canvas.alpha_composite(scaled, ((px - art) // 2, (px - art) // 2))
        canvas.save(folder / "ic_launcher_foreground.png")

        mono = Image.new("RGBA", (px, px), (0, 0, 0, 0))
        mono.alpha_composite(glyph_image.resize((art, art), Image.LANCZOS), ((px - art) // 2, (px - art) // 2))
        mono.save(folder / "ic_launcher_monochrome.png")

    for density, px in LEGACY_SIZES.items():
        folder = RES / f"mipmap-{density}"
        folder.mkdir(parents=True, exist_ok=True)

        art = int(round(px * 0.92))
        for name, mask in (("ic_launcher.png", squircle_mask(px)), ("ic_launcher_round.png", circle_mask(px))):
            canvas = Image.new("RGBA", (px, px), (0, 0, 0, 0))
            disc = bg_image.resize((art, art), Image.LANCZOS).convert("RGBA")
            disc.putalpha(squircle_mask(art))
            canvas.alpha_composite(disc, ((px - art) // 2, (px - art) // 2))

            shapes_scaled = shapes.resize((art, art), Image.LANCZOS)
            canvas.alpha_composite(shapes_scaled, ((px - art) // 2, (px - art) // 2))
            canvas.putalpha(Image.composite(canvas.getchannel("A"), Image.new("L", (px, px), 0), mask))
            canvas.save(folder / name)

    # A 512px marketing copy for the README.
    (ROOT / "docs").mkdir(exist_ok=True)
    preview = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    disc = bg_image.resize((512, 512), Image.LANCZOS).convert("RGBA")
    disc.putalpha(squircle_mask(512))
    preview.alpha_composite(disc)
    preview.alpha_composite(shapes.resize((512, 512), Image.LANCZOS))
    preview.save(ROOT / "docs" / "icon.png")

    print("icons written")


if __name__ == "__main__":
    main()
