import random, re
from PIL import Image, ImageDraw
random.seed(7)
A='src/main/resources/assets/ashen/textures/'
# part: (u, v, w, h, d, colour)
parts={'body':(0,0,14,14,8,(62,58,56)),'head':(48,0,8,9,8,(74,70,66)),
 'crown':(84,0,10,3,10,(176,134,52)),'armR':(0,24,5,16,5,(54,50,50)),
 'armL':(24,24,5,16,5,(54,50,50)),'legR':(48,24,6,12,6,(42,39,40)),
 'legL':(76,24,6,12,6,(42,39,40)),'blade':(0,48,2,22,5,(120,118,122))}
img=Image.new('RGBA',(128,128),(0,0,0,0))
def paint(x,y,w,h,c):
    for i in range(x,x+w):
        for j in range(y,y+h):
            n=random.randint(-9,9)
            img.putpixel((i,j),tuple(max(0,min(255,k+n)) for k in c)+(255,))
for name,(u,v,w,h,d,c) in parts.items():
    paint(u+d,v,2*w,d,c); paint(u,v+d,2*(w+d),h,c)
dr=ImageDraw.Draw(img)
for x in (48+8+1,48+8+5): dr.rectangle([x,12,x+1,12],fill=(255,150,40,255))  # eyes
for p in [(12,10),(13,11),(14,11),(14,12),(15,13),(14,14),(14,15),(13,16),(16,14)]:
    img.putpixel(p,(255,120,30,255))  # ember crack on chest
img.save(A+'entity/ash_warden.png')

def icon(name,rows,pal):
    im=Image.new('RGBA',(16,16),(0,0,0,0))
    for j,r in enumerate(rows):
        for i,ch in enumerate(r):
            if ch in pal: im.putpixel((i,j),pal[ch])
    im.save(A+'item/'+name+'.png')
P={'#':(40,30,20,255),'o':(150,110,50,255),'+':(200,160,80,255),'r':(190,50,30,255),'y':(255,170,60,255)}
icon('dead_bell',['','       ##','      #oo#','       ##','     ######','    #++oooo#','    #+ooooo#','    #+ooooo#',
 '    #oooooo#','   #+oooooo##','  #+ooooooooo#','  ############','       ##','       ##'],P)
icon('heart_shard',['','','    ##   ##','   #rr# #rr#','  #ryyr#rrrr#','  #ryrrrrrrr#','  #rrrryrrrr#','   #rrryrrr#',
 '    #rrrrr#','     #rrr#','      #r#','       #'],P)

# model code is generated from the same table so UVs always match
pos={'body':(0,-2,0, -7,0,-4),'head':(0,-2,0, -4,-9,-4),'crown':(0,-2,0, -5,-11,-5),
 'armR':(-9.5,0,0, -2.5,-2,-2.5),'armL':(9.5,0,0, -2.5,-2,-2.5),
 'legR':(-3.5,12,0, -3,0,-3),'legL':(3.5,12,0, -3,0,-3),'blade':(-9.5,0,0, -1,11,-12)}
fields=', '.join(parts)
code=''
for n,(u,v,w,h,d,c) in parts.items():
    px,py,pz,ox,oy,oz=pos[n]
    code+=f'        {n} = new ModelPart(this, {u}, {v});\n        {n}.setPivot({px}f, {py}f, {pz}f);\n        {n}.addCuboid({ox}f, {oy}f, {oz}f, {w}, {h}, {d});\n'
renders=''.join(f'        {n}.render(matrices, vertices, light, overlay, red, green, blue, alpha);\n' for n in parts)
open('src/main/java/ru/ashen/client/WardenModel.java','w').write(f'''package ru.ashen.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.ashen.entity.WardenEntity;

public class WardenModel extends EntityModel<WardenEntity> {{
    private final ModelPart {fields};

    public WardenModel() {{
        textureWidth = 128;
        textureHeight = 128;
{code}    }}

    @Override
    public void setAngles(WardenEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {{
        head.yaw = headYaw * 0.017453292f;
        head.pitch = headPitch * 0.017453292f;
        crown.yaw = head.yaw;
        crown.pitch = head.pitch;
        float swing = MathHelper.cos(limbAngle * 0.5f) * limbDistance;
        legR.pitch = swing;
        legL.pitch = -swing;
        armR.pitch = -swing * 0.5f;
        armL.pitch = swing * 0.5f;
        armR.roll = 0;
        armL.roll = 0;
        body.pitch = 0;
        // позы замаха: по ним игрок узнаёт атаку
        if (entity.getAttack() == WardenEntity.CLEAVE) {{
            armR.pitch = -2.6f;
            armR.roll = 0.5f;
        }} else if (entity.getAttack() == WardenEntity.SLAM) {{
            armR.pitch = -3.0f;
            armL.pitch = -3.0f;
        }} else if (entity.getAttack() == WardenEntity.CHARGE) {{
            armR.pitch = 0.9f;
            armL.pitch = 0.9f;
            body.pitch = 0.3f;
        }}
        blade.pitch = armR.pitch;
        blade.roll = armR.roll;
    }}

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {{
{renders}    }}
}}
''')
