"""Designs GitaVerse's alternative launcher icons. Each icon: a list of (pathData, fill, alpha) in a 108x108 adaptive
foreground (content kept inside the 66dp safe circle around 54,54), plus a background colour.
Writes SVG previews and Android VectorDrawable XML."""
import math, sys, os
import uharfbuzz as hb
from fontTools.ttLib import TTFont
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.boundsPen import BoundsPen

OUT = sys.argv[1]; RES = sys.argv[2]; FONT = sys.argv[3]

def f(x): return ("%.2f" % x).rstrip('0').rstrip('.')

def text_path(text, cx, cy, height):
    blob = hb.Blob.from_file_path(FONT); face = hb.Face(blob); font = hb.Font(face)
    buf = hb.Buffer(); buf.add_str(text); buf.guess_segment_properties(); hb.shape(font, buf, {})
    tt = TTFont(FONT); gs = tt.getGlyphSet(); order = tt.getGlyphOrder()
    # bounds first
    x = 0; parts = []
    for info, pos in zip(buf.glyph_infos, buf.glyph_positions):
        parts.append((order[info.codepoint], x + pos.x_offset, pos.y_offset)); x += pos.x_advance
    bp = BoundsPen(gs)
    for name, dx, dy in parts:
        gs[name].draw(TransformPen(bp, (1, 0, 0, 1, dx, dy)))
    x0, y0, x1, y1 = bp.bounds
    s = height / (y1 - y0)
    tx = cx - (x0 + x1) / 2 * s; ty = cy + (y0 + y1) / 2 * s
    sp = SVGPathPen(gs, ntos=f)
    for name, dx, dy in parts:
        gs[name].draw(TransformPen(sp, (s, 0, 0, -s, tx + dx * s, ty - dy * s)))
    return sp.getCommands()

def circle(cx, cy, r):
    return "M%s,%sa%s,%s 0 1,0 %s,0a%s,%s 0 1,0 %s,0Z" % (f(cx - r), f(cy), f(r), f(r), f(2 * r), f(r), f(r), f(-2 * r))

def ellipse(cx, cy, rx, ry):
    return "M%s,%sa%s,%s 0 1,0 %s,0a%s,%s 0 1,0 %s,0Z" % (f(cx - rx), f(cy), f(rx), f(ry), f(2 * rx), f(rx), f(ry), f(-2 * rx))

def rot(points, ang, cx, cy):
    a = math.radians(ang); c, s = math.cos(a), math.sin(a)
    return [(cx + (x - cx) * c - (y - cy) * s, cy + (x - cx) * s + (y - cy) * c) for x, y in points]

def petal(cx, by, length, width, ang, pcx, pcy):
    # a pointed petal from base (cx,by) upward, rotated by ang about (pcx,pcy); cubic curves
    tip = (cx, by - length); l1 = (cx - width, by - length * 0.35); l2 = (cx - width * 0.7, by - length * 0.8)
    r2 = (cx + width * 0.7, by - length * 0.8); r1 = (cx + width, by - length * 0.35); base = (cx, by)
    p = rot([base, l1, l2, tip, r2, r1], ang, pcx, pcy)
    b, a1, a2, t, b2, b1 = p
    return "M%s,%sC%s,%s %s,%s %s,%sC%s,%s %s,%s %s,%sZ" % (*map(f, b), *map(f, a1), *map(f, a2), *map(f, t), *map(f, b2), *map(f, b1), *map(f, b))

icons = {}

# Om: a saffron ॐ on cream, with a soft sun behind it.
icons['om'] = ('#FFF6E5', [
    (circle(54, 54, 27), '#FFD8A8', 1),
    (text_path('ॐ', 54, 55, 36), '#B4470F', 1),
])

# Lotus: rose petals opening over still water, on deep teal.
lot = []
for ang, ln, w, col in [(-72, 20, 7, '#F48FB1'), (72, 20, 7, '#F48FB1'), (-38, 25, 8.5, '#F06292'), (38, 25, 8.5, '#F06292'), (0, 29, 10, '#EC407A')]:
    lot.append((petal(54, 66, ln, w, ang, 54, 66), col, 1))
lot.append((petal(54, 66, 18, 5, 0, 54, 66), '#FCE4EC', 1))
lot.append(("M33,70C42,74 66,74 75,70C66,78 42,78 33,70Z", '#80CBC4', 1))
icons['lotus'] = ('#0F3D3E', lot)

# Diya: a clay lamp and its flame, glowing in the night.
icons['diya'] = ('#1E1B4B', [
    (circle(54, 46, 22), '#FFB300', 0.18),
    (circle(54, 46, 14), '#FFB300', 0.22),
    ("M54,25C61,34 63,42 60,48C58,52 56,53 54,53C52,53 50,52 48,48C45,42 47,34 54,25Z", '#FFB300', 1),
    ("M54,35C57,40 58,44 56,48C55,50 53,50 52,48C50,44 51,40 54,35Z", '#FFF3C4', 1),
    ("M30,58L78,58C76,70 66,77 54,77C42,77 32,70 30,58Z", '#D9692B', 1),
    ("M30,58L78,58L76,62L32,62Z", '#F08A3C', 1),
    ("M44,66L64,66", None, 0),
])
icons['diya'][1].pop()

