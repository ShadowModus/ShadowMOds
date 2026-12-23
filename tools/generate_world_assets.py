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

# алтари и концовки новых боссов
for n,c,m in (('abbess_altar',(40,80,110),(150,220,230)),('huntsman_altar',(70,50,34),(220,214,196)),
              ('smith_altar',(36,32,34),(240,110,30)),('queen_altar',(160,190,210),(255,255,255)),('king_altar',(60,22,20),(230,180,60))):
    im=stone(c); d=ImageDraw.Draw(im); d.rectangle([4,4,11,11],outline=m+(255,)); d.rectangle([7,7,8,8],fill=m+(255,))
    im.save(A+f'textures/block/{n}.png')
    dump(A+f'blockstates/{n}.json',{"variants":{"":{"model":f"ashen:block/{n}"}}})
    dump(A+f'models/block/{n}.json',{"parent":"block/cube_all","textures":{"all":f"ashen:block/{n}"}})
    dump(A+f'models/item/{n}.json',{"parent":f"ashen:block/{n}"})
for n in ('ember_crown','quiet_bell'):
    dump(A+f'models/item/{n}.json',{"parent":"item/generated","textures":{"layer0":f"ashen:item/{n}"}})
T={
'ru_ru':{'abbess':("Сестра Иделла, Немая Аббатиса","Иделла пишет на воде: «Брат снял колокола. Кто тебя прислал?»","«Я дала ему обряд. Я не дам его отменить»","«Вода холодная... наконец я снова слышу»"),
 'huntsman':("Псарь Горм","Горм: Чуете, девочки? Живой.","Горм: Я увёл детей от него! От него, слышишь?!","Горм: Штольни... они в старых штольнях. Псов не бросай."),
 'smith':("Кузнец без Лица","Кузнец молча поднимает молот.","Кузнец: Венец... не должен... остыть.","Кузнец: Ковал из их имён. Забери. Верни."),
 'queen':("Королева Ливия в Зеркалах","Ливия: Которая из нас настоящая? Я и сама забыла.","Ливия: Я просила его остановиться. Теперь прошу тебя.","Ливия: Если дойдёшь до него, назови по имени: Эдмар."),
 'king':("Эдмар, Король-Уголь","Эдмар: Звонарь. Пока я горю, никто в Вельме не умрёт.","Эдмар: Ты хочешь вернуть им смерть?!","Эдмар: Ливия... я всё ещё чувствую жар.","Эдмар: Холодно. Кто-то должен держать огонь...")},
'en_us':{'abbess':("Sister Idella, the Mute Abbess","Idella writes on the water: 'My brother took down the bells. Who sent you?'","'I gave him the rite. I will not let it be undone'","'The water is cold... I can hear again'"),
 'huntsman':("Gorm the Houndmaster","Gorm: Smell that, girls? A living one.","Gorm: I took the children away from him!","Gorm: The old mines... they are there. Do not leave the dogs."),
 'smith':("The Faceless Smith","The smith raises his hammer in silence.","Smith: The crown... must not... cool.","Smith: I forged it from their names. Take them back."),
 'queen':("Queen Livia of the Mirrors","Livia: Which of us is real? I forget myself.","Livia: I begged him to stop. Now I beg you.","Livia: If you reach him, call him by name: Edmar."),
 'king':("Edmar, the Cinder King","Edmar: Ringer. While I burn, no one in Velm will die.","Edmar: You would give them death again?!","Edmar: Livia... I still feel the heat.","Edmar: Cold. Someone must keep the fire...")}}
extra={'ru_ru':["Осколков Сердца нужно: %s","Корона Углей","Тихий колокол","Вы надеваете венец. Вельм снова горит ровно и тихо, а вы забываете своё имя. КОНЕЦ: Новый король.","Вы звоните. Огонь гаснет, мёртвые вспоминают имена и засыпают. КОНЕЦ: Последний звон.",
   ["Алтарь аббатства","Алтарь псаря","Алтарь кузни","Алтарь зеркал","Алтарь трона"]],
 'en_us':["Heart shards needed: %s","Ember Crown","Quiet Bell","You wear the crown. Velm burns quietly again, and you forget your name. ENDING: The New King.","You ring. The fire dies, the dead recall their names and sleep. ENDING: The Last Toll.",
   ["Abbey Altar","Houndmaster Altar","Forge Altar","Mirror Altar","Throne Altar"]]}
for lang,bosses in T.items():
    p=A+f'lang/{lang}.json'; o=json.load(open(p))
    for k,v in bosses.items():
        o[f'entity.ashen.{k}'],o[f'dialog.ashen.{k}.intro'],o[f'dialog.ashen.{k}.phase2']=v[:3]
        if k=='king': o['dialog.ashen.king.phase3'],o['dialog.ashen.king.death']=v[3],v[4]
        else: o[f'dialog.ashen.{k}.death']=v[3]
    e=extra[lang]
    o.update(dict(zip(['message.ashen.need_shards','item.ashen.ember_crown','item.ashen.quiet_bell','ending.ashen.throne','ending.ashen.silence'],e[:5])))
    o.update({f'block.ashen.{k}_altar':v for k,v in zip(['abbess','huntsman','smith','queen','king'],e[5])})
    o['dialog.ashen.ash_warden.intro']=o.get('dialog.ashen.warden.intro',o.get('dialog.ashen.ash_warden.intro'))
    for s in ('phase2','death'):
        o[f'dialog.ashen.ash_warden.{s}']=o.get(f'dialog.ashen.warden.{s}',o.get(f'dialog.ashen.ash_warden.{s}'))
    for s in ('intro','phase2','death'): o.pop(f'dialog.ashen.warden.{s}',None)
    dump(p,o)
