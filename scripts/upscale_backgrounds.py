"""Upscale weather backgrounds for 3840x1440 ultrawide displays."""

from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
SRC_DIR = Path(
    r"C:\Users\25939\.cursor\projects\c-Users-25939-Projects-personal-site\assets"
)
if not SRC_DIR.exists():
    SRC_DIR = ROOT / "frontend" / "public" / "assets" / "backgrounds"

OUT_DIRS = [
    ROOT / "frontend" / "public" / "assets" / "backgrounds" / "uhd",
    ROOT / "assets" / "images" / "backgrounds" / "uhd",
]

# 5120x3413 keeps 3:2 and maps 1:1 to 3840px width on cover (scale 0.75).
TARGET_W = 5120
TARGET_H = 3413

# 21:9 crop for ultrawide-native framing (optional companion assets).
ULTRAWIDE_W = 3840
ULTRAWIDE_H = 1440

CROPS = {
    "rain": (0.55, 0.50),
    "snow": (0.62, 0.50),
    "clear": (0.60, 0.30),
    "fog": (0.50, 0.50),
}

FILES = {
    "rain": "bg-rain-pure.png",
    "snow": "bg-snow-pure.png",
    "clear": "bg-clear-pure.png",
    "fog": "bg-fog-pure.png",
}


def progressive_upscale(img: Image.Image, target_w: int, target_h: int) -> Image.Image:
    work = img.convert("RGB")
    w, h = work.size
    while w * 2 < target_w:
        w *= 2
        h *= 2
        work = work.resize((w, h), Image.Resampling.LANCZOS)
    work = work.resize((target_w, target_h), Image.Resampling.LANCZOS)
    return work.filter(ImageFilter.UnsharpMask(radius=1.4, percent=135, threshold=2))


def ultrawide_crop(img: Image.Image, ax: float, ay: float) -> Image.Image:
    w, h = img.size
    ratio = ULTRAWIDE_W / ULTRAWIDE_H
    if w / h > ratio:
        crop_h = h
        crop_w = int(h * ratio)
    else:
        crop_w = w
        crop_h = int(w / ratio)
    left = int((w - crop_w) * ax)
    top = int((h - crop_h) * ay)
    left = max(0, min(left, w - crop_w))
    top = max(0, min(top, h - crop_h))
    cropped = img.crop((left, top, left + crop_w, top + crop_h))
    return cropped.resize((ULTRAWIDE_W, ULTRAWIDE_H), Image.Resampling.LANCZOS)


def save_outputs(name: str, full: Image.Image, ultrawide: Image.Image, out_dir: Path) -> None:
    out_dir.mkdir(parents=True, exist_ok=True)
    png = out_dir / f"bg-{name}.png"
    webp = out_dir / f"bg-{name}.webp"
    uw_png = out_dir / f"bg-{name}-21x9.png"
    uw_webp = out_dir / f"bg-{name}-21x9.webp"

    full.save(png, optimize=True, compress_level=6)
    full.save(webp, format="WEBP", quality=92, method=6)
    ultrawide.save(uw_png, optimize=True, compress_level=6)
    ultrawide.save(uw_webp, format="WEBP", quality=92, method=6)

    print(f"  {name}: {full.size[0]}x{full.size[1]} png={png.stat().st_size // 1024}KB webp={webp.stat().st_size // 1024}KB")
    print(f"  {name}-21x9: {ultrawide.size[0]}x{ultrawide.size[1]} webp={uw_webp.stat().st_size // 1024}KB")


def main() -> None:
    for out_dir in OUT_DIRS:
        out_dir.mkdir(parents=True, exist_ok=True)

    for name, filename in FILES.items():
        src = SRC_DIR / filename
        if not src.exists():
            src = ROOT / "frontend" / "public" / "assets" / "backgrounds" / f"bg-{name}.png"
        if not src.exists():
            raise FileNotFoundError(f"Missing source for {name}: {src}")

        print(f"Processing {name} from {src.name} ...")
        with Image.open(src) as img:
            print(f"  source: {img.size[0]}x{img.size[1]}")
            full = progressive_upscale(img, TARGET_W, TARGET_H)
            ax, ay = CROPS[name]
            ultrawide = ultrawide_crop(full, ax, ay)
            for out_dir in OUT_DIRS:
                save_outputs(name, full, ultrawide, out_dir)

    # Also publish ultrawide crops as primary filenames for desktop bundle.
    pub = ROOT / "frontend" / "public" / "assets" / "backgrounds"
    uhd = pub / "uhd"
    for name in FILES:
        for ext in ("webp", "png"):
            src = uhd / f"bg-{name}-21x9.{ext}"
            dst = pub / f"bg-{name}.{ext}"
            if src.exists():
                dst.write_bytes(src.read_bytes())
    print("Done.")


if __name__ == "__main__":
    main()
