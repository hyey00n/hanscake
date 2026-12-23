import os,re,glob,subprocess as sp
from PIL import Image
def git(*a): sp.run(['git',*a],check=True,stdout=sp.DEVNULL)
code=lambda:[f for f in glob.glob('src/**/*.*',recursive=True) if f.endswith(('.js','.jsx','.css'))]
allsrc=''.join(open(f,encoding='utf-8').read() for f in code())
refs={}
moves={}
for f in glob.glob('src/assets/**/*.*',recursive=True):
    n=os.path.basename(f)
    if not re.search(r'[/\'"(]'+re.escape(n)+r'[\'")]',allsrc): git('rm','-q',f); continue
    if '/logo/' in f: d='brands'
    elif '/svg/' in f: d='icons'
    elif n in('banner.png','mini_banner.png'): d='banners'
    else: d='cakes'
    moves[f]=f'src/assets/{d}/'+n.replace('Capérie','caperie-logo')
for a,b in moves.items():
    os.makedirs(os.path.dirname(b),exist_ok=True); git('mv',a,b)
def rewrite(pairs):
    for f in code():
        s=open(f,encoding='utf-8').read(); t=s
        for a,b in pairs: t=t.replace(a,b)
        if t!=s: open(f,'w',encoding='utf-8').write(t)
rewrite([(a.split('src/')[1],b.split('src/')[1]) for a,b in moves.items()])
if os.path.exists('src/pages/SignaturePage.css') and 'SignaturePage.css' not in allsrc: git('rm','-q','src/pages/SignaturePage.css')
git('add','-A'); git('commit','-qm','에셋 폴더 정리 및 사용하지 않는 파일 삭제','-m','- assets를 cakes, banners, brands, icons로 분류\n- 코드에서 참조하지 않는 이미지·아이콘·CSS 삭제')
pairs=[];b0=b1=0
for f in glob.glob('src/assets/cakes/*.png'):
    o=f[:-4]+'.webp'; b0+=os.path.getsize(f)
    Image.open(f).save(o,'WEBP',quality=85,method=6); b1+=os.path.getsize(o)
    os.remove(f); pairs.append(('cakes/'+os.path.basename(f),'cakes/'+os.path.basename(o)))
rewrite(pairs)
print('cakes KB',b0//1024,'->',b1//1024)
git('add','-A'); git('commit','-qm',f'케이크 이미지를 WebP로 변환 (약 {b0//1024}KB에서 {b1//1024}KB로 감소)')
