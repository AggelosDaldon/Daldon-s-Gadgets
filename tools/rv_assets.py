from pathlib import Path
from PIL import Image,ImageDraw
import random, math, wave, struct
A=Path('src/main/resources/assets/daldonsgadgets')
D=A/'textures/entity/rv';D.mkdir(parents=True,exist_ok=True)
R=random.Random(921)
def image(n,size,func):
 im=Image.new('RGBA',(size,size));im.putdata([func(x,y,size) for y in range(size) for x in range(size)]);im.save(D/(n+'.png'));return im
def rgb(v):return (max(0,min(255,v)),)*3+(255,)
def paint(x,y,s):
 # Subtle rolled enamel, bevels and integral screw heads.
 v=232-round(y*0.16)+R.choice([-2,-1,0,0,0,1,2])
 if x in (0,s-1) or y in (0,s-1):v=179
 if x==1 or y==1:v=249
 if x==s-2 or y==s-2:v=204
 for a,b in [(4,4),(s-5,4),(4,s-5),(s-5,s-5)]:
  if abs(x-a)<=1 and abs(y-b)<=1:v=148+(x==a and y==b)*49
 return rgb(v)
image('paint',64,paint)
def steel(x,y,s):
 v=220+R.randint(-3,3)+(y%5==0)*3
 if x==0 or y==0:v=247
 if x==s-1 or y==s-1:v=162
 return rgb(v)
image('steel',32,steel)
image('rubber',32,lambda x,y,s:rgb(220 if (x+y//3)%12<3 else 157+R.randint(-5,5)))
image('glass',32,lambda x,y,s:(188,217,220,110 if x in (0,31) or y in (0,31) else 70 if (x+y)%27 in (0,1) else 20))
image('fabric',32,lambda x,y,s:rgb(223+R.randint(-5,5)-(x in (0,31) or y in (0,31))*28))
image('floor',64,lambda x,y,s:rgb(174+R.randint(-6,6)+((y//8)%2)*20-(y%8==0)*45-(((x+(y//8)*15)%32)==0)*25))
image('wood',32,lambda x,y,s:rgb(221+R.randint(-3,3)-((x//3)%4==0)*8-(x in (0,31) or y in (0,31))*30))
image('light',32,lambda x,y,s:rgb(244-(x in (0,31) or y in (0,31))*58-(x%6==0)*9))
image('dash',32,lambda x,y,s:rgb(214+R.randint(-4,4)-(x in (0,31) or y in (0,31))*35))
image('grille',32,lambda x,y,s:rgb(92 if x%4 in (0,1) else 232 if x%4==2 else 188))
# Original small sprite with red coach, large tires, glass and windows.
im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
d.polygon([(2,9),(24,9),(29,13),(29,23),(2,23)],fill=(62,65,66,255))
d.rectangle((3,8,24,21),fill=(197,192,175,255));d.polygon([(24,9),(29,13),(29,21),(24,21)],fill=(169,163,148,255))
d.rectangle((3,9,24,10),fill=(146,40,32,255));d.polygon([(25,10),(28,13),(28,14),(25,12)],fill=(147,42,36,255))
d.rectangle((3,17,29,19),fill=(166,45,38,255))
for x in [5,11,17]:d.rectangle((x,11,x+4,16),fill=(50,66,70,255));d.line((x+1,12,x+3,12),fill=(126,162,165,255))
d.polygon([(24,11),(28,14),(28,16),(24,16)],fill=(74,99,104,255))
d.rectangle((3,20,28,21),fill=(174,171,157,255));d.rectangle((28,17,29,18),fill=(255,218,156,255))
for x in [7,24]:
 d.ellipse((x-4,19,x+4,27),fill=(37,40,43,255));d.ellipse((x-2,21,x+2,25),fill=(126,134,137,255));d.point((x,23),fill=(73,80,82,255))
im.save(A/'textures/item/expedition_rv.png')
# Original synthetic low-RPM diesel loop, exact periodic components (no sampled third-party sound).
rate=22050;length=2*rate;data=bytearray()
for i in range(length):
 t=i/rate;phase=2*math.pi*24*t
 pulse=(.5+.5*math.sin(phase))**7
 motor=.35*math.sin(phase)+.17*math.sin(2*phase)+.10*math.sin(4*phase)+.06*math.sin(7*phase)
 chug=.27*pulse*math.sin(2*math.pi*142*t)+.06*math.sin(2*math.pi*232*t)
 v=math.tanh(motor+chug)*.58
 data.extend(struct.pack('<h',int(v*32767)))
with wave.open('/tmp/rv_motor.wav','wb') as out:out.setparams((1,2,rate,length,'NONE','not compressed'));out.writeframes(data)
