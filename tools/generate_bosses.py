# Модели и текстуры боссов из одной таблицы, чтобы развёртка всегда совпадала.
import random
from PIL import Image
random.seed(11)
BODY, HEAD, ARM_R, ARM_L, LEG_R, LEG_L, WEAPON = range(7)

def humanoid(bw, bh, bd, head, aw, leg, c_body, c_head, c_limb):
    top = 24 - leg - bh
    ax = bw // 2 + aw // 2 + 1
    return [
        (BODY, (0, top, 0), (-bw//2, 0, -bd//2), (bw, bh, bd), c_body),
        (HEAD, (0, top, 0), (-head//2, -head, -head//2), (head, head, head), c_head),
        (ARM_R, (-ax, top+2, 0), (-aw//2, -2, -aw//2), (aw, bh+2, aw), c_limb),
        (ARM_L, (ax, top+2, 0), (-aw//2, -2, -aw//2), (aw, bh+2, aw), c_limb),
        (LEG_R, (-bw//4, 24-leg, 0), (-aw//2, 0, -aw//2), (aw, leg, aw), c_limb),
        (LEG_L, (bw//4, 24-leg, 0), (-aw//2, 0, -aw//2), (aw, leg, aw), c_limb),
    ], top, ax

def build(name):
    gold, steel, ember = (176,134,52), (122,120,126), (210,90,30)
    if name == 'ash_warden':
        p, top, ax = humanoid(14,14,8,8,5,12,(62,58,56),(74,70,66),(52,48,48))
        p += [(HEAD,(0,top,0),(-5,-11,-5),(10,3,10),gold), (WEAPON,(-ax,top+2,0),(-1,11,-14),(2,4,18),steel)]
    elif name == 'abbess':
        p, top, ax = humanoid(8,12,5,8,3,12,(40,44,70),(170,176,180),(48,52,80))
        p += [(BODY,(0,top,0),(-7,11,-5),(14,13,10),(32,36,58)), (HEAD,(0,top,0),(-5,-9,-3),(10,13,8),(28,30,48)),
              (WEAPON,(-ax,top+2,0),(-1,-6,-4),(2,26,2),gold)]
    elif name == 'huntsman':
        p, top, ax = humanoid(14,12,9,8,5,11,(88,62,40),(150,112,88),(70,50,34))
        p += [(BODY,(0,top,0),(-10,-2,-6),(20,5,12),(58,52,46)), (HEAD,(0,top,0),(-5,-9,-5),(10,4,10),(58,52,46)),
              (WEAPON,(-ax,top+2,0),(-1,10,-9),(2,2,12),(80,54,30)), (WEAPON,(-ax,top+2,0),(-1,7,-14),(2,9,5),steel)]
    elif name == 'smith':
        p, top, ax = humanoid(16,15,10,7,6,10,(50,38,32),(34,32,34),(108,66,46))
        p += [(BODY,(0,top,0),(-7,4,-7),(14,12,2),(96,60,34)), (HEAD,(0,top,0),(-4,-8,-5),(8,8,2),(20,18,20)),
              (WEAPON,(-ax,top+2,0),(-1,11,-12),(2,3,14),(80,54,30)), (WEAPON,(-ax,top+2,0),(-4,8,-20),(8,9,8),steel)]
    elif name == 'queen':
        p, top, ax = humanoid(8,11,4,7,3,14,(150,170,196),(222,214,214),(184,202,222))
        p += [(BODY,(0,top,0),(-8,10,-7),(16,15,14),(112,132,170)), (HEAD,(0,top,0),(-1,-13,-1),(2,6,2),(200,230,250)),
              (HEAD,(0,top,0),(-4,-9,-4),(8,2,8),(200,230,250)), (WEAPON,(-ax,top+2,0),(-1,9,-16),(1,3,16),(200,235,255))]
    else:
        p, top, ax = humanoid(14,15,8,8,5,13,(38,30,30),(60,40,34),(34,28,30))
        p += [(HEAD,(0,top,0),(-5,-10,-5),(10,3,10),gold), (HEAD,(0,top,0),(-5,-14,-1),(2,4,2),ember),
              (HEAD,(0,top,0),(3,-14,-1),(2,4,2),ember), (HEAD,(0,top,0),(-1,-15,-5),(2,5,2),ember),
              (BODY,(0,top,0),(-8,0,4),(16,24,2),(110,28,22)), (WEAPON,(-ax,top+2,0),(-1,12,-24),(2,5,28),(96,88,92))]
    return p

def pack(parts):
    x = y = row = 0; uv = []
    for _, _, _, (w, h, d), _ in parts:
        tw, th = 2*(w+d), h+d
        if x + tw > 128: x, y, row = 0, y+row, 0
        uv.append((x, y)); x += tw; row = max(row, th)
    assert y + row <= 256, y + row
    return uv

java = ['package ru.ashen.client;', '', '/** Сгенерировано tools/generate_bosses.py: {роль, u, v, pivot xyz, origin xyz, размер whd}. */',
        'final class BossSpecs {']
for name in ['ash_warden','abbess','huntsman','smith','queen','king']:
    parts = build(name); uv = pack(parts)
    img = Image.new('RGBA', (128, 256), (0,0,0,0))
    def paint(x, y, w, h, c):
        for i in range(x, x+w):
            for j in range(y, y+h):
                n = random.randint(-9, 9)
                img.putpixel((i, j), tuple(max(0, min(255, k+n)) for k in c) + (255,))
    rows = []
    for (role, piv, org, (w,h,d), c), (u, v) in zip(parts, uv):
        paint(u+d, v, 2*w, d, c); paint(u, v+d, 2*(w+d), h, c)
        rows.append('{%d,%d,%d, %d,%d,%d, %d,%d,%d, %d,%d,%d}' % (role, u, v, *piv, *org, w, h, d))
    (_, _, _, (w,h,d), _), (u, v) = (parts[1], uv[1])
    if name != 'smith':
        eye = {'abbess': (20,20,30), 'queen': (80,170,255)}.get(name, (255,150,40))
        for dx in (1, w-3):
            paint(u+d+dx, v+d+h//2, 2, 1, eye)
    else:
        paint(u+d+1, v+d+h//2, w-2, 1, (230,100,30))
    img.save(f'src/main/resources/assets/ashen/textures/entity/{name}.png')
    java.append(f'    static final int[][] {name.upper()} = {{' + ',\n            '.join(rows) + '};')
java.append('}')
open('src/main/java/ru/ashen/client/BossSpecs.java', 'w').write('\n'.join(java) + '\n')
