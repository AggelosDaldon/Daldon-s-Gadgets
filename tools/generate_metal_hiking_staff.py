from pathlib import Path
import math, random, json
from PIL import Image
root=Path(__file__).parent
rng=random.Random(6065)
im=Image.new("RGBA",(32,32))
for x in range(32):
 for y in range(32):
  if x < 8: # brushed aluminium shaft
   value=[88,132,174,207,186,149,116,79][x]
   value+=rng.choice([-3,-2,0,0,1,3])+int(2*math.sin(y*.4))
   rgb=(value-4,value,value+5)
  elif x < 16: # ribbed injection-moulded black plastic grip
   value=[26,35,48,57,51,43,33,22][x-8]
   value+=(-10 if y%4==0 else 4 if y%4==1 else 0)+rng.randrange(-2,3)
   rgb=(value,value+2,value+4)
  elif x < 24: # anodised dark steel and end accents
   value=[38,54,79,105,95,71,55,36][x-16]+rng.randrange(-2,3)
   rgb=(value,value+4,value+8)
  else: # matte rubber foot, moulded cap
   value=[25,33,43,49,42,37,29,25][x-24]+(-7 if y%5==0 else 0)+rng.randrange(-2,3)
   rgb=(value,value,value+1)
  im.putpixel((x,y),tuple(max(0,min(255,c)) for c in rgb)+(255,))
im.save(root/"staff.png")
model={"textures":{"staff":"daldonsgadgets:item/hiking_staff_atlas","particle":"daldonsgadgets:item/hiking_staff_atlas"},"elements":[]}
def part(f,t,m):
 uv={"silver":[0,0,4,16],"grip":[4,0,8,16],"steel":[8,0,12,8],"rubber":[12,0,16,8]}[m]
 faces={face:{"uv":uv,"texture":"#staff"} for face in ["north","south","east","west"]}
 faces.update({face:{"uv":[uv[0],uv[1],uv[2],min(uv[1]+4,uv[3])],"texture":"#staff"} for face in ["up","down"]})
 model["elements"].append({"from":f,"to":t,"faces":faces})
# Lower tip and telescopic aluminium sections. Hand is at y=8.
part([6.85,-13.6,6.85],[9.15,-11.8,9.15],"rubber")
part([7.15,-11.8,7.15],[8.85,-4.8,8.85],"silver")
part([6.95,-5.1,6.95],[9.05,-4.25,9.05],"steel")
part([6.95,-4.25,6.95],[9.05,3.8,9.05],"silver")
part([6.62,3.8,6.62],[9.38,4.7,9.38],"steel")
part([6.45,4.7,6.45],[9.55,5.4,9.55],"grip")
part([6.62,5.4,6.62],[9.38,11.3,9.38],"grip")
part([6.32,11.3,6.32],[9.68,12.25,9.68],"grip")
part([6.65,12.25,6.65],[9.35,12.9,9.35],"rubber")
# Top is above hand, rubber foot points toward floor. Flip third-person X
# relative to v0.6.4 (which screenshot confirmed held the model upside down).
model["display"]={
 "thirdperson_righthand":{"rotation":[90,0,0],"translation":[0,1.3,0],"scale":[0.62]*3},
 "thirdperson_lefthand":{"rotation":[90,0,0],"translation":[0,1.3,0],"scale":[0.62]*3},
 "firstperson_righthand":{"rotation":[0,-12,-7],"translation":[1.1,0,0],"scale":[0.68]*3},
 "firstperson_lefthand":{"rotation":[0,12,7],"translation":[1.1,0,0],"scale":[0.68]*3},
 "gui":{"rotation":[15,30,-42],"translation":[3.3,4.6,-0.7],"scale":[0.68]*3},
 "ground":{"rotation":[0,0,0],"translation":[0,4,0],"scale":[0.45]*3},
 "fixed":{"rotation":[0,0,-42],"translation":[3.8,4.2,0],"scale":[0.68]*3},
 "head":{"rotation":[0,0,0],"translation":[0,0,0],"scale":[0.5]*3}}
(root/"hiking_stick.json").write_text(json.dumps(model,indent=2))
