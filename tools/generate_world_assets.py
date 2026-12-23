import json, random
from PIL import Image, ImageDraw
random.seed(3)
A='src/main/resources/assets/ashen/'
def stone(c):
    im=Image.new('RGBA',(16,16))
    for x in range(16):
        for y in range(16):
            n=random.randint(-10,10); im.putpixel((x,y),tuple(k+n for k in c)+(255,))
    return im
b=stone((48,42,40)); d=ImageDraw.Draw(b)
for _ in range(34):
    x,y=random.randint(2,13),random.randint(2,13)
    b.putpixel((x,y),random.choice([(255,120,30,255),(255,190,60,255),(200,60,25,255)]))
d.line([(8,2),(8,13)],fill=(150,150,155,255)); d.line([(6,5),(10,5)],fill=(90,70,40,255))
b.save(A+'textures/block/bonfire.png')
a=stone((52,50,56)); d=ImageDraw.Draw(a)
d.polygon([(7,3),(8,3),(10,5),(11,11),(4,11),(5,5)],fill=(176,134,52,255)); d.rectangle([7,12,8,13],fill=(120,90,40,255))
a.save(A+'textures/block/bell_altar.png')
def dump(p,o): json.dump(o,open(p,'w'),ensure_ascii=False,indent=2)
for n in ('bonfire','bell_altar'):
    dump(A+f'blockstates/{n}.json',{"variants":{"":{"model":f"ashen:block/{n}"}}})
    dump(A+f'models/block/{n}.json',{"parent":"block/cube_all","textures":{"all":f"ashen:block/{n}"}})
    dump(A+f'models/item/{n}.json',{"parent":f"ashen:block/{n}"})
for lang,v in (('ru_ru',["Пепельный костёр","Колокол ворот","Вы отдохнули у костра. Здесь вы вернётесь","Колокол молчит"]),
               ('en_us',["Ashen Bonfire","Gate Bell","You rest. You will return here","The bell is silent"])):
    p=A+f'lang/{lang}.json'; o=json.load(open(p))
    o.update(dict(zip(["block.ashen.bonfire","block.ashen.bell_altar","message.ashen.rest","message.ashen.silent"],v)))
    dump(p,o)
def item(n,w,lo,hi): return {"type":"minecraft:item","name":n,"weight":w,"functions":[{"function":"minecraft:set_count","count":{"min":lo,"max":hi,"type":"minecraft:uniform"}}]}
for n,e in (('chapel',[item("minecraft:golden_apple",2,1,2),item("minecraft:iron_ingot",5,3,8),item("minecraft:bread",5,2,6),item("minecraft:coal_block",2,1,2),item("minecraft:soul_sand",2,1,3)]),
            ('tower',[item("minecraft:arrow",5,6,16),item("minecraft:iron_sword",2,1,1),item("minecraft:shield",2,1,1),item("minecraft:cooked_beef",5,2,5),item("minecraft:iron_ingot",4,2,5)])):
    dump(f'src/main/resources/data/ashen/loot_tables/chests/{n}.json',{"type":"minecraft:chest","pools":[{"rolls":{"min":3,"max":6,"type":"minecraft:uniform"},"entries":e}]})
