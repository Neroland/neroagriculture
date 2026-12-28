#!/usr/bin/env python3
"""
Generate the art of the kitchens-and-cooking feature: the Galley Stove, Pantry, Prep Counter,
Serving Counter and Crew Feast blocks, the cookbook, recipe card, ration wrap, the fifteen dishes
(plain and packed) and the Well Fed effect icon.

Everything is drawn here, in the house style of tools/gen_textures.py (32x32 lab panels with a
bio-green accent), and is deterministic. The big faces of a block are painted as elevations
(front, side, back, top) and every element takes the part of the elevation it covers; small parts
take swatches from a shared atlas. The model builder drops faces another element hides, sets a
cullface only on faces that lie on the block's boundary and refuses a model with faces that would
z-fight, leave the block's shape or have a uv outside 0..16.

Outputs (under common/src/main/resources/assets/neroagriculture):
  textures/block/*.png, textures/item/*.png, textures/mob_effect/well_fed.png
  models/block/*.json, models/item/*.json, blockstates/*.json, items/*.json
Block textures are finished and marked by tools/neroland_style.py as they are written.

Usage:  python3 tools/gen_kitchen_art.py [--check]
        --check writes nothing and fails when a file is missing or differs from what would be written.
Deps:   Pillow
"""

import hashlib
import io
import json
import math
import os
import random
import sys

from PIL import Image

import neroland_style

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "common", "src", "main", "resources", "assets", "neroagriculture")
NS = "neroagriculture"
S = 32

# ---------------- palette (mirrors tools/gen_textures.py) ----------------
CLEAR = (0, 0, 0, 0)
LAB = [(192, 198, 202), (180, 187, 192), (198, 204, 208), (171, 180, 186)]
LAB_LIGHT = (210, 214, 216)
LAB_DARK = (127, 138, 147)
LAB_SEAM = (102, 113, 121)
RECESS_FILL = (34, 44, 50)
RECESS_EDGE = (16, 22, 26)
G0 = (22, 74, 34)
G1 = (54, 132, 66)
G2 = (120, 200, 96)
G3 = (188, 240, 158)
G4 = (236, 252, 228)
LED_G = (128, 224, 120)
LED_CORE = (214, 255, 196)
AMBER = [(120, 78, 28), (170, 116, 44), (216, 168, 74), (244, 208, 120)]
# Kitchen additions: a graphite worktop, brushed steel and heat.
TOP = [(66, 74, 80), (60, 68, 74), (72, 80, 86), (56, 64, 70)]
TOP_LIGHT = (104, 114, 120)
TOP_DARK = (40, 46, 52)
STEEL = [(150, 158, 164), (140, 148, 155), (160, 168, 173)]
STEEL_LIGHT = (214, 220, 224)
STEEL_DARK = (92, 100, 108)
HEAT = [(96, 30, 14), (176, 62, 22), (236, 118, 34), (255, 176, 66), (255, 232, 150)]
KICK = (44, 52, 58)
BOARD = [(206, 176, 124), (196, 166, 114), (214, 186, 136)]
BOARD_DARK = (150, 118, 74)


def rng_for(name):
    return random.Random(int(hashlib.md5(name.encode()).hexdigest(), 16) & 0xffffffff)


def clamp(v):
    return 0 if v < 0 else 255 if v > 255 else int(v)


def rgba(c):
    return tuple(c) if len(c) == 4 else (c[0], c[1], c[2], 255)


def mix(a, b, t):
    return (clamp(a[0] + (b[0] - a[0]) * t), clamp(a[1] + (b[1] - a[1]) * t), clamp(a[2] + (b[2] - a[2]) * t))


def shade(c, f):
    if f <= 1:
        return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f))
    return mix(c, (255, 255, 255), min(1.0, f - 1.0))


class Tex:
    """A small canvas. Rectangles take an exclusive right and bottom edge."""

    def __init__(self, w=S, h=S, fill=CLEAR):
        self.w, self.h = w, h
        self.im = Image.new("RGBA", (w, h), rgba(fill))
        self.px = self.im.load()

    def p(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[x, y] = rgba(c)

    def get(self, x, y):
        if 0 <= x < self.w and 0 <= y < self.h:
            return self.px[x, y]
        return CLEAR

    def blend(self, x, y, c, a):
        if 0 <= x < self.w and 0 <= y < self.h:
            o = self.px[x, y]
            if o[3] == 0:
                return
            self.px[x, y] = mix(o, c, a) + (o[3],)

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1):
            for x in range(x0, x1):
                self.p(x, y, c)

    def noise(self, x0, y0, x1, y1, pal, rng):
        for y in range(y0, y1):
            for x in range(x0, x1):
                self.p(x, y, rng.choice(pal))

    def bevel(self, x0, y0, x1, y1, light, dark):
        for x in range(x0, x1):
            self.p(x, y0, light)
            self.p(x, y1 - 1, dark)
        for y in range(y0, y1):
            self.p(x0, y, light)
            self.p(x1 - 1, y, dark)
        self.p(x1 - 1, y0, mix(light, dark, 0.5))
        self.p(x0, y1 - 1, mix(light, dark, 0.5))

    def hline(self, x0, x1, y, c):
        self.rect(x0, y, x1, y + 1, c)

    def vline(self, x, y0, y1, c):
        self.rect(x, y0, x + 1, y1, c)

    def ell(self, cx, cy, rx, ry, c):
        for y in range(int(cy - ry) - 1, int(cy + ry) + 2):
            for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
                if ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2 <= 1.0:
                    self.p(x, y, c)

    def ell_lower(self, cx, cy, rx, ry, c):
        """The lower half of an ellipse: a bowl seen from the side."""
        for y in range(int(cy), int(cy + ry) + 2):
            for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
                if y + 0.5 >= cy and ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2 <= 1.0:
                    self.p(x, y, c)

    def line(self, x0, y0, x1, y1, c):
        n = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(n + 1):
            self.p(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), c)

    def pts(self, pts, c):
        for x, y in pts:
            self.p(x, y, c)

    def paste(self, other, dx=0, dy=0):
        for y in range(other.h):
            for x in range(other.w):
                c = other.px[x, y]
                if c[3]:
                    self.p(x + dx, y + dy, c)


def panel(t, x0, y0, x1, y1, rng, pal=LAB, light=LAB_LIGHT, dark=LAB_DARK):
    t.noise(x0, y0, x1, y1, pal, rng)
    t.bevel(x0, y0, x1, y1, light, dark)


def recess(t, x0, y0, x1, y1, fill=RECESS_FILL):
    t.rect(x0, y0, x1, y1, fill)
    t.hline(x0, x1, y0, RECESS_EDGE)
    t.vline(x0, y0, y1, RECESS_EDGE)
    t.hline(x0 + 1, x1, y1 - 1, mix(LAB_LIGHT, LAB_DARK, 0.5))
    t.vline(x1 - 1, y0 + 1, y1, mix(LAB_LIGHT, LAB_DARK, 0.5))


def led(t, x, y, col=LED_G, core=LED_CORE):
    t.rect(x - 1, y - 1, x + 2, y + 2, mix(col, (0, 0, 0), 0.6))
    t.p(x, y, col)
    t.p(x, y, core)
    t.p(x + 1, y, col)
    t.p(x, y + 1, col)
    t.p(x + 1, y + 1, mix(col, (0, 0, 0), 0.25))


def vents(t, x0, y0, x1, y1, step=2):
    for y in range(y0, y1, step):
        t.hline(x0, x1, y, LAB_SEAM)
        if y + 1 < y1 and step > 2:
            t.hline(x0, x1, y + 1, LAB_LIGHT)


def worktop(t, x0, y0, x1, y1, rng):
    t.noise(x0, y0, x1, y1, TOP, rng)
    t.bevel(x0, y0, x1, y1, TOP_LIGHT, TOP_DARK)


def steel(t, x0, y0, x1, y1, rng, vertical=False):
    for y in range(y0, y1):
        for x in range(x0, x1):
            t.p(x, y, STEEL[(x if vertical else y) % 3] if rng.random() < 0.8 else rng.choice(STEEL))


# =====================================================================================
#  Block textures
# =====================================================================================
def tex_base():
    """Underside of every kitchen block."""
    t = Tex()
    r = rng_for("kitchen_base")
    t.noise(0, 0, S, S, [shade(c, 0.72) for c in LAB], r)
    t.bevel(0, 0, S, S, shade(LAB_DARK, 0.95), shade(LAB_SEAM, 0.7))
    for x, y in ((4, 4), (25, 4), (4, 25), (25, 25)):
        t.rect(x, y, x + 3, y + 3, KICK)
        t.p(x, y, shade(KICK, 1.4))
    t.rect(11, 14, 21, 18, shade(LAB_SEAM, 0.8))
    for x in range(12, 20, 2):
        t.vline(x, 15, 17, RECESS_EDGE)
    return t


def kick(t, x0, y0, x1, y1):
    t.rect(x0, y0, x1, y1, KICK)
    t.hline(x0, x1, y0, shade(KICK, 0.6))
    t.hline(x0, x1, y1 - 1, shade(KICK, 0.75))


