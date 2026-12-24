#!/usr/bin/env python3
# 📌 アプリアイコンを生成する（Pillow使用・生成済みPNGも同梱）
import os

from PIL import Image, ImageDraw

# 💡 密度ごとのサイズ
SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")


def draw(size):
    # 💡 紺地に緑の道具箱と白い十字を描く
    img = Image.new("RGBA", (size, size), (15, 20, 32, 255))
    d = ImageDraw.Draw(img)
    m = size * 0.14
    d.rounded_rectangle([m, size * 0.34, size - m, size * 0.86],
                        radius=size * 0.10, fill=(74, 222, 128, 255))
    d.rounded_rectangle([size * 0.34, size * 0.18, size * 0.66, size * 0.38],
                        radius=size * 0.06, outline=(242, 244, 248, 255),
                        width=max(2, int(size * 0.05)))
    cx, cy = size / 2, size * 0.60
    w, h = size * 0.07, size * 0.16
    d.rectangle([cx - w, cy - h, cx + w, cy + h], fill=(15, 20, 32, 255))
    d.rectangle([cx - h, cy - w, cx + h, cy + w], fill=(15, 20, 32, 255))
    return img


def main():
    for folder, size in SIZES.items():
        path = os.path.join(ROOT, "res", folder)
        os.makedirs(path, exist_ok=True)
        draw(size).save(os.path.join(path, "ic_launcher.png"))
    print("icons written")


if __name__ == "__main__":
    main()
