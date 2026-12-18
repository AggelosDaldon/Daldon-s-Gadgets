from PIL import Image,ImageDraw
import json, random, math, wave, struct
from pathlib import Path
root=Path(__file__).parent
rng=random.Random(741)
im=Image.new("RGBA",(32,32),(0,0,0,0))
# atlas: 8x32 warm ash wood; 8x32 burnished leather; brass and iron sections
for x in range(32):
 for y in range(32):
  if x < 8:
   base=[(112,72,41),(150,100,60),(166,113,68),(134,85,47),(112,69,39),(152,96,55),(180,128,78),(125,79,44)][x]
   shift=rng.choice([-8,-4,0,0,3,7])+int(4*math.sin(y*.6+x))
  elif x<16:
   base=(75,47,32) if (y//3)%2 else (91,57,38)
   shift=[-14,-7,4,10,5,0,-8,-14][x-8]+rng.randrange(-3,4)
  elif x<24:
   base=(173,132,69) if y<16 else (114,121,118)
   shift=[-54,-20,18,42,30,5,-12,-35][x-16]+rng.randrange(-4,5)
  else:
   base=(105,65,35)
   shift=rng.randrange(-7,8)
  im.putpixel((x,y),tuple(max(0,min(255,c+shift)) for c in base)+(255,))
im.save(root/"staff.png")
# Unique 3D shaft, slightly tapered with metal spike, leather grip, ornate wood knob,
# centered on (8,8,8) where the player grips it.
model={"textures":{"staff":"daldonsgadgets:item/hiking_staff_atlas","particle":"daldonsgadgets:item/hiking_staff_atlas"},"elements":[]}
def part(f,t,material):
 regions={"wood":[0,0,4,16],"leather":[4,0,8,12],"brass":[8,0,12,4],"iron":[8,8,12,12],"end":[12,0,16,4]}
 uv=regions[material]
 faces={face:{"uv":uv,"texture":"#staff"} for face in ["north","south","east","west"]}
 faces.update({face:{"uv":regions["end"] if material=="wood" else uv,"texture":"#staff"} for face in ["up","down"]})
 model["elements"].append({"from":f,"to":t,"faces":faces})
part([7.05,-13,7.05],[8.95,-10,8.95],"iron")
part([7.25,-10,7.25],[8.75,4.7,8.75],"wood")
part([6.85,4.7,6.85],[9.15,5.6,9.15],"brass")
part([6.7,5.6,6.7],[9.3,12.1,9.3],"leather")
part([6.85,12.1,6.85],[9.15,13,9.15],"brass")
part([7.05,13,7.05],[8.95,23.5,8.95],"wood")
part([6.8,23.5,6.8],[9.2,24.3,9.2],"brass")
part([6.55,24.3,6.55],[9.45,25.1,9.45],"wood")
part([6.15,25.1,6.15],[9.85,27.1,9.85],"wood")
part([6.65,27.1,6.65],[9.35,27.9,9.35],"wood")
model["display"]={
 "thirdperson_righthand":{"rotation":[-90,0,0],"translation":[0,1.3,0],"scale":[0.65]*3},
 "thirdperson_lefthand":{"rotation":[-90,0,0],"translation":[0,1.3,0],"scale":[0.65]*3},
 "firstperson_righthand":{"rotation":[0,-12,-7],"translation":[1.1,0,0],"scale":[0.64]*3},
 "firstperson_lefthand":{"rotation":[0,12,7],"translation":[1.1,0,0],"scale":[0.64]*3},
 "gui":{"rotation":[15,30,-42],"translation":[0,0,0],"scale":[0.46]*3},
 "ground":{"rotation":[0,0,0],"translation":[0,4,0],"scale":[0.37]*3},
 "fixed":{"rotation":[0,0,-42],"translation":[0,0,0],"scale":[0.46]*3},
 "head":{"rotation":[0,0,0],"translation":[0,0,0],"scale":[0.5]*3}}
(root/"hiking_stick.json").write_text(json.dumps(model,indent=2))
# Procedurally synthesize three independent short wooden contacts.
sr=44100
for j in range(3):
 rng=random.Random(1700+j)
 samples=[]
 modes=[(355+18*j,0.22,55),(721-17*j,0.18,75),(1332+27*j,0.12,115),(2150-44*j,0.07,165)]
 last=0
 for n in range(int(sr*0.215)):
  t=n/sr
  noise=rng.uniform(-1,1)
  last=last*.62+noise*.38
  thump=sum(a*math.exp(-t*d)*math.sin(2*math.pi*f*t) for f,a,d in modes)
  crack=.57*last*math.exp(-t*250) + .11*noise*math.exp(-t*420)
  body=.12*math.sin(2*math.pi*155*t)*math.exp(-t*75)
  sample=(thump+crack+body)*min(1,t/.0007)*.8
  samples.append(int(max(-1,min(1,sample))*32767))
 with wave.open(str(root/f"tap{j+1}.wav"),"wb") as w:
  w.setnchannels(1);w.setsampwidth(2);w.setframerate(sr)
  w.writeframes(struct.pack("<"+"h"*len(samples),*samples))
