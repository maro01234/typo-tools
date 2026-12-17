# LC_ALL=C awk -f awk/check.awk c/dictionary.txt file.java ...
NR==FNR {
    p=index($0,"->")
    if(p>1){
        fix=substr($0,p+2)
        sub(/,?[\r]?$/, "", fix)
        dict[tolower(substr($0,1,p-1))]=fix
    }
    next
}
function check(s, key){
    key=tolower(s)
    if(length(s)<2 || !(key in dict)) return 0
    printf "%s:%d: %s ==> %s\n", FILENAME,FNR,s,dict[key]
    return 1
}
{
    n=split($0,w,/[^A-Za-z0-9_]+/)
    for(i=1;i<=n;i++){
        s=w[i]
        if(check(s)) continue
        while(length(s)){
            if(match(s,/^[A-Z]+[a-z]/) && RLENGTH>2) k=RLENGTH-2
            else if(match(s,/^[A-Z]?[a-z]+/)) k=RLENGTH
            else if(match(s,/^[A-Z]+/)) k=RLENGTH
            else {s=substr(s,2);continue}
            check(substr(s,1,k))
            s=substr(s,k+1)
        }
    }
}
