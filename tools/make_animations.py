#!/usr/bin/env python3
"""Draws the six animations that come with Boot Animation, from nothing but code.

    python3 tools/make_animations.py OUT_FOLDER [name ...]      needs numpy and Pillow

Everything is drawn on a 256 x 192 grid and shown four times as large, so a dot is a dot. Each animation becomes a
standard Android boot animation: desc.txt, part0 (played once) and part1 (repeated until Android is up). The pictures
are stored without compression inside the zip, because Android's player skips compressed ones.
"""
import io
import sys
import zipfile
from pathlib import Path

import numpy as np
from PIL import Image

W, H, ZOOM, FPS = 256, 192, 4, 30
LOOP_LIMIT = 30     # the player keeps every picture of the loop in graphics memory
INTRO_LIMIT = 105   # 3.5 seconds: a restart shows the animation for about five

BLACK, WHITE, INK, GREY, DARK = (0, 0, 0), (255, 255, 255), (228, 228, 231), (130, 130, 136), (52, 52, 58)

# A 5 x 7 alphabet, only the signs that are used. One text per row, seven rows of five dots each.
GLYPHS = {
    'a': '01110 10001 10001 11111 10001 10001 10001', 'b': '11110 10001 11110 10001 10001 10001 11110',
    'c': '01111 10000 10000 10000 10000 10000 01111', 'd': '11110 10001 10001 10001 10001 10001 11110',
    'e': '11111 10000 10000 11110 10000 10000 11111', 'f': '11111 10000 10000 11110 10000 10000 10000',
    'g': '01111 10000 10000 10011 10001 10001 01111', 'i': '11111 00100 00100 00100 00100 00100 11111',
    'k': '10001 10010 10100 11000 10100 10010 10001', 'l': '10000 10000 10000 10000 10000 10000 11111',
    'm': '10001 11011 10101 10101 10001 10001 10001', 'n': '10001 11001 10101 10101 10011 10001 10001',
    'o': '01110 10001 10001 10001 10001 10001 01110', 'p': '11110 10001 10001 11110 10000 10000 10000',
    'r': '11110 10001 10001 11110 10100 10010 10001', 's': '01111 10000 10000 01110 00001 00001 11110',
    't': '11111 00100 00100 00100 00100 00100 00100', 'u': '10001 10001 10001 10001 10001 10001 01110',
    'w': '10001 10001 10001 10101 10101 11011 10001', 'y': '10001 10001 01010 00100 00100 00100 00100',
    'h': '10001 10001 10001 11111 10001 10001 10001',
    '>': '10000 01000 00100 00010 00100 01000 10000', '.': '00000 00000 00000 00000 00000 01100 01100',
    '_': '11111 11111 11111 11111 11111 11111 11111',
}


def blank(colour=BLACK):
    return np.full((H, W, 3), colour, np.uint8)


def box(f, x, y, w, h, colour):
    x, y, w, h = int(round(x)), int(round(y)), int(round(w)), int(round(h))
    f[max(0, y):max(0, y + h), max(0, x):max(0, x + w)] = colour


def write(f, text, x, y, colour):
    for k, sign in enumerate(text):
        for row, dots in enumerate(GLYPHS.get(sign, ' '.join(['00000'] * 7)).split()):
            for col, dot in enumerate(dots):
                if dot == '1':
                    box(f, x + k * 6 + col, y + row, 1, 1, colour)


def ease(t):
    return 1 - (1 - min(max(t, 0), 1)) ** 3


def mix(a, b, t):
    return tuple(int(p + (q - p) * t) for p, q in zip(a, b))


# ---------------------------------------------------------------------------------------------------------------------

ROCKET = [
    '....w....', '...www...', '...wwg...', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..kkkkk..', '..wwwgg..', '..wwwgg..',
    '..wwwgg..', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..wwwgg..',
    '..wwwgg..', '..wwwgg..', '..wwwgg..', '..kkkkk..', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..wwwgg..', '..kkkkk..',
    '...kkk...',
]


