// typo-c for Windows x64. Dictionary credit: see README.txt and --license.
typedef unsigned int U;
typedef unsigned long long Z;
typedef unsigned short W;
typedef void *H;
typedef struct {
 U attr,times[6],hi,lo,res[2];
 W name[260],alt[14];
} FindData;
_Static_assert(sizeof(FindData)==592,"WIN32_FIND_DATAW");
#ifdef _WIN32
#define API __declspec(dllimport)
#else
#define API
#endif
API H GetStdHandle(U);
API int GetConsoleMode(H,U*);
API int WriteConsoleW(H,const W*,U,U*,H);
API int WriteFile(H,const void*,U,U*,H);
API int ReadFile(H,void*,U,U*,H);
API int MultiByteToWideChar(U,U,const char*,int,W*,int);
API H GetProcessHeap(void);
API H HeapAlloc(H,U,Z);
API void HeapFree(H,U,H);
API H HeapReAlloc(H,U,H,Z);
API U GetLastError(void);
API W *GetCommandLineW(void);
API W **CommandLineToArgvW(W*,int*);
API H FindFirstFileW(const W*,FindData*);
API int FindNextFileW(H,FindData*);
API int FindClose(H);
API U GetFileAttributesW(const W*);
API H CreateFileW(const W*,U,U,H,U,U,H);
API int CloseHandle(H);
API void ExitProcess(U);
API int WideCharToMultiByte(U,U,const W*,int,char*,int,H,H);
#define INVALID ((H)(Z)-1)
#define WS(s) ((const W*)u##s)
static char dictionary[] =
#include "dictionary.inc"
;
static U errors,hits,count;
static const W *ext;
static void *alloc(Z n){
 H p=HeapAlloc(GetProcessHeap(),8,n);
 if(!p)ExitProcess(2);
 return p;
}
static void release(H p){HeapFree(GetProcessHeap(),0,p);}
static U len(const char *s){U i=0;while(s[i])i++;return i;}
static U wlen(const W *s){U i=0;while(s[i])i++;return i;}
static int eq(const W *s,const W *t){while(*s&&*s==*t){s++;t++;}return *s==*t;}
static char *utf(const W *p){
 int n=WideCharToMultiByte(65001,0,p,-1,0,0,0,0);
 if(n<=0)ExitProcess(2);
 char *s=alloc(n);
 if(!WideCharToMultiByte(65001,0,p,-1,s,n,0,0))ExitProcess(2);
 return s;
}
static void put(U fd,const char *s,U n){
 H h=GetStdHandle(fd); U mode,k;
 if(!n)return;
 if(GetConsoleMode(h,&mode)){
  W *w=alloc(((Z)n+1)*2);
  int m=MultiByteToWideChar(65001,0,s,(int)n,w,(int)n);
  if(!m||!WriteConsoleW(h,w,m,&k,0)||k!=(U)m)errors++;
  release(w);
 }else if(!WriteFile(h,s,n,&k,0)||k!=n)errors++;
}
static void out(const char *s){put(-11,s,len(s));}
static void number(U fd,U x){
 char b[12];U i=12;do{b[--i]=(char)('0'+x%10);x/=10;}while(x);
 put(fd,b+i,12-i);
}
static void fail(const W *path,U code){
 char *s=utf(path);put(-12,s,len(s));release(s);
 put(-12,": error ",8);number(-12,code);put(-12,"\r\n",2);errors++;
}
// Linear probing, FNV-1a. Load factor below 0.5 for the embedded data.
typedef struct {char *key,*fix;U n;} Entry;
static Entry *table;
static int upper(int c){return c>='A'&&c<='Z';}
static int lower(int c){return c>='a'&&c<='z';}
static int alpha(int c){return upper(c)||lower(c);}
static int fold(int c){return upper(c)?c+32:c;}
static Entry *slot(const char *s,U n){
 U h=2166136261u;
 for(U i=0;i<n;i++)h=(h^fold((unsigned char)s[i]))*16777619u;
 for(U j=h&131071;;j=(j+1)&131071){
  Entry *e=table+j;
  if(!e->key)return e;
  if(e->n!=n)continue;
  U i=0;
  while(i<n&&(unsigned char)e->key[i]==fold((unsigned char)s[i]))i++;
  if(i==n)return e;
 }
}
static void init(void){
 table=alloc(sizeof(Entry)*131072);
 for(char *s=dictionary;*s;){
  char *p=s;
  while(*p&&!(p[0]=='-'&&p[1]=='>')){*p=(char)fold((unsigned char)*p);p++;}
  if(!*p||count>=131071)ExitProcess(2);
  *p=0;Entry *e=slot(s,(U)(p-s));
  e->key=s;e->n=(U)(p-s);e->fix=p+2;count++;
  s=p+2;while(*s&&*s!='\n')s++;
  if(s>p+2&&s[-1]==',')s[-1]=0;
  if(*s)*s++=0;
 }
}
static int report(const char *file,U line,const char *s,U a,U b){
 if(b-a<2||b-a>128)return 0;
 Entry *e=slot(s+a,b-a);
 if(!e->key)return 0;
 out(file);out(":");number(-11,line);out(":");number(-11,a+1);
 out(": ");put(-11,s+a,b-a);out(" ==> ");out(e->fix);out("\r\n");hits++;return 1;
}
static int ident(unsigned char c){return alpha(c)||c=='_'||(c>='0'&&c<='9')||c>=128;}
static void scan(const char *file,U line,const char *s,U n){
 for(U i=0;i<n;){
  if(!ident(s[i])){i++;continue;}
  U a=i;
  while(i<n&&ident(s[i]))i++;
  if(report(file,line,s,a,i))continue;
  for(U j=a;j<i;){
   if(!alpha(s[j])){j++;continue;}
   U k=j+1;
   while(k<i&&alpha(s[k])){
    if(upper(s[k])&&(lower(s[k-1])||(k+1<i&&lower(s[k+1]))))break;
    k++;
   }
   if(j!=a||k!=i)report(file,line,s,j,k);
   j=k;
  }
 }
}
static void readfile(H h,const W *path){
 char *name=utf(path),*buf=alloc(65536),*line=alloc(4096);
 U cap=4096,n=0,num=1,got;
 for(;;){
  if(!ReadFile(h,buf,65536,&got,0)){
   U err=GetLastError();if(err!=109)fail(path,err);break;
  }
  if(!got)break;
  for(U i=0;i<got;i++){
   if(buf[i]=='\n'){scan(name,num++,line,n);n=0;continue;}
   if(!buf[i]){fail(path,13);goto done;}
   if(n==cap){
    if(cap>=67108864){fail(path,223);goto done;}
    cap*=2;line=HeapReAlloc(GetProcessHeap(),0,line,cap);
    if(!line)ExitProcess(2);
   }
   line[n++]=buf[i];
  }
 }
 if(n)scan(name,num,line,n);
done:
 release(name);release(buf);release(line);
}
static W *join(const W *a,const W *b){
 U i=0; W *p=alloc(2*(wlen(a)+wlen(b)+2));
 while(*a)p[i++]=*a++;
 if(i&&p[i-1]!='\\'&&p[i-1]!='/')p[i++]='\\';
 while(*b)p[i++]=*b++;
 p[i]=0;return p;
}
static int ends(const W *p){
 U n=wlen(p),m=wlen(ext);if(n<m)return 0;
 for(U i=0;i<m;i++)if(fold(p[n-m+i])!=fold(ext[i]))return 0;
 return 1;
}
static void visit(const W *path,U attr,U depth){
 if(attr==0xffffffffu){fail(path,GetLastError());return;}
 if(depth>256){fail(path,206);return;}
 if(attr&1024){if(!depth)fail(path,50);return;}
 if(attr&16){
  W *pattern=join(path,WS("*"));FindData d;
  H h=FindFirstFileW(pattern,&d);U err=GetLastError();release(pattern);
  if(h==INVALID){if(err!=2)fail(path,err);return;}
  do{
   if(eq(d.name,WS("."))||eq(d.name,WS(".."))||eq(d.name,WS(".git")))continue;
   if(!(d.attr&16)&&!ends(d.name))continue;
   W *p=join(path,d.name);visit(p,d.attr,depth+1);release(p);
  }while(FindNextFileW(h,&d));
  err=GetLastError();if(err!=18)fail(path,err);
  FindClose(h);
 }else{
  H h=CreateFileW(path,0x80000000u,7,0,3,0x08000000,0);
  if(h==INVALID){fail(path,GetLastError());return;}
  readfile(h,path);CloseHandle(h);
 }
}
static void usage(void){
 out("typo.exe [-s] [-e .java] FILE|DIR|- ...\r\n"
     "  -s  show counts    -e  folder file suffix    -  stdin\r\n"
     "  --license  dictionary credits    Exit: 0 clean, 1 matches, 2 error\r\n");
}
void start(void){
 int argc=0,stats=0,i=1;
 W **v=CommandLineToArgvW(GetCommandLineW(),&argc);
 if(!v)ExitProcess(2);
 ext=WS(".java");
 for(;i<argc;i++){
  if(eq(v[i],WS("-s")))stats=1;
  else if(eq(v[i],WS("-e"))&&i+1<argc)ext=v[++i];
  else if(eq(v[i],WS("--license"))){
   out("codespell contributors and English Wikipedia contributors, CC BY-SA 3.0\r\n"
       "https://github.com/codespell-project/codespell/blob/main/codespell_lib/data/dictionary.txt\r\n"
       "https://creativecommons.org/licenses/by-sa/3.0/\r\n"
       "Embedded dictionary, final suggestion delimiters trimmed for display.\r\n");ExitProcess(0);
  }else if(eq(v[i],WS("-h"))||eq(v[i],WS("--help"))){usage();ExitProcess(0);}
  else if(eq(v[i],WS("--"))){i++;break;}
  else if(v[i][0]=='-'&&v[i][1]){usage();ExitProcess(2);}
  else break;
 }
 if(i==argc){usage();ExitProcess(2);}
 init();
 for(;i<argc;i++){
  if(eq(v[i],WS("-")))readfile(GetStdHandle(-10),v[i]);
  else visit(v[i],GetFileAttributesW(v[i]),0);
 }
 if(stats){
  put(-12,"entries=",8);number(-12,count);put(-12," hits=",6);number(-12,hits);put(-12,"\r\n",2);
 }
 ExitProcess(errors?2:(hits?1:0));
}
