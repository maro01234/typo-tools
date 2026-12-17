#define _POSIX_C_SOURCE 200809L
#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <string.h>
#include <errno.h>
#include <sys/stat.h>
#include <dirent.h>
#include <unistd.h>

typedef struct { char *word, *fix; size_t len; } Entry;
static Entry *table;
static size_t mask, hits, count;
static int errors;
static const char *suffix=".java";
static int lower(int c){return c>='a' && c<='z';}
static int upper(int c){return c>='A' && c<='Z';}
static int letter(int c){return lower(c)||upper(c);}
static int fold(int c){return upper(c)?c+32:c;}
static void *allocate(size_t n){
    void *p=malloc(n);
    if(!p){perror("malloc");exit(2);}
    return p;
}
static char *join(const char *dir,size_t n,const char *name){
    char *s=allocate(n+strlen(name)+2);
    memcpy(s,dir,n);s[n]='/';strcpy(s+n+1,name);return s;
}
/* FNV-1a with linear probing. The table is always at least half empty. */
static Entry *slot(const char *s,size_t n){
    uint32_t h=2166136261u;
    for(size_t i=0;i<n;i++) h=(h^(unsigned)fold((unsigned char)s[i]))*16777619u;
    for(size_t j=h&mask;;j=(j+1)&mask){
        Entry *e=table+j;
        if(!e->word)return e;
        if(e->len!=n)continue;
        size_t i=0;
        while(i<n && (unsigned char)e->word[i]==fold((unsigned char)s[i]))i++;
        if(i==n)return e;
    }
}
static char *load(const char *path){
    FILE *f=fopen(path,"rb");
    if(!f){perror(path);exit(2);}
    struct stat st;
    if(fstat(fileno(f),&st)||!S_ISREG(st.st_mode)||st.st_size<=0||st.st_size>67108864){
        fprintf(stderr,"%s: expected a dictionary file (1 byte to 64 MiB)\n",path);exit(2);
    }
    size_t len=(size_t)st.st_size, lines=1, cap=16;
    char *data=allocate(len+1);
    if(fread(data,1,len,f)!=len||memchr(data,0,len)){fprintf(stderr,"%s: invalid data\n",path);exit(2);}
    fclose(f); data[len]=0;
    for(size_t i=0;i<len;i++)if(data[i]=='\n')lines++;
    while(cap<lines*2)cap*=2;
    mask=cap-1;table=calloc(cap,sizeof *table);
    if(!table){perror("calloc");exit(2);}
    char *ctx=NULL;
    for(char *p=strtok_r(data,"\r\n",&ctx);p;p=strtok_r(NULL,"\r\n",&ctx)){
        if(*p=='#')continue;
        char *sep=strstr(p,"->");
        if(!sep||sep==p||!sep[2]){fprintf(stderr,"%s: expected typo->correction\n",path);exit(2);}
        *sep=0;
        for(char *q=p;q<sep;q++)*q=(char)fold((unsigned char)*q);
        char *last=sep+2+strlen(sep+2)-1;
        if(*last==',')*last=0;
        Entry *e=slot(p,(size_t)(sep-p));
        if(!e->word){*e=(Entry){p,sep+2,(size_t)(sep-p)};count++;}
    }
    if(!count){fprintf(stderr,"Empty dictionary\n");exit(2);}
    return data;
}
static int report(const char *file,size_t num,const char *line,size_t a,size_t b){
    if(b-a<2)return 0;
    Entry *e=slot(line+a,b-a);
    if(!e->word)return 0;
    printf("%s:%zu:%zu: %.*s ==> %s\n",file,num,a+1,(int)(b-a),line+a,e->fix);
    hits++;return 1;
}
static int ident(unsigned char c){
    return letter(c)||(c>='0'&&c<='9')||c=='_'||c>=128;
}
static void scan(FILE *f,const char *file){
    char *s=NULL;size_t size=0,num=0;ssize_t len;
    while((len=getline(&s,&size,f))>=0){
        if(memchr(s,0,(size_t)len))break;
        num++;
        size_t n=(size_t)len;
        for(size_t i=0;i<n;){
            if(!ident((unsigned char)s[i])){i++;continue;}
            size_t start=i;
            int split=0;
            while(i<n && ident((unsigned char)s[i])){
                if(!letter(s[i])||(i>start&&upper(s[i])))split=1;
                i++;
            }
            if(report(file,num,s,start,i)||!split)continue;
            /* Separate digits, underscores, camelCase and XMLParser-style prefixes. */
            for(size_t a=start;a<i;){
                if(!letter(s[a])){a++;continue;}
                size_t b=a+1;
                while(b<i&&letter(s[b])){
                    if(upper(s[b])&&(lower(s[b-1])||(b+1<i&&lower(s[b+1]))))break;
                    b++;
                }
                if(a!=start||b!=i)report(file,num,s,a,b);
                a=b;
            }
        }
    }
    if(ferror(f)||(!feof(f)&&len<0)){perror(file);errors=1;}
    free(s);
}
static void visit(const char *path,int nested){
    struct stat st;
    if(lstat(path,&st)){perror(path);errors=1;return;}
    if(S_ISDIR(st.st_mode)){
        DIR *d=opendir(path);
        if(!d){perror(path);errors=1;return;}
        for(;;){
            errno=0;struct dirent *p=readdir(d);
            if(!p){if(errno){perror(path);errors=1;}break;}
            if(!strcmp(p->d_name,".")||!strcmp(p->d_name,"..")||!strcmp(p->d_name,".git"))continue;
            char *child=join(path,strlen(path),p->d_name);
            visit(child,1);free(child);
        }
        closedir(d);
    }else if(S_ISREG(st.st_mode)){
        size_t n=strlen(path),m=strlen(suffix);
        if(nested&&(n<m||strcmp(path+n-m,suffix)))return;
        FILE *f=fopen(path,"rb");
        if(!f){perror(path);errors=1;return;}
        scan(f,path);fclose(f);
    }else if(!nested){fprintf(stderr,"%s: unsupported file or symlink\n",path);errors=1;}
}
int main(int argc,char **argv){
    const char *dict=NULL;int opt,stats=0;
    while((opt=getopt(argc,argv,"d:e:sh"))!=-1){
        if(opt=='d')dict=optarg;
        else if(opt=='e')suffix=optarg;
        else if(opt=='s')stats=1;
        else {puts("typo [-s] [-d dictionary.txt] [-e .java] [FILE | DIR | -] ...");return opt=='h'?0:2;}
    }
    const char *slash=strrchr(argv[0],'/');
    char *own=NULL;
    if(!dict)dict=own=slash?join(argv[0],(size_t)(slash-argv[0]),"dictionary.txt"):join(".",1,"dictionary.txt");
    char *data=load(dict);
    if(optind==argc)scan(stdin,"-");
    for(int i=optind;i<argc;i++){
        if(!strcmp(argv[i],"-"))scan(stdin,"-");else visit(argv[i],0);
    }
    if(stats)fprintf(stderr,"entries=%zu hits=%zu\n",count,hits);
    free(data);free(table);free(own);
    if(fflush(stdout)||ferror(stdout))errors=1;
    return errors?2:(hits?1:0);
}