def landing():
    """A booster comes home and stands on its pad."""
    rng = np.random.default_rng(3)
    stars = [(int(rng.integers(0, W)), int(rng.integers(0, 130)), int(rng.integers(50, 150))) for _ in range(46)]
    ground, x, tall, middle = 164, 119, 56, 128                     # the sprite is drawn at twice its size

    def scene(y, flame, legs, dust, lamps):
        f = blank()
        for sx, sy, s in stars:
            box(f, sx, sy, 1, 1, (s, s, s))
        box(f, 0, ground, W, 1, DARK)
        near = max(0, 1 - (ground - (y + tall)) / 110) * min(1, flame * 2)
        for k in range(80):                                         # the light the engine throws on the ground
            g = near * (1 - k / 80)
            box(f, middle - k, ground, 1, 1, mix(DARK, (255, 170, 80), g))
            box(f, middle + k, ground, 1, 1, mix(DARK, (255, 170, 80), g))
        box(f, middle - 44, ground, 88, 3, mix(GREY, (255, 210, 150), near * .6))
        for k, lx in enumerate((middle - 44, middle + 42)):
            box(f, lx, ground - 3, 2, 3, (255, 70, 50) if lamps == k else DARK)
        reach = int(13 * legs)
        for k in range(reach + 1):                                  # the legs fold out
            for lx in (x + 3 - k, x + 13 + k):
                box(f, lx, y + tall - 13 + k, 2, 2, INK)
        for r, row in enumerate(ROCKET):
            for c, sign in enumerate(row):
                if sign != '.':
                    box(f, x + c * 2, y + r * 2, 2, 2, {'w': INK, 'g': (150, 150, 158), 'k': (70, 70, 78)}[sign])
        length = int(flame * 40)
        for k in range(length):
            heat = k / length
            wide = max(1, round(6.5 * (1 - heat) + 2 * rng.random()))
            if y + tall + k < ground:                               # it ends at the pad
                box(f, middle - wide // 2, y + tall + k, wide, 1, mix((255, 250, 220), (255, 90, 10), heat))
        for px, py, size, s in dust:
            box(f, px, py, size, size, (s, s, s))
        return f

    down, intro, n = ground - tall - 1, [], 74
    for k in range(n):
        t = k / (n - 1)
        y = -100 + (down + 100) * ease(t * .86) / ease(.86)
        near = max(0, (t - .68) / .32)
        dust = []
        for i in range(int(40 * near)):
            far = (12 + 70 * rng.random()) * near
            dust.append((middle + (-far if i % 2 else far), ground - 2 - rng.random() * 9 * near, 1 + i % 3, int(125 - 80 * far / 82)))
        intro.append(scene(int(round(y)), .55 + .45 * rng.random() * (1 - t) + .25 * t, ease((t - .5) / .3), dust, -1))
    for k in range(14):                                             # engine off, the dust settles
        fade = 1 - k / 14
        dust = [(middle + s * (26 + i * 4 + k), ground - 2 - (i * 7) % 8 * fade, 1 + i % 3, int(95 * fade))
                for i in range(14) for s in (-1, 1)]
        intro.append(scene(down, max(0, .3 - k * .1), 1, dust, -1))
    calm = [scene(down, 0, 1, [], lamp) for lamp in (0, -1, 1)]
    return intro + [calm[1]] * 4, [calm[0]] * 8 + [calm[1]] * 7 + [calm[2]] * 8 + [calm[1]] * 7, 0


def sunrise():
    """A striped sun comes up behind a grid that runs towards you."""
    yy, xx = np.mgrid[0:H, 0:W]
    horizon, r = 118, 50

    def scene(rise, roll, lines):
        f = blank()
        cy = horizon + r + 6 - rise * (r + 30)
        disc = (xx - 127.5) ** 2 + (yy - cy) ** 2 < r * r
        down = np.clip((yy - (cy - r)) / (2 * r), 0, 1)
        sun = np.stack([np.full_like(down, 255), 214 - 150 * down, 90 + 90 * down], 2)
        for k in range(6):                                          # the gaps get wider towards the bottom
            top = cy + 2 + k * 9
            disc &= ~((yy >= top) & (yy < top + 1 + k * .8))
        disc &= yy < horizon
        f[disc] = sun[disc].astype(np.uint8)
        box(f, 0, horizon, W, 1, (255, 80, 170))
        for k in range(9):
            depth = (k + roll) / 9
            y = horizon + 2 + (H - horizon) * depth ** 2.2
            if depth <= lines:
                box(f, 0, y, W, 1, mix((70, 16, 70), (210, 50, 160), depth))
        for y in range(horizon + 1, H):
            far = (y - horizon) / (H - horizon)
            if far <= lines:
                for k in range(-9, 10):
                    x = 127.5 + k * (7 + 30 * far)
                    if 0 <= x < W:
                        f[y, int(x)] = mix((70, 16, 70), (210, 50, 160), far)
        return f

    intro = [scene(0, 0, ease(k / 16)) for k in range(16)]
    intro += [scene(ease(k / 59), (k / 15) % 1, 1) for k in range(60)]
    return intro, [scene(1, k / 15, 1) for k in range(15)], 0


def warp():
    """Stars rush past, slow down and leave one of them in the middle."""
    rng = np.random.default_rng(11)
    angle, start = rng.random(150) * 2 * np.pi, rng.random(150)
    shade = rng.integers(110, 256, 150)

    def scene(travel, streak, star, twinkle):
        f = blank()
        for a, s, v in zip(angle, start, shade):
            z = 1 - (s + travel) % 1
            head = 10 / max(z, .03)
            tail = 10 / max(min(z + streak, 1.2), .03)
            for q in np.arange(tail, head + .5, .8):
                x, y = int(128 + np.cos(a) * q * 1.3), int(96 + np.sin(a) * q)
                if q > 13 and 0 <= x < W and 0 <= y < H:
                    glow = int(v * min(1, q / 70))
                    f[y, x] = np.maximum(f[y, x], (glow, glow, min(255, glow + 12)))
        size = int(round(star * 9 + twinkle))
        for k in range(-size, size + 1):                            # a star with four points
            fat = 2 if abs(k) < size * .22 else 1 if abs(k) < size * .5 else 0
            for off in range(-fat, fat + 1):
                c = mix(WHITE, (120, 150, 255), abs(k) / max(1, size) * .8)
                box(f, 128 + k, 96 + off, 1, 1, c)
                box(f, 128 + off, 96 + k, 1, 1, c)
        return f

    intro, travel = [], 0.0
    for k in range(84):
        t = k / 83
        speed = .034 * (1 - ease(t)) + .0008
        travel += speed
        intro.append(scene(travel, speed * 4.2, ease((t - .55) / .45), 0))
    glow = [scene(travel, .0034, 1, w) for w in (0, 1, 2, 3)]
    return intro + [glow[0]] * 6, [glow[0]] * 9 + [glow[1]] * 3 + [glow[2]] * 3 + [glow[3]] * 4 + [glow[2]] * 3 + [glow[1]] * 3 + [glow[0]] * 5, 0


def cartridge():
    """A cartridge drops into its slot and the light comes on."""
    slot = 122

    def scene(y, light, shake=0):
        f = blank()
        x = 128 - 29
        top = int(round(y))
        for row in range(58):                                       # only what is still above the slot
            yy = top + row
            if yy >= slot:
                break
            inset = 2 if row < 2 else 0
            box(f, x + inset, yy, 58 - 2 * inset, 1, (96, 98, 108))
            box(f, x + inset, yy, 2, 1, (134, 136, 148))
            box(f, x + 56 - inset, yy, 2, 1, (66, 68, 76))
            if 3 <= row < 9 and row % 2:
                box(f, x + 8, yy, 42, 1, (66, 68, 76))
            if 14 <= row < 46:
                box(f, x + 8, yy, 42, 1, INK)
                if 17 <= row < 37:
                    for c in range(36):                             # the label: hills, a sky and a sun
                        hill = 30 - 5 * np.sin(c / 5.2) - 3 * np.sin(c / 2.3 + 1)
                        sun = (c - 26) ** 2 + (row - 22) ** 2 < 14
                        colour = (54, 160, 120) if row > hill else (255, 206, 84) if sun else (92, 124, 224)
                        box(f, x + 11 + c, yy, 1, 1, colour)
                if row in (40, 42):
                    box(f, x + 11, yy, 36 if row == 40 else 22, 1, GREY)
        s = shake
        box(f, 60, slot + s, 136, 40, (38, 39, 45))
        box(f, 60, slot + s, 136, 1, (84, 86, 96))
        box(f, 94, slot + s, 68, 3, (14, 14, 17))
        box(f, 60, slot + 39 + s, 136, 1, (22, 22, 26))
        for k in range(5):
            box(f, 156 + k * 6, slot + 14 + s, 3, 14, (24, 24, 29))
        if light > 0:
            for r in (4, 3, 2):
                glow = mix((38, 39, 45), (255, 60, 50), light * (.12 + .1 * (4 - r)))
                box(f, 76 - r, slot + 20 - r + s, 2 * r + 3, 2 * r + 3, glow)
        box(f, 75, slot + 19 + s, 5, 5, mix((70, 20, 22), (255, 74, 60), light))
        return f

    rest = slot - 24
    intro = [scene(-60, 0)] * 6
    intro += [scene(-60 + (rest - 14 + 60) * ease(k / 25), 0) for k in range(26)]
    intro += [scene(rest - 14, 0)] * 6
    intro += [scene(rest - 14 + 14 * (k / 4) ** 2, 0) for k in range(1, 5)]
    intro += [scene(rest, 0, s) for s in (2, 2, 1, 1, 0, 0, 0, 0, 0, 0)]
    intro += [scene(rest, v) for v in (1, 1, .2, .2, 1, 1, .4, .4)] + [scene(rest, 1)] * 16
    breath = [scene(rest, .72 + .28 * np.cos(k / 15 * 2 * np.pi)) for k in range(15)]
    return intro, [b for b in breath for _ in (0, 1)], 0


def pulse():
    """A heartbeat that turns into a controller."""
    t = np.linspace(0, 2 * np.pi, 900)
    pad = []                                                        # the outline, starting on the left
    for a in (*t, 0):
        cx, cy = -np.cos(a), -np.sin(a)
        x = 128 + 58 * np.sign(cx) * abs(cx) ** .62
        y = 92 + 30 * np.sign(cy) * abs(cy) ** .7
        if cy > 0:                                                  # grips
            y += 17 * np.exp(-((abs(x - 128) - 43) / 13) ** 2) - 12 * np.exp(-((x - 128) / 24) ** 2)
        if pad:                                                     # no gaps where the curve runs fast
            px, py = pad[-1]
            steps = int(max(abs(x - px), abs(y - py)) * 2) + 1
            pad += [(px + (x - px) * k / steps, py + (y - py) * k / steps) for k in range(1, steps)]
        pad.append((x, y))
    line = [(x, 92) for x in np.arange(0, 22, .5)]
    beat = [(0, 0), (6, 0), (10, -7), (14, 0), (18, 5), (23, -40), (29, 26), (34, 0), (48, 0)]
    for (x0, y0), (x1, y1) in zip(beat, beat[1:]):
        steps = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 1
        line += [(22 + x0 + (x1 - x0) * k / steps, 92 + y0 + (y1 - y0) * k / steps) for k in range(steps)]
    path = line + pad
    turn = len(line)
    green = (72, 235, 150)

    def scene(head, fade, buttons, beatlight):
        f = blank()
        for k, (x, y) in enumerate(path[:int(head)]):
            v = 1.0 if k >= turn else max(0, 1 - fade)
            if k >= turn and beatlight:
                v = 1 + beatlight
            box(f, x, y, 2, 2, mix(BLACK, mix(green, WHITE, max(0, v - 1)), min(v, 1)))
        if 0 < head < len(path):
            x, y = path[int(head) - 1]
            box(f, x - 1, y - 1, 4, 4, WHITE)
        if buttons > 0:
            c = mix(BLACK, INK, buttons)
            box(f, 92, 88, 15, 5, c)
            box(f, 97, 83, 5, 15, c)
            for bx, by in ((156, 82), (164, 88), (148, 88), (156, 94)):
                box(f, bx, by, 4, 4, c)
            box(f, 118, 92, 7, 2, mix(BLACK, GREY, buttons))
            box(f, 131, 92, 7, 2, mix(BLACK, GREY, buttons))
        return f

    intro = [scene(turn * k / 30, 0, 0, 0) for k in range(1, 31)]
    intro += [scene(turn + len(pad) * ease(k / 38), k / 38, 0, 0) for k in range(1, 39)]
    intro += [scene(len(path), 1, k / 10, 0) for k in range(1, 11)] + [scene(len(path), 1, 1, 0)] * 6
    glow = [0, .5, .8, .5, .2, 0, .3, .5, .3, .1] + [0] * 20
    seen = {v: scene(len(path), 1, 1, v) for v in set(glow)}
    return intro, [seen[v] for v in glow], 0


def terminal():
    """A very short conversation between a console and itself."""
    lines = [('> wake up', INK, None), ('screen', GREY, 'ok'), ('buttons', GREY, 'ok'), ('games', GREY, 'too many'),
             ('bedtime', GREY, 'not found'), ('> play', INK, None)]
    x, y0, step = 52, 48, 17
    intro = []

    def scene(shown, cursor):
        f = blank()
        for k, (text, colour, answer, typed) in enumerate(shown):
            write(f, text[:typed], x, y0 + k * step, colour)
            if answer:
                write(f, '.' * (11 - len(text)), x + 6 * (len(text) + 1), y0 + k * step, DARK)
                good = answer == 'ok'
                write(f, answer, x + 6 * 13, y0 + k * step, (72, 235, 150) if good else (255, 206, 84))
        if cursor and shown:
            text, _, _, typed = shown[-1]
            write(f, '_', x + 6 * typed + 1, y0 + (len(shown) - 1) * step, INK)
        return f

    done = []
    for text, colour, answer in lines:
        if answer is None:
            for n in range(len(text) + 1):
                intro += [scene(done + [(text, colour, None, n)], True)] * 2
        else:
            intro += [scene(done + [(text, colour, None, 99)], False)] * 4
            intro += [scene(done + [(text, colour, answer, 99)], False)] * 5
        done.append((text, colour, answer, 99))
    last = done[:-1] + [(lines[-1][0], INK, None, len(lines[-1][0]))]
    on, off = scene(last, True), scene(last, False)
    return intro, [on] * 15 + [off] * 15, 0


ANIMATIONS = {'Landing': landing, 'Sunrise': sunrise, 'Warp': warp, 'Cartridge': cartridge, 'Pulse': pulse, 'Terminal': terminal}


def png(frame):
    out = io.BytesIO()
    Image.fromarray(frame.repeat(ZOOM, 0).repeat(ZOOM, 1)).save(out, 'PNG', compress_level=9)
    return out.getvalue()


def save(path, intro, loop, pause):
    assert len(intro) <= INTRO_LIMIT and len(loop) <= LOOP_LIMIT, (path.name, len(intro), len(loop))
    seen = {}

    def entry(name, data):
        # A fixed date, so that the same code always makes the same file.
        z.writestr(zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0)), data)

    with zipfile.ZipFile(path, 'w', zipfile.ZIP_STORED) as z:
        entry('desc.txt', f'{W * ZOOM} {H * ZOOM} {FPS}\np 1 0 part0\np 0 {pause} part1\n')
        for part, frames in (('part0', intro), ('part1', loop)):
            for k, frame in enumerate(frames):
                assert frame.shape == (H, W, 3) and frame.dtype == np.uint8
                if id(frame) not in seen:
                    seen[id(frame)] = png(frame)
                entry(f'{part}/{k:04d}.png', seen[id(frame)])


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    out = Path(sys.argv[1])
    out.mkdir(parents=True, exist_ok=True)
    for number, (name, make) in enumerate(ANIMATIONS.items(), 41):
        if sys.argv[2:] and name.lower() not in [a.lower() for a in sys.argv[2:]]:
            continue
        intro, loop, pause = make()
        path = out / f'{number}_{name}.zip'
        save(path, intro, loop, pause)
        print(f'{path.name:20s} {len(intro) / FPS:.1f} s, then a loop of {len(loop) / FPS:.1f} s, {path.stat().st_size // 1024} KB')


if __name__ == '__main__':
    main()
