"""Single-object PE32+ writer for the freestanding clang build of typo.c."""
from pathlib import Path
from struct import unpack_from as read,pack as pack,pack_into as write
def align(n,k=4096):return (n+k-1)//k*k
obj=Path('typo.obj').read_bytes()
machine,num,_,symoff,ns,_,_=read('<HHIIIHH',obj,0)
assert machine==0x8664
syms={}
i=0
while i<ns:
    name,val,sect,_,_,aux=read('<8sIhHBB',obj,symoff+18*i)
    if name[:4]==bytes(4):
        name=obj[symoff+18*ns+int.from_bytes(name[4:],'little'):].split(b'\0',1)[0]
    syms[i]=(name.rstrip(b'\0').decode(),sect,val)
    i+=1+aux
sections={};targets={};fixups=[]
base=4096
for group,types,flags in [('.text',['.text'],0x60000020),('.rdata',['.rdata','.xdata','.pdata'],0x40000040),('.data',['.data','.bss'],0xc0000040)]:
    buf=bytearray()
    for j in range(1,num+1):
        name,_,_,size,raw,rel,_,nr,_,_=read('<8sIIIIIIHHI',obj,20+(j-1)*40)
        kind=name.rstrip(b'\0').decode()
        if kind not in types:continue
        buf.extend(bytes(-len(buf)%32))
        off=len(buf);targets[j]=base+off
        if kind=='.pdata':pdata=(targets[j],size)
        buf.extend(obj[raw:raw+size] if raw else bytes(size))
        for r in range(nr):
            pos,key,typ=read('<IIH',obj,rel+10*r)
            fixups.append((buf,off+pos,base+off+pos,key,typ))
    sections[group]=(base,buf,flags)
    base+=align(len(buf))
imports=[[],[]]
for key,(name,sect,val) in syms.items():
    if sect==0:
        assert name.startswith('__imp_')
        imports[name=='__imp_CommandLineToArgvW'].append((name[6:],key))
    if name=='start':entry=targets[sect]+val
imp=bytearray(64)
iat=64
iatlen=sum((len(g)+1)*8 for g in imports)
imp.extend(bytes(2*iatlen))
refs={}
for j,g in enumerate(imports):
    dll=len(imp)
    imp.extend([b'KERNEL32.dll\0',b'SHELL32.dll\0'][j])
    write('<5I',imp,20*j,base+iat+iatlen,0,0,base+dll,base+iat)
    for name,key in sorted(g):
        imp.extend(bytes(len(imp)%2))
        for a in (iat,iat+iatlen):write('<Q',imp,a,base+len(imp))
        refs[key]=base+iat
        imp.extend(b'\0\0'+name.encode()+b'\0')
        iat+=8
    iat+=8
sections['.idata']=(base,imp,0xc0000040)
dirs={1:(base,60),3:pdata,12:(base+64,iatlen)}
base+=align(len(imp))
# All references in this build are relative. No absolute fixups are required.
sections['.reloc']=(base,pack('<IIHH',4096,12,0,0),0x42000040)
dirs[5]=(base,12)
base+=4096
for buf,k,addr,key,typ in fixups:
    name,sect,val=syms[key]
    dst=targets[sect]+val if sect else refs[key]
    v=read('<i',buf,k)[0]
    assert typ in (3,4)
    write('<i',buf,k,v+dst-(addr+4 if typ==4 else 0))
hdr=bytearray(1024)
hdr[:2]=b'MZ'
write('<I',hdr,60,128)
write('<4sHHIIIHH',hdr,128,b'PE\0\0',machine,len(sections),0,0,0,240,0x22)
o=152
code=align(len(sections['.text'][1]),512)
other=sum(align(len(d),512) for _,d,_ in sections.values())-code
write('<HBBIIIIIQII',hdr,o,0x20b,14,0,code,other,0,entry,4096,0x140000000,4096,512)
write('<6H4IHH4QII',hdr,o+40,6,0,0,0,6,0,0,base,1024,0,3,0x8160,4194304,4096,1048576,4096,0,16)
for idx,d in dirs.items():write('<II',hdr,o+112+idx*8,*d)
data=bytearray()
for j,(name,(rva,d,flags)) in enumerate(sections.items()):
    write('<8s8I',hdr,o+240+40*j,name.encode(),len(d),rva,align(len(d),512),1024+len(data),0,0,0,flags)
    data.extend(d);data.extend(bytes(-len(data)%512))
Path('typo.exe').write_bytes(hdr+data)