# ---------------- galley stove ----------------
def tex_stove_front(lit):
    t = Tex()
    r = rng_for("galley_stove_front")
    # riser (y 14..16): a status strip
    panel(t, 0, 0, 32, 4, r)
    t.rect(3, 1, 29, 3, RECESS_FILL)
    t.hline(3, 29, 1, RECESS_EDGE)
    for i, x in enumerate(range(5, 27, 2)):
        if lit:
            c = HEAT[min(4, 1 + i // 3)] if i < 9 else LED_G
        else:
            c = (46, 70, 56) if i >= 9 else (58, 62, 60)
        t.p(x, 2, c)
    # worktop edge (y 13..14)
    t.hline(0, 32, 4, TOP_LIGHT)
    t.hline(0, 32, 5, TOP_DARK)
    # body (y 2..13)
    panel(t, 0, 6, 32, 28, r)
    t.hline(1, 31, 10, LAB_SEAM)              # control strip seam
    for x in (5, 10, 19, 24):                 # knob seats (the knobs are their own elements)
        t.rect(x, 7, x + 3, 10, LAB_DARK)
    led(t, 15, 8, HEAT[3] if lit else LED_G, HEAT[4] if lit else LED_CORE)
    # door (x 2..14, y 3..10.5)
    panel(t, 4, 11, 28, 26, r, [shade(c, 1.06) for c in LAB], shade(LAB_LIGHT, 1.3), LAB_DARK)
    recess(t, 7, 15, 25, 24, (26, 34, 40))
    if lit:
        for y in range(16, 23):
            f = (y - 16) / 6.0
            for x in range(8, 24):
                edge = min(x - 8, 23 - x) / 8.0
                t.p(x, y, mix(HEAT[1], HEAT[3], min(1.0, 0.25 + 0.6 * f + 0.3 * edge)))
        t.hline(8, 24, 16, HEAT[4])           # top element
        t.hline(8, 24, 22, HEAT[4])           # bottom element
        t.hline(8, 24, 19, HEAT[0])           # rack
        t.rect(12, 17, 20, 19, (70, 34, 20))  # a dish in the oven
        t.hline(13, 19, 17, (120, 60, 30))
        t.rect(11, 18, 21, 19, (52, 26, 16))
    else:
        t.hline(8, 24, 19, (58, 70, 78))
        t.hline(8, 24, 22, (48, 58, 66))
        for i in range(4):
            t.p(9 + i, 20 - i, (70, 86, 96))
            t.p(12 + i, 20 - i, (56, 70, 80))
    # kick (y 0..2)
    kick(t, 0, 28, 32, 32)
    return t


def tex_stove_top(lit):
    t = Tex()
    r = rng_for("galley_stove_top")
    worktop(t, 0, 0, 32, 24, r)
    for x0 in (3, 17):                        # two hobs, 6x6 units
        t.rect(x0, 4, x0 + 12, 16, (26, 30, 36))
        t.bevel(x0, 4, x0 + 12, 16, (16, 20, 24), (58, 66, 74))
        cx, cy = x0 + 6, 10
        for y in range(5, 15):
            for x in range(x0 + 1, x0 + 11):
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if lit:
                    if d < 1.2:
                        c = HEAT[4]
                    elif d < 2.4:
                        c = HEAT[2]
                    elif d < 3.4:
                        c = HEAT[3]
                    elif d < 4.6:
                        c = HEAT[1]
                    else:
                        c = None
                else:
                    c = (70, 78, 86) if 3.4 <= d < 4.6 else (50, 56, 64) if 1.2 <= d < 2.4 else None
                if c:
                    t.p(x, y, c)
    # touch strip between the hobs and the riser
    t.hline(3, 29, 19, G1 if not lit else G2)
    for x in (5, 9, 13, 19, 23, 27):
        t.p(x, 21, LED_G if lit else (84, 110, 92))
    # riser top: exhaust slots
    panel(t, 0, 24, 32, 32, r)
    for x in range(4, 28, 3):
        t.rect(x, 26, x + 2, 30, RECESS_FILL)
        t.p(x, 26, RECESS_EDGE)
        t.p(x + 1, 26, RECESS_EDGE)
    return t


def tex_stove_side():
    """Seen from the west: the front is on the left."""
    t = Tex()
    r = rng_for("galley_stove_side")
    t.rect(0, 0, 32, 32, KICK)
    panel(t, 24, 0, 32, 4, r)                          # riser
    t.hline(0, 32, 4, TOP_LIGHT)
    t.hline(0, 32, 5, TOP_DARK)
    panel(t, 4, 6, 32, 28, r)                          # body
    t.rect(2, 11, 4, 26, LAB_DARK)                     # door edge
    t.vline(2, 11, 26, LAB_LIGHT)
    t.rect(2, 6, 4, 10, LAB[0])                        # fascia edge
    t.vline(2, 6, 10, LAB_LIGHT)
    t.hline(2, 4, 9, LAB_DARK)
    t.vline(7, 8, 26, G1)                              # accent conduit
    t.vline(8, 8, 26, G2)
    for y in range(18, 26, 2):                         # louvres
        t.hline(12, 28, y, LAB_SEAM)
        t.hline(12, 28, y + 1, LAB_LIGHT)
    recess(t, 12, 9, 28, 15)
    for x in range(14, 27, 3):
        t.vline(x, 11, 13, (64, 78, 86))
    kick(t, 4, 28, 30, 32)
    return t


def tex_stove_back():
    t = Tex()
    r = rng_for("galley_stove_back")
    panel(t, 0, 0, 32, 4, r)
    t.hline(0, 32, 4, TOP_LIGHT)
    t.hline(0, 32, 5, TOP_DARK)
    panel(t, 0, 6, 32, 28, r)
    recess(t, 5, 9, 27, 19)
    for y in range(11, 18, 2):
        t.hline(7, 25, y, (62, 74, 82))
    t.rect(13, 21, 19, 26, LAB_DARK)                   # flux socket
    t.rect(14, 22, 18, 25, RECESS_FILL)
    t.p(15, 23, G2)
    t.p(16, 23, G3)
    for x, y in ((2, 8), (28, 8), (2, 25), (28, 25)):
        t.p(x, y, LAB_LIGHT)
        t.p(x + 1, y + 1, LAB_DARK)
    kick(t, 0, 28, 32, 32)
    return t


# ---------------- pantry ----------------
JARS = [(G2, G3), (AMBER[2], AMBER[3]), ((196, 70, 60), (240, 130, 110)), ((150, 96, 190), (200, 160, 232)),
        ((230, 200, 80), (250, 236, 160)), ((90, 170, 190), (160, 224, 236))]


def tex_pantry_front():
    t = Tex()
    r = rng_for("pantry_front")
    t.rect(0, 0, 32, 2, KICK)
    t.rect(2, 0, 30, 2, (52, 62, 68))                  # crown front: intake slots
    for x in range(4, 28, 2):
        t.p(x, 1, RECESS_EDGE)
    t.hline(2, 30, 0, LAB_DARK)
    panel(t, 0, 2, 32, 30, r, [shade(c, 0.93) for c in LAB])
    t.rect(15, 4, 17, 28, RECESS_FILL)                 # seam between the doors: a stasis light
    for y in range(6, 26):
        t.p(15, y, G1 if y % 4 else G3)
        t.p(16, y, G2 if y % 4 else G4)
    jar = 0
    for x0 in (2, 17):                                 # the two doors, 6.5 units wide
        x1 = x0 + 13
        panel(t, x0, 4, x1, 28, r, [shade(c, 1.05) for c in LAB], shade(LAB_LIGHT, 1.3), LAB_DARK)
        recess(t, x0 + 2, 6, x1 - 2, 18, (30, 46, 54))
        for shelf in (11, 17):                         # shelves with jars behind the glass
            t.hline(x0 + 3, x1 - 3, shelf, (96, 112, 120))
            x = x0 + 3
            while x + 2 <= x1 - 3:
                body, hi = JARS[jar % len(JARS)]
                jar += 1
                h = 3 if jar % 3 else 4
                t.rect(x, shelf - h, x + 2, shelf, body)
                t.p(x, shelf - h, hi)
                t.hline(x, x + 2, shelf - h - 1, (150, 160, 166) if jar % 2 else (70, 84, 92))
                x += 3
        t.line(x0 + 3, 9, x0 + 5, 7, (120, 150, 160))  # glass glint
        for y in (21, 23, 25):                         # lower door: louvres
            t.hline(x0 + 3, x1 - 3, y, LAB_SEAM)
            t.hline(x0 + 3, x1 - 3, y + 1, LAB_LIGHT)
    led(t, 4, 20, (110, 200, 232), (220, 246, 255))
    kick(t, 0, 30, 32, 32)
    return t


def tex_pantry_side():
    t = Tex()
    r = rng_for("pantry_side")
    t.rect(0, 0, 32, 32, KICK)
    t.rect(6, 0, 30, 2, (52, 62, 68))
    t.hline(6, 30, 0, LAB_DARK)
    panel(t, 4, 2, 32, 30, r)
    t.rect(2, 4, 4, 28, LAB_DARK)
    t.vline(2, 4, 28, LAB_LIGHT)
    for y in (9, 16, 23):                              # insulation ribs
        t.hline(6, 30, y, LAB_SEAM)
        t.hline(6, 30, y + 1, LAB_LIGHT)
    t.vline(27, 4, 28, G1)
    t.vline(28, 4, 28, G2)
    t.rect(9, 11, 15, 14, RECESS_FILL)                 # temperature readout
    t.p(10, 12, (110, 200, 232))
    t.p(12, 12, (110, 200, 232))
    t.p(13, 12, (70, 130, 150))
    kick(t, 6, 30, 30, 32)
    return t


def tex_pantry_back():
    t = Tex()
    r = rng_for("pantry_back")
    t.rect(0, 0, 32, 2, KICK)
    t.rect(2, 0, 30, 2, (52, 62, 68))
    t.hline(2, 30, 0, LAB_DARK)
    panel(t, 0, 2, 32, 30, r)
    recess(t, 4, 5, 28, 16)
    for x in range(6, 27, 2):                          # condenser fins
        t.vline(x, 7, 14, (70, 86, 94))
    for y in (20, 24):                                 # coolant lines
        t.hline(4, 28, y, (90, 150, 170))
        t.hline(4, 28, y + 1, (60, 104, 122))
    t.rect(14, 19, 18, 27, LAB_DARK)
    t.rect(15, 20, 17, 26, RECESS_FILL)
    kick(t, 0, 30, 32, 32)
    return t


def tex_pantry_top():
    t = Tex()
    r = rng_for("pantry_top")
    t.rect(0, 0, 32, 4, LAB_DARK)
    t.hline(2, 30, 2, LAB_LIGHT)                       # door tops
    panel(t, 0, 4, 32, 32, r)
    t.rect(2, 6, 30, 30, (52, 62, 68))                 # crown
    t.bevel(2, 6, 30, 30, (84, 96, 104), (30, 38, 44))
    for y in range(8, 28):                             # fan grille
        for x in range(5, 27):
            d = math.hypot(x + 0.5 - 16, y + 0.5 - 18)
            if d < 9.5:
                ring = int(d) % 3 == 0
                t.p(x, y, RECESS_EDGE if ring else (40, 50, 56))
    t.rect(15, 17, 17, 19, G2)
    t.p(15, 17, G4)
    return t


# ---------------- prep counter ----------------
def tex_prep_front():
    t = Tex()
    r = rng_for("prep_counter_front")
    # backsplash (y 13..16): a rail with tools
    panel(t, 0, 0, 32, 6, r)
    t.hline(2, 30, 1, STEEL_DARK)
    for x, tool in ((5, "ladle"), (11, "whisk"), (17, "spat"), (23, "knife"), (27, "spoon")):
        t.p(x, 1, STEEL_LIGHT)
        t.vline(x, 2, 4, STEEL_DARK)
        if tool == "ladle":
            t.rect(x - 1, 4, x + 2, 5, STEEL_DARK)
        elif tool == "whisk":
            t.p(x - 1, 3, STEEL_DARK)
            t.p(x + 1, 3, STEEL_DARK)
            t.p(x, 4, STEEL_DARK)
        elif tool == "spat":
            t.rect(x - 1, 3, x + 2, 5, (60, 70, 76))
        elif tool == "knife":
            t.vline(x, 2, 5, STEEL_LIGHT)
            t.p(x, 2, G1)
        else:
            t.p(x, 4, STEEL_DARK)
    # worktop edge (y 12..13)
    t.hline(0, 32, 6, TOP_LIGHT)
    t.hline(0, 32, 7, TOP_DARK)
    # cabinet (y 1..12, x 1..15)
    t.rect(0, 8, 32, 32, KICK)
    panel(t, 2, 8, 30, 30, r, [shade(c, 0.9) for c in LAB])
    panel(t, 4, 9, 28, 15, r, [shade(c, 1.05) for c in LAB], shade(LAB_LIGHT, 1.3), LAB_DARK)   # drawer
    t.rect(6, 10, 9, 12, G1)
    t.p(6, 10, G3)
    panel(t, 4, 17, 28, 28, r, [shade(c, 1.05) for c in LAB], shade(LAB_LIGHT, 1.3), LAB_DARK)  # door
    t.vline(16, 18, 27, LAB_SEAM)
    for y in (24, 26):
        t.hline(6, 14, y, LAB_SEAM)
        t.hline(18, 26, y, LAB_SEAM)
    kick(t, 2, 30, 30, 32)
    return t


def tex_prep_side():
    t = Tex()
    r = rng_for("prep_counter_side")
    t.rect(0, 0, 32, 32, KICK)
    panel(t, 28, 0, 32, 6, r)
    t.hline(0, 32, 6, TOP_LIGHT)
    t.hline(0, 32, 7, TOP_DARK)
    panel(t, 4, 8, 30, 30, r)
    t.rect(2, 9, 4, 15, LAB_DARK)
    t.rect(2, 17, 4, 28, LAB_DARK)
    t.vline(2, 9, 15, LAB_LIGHT)
    t.vline(2, 17, 28, LAB_LIGHT)
    t.hline(6, 28, 12, G1)
    t.hline(6, 28, 13, G2)
    recess(t, 9, 17, 25, 26)
    for y in (19, 21, 23):
        t.hline(11, 23, y, (64, 78, 86))
    kick(t, 6, 30, 28, 32)
    return t


def tex_prep_back():
    t = Tex()
    r = rng_for("prep_counter_back")
    t.rect(0, 0, 32, 32, KICK)
    panel(t, 0, 0, 32, 6, r)
    t.hline(0, 32, 6, TOP_LIGHT)
    t.hline(0, 32, 7, TOP_DARK)
    panel(t, 2, 8, 30, 30, r)
    t.vline(16, 9, 29, LAB_SEAM)
    for x, y in ((5, 11), (26, 11), (5, 26), (26, 26)):
        t.p(x, y, LAB_LIGHT)
        t.p(x + 1, y + 1, LAB_DARK)
    kick(t, 4, 30, 28, 32)
    return t


def tex_prep_top():
    t = Tex()
    r = rng_for("prep_counter_top")
    worktop(t, 0, 0, 32, 28, r)
    # cutting board (x 2..10, z 3..10)
    t.noise(4, 6, 20, 20, BOARD, r)
    t.bevel(4, 6, 20, 20, (232, 208, 160), BOARD_DARK)
    for y in (9, 13, 16):
        t.hline(6, 18, y, mix(BOARD[0], BOARD_DARK, 0.35))
    t.rect(17, 7, 19, 9, BOARD_DARK)                    # hanging hole
    t.rect(12, 10, 15, 13, (120, 190, 90))              # sliced greens
    t.p(12, 10, G3)
    t.rect(13, 15, 15, 17, (236, 150, 60))
    t.rect(16, 14, 18, 16, (236, 150, 60))
    t.p(13, 15, (255, 214, 130))
    t.p(16, 14, (255, 214, 130))
    # whole fruit on the board (x 3..5, z 4.5..6.5) is an element; this is its top
    t.rect(6, 9, 10, 13, (226, 96, 60))
    t.rect(7, 10, 9, 12, (250, 150, 90))
    t.p(8, 9, G1)
    # knife (x 11..12, z 3..8.5)
    t.rect(22, 6, 24, 13, STEEL_LIGHT)
    t.vline(23, 6, 13, STEEL[0])
    t.rect(22, 13, 24, 17, (40, 46, 52))
    t.p(22, 14, G2)
    # bowl of greens (x 10.5..14.5, z 9.5..13.5)
    t.rect(21, 19, 29, 27, STEEL_LIGHT)
    t.bevel(21, 19, 29, 27, (236, 240, 242), STEEL_DARK)
    t.noise(22, 20, 28, 26, [G1, G2, (90, 168, 78), G0], r)
    t.p(24, 22, (226, 96, 60))
    t.p(26, 24, (250, 214, 90))
    t.p(23, 24, G3)
    # backsplash top
    panel(t, 0, 28, 32, 32, r)
    t.hline(2, 30, 29, G1)
    return t


# ---------------- serving counter ----------------
def tex_serving_front():
    t = Tex()
    r = rng_for("serving_counter_front")
    # hood front edge (y 15..16): the sign
    panel(t, 0, 0, 32, 2, r)
    for x in range(3, 29, 2):
        t.p(x, 1, G2 if x % 4 == 3 else G4)
    # back wall inside the hood (y 10..15): warm light on a dark panel
    for y in range(2, 12):
        for x in range(0, 32):
            f = max(0.0, 1.0 - (y - 2) / 7.0)
            t.p(x, y, mix((44, 40, 40), HEAT[2], 0.55 * f * f))
    for x in (8, 16, 24):
        t.vline(x, 2, 12, (36, 32, 32))
    t.hline(0, 32, 11, (30, 28, 28))
    steel(t, 0, 2, 2, 12, r, True)                      # posts
    steel(t, 30, 2, 32, 12, r, True)
    # slab edge (y 9..10)
    t.hline(0, 32, 12, TOP_LIGHT)
    t.hline(0, 32, 13, TOP_DARK)
    # base (y 1..9)
    panel(t, 0, 14, 32, 30, r)
    recess(t, 3, 16, 29, 24)                            # menu board
    for i, (x, col) in enumerate(((5, (230, 150, 60)), (13, G2), (21, (200, 90, 110)))):
        t.rect(x, 18, x + 3, 20, col)                   # dish pictogram
        t.hline(x - 1, x + 4, 20, (200, 208, 214))
        t.p(x + 1, 17, shade(col, 1.4))
        t.hline(x - 1, x + 3 - i, 22, LED_G)            # price bar
    t.hline(2, 30, 28, G1)
    t.hline(2, 30, 27, G2)
    kick(t, 0, 30, 32, 32)
    return t


def tex_serving_side():
    t = Tex()
    r = rng_for("serving_counter_side")
    t.rect(0, 0, 32, 32, (40, 38, 40))
    panel(t, 26, 0, 32, 12, r)                          # back wall
    panel(t, 16, 0, 26, 2, r)                           # canopy edge
    panel(t, 22, 2, 26, 12, r)                          # fin
    t.vline(23, 3, 11, G2)
    t.hline(0, 32, 12, TOP_LIGHT)
    t.hline(0, 32, 13, TOP_DARK)
    panel(t, 2, 14, 32, 30, r)
    t.hline(4, 30, 27, G2)
    t.hline(4, 30, 28, G1)
    recess(t, 8, 17, 26, 24)
    for x in range(10, 25, 2):
        t.vline(x, 19, 22, (64, 78, 86))
    kick(t, 4, 30, 30, 32)
    return t


def tex_serving_back():
    t = Tex()
    r = rng_for("serving_counter_back")
    panel(t, 0, 0, 32, 12, r)                           # back wall, staff side
    recess(t, 4, 2, 28, 9)
    for x in range(6, 27, 3):
        t.vline(x, 4, 7, HEAT[1])
        t.vline(x + 1, 4, 7, (70, 40, 30))
    t.hline(0, 32, 12, TOP_LIGHT)
    t.hline(0, 32, 13, TOP_DARK)
    panel(t, 0, 14, 32, 30, r)
    panel(t, 4, 16, 28, 28, r, [shade(c, 1.05) for c in LAB], shade(LAB_LIGHT, 1.3), LAB_DARK)  # hatch
    t.vline(16, 17, 27, LAB_SEAM)
    t.rect(13, 20, 15, 24, STEEL_DARK)
    t.rect(17, 20, 19, 24, STEEL_DARK)
    t.p(13, 20, STEEL_LIGHT)
    t.p(17, 20, STEEL_LIGHT)
    led(t, 6, 18)
    kick(t, 0, 30, 32, 32)
    return t


def tex_serving_top():
    t = Tex()
    r = rng_for("serving_counter_top")
    worktop(t, 0, 0, 32, 26, r)
    # warm shelf (x 1..15, z 5..13)
    steel(t, 2, 10, 30, 26, r)
    t.bevel(2, 10, 30, 26, STEEL_LIGHT, STEEL_DARK)
    for x in range(4, 28):
        for y in range(12, 24):
            if (x + y) % 4 == 0:
                t.blend(x, y, HEAT[2], 0.35)
    # terminal top (x 10..15, z 0.5..2.5)
    t.rect(20, 1, 30, 5, (52, 62, 68))
    t.bevel(20, 1, 30, 5, (96, 108, 116), (30, 38, 44))
    t.p(28, 2, LED_G)
    # back wall top
    panel(t, 0, 26, 32, 32, r)
    for x in range(4, 28, 3):
        t.rect(x, 28, x + 2, 30, RECESS_FILL)
    return t


def tex_serving_hood():
    """Upper half: the hood's roof. Lower half: its underside with the heat lamps."""
    t = Tex()
    r = rng_for("serving_counter_hood")
    t.rect(0, 0, 32, 32, KICK)
    panel(t, 0, 0, 32, 10, r)
    t.hline(2, 30, 1, G2)
    t.hline(2, 30, 2, G1)
    for x in range(5, 27, 3):
        t.rect(x, 4, x + 2, 8, RECESS_FILL)
        t.p(x, 4, RECESS_EDGE)
        t.p(x + 1, 4, RECESS_EDGE)
    t.rect(0, 16, 32, 26, (58, 52, 50))
    t.bevel(0, 16, 32, 26, (88, 80, 76), (34, 30, 30))
    for x0 in (3, 13, 23):                              # three lamps
        t.rect(x0, 18, x0 + 6, 24, HEAT[1])
        t.rect(x0 + 1, 19, x0 + 5, 23, HEAT[3])
        t.rect(x0 + 2, 20, x0 + 4, 22, HEAT[4])
        t.bevel(x0, 18, x0 + 6, 24, (30, 26, 26), (110, 70, 40))
    return t


# ---------------- shared small parts ----------------
# Swatch origins, in model units (1 unit = 2 pixels).
P_STEEL = (0, 0)        # 14 x 1 bar
P_VBAR = (14, 0)        # 1 x 4 upright bar
P_DARK = (15, 0)        # 1 x 4 dark
P_KNOB = (0, 1)         # 1.5 x 1.5
P_HOB = (2, 1)          # 6 x 0.5
P_PAN_TOP = (0, 3)      # 4 x 4
P_PAN_SIDE = (4, 3)     # 4 x 1.5
P_PAN_GRIP = (4, 5)     # 2 x 1
P_BOWL = (8, 3)         # 4 x 2
P_FRUIT = (12, 4)       # 2 x 1.5
P_BOARD = (0, 7)        # 8 x 1
P_DISH_A_TOP = (0, 8)   # 3.5 x 3.5
P_DISH_A_SIDE = (0, 11.5)   # 3.5 x 1.5
P_DISH_B_TOP = (4, 8)   # 3 x 3
P_DISH_B_SIDE = (4, 11)     # 3 x 1
P_DISH_C_TOP = (7, 8)   # 2.5 x 2.5
P_DISH_C_SIDE = (7, 10.5)   # 2.5 x 2.5
P_SCREEN = (10, 8)      # 5 x 3
P_CASE = (10, 11)       # 5 x 3
P_SHELF = (0, 14)       # 14 x 0.5
P_KNIFE = (0, 15)       # 5.5 x 0.5


def tex_parts():
    t = Tex()
    r = rng_for("kitchen_parts")
    t.rect(0, 0, 32, 32, KICK)
    # steel bar
    t.hline(0, 28, 0, STEEL_LIGHT)
    t.hline(0, 28, 1, STEEL_DARK)
    t.p(0, 0, (236, 240, 242))
    # upright bar and dark
    t.vline(28, 0, 8, STEEL_LIGHT)
    t.vline(29, 0, 8, STEEL_DARK)
    t.rect(30, 0, 32, 8, (36, 42, 48))
    # knob
    t.rect(0, 2, 3, 5, (58, 66, 74))
    t.p(0, 2, (110, 122, 130))
    t.p(1, 3, G2)
    t.p(2, 4, (30, 36, 42))
    # hob side
    t.hline(4, 16, 2, (30, 36, 42))
    # pan: top (dark non-stick with a steel rim and a simmering stew), side, grip
    t.rect(0, 6, 8, 14, STEEL_DARK)
    t.bevel(0, 6, 8, 14, STEEL_LIGHT, (70, 78, 86))
    t.noise(1, 7, 7, 13, [(150, 84, 40), (136, 72, 34), (164, 96, 46)], r)
    t.p(2, 8, (236, 150, 60))
    t.p(5, 9, G2)
    t.p(3, 11, (240, 224, 170))
    t.p(5, 12, (236, 150, 60))
    t.rect(8, 6, 16, 9, (62, 70, 78))
    t.hline(8, 16, 6, STEEL_LIGHT)
    t.hline(8, 16, 8, (44, 50, 58))
    t.rect(8, 10, 12, 12, (40, 46, 52))
    t.hline(8, 12, 10, (84, 94, 102))
    t.p(10, 11, G2)
    # prep bowl side
    t.rect(16, 6, 24, 10, STEEL[0])
    t.hline(16, 24, 6, (236, 240, 242))
    t.hline(16, 24, 7, STEEL_LIGHT)
    t.hline(16, 24, 9, STEEL_DARK)
    t.hline(16, 24, 8, G2)
    # fruit side
    t.rect(24, 8, 28, 11, (226, 96, 60))
    t.hline(24, 28, 8, (250, 150, 90))
    t.hline(24, 28, 10, (170, 62, 44))
    # cutting board side
    t.hline(0, 16, 14, (232, 208, 160))
    t.hline(0, 16, 15, BOARD_DARK)
    # serving dishes: A a bowl of stew, B a pie, C a tall cup
    t.rect(0, 16, 7, 23, (232, 236, 238))
    t.bevel(0, 16, 7, 23, (250, 252, 252), (160, 170, 176))
    t.noise(1, 17, 6, 22, [(170, 98, 44), (150, 84, 38), (186, 112, 52)], r)
    t.p(2, 18, (236, 150, 60))
    t.p(4, 20, G2)
    t.p(3, 21, (240, 224, 170))
    t.rect(0, 23, 7, 26, (226, 230, 232))
    t.hline(0, 7, 23, (250, 252, 252))
    t.hline(0, 7, 24, G2)
    t.hline(0, 7, 25, (160, 170, 176))
    t.rect(8, 16, 14, 22, (214, 160, 80))
    t.bevel(8, 16, 14, 22, (240, 200, 120), (150, 100, 46))
    for i in range(1, 5):
        t.p(8 + i, 16 + i, (170, 70, 44))
        t.p(13 - i, 16 + i, (170, 70, 44))
    t.rect(8, 22, 14, 24, (196, 140, 66))
    t.hline(8, 14, 22, (240, 200, 120))
    t.hline(8, 14, 23, (140, 96, 44))
    t.rect(14, 16, 19, 21, (236, 240, 242))
    t.rect(15, 17, 18, 20, (120, 200, 230))
    t.p(15, 17, (220, 246, 255))
    t.p(17, 19, (90, 120, 200))
    t.rect(14, 21, 19, 26, (200, 226, 236))
    t.vline(14, 21, 26, (236, 246, 250))
    t.vline(18, 21, 26, (140, 176, 190))
    t.hline(14, 19, 23, (120, 200, 230))
    t.hline(14, 19, 24, (120, 200, 230))
    # price screen: green digits and a credit mark
    t.rect(20, 16, 30, 22, RECESS_FILL)
    t.bevel(20, 16, 30, 22, RECESS_EDGE, (70, 82, 90))
    for x, y in ((22, 17), (22, 18), (22, 19), (22, 20), (24, 17), (25, 17), (25, 18), (24, 19), (25, 19),
                 (24, 20), (25, 20), (24, 18)):
        t.p(x, y, LED_G)
    t.p(24, 18, RECESS_FILL)
    t.p(27, 18, AMBER[3])
    t.p(28, 18, AMBER[2])
    t.p(27, 19, AMBER[2])
    t.p(28, 19, AMBER[1])
    # terminal case
    t.noise(20, 22, 30, 28, [(52, 62, 68), (48, 58, 64), (56, 66, 72)], r)
    t.bevel(20, 22, 30, 28, (96, 108, 116), (30, 38, 44))
    # warm shelf edge and knife side
    t.hline(0, 28, 28, HEAT[2])
    t.hline(0, 11, 30, STEEL_LIGHT)
    return t


# ---------------- crew feast ----------------
def tex_feast_tray():
    t = Tex()
    r = rng_for("crew_feast_tray")
    steel(t, 0, 0, 32, 32, r)
    t.hline(0, 32, 0, STEEL_LIGHT)                      # rim sides (rows 0..1)
    t.hline(0, 32, 1, STEEL_DARK)
    t.hline(0, 32, 30, STEEL_DARK)                      # tray edge (row 30)
    t.hline(0, 32, 31, STEEL_DARK)
    t.rect(2, 2, 30, 30, STEEL_LIGHT)                   # rim top
    t.bevel(2, 2, 30, 30, (236, 240, 242), STEEL[1])
    steel(t, 3, 3, 29, 29, r)
    t.bevel(3, 3, 29, 29, STEEL_DARK, STEEL_LIGHT)
    # a green cloth under the dishes
    for y in range(5, 27):
        for x in range(5, 27):
            t.p(x, y, (58, 120, 78) if (x + y) % 2 else (50, 108, 70))
    t.bevel(5, 5, 27, 27, (96, 160, 110), (34, 80, 50))
    for i in range(7, 25, 3):
        t.p(i, 7, G3)
        t.p(i, 24, G3)
        t.p(7, i, G3)
        t.p(24, i, G3)
    return t


# name, (width, height, depth) in units
FEAST_FOODS = [("roast", (2.5, 1.5, 2.5)), ("potatoes", (2.5, 1, 2.5)), ("bread", (3, 1.5, 2)),
               ("apples", (2, 2, 2)), ("berries", (2.5, 1.5, 2.5)), ("rolls", (2.5, 1, 2.5)),
               ("joint", (3, 1.5, 2)), ("mash", (2, 2, 2))]
F_PLATE = (0, 10)
F_PLATE_USED = (4, 10)
F_PLATE_SIDE = (0, 13.5)
F_POT_TOP = (8, 10)
F_POT_OPEN = (12, 10)
F_POT_SIDE = (8, 14)
F_LID_SIDE = (12, 14)
F_STEM = (15, 15)


def food_cell(i):
    return (4 * (i % 4), 5 * (i // 4))


def tex_feast_food():
    t = Tex()
    r = rng_for("crew_feast_food")
    t.rect(0, 0, 32, 32, (70, 50, 36))

    def cell(i, top_pal, side_pal, light, dark):
        u, v = food_cell(i)
        x, y = u * 2, v * 2
        t.noise(x, y, x + 6, y + 6, top_pal, r)
        t.bevel(x, y, x + 6, y + 6, light, dark)
        t.noise(x, y + 6, x + 6, y + 10, side_pal, r)
        t.hline(x, x + 6, y + 6, light)
        return x, y

    # roast: glazed brown, sliced
    x, y = cell(0, [(150, 80, 44), (136, 70, 38), (164, 92, 50)], [(126, 64, 36), (112, 56, 32)],
                (196, 120, 70), (90, 44, 26))
    t.vline(x + 2, y + 1, y + 4, (214, 150, 120))
    t.vline(x + 3, y + 1, y + 4, (96, 48, 28))
    t.hline(x, x + 6, y + 9, (60, 30, 20))
    # baked potatoes: golden lumps
    x, y = cell(1, [(222, 184, 104), (210, 170, 92)], [(196, 154, 80), (180, 140, 70)],
                (244, 216, 150), (150, 110, 56))
    t.pts([(x + 2, y + 2), (x + 3, y + 3)], (250, 236, 190))
    t.pts([(x + 1, y + 3), (x + 3, y + 1)], (150, 110, 56))
    t.pts([(x + 2, y + 1)], G2)
    # bread: crusty loaf with scores
    x, y = cell(2, [(206, 150, 82), (196, 140, 74)], [(186, 130, 66), (172, 118, 58)],
                (236, 190, 120), (134, 88, 40))
    for sx in (1, 3):
        t.line(x + sx, y + 1, x + sx + 1, y + 2, (250, 226, 170))
    # apples: red with a leaf
    x, y = cell(3, [(206, 52, 48), (190, 44, 42)], [(186, 42, 40), (166, 34, 36)], (240, 110, 96), (120, 24, 30))
    t.p(x + 1, y + 1, (255, 190, 170))
    t.p(x + 2, y + 2, (90, 54, 30))
    t.p(x + 3, y + 1, G2)
    # sweet berries in a white bowl
    x, y = cell(4, [(196, 40, 60), (170, 30, 52), (220, 70, 84)], [(230, 234, 236), (222, 226, 230)],
                (250, 252, 252), (160, 170, 176))
    t.pts([(x + 2, y + 2), (x + 3, y + 3)], (250, 150, 150))
    t.pts([(x + 1, y + 3)], G1)
    t.hline(x, x + 6, y + 7, (196, 40, 60))
    # rolls: pale buns with seeds
    x, y = cell(5, [(232, 196, 130), (224, 186, 120)], [(212, 172, 106), (200, 160, 96)],
                (250, 226, 170), (160, 116, 60))
    t.pts([(x + 1, y + 1), (x + 3, y + 2), (x + 2, y + 3)], (255, 246, 214))
    t.vline(x + 2, y + 7, y + 9, (160, 116, 60))
    # joint: dark crust with a bone end
    x, y = cell(6, [(128, 62, 40), (114, 54, 34)], [(104, 50, 32), (92, 44, 28)], (176, 100, 60), (70, 32, 22))
    t.rect(x + 4, y + 2, x + 6, y + 4, (240, 232, 214))
    t.p(x + 1, y + 1, (214, 140, 90))
    # mash in a steel cup with a pat of butter
    x, y = cell(7, [(244, 232, 190), (236, 222, 176)], [STEEL[0], STEEL[1]], (255, 250, 226), STEEL_DARK)
    t.rect(x + 1, y + 1, x + 3, y + 3, (250, 210, 90))
    t.p(x + 2, y + 2, G2)
    t.hline(x, x + 6, y + 7, STEEL_LIGHT)

    # plates
    for (u, v), used in ((F_PLATE, False), (F_PLATE_USED, True)):
        x, y = u * 2, v * 2
        t.rect(x, y, x + 7, y + 7, (232, 236, 238))
        t.bevel(x, y, x + 7, y + 7, (250, 252, 252), (170, 180, 186))
        t.rect(x + 1, y + 1, x + 6, y + 6, (220, 226, 230))
        if used:
            t.pts([(x + 2, y + 2), (x + 4, y + 3), (x + 3, y + 4)], (150, 100, 60))
            t.pts([(x + 4, y + 2), (x + 2, y + 4)], (206, 170, 110))
            t.line(x + 1, y + 5, x + 4, y + 5, STEEL_DARK)
    t.hline(0, 7, 27, (200, 208, 214))
    # the pumpkin tureen: top with lid, top open, side, lid side, stem
    for (u, v), is_open in ((F_POT_TOP, False), (F_POT_OPEN, True)):
        x, y = u * 2, v * 2
        t.rect(x, y, x + 8, y + 8, (232, 130, 36))
        t.bevel(x, y, x + 8, y + 8, (252, 176, 80), (170, 84, 22))
        if is_open:
            t.rect(x + 1, y + 1, x + 7, y + 7, (120, 56, 18))
            t.rect(x + 2, y + 3, x + 6, y + 7, (250, 170, 60))
            t.p(x + 3, y + 4, (255, 226, 150))
            t.p(x + 5, y + 6, G2)
        else:
            for i in (2, 5):
                t.vline(x + i, y + 1, y + 7, (200, 104, 28))
            t.rect(x + 3, y + 3, x + 5, y + 5, G1)
            t.p(x + 3, y + 3, G3)
    x, y = F_POT_SIDE[0] * 2, F_POT_SIDE[1] * 2
    t.rect(x, y, x + 8, y + 4, (232, 130, 36))
    t.hline(x, x + 8, y, (252, 176, 80))
    t.hline(x, x + 8, y + 3, (170, 84, 22))
    for i in (0, 3, 4, 7):
        t.vline(x + i, y + 1, y + 3, (200, 104, 28))
    x, y = F_LID_SIDE[0] * 2, F_LID_SIDE[1] * 2
    t.rect(x, y, x + 6, y + 2, (240, 146, 50))
    t.hline(x, x + 6, y, (252, 190, 100))
    t.rect(30, 30, 32, 32, G1)
    t.p(30, 30, G3)
    return t


# =====================================================================================
#  Models
# =====================================================================================
DIRS = ("down", "up", "north", "south", "west", "east")
VIEW = {"north": "front", "south": "back", "west": "side", "east": "side", "up": "top", "down": "base"}


def num(v):
    v = round(float(v), 4)
    return int(v) if v == int(v) else v


class Model:
    """Element model whose faces take either a part of an elevation or a swatch."""

    def __init__(self, name, textures, particle, lo=(0, 0, 0), hi=(16, 16, 16), display=None):
        self.name = name
        self.textures = textures          # key -> texture file name
        self.particle = particle
        self.lo, self.hi = lo, hi
        self.display = display
        self.boxes = []

    def box(self, frm, to, all=None, **faces):
        """all / faces: an elevation key, or (key, u, v) for a swatch whose origin is u, v."""
        for i in range(3):
            if not (self.lo[i] <= frm[i] < to[i] <= self.hi[i]):
                raise ValueError(f"{self.name}: element {frm}..{to} leaves the block's shape")
        spec = {}
        for d in DIRS:
            if d in faces:
                spec[d] = faces[d]
            elif all is not None:
                spec[d] = all
            else:
                spec[d] = VIEW[d]
        self.boxes.append((tuple(frm), tuple(to), spec))

    @staticmethod
    def _plane(frm, to, d):
        """axis, coordinate and the rectangle of a face."""
        x0, y0, z0 = frm
        x1, y1, z1 = to
        if d == "down":
            return 1, y0, (x0, z0, x1, z1)
        if d == "up":
            return 1, y1, (x0, z0, x1, z1)
        if d == "north":
            return 2, z0, (x0, y0, x1, y1)
        if d == "south":
            return 2, z1, (x0, y0, x1, y1)
        if d == "west":
            return 0, x0, (y0, z0, y1, z1)
        return 0, x1, (y0, z0, y1, z1)

    def _uv(self, frm, to, d, spec):
        x0, y0, z0 = frm
        x1, y1, z1 = to
        if isinstance(spec, str):
            key = spec
            uv = {"north": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "south": [x0, 16 - y1, x1, 16 - y0],
                  "west": [z0, 16 - y1, z1, 16 - y0], "east": [z1, 16 - y1, z0, 16 - y0],
                  "up": [x0, z0, x1, z1], "down": [x0, 16 - z1, x1, 16 - z0]}[d]
        else:
            key, u, v = spec
            w, h = {"north": (x1 - x0, y1 - y0), "south": (x1 - x0, y1 - y0), "west": (z1 - z0, y1 - y0),
                    "east": (z1 - z0, y1 - y0), "up": (x1 - x0, z1 - z0), "down": (x1 - x0, z1 - z0)}[d]
            uv = [u, v, u + w, v + h]
        if min(uv) < 0 or max(uv) > 16:
            raise ValueError(f"{self.name}: uv {uv} of {d} on {frm}..{to} is outside 0..16")
        if key not in self.textures:
            raise ValueError(f"{self.name}: no texture '{key}'")
        return key, [num(c) for c in uv]

    def build(self):
        opposite = {"down": "up", "up": "down", "north": "south", "south": "north", "west": "east", "east": "west"}
        elements = []
        used = set()
        shown = []      # (direction, axis, coordinate, rectangle) of every face kept
        for i, (frm, to, spec) in enumerate(self.boxes):
            out = {}
            for d in DIRS:
                if spec[d] is None:
                    continue
                axis, at, (a0, b0, a1, b1) = self._plane(frm, to, d)
                hidden = False
                for j, (f2, t2, _) in enumerate(self.boxes):
                    if i == j:
                        continue
                    ax2, at2, (c0, d0, c1, d1) = self._plane(f2, t2, opposite[d])
                    if ax2 == axis and at2 == at and c0 <= a0 and d0 <= b0 and c1 >= a1 and d1 >= b1:
                        hidden = True
                        break
                if hidden:
                    continue
                key, uv = self._uv(frm, to, d, spec[d])
                used.add(key)
                face = {"uv": uv, "texture": "#" + key}
                bound = (self.lo if d in ("down", "north", "west") else self.hi)[axis]
                if at == bound and bound in (0, 16):
                    face["cullface"] = d
                out[d] = face
                shown.append((d, axis, at, (a0, b0, a1, b1), frm, to))
            if not out:
                raise ValueError(f"{self.name}: element {frm}..{to} shows no face")
            elements.append({"from": [num(c) for c in frm], "to": [num(c) for c in to], "faces": out})
        for i in range(len(shown)):
            for j in range(i + 1, len(shown)):
                a, b = shown[i], shown[j]
                if a[0] == b[0] and a[2] == b[2]:
                    (a0, b0, a1, b1), (c0, d0, c1, d1) = a[3], b[3]
                    if min(a1, c1) - max(a0, c0) > 1e-6 and min(b1, d1) - max(b0, d0) > 1e-6:
                        raise ValueError(f"{self.name}: {a[0]} faces of {a[4]}..{a[5]} and {b[4]}..{b[5]} z-fight")
        textures = {k: f"{NS}:block/{v}" for k, v in self.textures.items() if k in used}
        textures["particle"] = f"{NS}:block/{self.particle}"
        obj = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
        if self.display:
            obj["display"] = self.display
        return obj


def sw(origin, key="parts"):
    return (key, origin[0], origin[1])


def model_stove():
    m = Model("galley_stove", {"front": "galley_stove_front", "back": "galley_stove_back",
                               "side": "galley_stove_side", "top": "galley_stove_top", "base": "kitchen_base",
                               "parts": "kitchen_parts"}, "galley_stove_side")
    m.box((1, 0, 2), (15, 2, 15))                                   # kick
    m.box((0, 2, 2), (16, 13, 16))                                  # body
    m.box((0, 11, 1), (16, 13, 2))                                  # control fascia
    m.box((2, 3, 1), (14, 10.5, 2), up=sw(P_STEEL), down=sw(P_STEEL))    # oven door
    m.box((3, 9, 0), (13, 10, 1), all=sw(P_STEEL))                  # door handle
    for x in (2.5, 5, 9.5, 12):                                     # knobs
        m.box((x, 11.25, 0), (x + 1.5, 12.75, 1), all=sw(P_KNOB))
    m.box((0, 13, 0), (16, 14, 16))                                 # worktop
    for x in (1.5, 8.5):                                            # hobs
        m.box((x, 14, 2), (x + 6, 14.5, 8), all=sw(P_HOB), up="top")
    m.box((9.5, 14.5, 3), (13.5, 16, 7), all=sw(P_PAN_SIDE), up=sw(P_PAN_TOP))      # pan
    m.box((13.5, 15, 4.5), (15.5, 15.5, 5.5), all=sw(P_PAN_GRIP))
    m.box((0, 14, 12), (16, 16, 16))                                # riser
    return m


def model_pantry():
    m = Model("pantry", {"front": "pantry_front", "back": "pantry_back", "side": "pantry_side",
                         "top": "pantry_top", "base": "kitchen_base", "parts": "kitchen_parts"}, "pantry_side")
    m.box((1, 0, 3), (15, 1, 15))                                   # plinth
    m.box((0, 1, 2), (16, 15, 16))                                  # body
    m.box((1, 2, 1), (7.5, 14, 2), down=sw(P_STEEL))                # doors
    m.box((8.5, 2, 1), (15, 14, 2), down=sw(P_STEEL))
    m.box((6, 6, 0), (7, 10, 1), all=sw(P_VBAR), up=sw(P_STEEL), down=sw(P_STEEL))   # handles
    m.box((9, 6, 0), (10, 10, 1), all=sw(P_VBAR), up=sw(P_STEEL), down=sw(P_STEEL))
    m.box((1, 15, 3), (15, 16, 15))                                 # cooling crown
    return m


def model_prep():
    m = Model("prep_counter", {"front": "prep_counter_front", "back": "prep_counter_back",
                               "side": "prep_counter_side", "top": "prep_counter_top", "base": "kitchen_base",
                               "parts": "kitchen_parts"}, "prep_counter_side")
    m.box((2, 0, 3), (14, 1, 14))                                   # kick
    m.box((1, 1, 2), (15, 12, 15))                                  # cabinet
    m.box((2, 8.5, 1), (14, 11.5, 2), up=sw(P_STEEL), down=sw(P_STEEL))      # drawer
    m.box((2, 2, 1), (14, 7.5, 2), up=sw(P_STEEL), down=sw(P_STEEL))         # door
    m.box((5, 9.5, 0), (11, 10.5, 1), all=sw(P_STEEL))              # handles
    m.box((5, 6, 0), (11, 7, 1), all=sw(P_STEEL))
    m.box((0, 12, 0), (16, 13, 16))                                 # worktop
    m.box((0, 13, 14), (16, 16, 16))                                # backsplash with the tool rail
    m.box((2, 13, 3), (10, 14, 10), all=sw(P_BOARD), up="top")      # cutting board
    m.box((3, 14, 4.5), (5, 15.5, 6.5), all=sw(P_FRUIT), up="top")  # fruit
    m.box((11, 13, 3), (12, 13.5, 8.5), all=sw(P_KNIFE), up="top")  # knife
    m.box((10.5, 13, 9.5), (14.5, 15, 13.5), all=sw(P_BOWL), up="top")       # bowl
    return m


def model_serving():
    m = Model("serving_counter", {"front": "serving_counter_front", "back": "serving_counter_back",
                                  "side": "serving_counter_side", "top": "serving_counter_top",
                                  "hood": "serving_counter_hood", "base": "kitchen_base",
                                  "parts": "kitchen_parts"}, "serving_counter_side")
    m.box((1, 0, 2), (15, 1, 15))                                   # kick
    m.box((0, 1, 1), (16, 9, 16))                                   # base
    m.box((1, 2, 0), (15, 3, 1), all=sw(P_STEEL))                   # foot rail
    m.box((0, 9, 0), (16, 10, 16))                                  # counter
    m.box((0, 10, 13), (16, 16, 16))                                # back wall
    m.box((0, 15, 8), (16, 16, 13), up=("hood", 0, 0), down=("hood", 0, 8))  # canopy with heat lamps
    m.box((0, 10, 11), (1, 15, 13))                                 # fins that carry it
    m.box((15, 10, 11), (16, 15, 13))
    m.box((1, 10, 5), (15, 10.5, 13), all=sw(P_SHELF), up="top")    # warm shelf
    m.box((2, 10.5, 6), (5.5, 12, 9.5), all=sw(P_DISH_A_SIDE), up=sw(P_DISH_A_TOP))
    m.box((6.5, 10.5, 6.5), (9.5, 11.5, 9.5), all=sw(P_DISH_B_SIDE), up=sw(P_DISH_B_TOP))
    m.box((10.5, 10.5, 6), (13, 13, 8.5), all=sw(P_DISH_C_SIDE), up=sw(P_DISH_C_TOP))
    m.box((10, 10, 0.5), (15, 13, 2.5), all=sw(P_CASE), north=sw(P_SCREEN), up="top")    # price display
    return m


# Where the eight servings stand, and the order in which they are eaten.
FEAST_SPOTS = [(4, 4), (8, 3.5), (12, 4), (12.5, 8), (12, 12), (8, 12.5), (4, 12), (3.5, 8)]
FEAST_EATEN = [1, 4, 7, 2, 5, 0, 3, 6]


def model_feast(servings):
    m = Model(f"crew_feast_{servings}", {"tray": "crew_feast_tray", "food": "crew_feast_food"}, "crew_feast_tray",
              lo=(1, 0, 1), hi=(15, 7, 15))
    edge = ("tray", 1, 15)
    rim = ("tray", 1, 0)
    m.box((1, 0, 1), (15, 0.5, 15), all=edge, up="tray", down="tray")
    m.box((1, 0.5, 1), (15, 1.5, 1.5), all=rim, up="tray")
    m.box((1, 0.5, 14.5), (15, 1.5, 15), all=rim, up="tray")
    m.box((1, 0.5, 1.5), (1.5, 1.5, 14.5), all=rim, up="tray")
    m.box((14.5, 0.5, 1.5), (15, 1.5, 14.5), all=rim, up="tray")
    # the centrepiece
    is_open = servings <= 4
    m.box((6, 0.5, 6), (10, 2.5, 10), all=sw(F_POT_SIDE, "food"),
          up=sw(F_POT_OPEN if is_open else F_POT_TOP, "food"))
    if not is_open:
        m.box((6.5, 2.5, 6.5), (9.5, 3.5, 9.5), all=sw(F_LID_SIDE, "food"),
              up=("food", F_POT_TOP[0] + 0.5, F_POT_TOP[1] + 0.5))
        m.box((7.5, 3.5, 7.5), (8.5, 4.5, 8.5), all=sw(F_STEM, "food"))
    eaten = set(FEAST_EATEN[:8 - servings])
    for i, (cx, cz) in enumerate(FEAST_SPOTS):
        gone = i in eaten
        m.box((cx - 1.75, 0.5, cz - 1.75), (cx + 1.75, 1, cz + 1.75), all=sw(F_PLATE_SIDE, "food"),
              up=sw(F_PLATE_USED if gone else F_PLATE, "food"))
        if gone:
            continue
        w, h, d = FEAST_FOODS[i][1]
        u, v = food_cell(i)
        m.box((cx - w / 2, 1, cz - d / 2), (cx + w / 2, 1 + h, cz + d / 2), all=("food", u, v + 3),
              up=("food", u, v))
    return m


# =====================================================================================
#  Item icons (32x32, as the mod's other items)
# =====================================================================================
def finish(t, strength=0.62):
    """Darken the outer pixels of a sprite, a little more below and to the right."""
    src = t.im.copy().load()

    def a(x, y):
        return src[x, y][3] if 0 <= x < t.w and 0 <= y < t.h else 0

    for y in range(t.h):
        for x in range(t.w):
            c = src[x, y]
            if not c[3]:
                continue
            f = 1.0
            if not a(x - 1, y) or not a(x, y - 1):
                f = strength + 0.14
            if not a(x + 1, y) or not a(x, y + 1):
                f = strength
            if f < 1.0:
                t.px[x, y] = shade(c, f) + (c[3],)
    return t


def bowl(t, cx, top, rx, ry, depth, body, rim, fill, band=None):
    """A bowl seen from a little above: body, rim ellipse and what is in it. Returns the fill's bounds."""
    t.ell_lower(cx, top, rx, depth, body)
    for y in range(int(top), int(top + depth) + 1):       # body shading: light left, dark right
        for x in range(int(cx - rx), int(cx + rx) + 1):
            if t.get(x, y)[3] and t.get(x, y)[:3] == tuple(body):
                f = (x - (cx - rx)) / (2.0 * rx)
                t.p(x, y, shade(body, 1.12 - 0.34 * f))
    if band:
        yb = int(top + depth * 0.55)
        for x in range(int(cx - rx), int(cx + rx) + 1):
            if t.get(x, yb)[3]:
                t.p(x, yb, band)
    t.rect(int(cx - rx * 0.35), int(top + depth), int(cx + rx * 0.35) + 1, int(top + depth) + 1, shade(body, 0.7))
    t.ell(cx, top, rx, ry, rim)
    t.ell(cx, top, rx - 1.2, ry - 1.0, fill)


def sprinkle(t, r, cx, cy, rx, ry, cols, n):
    for _ in range(n):
        a = r.random() * math.tau
        d = math.sqrt(r.random())
        t.p(int(cx + math.cos(a) * rx * d), int(cy + math.sin(a) * ry * d), r.choice(cols))


WHITE = (232, 236, 238)


def dish_field_stew(t, r):
    bowl(t, 16, 14, 11.5, 4.6, 11, WHITE, (250, 252, 252), (132, 84, 44), band=G2)
    sprinkle(t, r, 16, 14, 8.5, 2.6, [(150, 98, 54), (116, 72, 38)], 26)
    for x, y in ((10, 13), (17, 12), (20, 15)):             # carrot
        t.rect(x, y, x + 2, y + 2, (236, 138, 48))
        t.p(x, y, (255, 190, 100))
    for x, y in ((13, 15), (22, 13)):                       # potato
        t.rect(x, y, x + 2, y + 2, (232, 210, 150))
        t.p(x, y, (250, 240, 200))
    t.pts([(15, 12), (12, 12), (19, 13), (16, 16)], G2)
    t.pts([(13, 8), (14, 7), (19, 8), (20, 7)], (226, 232, 236, 190))   # steam


def dish_harvest_pie(t, r):
    t.rect(6, 15, 27, 24, (150, 158, 164))                  # tin
    t.ell_lower(16.5, 20, 10.5, 5, (150, 158, 164))
    for x in range(6, 27, 2):
        t.vline(x, 17, 24, (112, 120, 128))
    t.ell(16.5, 15, 11.5, 6, (196, 136, 62))                # crust rim
    t.ell(16.5, 14.6, 9.6, 4.6, (176, 58, 40))              # filling
    for i in range(-10, 12, 4):                             # lattice
        for k in range(12):
            for dx, dy in ((i + k, 10 + k), (i + 11 - k + 10, 10 + k)):
                x, y = 6 + dx, dy
                if ((x + 0.5 - 16.5) / 9.6) ** 2 + ((y + 0.5 - 14.6) / 4.6) ** 2 <= 1:
                    t.p(x, y, (232, 180, 96))
    for a in range(0, 360, 30):                             # crimped edge
        x = int(16.5 + math.cos(math.radians(a)) * 10.6)
        y = int(15 + math.sin(math.radians(a)) * 5.2)
        t.p(x, y, (240, 200, 120))
    t.pts([(14, 11), (19, 12)], (250, 226, 160))


def dish_mushroom_risotto(t, r):
    t.ell(16, 19, 11.5, 5.5, (66, 74, 82))                  # dark plate
    t.ell(16, 18.6, 9.5, 4.0, (48, 54, 62))
    t.ell(16, 16, 8, 5, (238, 228, 198))                    # rice mound
    sprinkle(t, r, 16, 16, 7, 4, [(250, 244, 222), (216, 204, 170)], 34)
    for x, y, cap in ((10, 14, (150, 100, 62)), (17, 12, (184, 64, 50)), (20, 16, (150, 100, 62))):
        t.rect(x, y, x + 4, y + 2, cap)                     # mushroom slice: cap and stem
        t.p(x, y, CLEAR if False else shade(cap, 1.3))
        t.p(x + 3, y, shade(cap, 0.8))
        t.rect(x + 1, y + 2, x + 3, y + 4, (244, 232, 206))
    t.pts([(14, 17), (15, 13), (22, 14), (12, 18), (18, 19)], G2)
    t.pts([(15, 17), (23, 15)], G1)


def dish_sunfruit_salad(t, r):
    bowl(t, 16, 16, 11.5, 4.4, 9, (70, 150, 84), (130, 206, 120), (60, 130, 66))
    t.ell(16, 13.5, 9, 4.6, (72, 150, 70))                  # heaped leaves
    sprinkle(t, r, 16, 13.5, 8.5, 4.2, [G2, (48, 116, 58), G3, (96, 176, 80)], 60)
    for x, y in ((9, 12), (15, 10), (20, 13)):              # sunfruit wedges
        t.rect(x, y, x + 4, y + 3, (252, 204, 60))
        t.hline(x, x + 4, y + 2, (236, 138, 40))
        t.p(x + 1, y, (255, 244, 170))
        t.p(x, y, CLEAR)
        t.p(x + 3, y, CLEAR)
        t.p(x, y, (72, 150, 70))
        t.p(x + 3, y, (72, 150, 70))
    t.pts([(13, 14), (19, 11), (23, 15), (11, 16)], (206, 50, 70))     # berries
    t.pts([(14, 15), (18, 16)], (240, 240, 232))


def dish_emberroot_curry(t, r):
    bowl(t, 16, 15, 11.5, 4.8, 10, (44, 46, 54), (84, 88, 98), (206, 78, 30), band=HEAT[2])
    for y in range(11, 20):                                 # rice on the left half
        for x in range(6, 16):
            if ((x + 0.5 - 16) / 10.3) ** 2 + ((y + 0.5 - 15) / 3.8) ** 2 <= 1 and x - 6 + (y - 11) * 0.4 < 9:
                t.p(x, y, (244, 240, 226) if (x + y) % 3 else (222, 214, 196))
    sprinkle(t, r, 20, 15, 5, 3, [(228, 104, 36), (176, 56, 24)], 18)
    for x, y in ((18, 13), (22, 15), (19, 16)):             # ember root chunks
        t.rect(x, y, x + 2, y + 2, HEAT[3])
        t.p(x, y, HEAT[4])
    t.pts([(21, 13), (17, 15)], G2)
    t.pts([(10, 14), (12, 16)], G1)
    t.pts([(15, 8), (16, 7), (21, 8)], (255, 190, 120, 200))


def dish_magmagourd_soup(t, r):
    t.ell(16, 17.5, 11, 8.5, (70, 46, 44))                  # the gourd is the bowl
    for y in range(9, 27):
        for x in range(5, 28):
            if t.get(x, y)[3]:
                f = (x - 5) / 22.0
                t.p(x, y, shade((78, 50, 46), 1.15 - 0.4 * f))
    for x0, pts in ((8, [(0, 16), (1, 17), (1, 18), (2, 19), (2, 20)]), (22, [(0, 17), (1, 18), (0, 19), (1, 20)]),
                    (14, [(0, 21), (1, 22), (1, 23), (2, 24)])):
        for dx, y in pts:                                   # glowing cracks
            t.p(x0 + dx, y, HEAT[3])
    t.ell(16, 13.5, 8.5, 3.6, (40, 26, 26))                 # opening
    t.ell(16, 13.8, 7.3, 2.7, HEAT[2])                      # lava soup
    t.pts([(12, 13), (13, 13), (14, 14), (15, 14), (16, 13), (17, 13), (18, 14), (19, 14)], HEAT[4])
    t.pts([(11, 14), (20, 13), (14, 12), (17, 15)], HEAT[3])
    t.pts([(21, 14)], (120, 200, 90))
    t.pts([(13, 8), (14, 7), (19, 8), (18, 7)], (255, 170, 90, 200))


def dish_frostberry_sorbet(t, r):
    glass = (176, 214, 230)
    t.rect(11, 25, 22, 27, glass)                           # foot
    t.hline(12, 21, 25, (236, 248, 252))
    t.rect(15, 20, 18, 25, glass)                           # stem
    t.vline(15, 20, 25, (236, 248, 252))
    t.ell_lower(16.5, 15, 9, 6, glass)                      # cup
    for y in range(16, 22):
        for x in range(8, 26):
            if t.get(x, y)[3]:
                t.p(x, y, shade(glass, 1.16 - 0.36 * (x - 8) / 17.0))
    for cx, cy, col, hi in ((12.5, 13, (120, 190, 244), (214, 240, 255)), (20.5, 13, (104, 110, 214), (176, 184, 250)),
                            (16.5, 10.6, (236, 244, 252), (255, 255, 255))):
        t.ell(cx, cy, 4.2, 3.4, col)
        t.ell_lower(cx, cy + 1, 4.0, 2.4, shade(col, 0.84))
        t.p(int(cx) - 2, int(cy) - 2, hi)
        t.p(int(cx) - 1, int(cy) - 2, hi)
    t.hline(8, 26, 15, (236, 248, 252))                     # rim of the glass
    t.hline(9, 25, 16, (140, 184, 206))
    for x, y in ((10, 10), (23, 10), (16, 14)):             # frostberries
        t.rect(x, y, x + 2, y + 2, (52, 60, 160))
        t.p(x, y, (140, 160, 250))
    t.pts([(18, 8), (19, 7), (19, 8)], G2)                  # mint
    t.p(20, 8, G1)
    t.pts([(10, 18), (11, 19)], (240, 250, 254))


def dish_glowcap_noodles(t, r):
    for y in range(14, 27):                                 # the carton: wider at the top
        inset = (y - 14) * 3 // 13
        t.rect(6 + inset, y, 27 - inset, y + 1, (226, 232, 236))
        t.p(6 + inset, y, (250, 252, 252))
        t.p(26 - inset, y, (176, 186, 194))
    t.rect(13, 18, 20, 23, G1)                              # the galley's mark
    t.rect(15, 19, 18, 22, G3)
    t.ell(16.5, 13.5, 10, 3.6, (236, 196, 84))              # noodles
    for i in range(7, 26, 3):
        t.line(i, 12, i + 2, 15, (250, 226, 130))
        t.line(i + 1, 15, i + 2, 12, (200, 150, 56))
    for x, y in ((10, 10), (17, 9), (21, 11)):              # glowcaps
        t.rect(x, y, x + 4, y + 2, (96, 232, 226))
        t.hline(x + 1, x + 3, y - 1, (170, 250, 244))
        t.p(x + 1, y, (240, 255, 255))
        t.rect(x + 1, y + 2, x + 3, y + 3, (226, 244, 240))
    t.line(21, 14, 25, 7, (120, 84, 50))                    # chopsticks
    t.line(23, 14, 27, 8, (150, 108, 64))


def dish_driftmelon_float(t, r):
    glass = (200, 226, 236)
    t.rect(10, 12, 23, 27, glass)                           # tumbler
    for y in range(13, 26):
        f = (y - 13) / 12.0
        for x in range(11, 22):
            t.p(x, y, mix((250, 168, 180), (232, 98, 130), f))
    t.rect(11, 23, 22, 26, (120, 196, 110))                 # rind syrup below
    t.hline(11, 22, 23, (190, 236, 160))
    t.hline(11, 22, 13, (255, 236, 240))                    # foam
    t.pts([(12, 14), (15, 14), (19, 14)], (255, 236, 240))
    t.vline(10, 12, 27, (240, 250, 252))
    t.vline(22, 12, 27, (150, 186, 200))
    t.hline(10, 23, 26, (170, 200, 212))
    t.pts([(13, 17), (18, 20), (15, 21)], (255, 214, 220))  # bubbles
    t.line(19, 15, 24, 7, (240, 244, 246))                  # straw
    t.pts([(20, 13), (22, 10), (24, 7)], G2)
    t.ell(14, 9.7, 3.2, 2.6, (240, 110, 136))               # the melon ball that will not stay down
    t.ell_lower(14, 10.4, 3.2, 1.9, (106, 180, 96))
    t.p(12, 8, (255, 200, 210))
    t.pts([(9, 7), (18, 7), (8, 10)], (255, 255, 255, 200))


def dish_lungmoss_broth(t, r):
    mug = (104, 168, 176)
    t.rect(7, 13, 23, 26, mug)                              # mug
    for y in range(13, 26):
        for x in range(7, 23):
            t.p(x, y, shade(mug, 1.14 - 0.36 * (x - 7) / 16.0))
    t.hline(8, 22, 26, shade(mug, 0.6))
    t.hline(7, 23, 21, G3)
    t.rect(23, 15, 27, 17, mug)                             # handle
    t.rect(25, 17, 27, 21, shade(mug, 0.85))
    t.rect(23, 21, 27, 23, shade(mug, 0.8))
    t.ell(15, 13, 8.5, 3.2, (200, 232, 232))                # rim
    t.ell(15, 13.2, 7.2, 2.3, (60, 150, 124))               # broth
    t.pts([(10, 13), (11, 13), (16, 12), (17, 13), (19, 14), (13, 14)], G2)   # moss
    t.pts([(11, 12), (17, 12), (20, 13)], G3)
    t.pts([(14, 13)], (150, 100, 62))
    t.pts([(12, 9), (13, 8), (13, 7), (17, 9), (18, 8), (18, 7)], (214, 240, 232, 200))


def dish_oxyvine_wrap(t, r):
    for i in range(16):                                     # a roll from lower left to upper right
        x, y = 6 + i, 22 - i * 3 // 4
        t.rect(x, y - 3, x + 4, y + 4, (226, 198, 142))
    for i in range(16):
        x, y = 6 + i, 22 - i * 3 // 4
        t.p(x + 1, y - 3, (246, 228, 184))
        if i % 4 == 1:
            t.p(x + 2, y, (190, 150, 96))                   # toasted spots
    for i in range(9):                                      # paper sleeve round the lower half
        x, y = 5 + i, 23 - i * 3 // 4
        t.rect(x, y - 3, x + 4, y + 4, WHITE)
        t.p(x + 1, y - 3, (252, 252, 252))
    for i in range(2, 8, 2):
        x, y = 5 + i, 23 - i * 3 // 4
        t.vline(x + 2, y - 2, y + 4, G2)
    t.ell(23.5, 11, 3.6, 3.8, (236, 214, 164))              # the open end
    t.ell(23.5, 11, 2.6, 2.8, G1)
    t.pts([(22, 9), (24, 11), (23, 12), (25, 9)], G3)
    t.pts([(24, 9), (22, 11)], (236, 138, 48))
    t.pts([(25, 7), (26, 7), (27, 8)], G2)                  # a vine tendril
    t.p(27, 9, G1)


def dish_algae_crackers(t, r):
    def cracker(x, y, body):
        t.rect(x, y, x + 12, y + 10, body)
        t.bevel(x, y, x + 12, y + 10, shade(body, 1.28), shade(body, 0.66))
        for cx, cy in ((x, y), (x + 11, y), (x, y + 9), (x + 11, y + 9)):
            t.p(cx, cy, CLEAR)                              # rounded corners
        for dx in (3, 6, 9):                                # docking holes
            for dy in (3, 6):
                t.p(x + dx - 1, y + dy, shade(body, 0.56))
                t.p(x + dx - 1, y + dy - 1, shade(body, 1.2))
        t.p(x + 4, y + 2, (240, 214, 120))                  # field gold
        t.p(x + 9, y + 7, (240, 214, 120))
        t.p(x + 2, y + 7, (40, 96, 70))
    cracker(4, 8, (58, 124, 86))
    cracker(15, 7, (74, 146, 98))
    cracker(10, 16, (104, 176, 116))
    t.pts([(6, 22), (25, 20), (24, 24), (7, 20)], (104, 176, 116))     # crumbs
    t.pts([(25, 22)], (240, 214, 120))


def dish_sporepod_skewers(t, r):
    def skewer(x0, y0, order):
        t.line(x0, y0, x0 + 21, y0 - 11, (214, 180, 120))
        t.line(x0, y0 + 1, x0 + 21, y0 - 10, (150, 112, 66))
        for i, kind in enumerate(order):
            cx = x0 + 5 + i * 6
            cy = y0 - 2 - i * 3
            if kind == "pod":                               # a round spore pod
                t.ell(cx + 0.5, cy, 3.3, 3.3, (160, 86, 184))
                t.pts([(cx - 1, cy - 2), (cx + 1, cy)], (226, 176, 240))
                t.p(cx - 1, cy + 1, (104, 50, 126))
            elif kind == "beef":                            # a seared cube
                t.rect(cx - 2, cy - 3, cx + 3, cy + 2, (146, 74, 44))
                t.hline(cx - 2, cx + 3, cy - 3, (196, 118, 76))
                t.line(cx - 1, cy, cx + 1, cy - 2, (84, 38, 24))
            else:                                           # something from a tree
                t.ell(cx + 0.5, cy, 3.0, 3.0, (240, 156, 60))
                t.pts([(cx - 1, cy - 2)], (255, 214, 140))
                t.p(cx + 1, cy + 1, (190, 100, 30))
    skewer(4, 19, ["pod", "beef", "fruit"])
    skewer(5, 25, ["beef", "pod", "fruit"])


def dish_gloomvine_gumbo(t, r):
    iron = (58, 60, 70)
    t.rect(6, 14, 26, 25, iron)                             # pot
    t.ell_lower(16, 22, 10, 4.5, iron)
    for y in range(14, 27):
        for x in range(5, 28):
            if t.get(x, y)[3]:
                t.p(x, y, shade(iron, 1.2 - 0.5 * (x - 5) / 22.0))
    t.rect(4, 15, 6, 18, (40, 42, 50))                      # handles
    t.rect(26, 15, 28, 18, (34, 36, 44))
    t.ell(16, 14, 10.5, 4.2, (96, 100, 112))                # rim
    t.ell(16, 14.2, 9.1, 3.2, (84, 44, 78))                 # gumbo
    sprinkle(t, r, 16, 14.2, 8, 2.4, [(104, 56, 92), (64, 32, 62)], 22)
    t.rect(15, 12, 19, 15, (240, 238, 228))                 # rice in the middle
    t.p(15, 12, (84, 44, 78))
    t.p(18, 12, (84, 44, 78))
    for x, y in ((9, 13), (21, 14)):                        # the catch of the day
        t.pts([(x, y), (x + 1, y), (x + 2, y + 1), (x + 2, y + 2)], (246, 164, 130))
        t.p(x, y + 1, (255, 210, 180))
    t.pts([(12, 12), (13, 13), (12, 15), (22, 12), (23, 13), (13, 16), (20, 16)], (30, 70, 50))    # gloomvine
    t.pts([(13, 12), (23, 12)], (70, 130, 90))
    t.pts([(14, 8), (15, 7), (20, 8)], (200, 180, 220, 190))


def dish_void_chorus_tart(t, r):
    crust = (214, 170, 100)
    t.rect(6, 16, 27, 22, crust)                            # fluted case
    t.ell_lower(16.5, 20, 10.5, 4.5, crust)
    for x in range(6, 27):
        if x % 3 == 0:
            for y in range(17, 25):
                if t.get(x, y)[3]:
                    t.p(x, y, (164, 120, 62))
    t.ell(16.5, 16, 11.5, 5.2, (236, 198, 130))             # rim
    t.ell(16.5, 16, 9.8, 4.0, (36, 20, 58))                 # the void
    for x, y, c in ((10, 15, (255, 255, 255)), (13, 17, (200, 160, 255)), (21, 14, (255, 255, 255)),
                    (23, 17, (200, 160, 255)), (18, 18, (255, 255, 255)), (11, 17, (120, 90, 190)),
                    (20, 16, (120, 90, 190)), (15, 14, (200, 160, 255))):
        t.p(x, y, c)
    t.line(12, 14, 14, 13, (86, 50, 130))                   # swirl
    t.line(19, 19, 22, 18, (86, 50, 130))
    t.ell(16.5, 12.5, 3.4, 3.0, (176, 128, 214))            # popped chorus fruit
    t.pts([(15, 11), (16, 10)], (232, 204, 250))
    t.pts([(14, 13), (18, 14), (17, 12)], (120, 80, 160))
    t.pts([(16, 8), (17, 8)], (140, 100, 180))


DISHES = [("field_stew", dish_field_stew, (150, 98, 54)), ("harvest_pie", dish_harvest_pie, (214, 160, 80)),
          ("mushroom_risotto", dish_mushroom_risotto, (238, 228, 198)),
          ("sunfruit_salad", dish_sunfruit_salad, (252, 204, 60)),
          ("emberroot_curry", dish_emberroot_curry, (206, 78, 30)),
          ("magmagourd_soup", dish_magmagourd_soup, HEAT[3]),
          ("frostberry_sorbet", dish_frostberry_sorbet, (150, 200, 240)),
          ("glowcap_noodles", dish_glowcap_noodles, (96, 232, 226)),
          ("driftmelon_float", dish_driftmelon_float, (240, 110, 136)),
          ("lungmoss_broth", dish_lungmoss_broth, (60, 150, 124)),
          ("oxyvine_wrap", dish_oxyvine_wrap, G2), ("algae_crackers", dish_algae_crackers, (60, 128, 92)),
          ("sporepod_skewers", dish_sporepod_skewers, (156, 84, 176)),
          ("gloomvine_gumbo", dish_gloomvine_gumbo, (84, 44, 78)),
          ("void_chorus_tart", dish_void_chorus_tart, (120, 80, 190))]

# The clear film of a ration pack. A dish is drawn one pixel lower than it sits in the pack.
WINDOW = (4, 6, 28, 26)


def icon_dish(name, paint):
    t = Tex()
    paint(t, rng_for("dish_" + name))
    finish(t)
    box = t.im.getbbox()
    if box[0] < WINDOW[0] or box[1] < WINDOW[1] + 1 or box[2] > WINDOW[2] or box[3] > WINDOW[3] + 1:
        raise ValueError(f"dish {name} {box} does not fit a ration pack's window")
    return t


FOIL = [(196, 204, 210), (186, 194, 201), (206, 213, 218)]
FOIL_LIGHT = (236, 240, 243)
FOIL_DARK = (122, 132, 142)
FILM = (40, 54, 60)


def pouch(t, r, label, x0=2, x1=30, film=FILM):
    """A ration pack: foil with crimped ends, a clear window and a label strip."""
    for y in range(1, 31):
        for x in range(x0, x1):
            t.p(x, y, FOIL[(x + y * 2) % 3] if r.random() < 0.85 else r.choice(FOIL))
    t.vline(x0, 1, 31, FOIL_LIGHT)
    for y0 in (1, 28):                                      # crimped ends
        t.rect(x0, y0, x1, y0 + 3, FOIL[2])
        for x in range(x0 + 1, x1 - 1, 2):
            t.vline(x, y0, y0 + 3, FOIL_DARK)
        t.hline(x0, x1, y0 + (3 if y0 == 1 else -1), FOIL_LIGHT)
    for x, y in ((x0, 1), (x1 - 1, 1), (x0, 30), (x1 - 1, 30)):
        t.p(x, y, CLEAR)
    t.rect(13, 2, 19, 3, (70, 80, 90))                      # hang slot
    wx0, wy0, wx1, wy1 = WINDOW
    t.rect(wx0 - 1, wy0 - 1, wx1 + 1, wy1 + 1, FOIL_DARK)
    t.rect(wx0, wy0, wx1, wy1, film)
    for x, y in ((wx0, wy0), (wx1 - 1, wy0), (wx0, wy1 - 1), (wx1 - 1, wy1 - 1)):
        t.p(x, y, FOIL_DARK)                                # rounded window
    # label strip under the window
    t.rect(5, 27, 19, 28, label)
    t.rect(21, 27, 23, 28, G2)
    t.rect(24, 27, 27, 28, (60, 70, 78))


def sheen(t):
    x0, y0, x1, y1 = WINDOW
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = (x - x0) + (y - y0)
            if d in (5, 6):
                t.blend(x, y, (255, 255, 255), 0.40)
            elif d == 9:
                t.blend(x, y, (255, 255, 255), 0.22)
            elif d in (33, 34):
                t.blend(x, y, (255, 255, 255), 0.14)


def icon_packed(name, dish, label):
    t = Tex()
    pouch(t, rng_for("packed_" + name), label)
    t.paste(dish, 0, -1)
    sheen(t)
    return finish(t, 0.7)


def icon_ration_wrap():
    """Empty packs, flat and fanned: nothing is behind the film yet."""
    def flat(x0, y0, w, h, seed):
        r = rng_for(seed)
        s = Tex()
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                s.p(x, y, FOIL[(x + y * 2) % 3] if r.random() < 0.85 else r.choice(FOIL))
        s.vline(x0, y0, y0 + h, FOIL_LIGHT)
        for yy in (y0, y0 + h - 3):                         # crimped ends
            s.rect(x0, yy, x0 + w, yy + 3, FOIL[2])
            for x in range(x0 + 1, x0 + w - 1, 2):
                s.vline(x, yy, yy + 3, FOIL_DARK)
        for x, y in ((x0, y0), (x0 + w - 1, y0), (x0, y0 + h - 1), (x0 + w - 1, y0 + h - 1)):
            s.p(x, y, CLEAR)
        s.rect(x0 + 2, y0 + 5, x0 + w - 2, y0 + h - 7, FOIL_DARK)       # empty window
        s.rect(x0 + 3, y0 + 6, x0 + w - 3, y0 + h - 8, (132, 160, 170))
        for y in range(y0 + 6, y0 + h - 8):
            for x in range(x0 + 3, x0 + w - 3):
                d = (x - x0) + (y - y0)
                if d % 9 in (0, 1):
                    s.p(x, y, (190, 214, 222))
                elif (x - x0) > w - 7:
                    s.p(x, y, (112, 140, 152))
        s.rect(x0 + 3, y0 + h - 6, x0 + w - 8, y0 + h - 4, G1)          # blank label
        s.hline(x0 + 3, x0 + w - 8, y0 + h - 6, G2)
        s.rect(x0 + w - 6, y0 + h - 6, x0 + w - 3, y0 + h - 4, (60, 70, 78))
        return finish(s, 0.7)
    t = Tex()
    t.paste(flat(10, 3, 18, 22, "ration_wrap_back"))
    t.paste(flat(4, 7, 18, 22, "ration_wrap_front"))
    return t


def icon_cookbook():
    t = Tex()
    r = rng_for("cookbook")
    cover = [(50, 122, 72), (44, 112, 66), (56, 132, 78)]
    t.rect(6, 5, 27, 28, (236, 232, 220))                   # pages
    for y in range(7, 28, 2):
        t.hline(24, 27, y, (190, 184, 168))
    t.hline(7, 27, 27, (190, 184, 168))
    t.noise(5, 3, 25, 26, cover, r)                         # cover
    t.bevel(5, 3, 25, 26, (104, 180, 110), (24, 70, 40))
    t.rect(5, 3, 8, 26, (32, 86, 50))                       # spine
    t.vline(5, 3, 26, (70, 140, 84))
    for y in (6, 22):
        t.hline(6, 8, y, AMBER[3])
    for x, y in ((22, 4), (22, 23)):                        # steel corners
        t.rect(x, y, x + 2, y + 2, STEEL_LIGHT)
        t.p(x + 1, y + 1, STEEL_DARK)
    # emblem: a cloche over a plate
    t.ell(16, 14.5, 5.5, 5.0, G4)
    t.rect(9, 15, 23, 20, CLEAR)
    t.noise(9, 15, 23, 20, cover, r)
    t.hline(9, 23, 15, G4)
    t.hline(10, 22, 16, G3)
    t.rect(15, 8, 17, 10, G4)
    t.pts([(13, 12), (14, 11)], (255, 255, 255))
    t.hline(11, 21, 19, G2)                                 # title bar and a status light
    t.hline(13, 19, 21, G1)
    t.p(22, 20, LED_G)
    t.vline(19, 26, 30, (226, 96, 60))                      # ribbon
    t.vline(20, 26, 29, (190, 70, 46))
    return finish(t)


def icon_recipe_card():
    t = Tex()
    card = (236, 240, 236)
    t.rect(6, 5, 26, 28, card)
    t.bevel(6, 5, 26, 28, (252, 254, 252), (170, 180, 176))
    for i in range(4):                                      # clipped corner
        t.rect(26 - 4 + i, 5 + i, 26, 6 + i, CLEAR)
        t.p(26 - 5 + i, 5 + i, (170, 180, 176))
    t.rect(6, 5, 22, 8, G1)                                 # header
    t.hline(6, 22, 5, G2)
    t.pts([(8, 6), (10, 6), (12, 6)], G4)
    # a bowl pictogram
    t.ell_lower(12.5, 13, 4.5, 4.5, (236, 150, 60))
    t.hline(8, 17, 13, (150, 84, 40))
    t.pts([(11, 10), (12, 11), (14, 10), (13, 11)], (150, 160, 158))
    for y, w in ((11, 5), (13, 4), (15, 5)):                # ingredient lines
        t.hline(19, 19 + w, y, (120, 132, 130))
    for y, w in ((19, 14), (21, 11), (23, 13)):
        t.hline(9, 9 + w, y, (150, 160, 158))
        t.p(8, y, G2)
    t.rect(8, 25, 24, 27, AMBER[2])                         # contact strip
    for x in range(9, 24, 3):
        t.vline(x, 25, 27, AMBER[0])
    return finish(t)


def icon_well_fed():
    """18x18, the size of the game's own effect icons."""
    t = Tex(18, 18)
    t.ell_lower(9, 9, 8, 7, (232, 236, 238))
    for y in range(9, 17):
        for x in range(0, 18):
            if t.get(x, y)[3]:
                t.p(x, y, shade((236, 240, 242), 1.1 - 0.3 * x / 17.0))
    t.rect(6, 16, 12, 17, (150, 160, 168))
    t.hline(2, 16, 13, G2)
    t.hline(3, 15, 14, G1)
    t.ell(9, 9, 8, 2.6, (250, 252, 252))
    t.ell(9, 9.2, 6.6, 1.6, (236, 150, 60))
    t.pts([(5, 9), (10, 9)], (255, 220, 140))
    t.pts([(7, 9), (12, 9)], G2)
    for x in (5, 9, 13):                                    # steam
        t.pts([(x, 5), (x, 4), (x - 1, 3), (x - 1, 2), (x, 1)], (255, 255, 255))
        t.pts([(x + 1, 5), (x, 3)], (214, 226, 232))
    return finish(t, 0.6)


# =====================================================================================
#  Output
# =====================================================================================
def dumps(obj):
    return json.dumps(obj, separators=(",", ":"))


def collect():
    """Every file this tool owns: relative path -> Tex or JSON text."""
    out = {}

    def tex(folder, name, t):
        out[f"textures/{folder}/{name}.png"] = t

    def js(folder, name, obj):
        out[f"{folder}/{name}.json"] = dumps(obj)

    # ---- block textures ----
    tex("block", "kitchen_base", tex_base())
    tex("block", "kitchen_parts", tex_parts())
    tex("block", "galley_stove_front", tex_stove_front(False))
    tex("block", "galley_stove_front_lit", tex_stove_front(True))
    tex("block", "galley_stove_top", tex_stove_top(False))
    tex("block", "galley_stove_top_lit", tex_stove_top(True))
    tex("block", "galley_stove_side", tex_stove_side())
    tex("block", "galley_stove_back", tex_stove_back())
    tex("block", "pantry_front", tex_pantry_front())
    tex("block", "pantry_side", tex_pantry_side())
    tex("block", "pantry_back", tex_pantry_back())
    tex("block", "pantry_top", tex_pantry_top())
    tex("block", "prep_counter_front", tex_prep_front())
    tex("block", "prep_counter_side", tex_prep_side())
    tex("block", "prep_counter_back", tex_prep_back())
    tex("block", "prep_counter_top", tex_prep_top())
    tex("block", "serving_counter_front", tex_serving_front())
    tex("block", "serving_counter_side", tex_serving_side())
    tex("block", "serving_counter_back", tex_serving_back())
    tex("block", "serving_counter_top", tex_serving_top())
    tex("block", "serving_counter_hood", tex_serving_hood())
    tex("block", "crew_feast_tray", tex_feast_tray())
    tex("block", "crew_feast_food", tex_feast_food())

    # ---- block models, states and their items ----
    facing = (("north", 0), ("east", 90), ("south", 180), ("west", 270))

    def rotated(model, y):
        v = {"model": f"{NS}:block/{model}"}
        if y:
            v["y"] = y
        return v

    def block_item(name, model=None, display=None):
        obj = {"parent": f"{NS}:block/{model or name}"}
        if display:
            obj["display"] = display
        js("models/item", name, obj)
        js("items", name, {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})

    for m in (model_pantry(), model_prep(), model_serving()):
        js("models/block", m.name, m.build())
        js("blockstates", m.name, {"variants": {f"facing={d}": rotated(m.name, y) for d, y in facing}})
        block_item(m.name)
    stove = model_stove()
    js("models/block", "galley_stove", stove.build())
    js("models/block", "galley_stove_lit", {"parent": f"{NS}:block/galley_stove", "textures": {
        "front": f"{NS}:block/galley_stove_front_lit", "top": f"{NS}:block/galley_stove_top_lit"}})
    variants = {}
    for d, y in facing:
        variants[f"facing={d},lit=false"] = rotated("galley_stove", y)
        variants[f"facing={d},lit=true"] = rotated("galley_stove_lit", y)
    js("blockstates", "galley_stove", {"variants": variants})
    block_item("galley_stove")
    for n in range(1, 9):
        js("models/block", f"crew_feast_{n}", model_feast(n).build())
    js("blockstates", "crew_feast", {"variants": {f"servings={n}": {"model": f"{NS}:block/crew_feast_{n}"}
                                                  for n in range(1, 9)}})
    # The feast is low and wide: lift and enlarge it in a slot and in the hand.
    block_item("crew_feast", "crew_feast_8", {
        "gui": {"rotation": [30, 225, 0], "translation": [0, 3.5, 0], "scale": [0.78, 0.78, 0.78]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 4, 0], "scale": [0.35, 0.35, 0.35]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 4, 0], "scale": [0.7, 0.7, 0.7]}})

    # ---- flat items ----
    def flat(name, t):
        tex("item", name, t)
        js("models/item", name, {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}})
        js("items", name, {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})

    flat("cookbook", icon_cookbook())
    flat("recipe_card", icon_recipe_card())
    flat("ration_wrap", icon_ration_wrap())
    for name, paint, label in DISHES:
        dish = icon_dish(name, paint)
        flat(name, dish)
        flat("packed_" + name, icon_packed(name, dish, label))
    tex("mob_effect", "well_fed", icon_well_fed())
    return out


def main():
    check = "--check" in sys.argv[1:]
    files = collect()
    drift = []
    for rel in sorted(files):
        path = os.path.join(RES, *rel.split("/"))
        content = files[rel]
        if isinstance(content, Tex):
            # Block textures get the shared Neroland block finish; compare against the finished picture.
            block = rel.startswith("textures/block/")
            name = os.path.splitext(os.path.basename(rel))[0]
            want = neroland_style.finish(content.im, name, NS) if block else content.im
            same = False
            if os.path.exists(path):
                with Image.open(path) as old:
                    marked = neroland_style.is_finished(old) or not block
                    old = old.convert("RGBA")
                    same = marked and old.size == want.size and old.tobytes() == want.tobytes()
            if same:
                continue
            if check:
                drift.append(rel)
                continue
            os.makedirs(os.path.dirname(path), exist_ok=True)
            if block:
                neroland_style.save_block(content.im, path)
                continue
            buf = io.BytesIO()
            content.im.save(buf, "PNG", optimize=False)
            with open(path, "wb") as fh:
                fh.write(buf.getvalue())
        else:
            old = None
            if os.path.exists(path):
                with open(path, encoding="utf-8") as fh:
                    old = fh.read()
            if old == content:
                continue
            if check:
                drift.append(rel)
                continue
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "w", encoding="utf-8", newline="\n") as fh:
                fh.write(content)
    if check:
        if drift:
            for rel in drift:
                print("differs:", rel)
            print(f"gen_kitchen_art: {len(drift)} of {len(files)} files differ; run tools/gen_kitchen_art.py")
            return 1
        print(f"gen_kitchen_art: {len(files)} files up to date")
        return 0
    print(f"gen_kitchen_art: {len(files)} files")
    return 0


if __name__ == "__main__":
    sys.exit(main())
