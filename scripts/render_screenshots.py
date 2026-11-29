#!/usr/bin/env python3
"""Marketing-style 1920x1080 screenshots for docs / artifacts (not in-app captures)."""
from pathlib import Path

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    raise SystemExit("pip install pillow")

OUT = Path("/opt/cursor/artifacts")
OUT.mkdir(parents=True, exist_ok=True)

W, H = 1920, 1080


def bg():
    im = Image.new("RGB", (W, H), "#0B3D2E")
    d = ImageDraw.Draw(im)
    for x in range(0, W, 40):
        d.line([(x, 0), (x, 120)], fill="#8B1A2B", width=1)
    for i in range(80):
        d.ellipse((i * 25 % W, 80 + (i * 13) % 200, (i * 25 % W) + 6, 86 + (i * 13) % 200), fill="#FFFFFF")
    return im, d


def font(sz):
    try:
        return ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", sz)
    except OSError:
        return ImageFont.load_default()


def pig(d, cx, cy, scale=1.0, moon=False):
    r = int(60 * scale)
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill="#FFB6C8")
    d.ellipse((cx - r - 40, cy - r, cx - r + 20, cy + 20), fill="#FFB6C8")
    d.ellipse((cx + r - 20, cy - r, cx + r + 40, cy + 20), fill="#FFB6C8")
    d.ellipse((cx - 18, cy - 20, cx - 6, cy - 8), fill="#1E1E1E")
    d.ellipse((cx + 6, cy - 20, cx + 18, cy - 8), fill="#1E1E1E")
    d.ellipse((cx - 25, cy + 10, cx + 25, cy + 45), fill="#E87A9A")
    if moon:
        d.ellipse((cx - 30, cy + 55, cx + 30, cy + 100), fill="#FFC0CB", outline="#E87A9A")


def save(name, draw_fn):
    im, d = bg()
    draw_fn(im, d)
    path = OUT / name
    im.save(path)
    print(path)


def main():
    f = font(56)
    f2 = font(32)

    def main_menu(_im, d):
        d.text((80, 60), "Porkmas", fill="#F5C542", font=f)
        d.text((80, 140), "The oinkiest family party on telly", fill="#FFF8E7", font=f2)
        for i, lbl in enumerate(["Kids Trivia", "Family Trivia", "Adults Trivia", "Piglet Playground"]):
            y = 280 + i * 100
            d.rounded_rectangle((120, y, 520, y + 70), radius=12, fill="#8B1A2B")
            d.text((150, y + 15), lbl, fill="#FFF8E7", font=f2)
        pig(d, 1500, 620, 2.2)
        d.text((80, 980), "Now playing: Jingle Swine", fill="#AAAAAA", font=f2)

    def trivia(_im, d):
        d.text((80, 60), "Curly Tail Pursuit — Family", fill="#F5C542", font=f)
        d.text((80, 150), "The Crackling Crew · Pig Facts", fill="#FFB6C8", font=f2)
        d.text((80, 220), "How many domestic pig breeds are recognised in the UK? (approx.)", fill="#FFFFFF", font=f2)
        for i, o in enumerate(["90", "25", "200", "5"]):
            y = 380 + i * 90
            d.rounded_rectangle((120, y, 700, y + 60), radius=8, fill="#165B33")
            d.text((140, y + 12), o, fill="#FFF8E7", font=f2)

    def scoreboard(_im, d):
        d.text((80, 60), "Scoreboard", fill="#F5C542", font=f)
        teams = [("Hamalot", 12, "#E91E63"), ("Trotters United", 9, "#4CAF50"), ("Oink Squad", 11, "#2196F3")]
        for i, (name, score, col) in enumerate(teams):
            x = 120 + i * 580
            d.rounded_rectangle((x, 200, x + 520, 500), radius=16, fill="#1E1E1E")
            d.text((x + 30, 230), name, fill=col, font=f2)
            d.text((x + 30, 300), f"Score: {score}", fill="#FFFFFF", font=f)
            d.text((x + 30, 380), "Tails: 4/6", fill="#F5C542", font=f2)

    def reward(_im, d):
        d.text((80, 60), "OINK YES!", fill="#F5C542", font=f)
        pig(d, 960, 520, 3.5, moon=True)
        d.text((80, 900), "Reward: mooning pig (cartoon, family-friendly)", fill="#FFF8E7", font=f2)

    save("porkmas-main-menu.png", main_menu)
    save("porkmas-trivia-question.png", trivia)
    save("porkmas-scoreboard.png", scoreboard)
    save("porkmas-reward-pig.png", reward)


if __name__ == "__main__":
    main()