# Chakra: a spinning wheel with sixteen teeth, gold on indigo.
ch = []
teeth = []
for i in range(16):
    a = 360 / 16 * i
    pts = rot([(54 - 3.2, 54 - 27), (54, 54 - 33), (54 + 3.2, 54 - 27)], a, 54, 54)
    teeth.append("M%s,%sL%s,%sL%s,%sZ" % (*map(f, pts[0]), *map(f, pts[1]), *map(f, pts[2])))
ch.append(("".join(teeth), '#FFC94D', 1))
ring = circle(54, 54, 28) + circle(54, 54, 22)  # even-odd ring
ch.append((ring, '#FFC94D', 1, 'evenOdd'))
spokes = []
for i in range(8):
    a = 360 / 8 * i
    pts = rot([(54 - 1.6, 54 - 22.5), (54 + 1.6, 54 - 22.5), (54 + 1.6, 54), (54 - 1.6, 54)], a, 54, 54)
    spokes.append("M%s,%sL%s,%sL%s,%sL%s,%sZ" % tuple(map(f, sum(pts, ()))))
ch.append(("".join(spokes), '#FFC94D', 1))
ch.append((circle(54, 54, 7), '#FFC94D', 1))
ch.append((circle(54, 54, 3), '#2A2A6E', 1))
icons['chakra'] = ('#2A2A6E', ch)

# Feather: a peacock feather, its eye in teal, blue and gold, on cream.
fe = []
fe.append(("M54,20C71,22 78,39 72,53C68,62 60,70 54,77C48,70 40,62 36,53C30,39 37,22 54,20Z", '#2E7D32', 1))
barbs = []
for i in range(22):
    a = -150 + 300 / 21 * i
    pts = rot([(53.4, 44), (54.6, 44), (54.9, 22), (53.1, 22)], a, 54, 44)
    barbs.append("M%s,%sL%s,%sL%s,%sL%s,%sZ" % tuple(map(f, sum(pts, ()))))
fe.append(("".join(barbs), '#81C784', 1))
fe.append((ellipse(54, 42, 12.5, 14.5), '#00897B', 1))
fe.append((ellipse(54, 43, 9.5, 11), '#FFC107', 1))
fe.append((ellipse(54, 44, 6.8, 7.8), '#1565C0', 1))
fe.append((ellipse(54, 45, 3.8, 4.4), '#0D1B4C', 1))
fe.append(("M53,70L55,70L55.6,88L52.4,88Z", '#8D6E63', 1))
icons['feather'] = ('#FFF8EC', fe)

# Monogram: गी (Gita) in white on saffron.
icons['monogram'] = ('#C2571A', [
    (text_path('गी', 54, 56, 32), '#FFFFFF', 1),
])

os.makedirs(OUT, exist_ok=True)
for name, (bg, layers) in icons.items():
    svg = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="432" height="432"><rect width="108" height="108" fill="%s"/>' % bg]
    vd = ['<?xml version="1.0" encoding="utf-8"?>',
          '<!-- Generated: GitaVerse app icon "%s" (made by docs/tools/app_icons.py). Foreground of an adaptive icon. -->' % name,
          '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
          '    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">']
    mono = list(vd); mono[1] = mono[1].replace('Foreground', 'Monochrome (themed icon) layer')
    for layer in layers:
        d, col, alpha = layer[:3]; rule = layer[3] if len(layer) > 3 else 'nonZero'
        svg.append('<path d="%s" fill="%s" fill-opacity="%s" fill-rule="%s"/>' % (d, col, alpha, 'evenodd' if rule == 'evenOdd' else 'nonzero'))
        attrs = ' android:fillAlpha="%s"' % alpha if alpha != 1 else ''
        vd.append('    <path android:fillColor="%s"%s android:fillType="%s"\n        android:pathData="%s" />' % (col, attrs, rule, d))
        if alpha == 1:
            mono.append('    <path android:fillColor="#FFFFFFFF" android:fillType="%s"\n        android:pathData="%s" />' % (rule, d))
    svg.append('</svg>'); vd.append('</vector>'); mono.append('</vector>')
    open(os.path.join(OUT, name + '.svg'), 'w').write('\n'.join(svg))
    open(os.path.join(RES, 'ic_launcher_%s_foreground.xml' % name), 'w').write('\n'.join(vd) + '\n')
    open(os.path.join(RES, 'ic_launcher_%s_monochrome.xml' % name), 'w').write('\n'.join(mono) + '\n')
    print(name, bg)
