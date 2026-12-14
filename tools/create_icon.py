from PIL import Image, ImageDraw, ImageCms
import numpy as np
from pathlib import Path
import math, json
root=Path(__file__).resolve().parent.parent
out=root/'design/assets/app-icon';out.mkdir(parents=True,exist_ok=True)
reference=Image.open(root/'.scratch/app-icon-work/R16.png')
profile=reference.info['icc_profile']
N=4096;S=4
mask=Image.new('L',(N,N));ImageDraw.Draw(mask).ellipse((0,0,N-1,N-1),fill=255)
mask=mask.resize((1024,1024),Image.Resampling.LANCZOS)
for y in range(1024):
    for x in range(1024):
        d=math.hypot(x+.5-512,y+.5-512)
        if d<=511:mask.putpixel((x,y),255)
        elif d>=513:mask.putpixel((x,y),0)
bg=Image.new('RGBA',(1024,1024))
# P3 raster working space. Colors sampled directly from the profiled R16 reference.
c1=reference.getpixel((512,60))[:3];c2=reference.getpixel((512,940))[:3]
# Match R16's top-left to bottom-right axis, 24 degrees from vertical.
y,x=np.mgrid[0:1024,0:1024]
t=(x*math.sin(math.radians(24))+y*math.cos(math.radians(24)))/(1023*(math.sin(math.radians(24))+math.cos(math.radians(24))))
rgb=np.stack([np.round(a*(1-t)+b*t) for a,b in zip(c1,c2)],axis=-1).astype('uint8')
bg=Image.fromarray(rgb,'RGB').convert('RGBA')
bg.putalpha(mask)
fg=Image.new('RGBA',(N,N));d=ImageDraw.Draw(fg)
def ellipse(box,fill):d.ellipse(tuple(int(v*S) for v in box),fill=fill)
# Complete rear case stays together with all face marks: one physical clock subject.
ellipse((162,192,862,892),(31,52,122,255))
ellipse((162,162,862,862),(126,170,245,255))
ellipse((180,180,844,844),(227,237,253,255))
# Local milky-face gradient with a darker inset at the top and a bright lower edge.
face=Image.new('RGBA',(N,N));fd=ImageDraw.Draw(face)
for yy in range(204*S,821*S):
    t=(yy-204*S)/(616*S)
    top=(212,226,247);bottom=(248,251,255)
    color=tuple(round(a*(1-t)+b*t) for a,b in zip(top,bottom))+(255,)
    fd.line((204*S,yy,820*S,yy),fill=color)
face_mask=Image.new('L',(N,N));ImageDraw.Draw(face_mask).ellipse((204*S,204*S,820*S,820*S),fill=255)
face.putalpha(face_mask);fg=Image.alpha_composite(fg,face);d=ImageDraw.Draw(fg)
d.arc((205*S,205*S,819*S,819*S),185,355,fill=(170,194,230,255),width=6*S)
d.arc((207*S,207*S,817*S,817*S),5,175,fill=(253,254,255,255),width=5*S)
for i in range(12):
    a=math.pi*i/6;x=512+math.sin(a)*270;y=512-math.cos(a)*270
    x1=512+math.sin(a)*246;y1=512-math.cos(a)*246
    d.line((x*S,y*S,x1*S,y1*S),fill=(46,77,143,255),width=10*S)
    for xx,yy in [(x,y),(x1,y1)]:ellipse((xx-5,yy-5,xx+5,yy+5),(46,77,143,255))
for angle,length,width,color in [(30,174,22,(46,77,143,255)),(120,238,13,(237,103,99,255))]:
    a=math.radians(angle);x=512+math.sin(a)*length;y=512-math.cos(a)*length
    d.line((512*S,512*S,x*S,y*S),fill=color,width=width*S)
    for xx,yy in [(x,y),(512,512)]:ellipse((xx-width/2,yy-width/2,xx+width/2,yy+width/2),color)
ellipse((488,488,536,536),(74,112,194,255));ellipse((501,501,523,523),(194,221,255,255))
fg=fg.resize((1024,1024),Image.Resampling.LANCZOS)
# Foreground is entirely inside circular core; clipping keeps identical registration.
fg.putalpha(Image.composite(fg.getchannel('A'),Image.new('L',(1024,1024)),mask))
preview=Image.alpha_composite(bg,fg)
for name,im in [('icon_bg.png',bg),('icon_fg2.png',fg),('icon_preview.png',preview)]:im.save(out/name,icc_profile=profile)
work=root/'.scratch/app-icon-work'
(work/'color-decisions.json').write_text(json.dumps({'reference':'R16 viewer','materialReference':'F1 frosted face with blue case edge','backgroundP3':{'top':c1,'bottom':c2,'axis':'top-left to bottom-right, 24 degrees from vertical'},'foreground':{'faceP3':{'dark':[212,226,247],'main':[227,239,251],'light':[248,251,255]},'materialCues':'Milky face with top inset shadow and local bright lower edge; opaque blue beveled case; coral hand'},'layers':['icon_bg.png','icon_fg2.png'],'construction':'4096px masks and geometry, Lanczos downsample; P3 raster values and embedded source ICC'},indent=2))
print('Original P3 clock artwork created: two layers and composite')
