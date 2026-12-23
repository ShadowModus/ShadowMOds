import random, re
from PIL import Image, ImageDraw
random.seed(7)
A='src/main/resources/assets/ashen/textures/'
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

icon('ember_crown',['','','','  #    ##    #','  ##  #oo#  ##','  #o##oooo##o#','  #ooooooooooo#','  #oorooyooroo#','  #ooooooooooo#','  #############'],P)
icon('quiet_bell',['','','       ##','      #++#','       ##','     ######','    #++++++#','    #++++++#','    #++++++#','   #++++++++#','  #++++++++++#','  ############'],P)
