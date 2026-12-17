# LC_ALL=C awk -f generate.awk dictionary.txt > codespell.sed
function title(s) { return toupper(substr(s,1,1)) substr(s,2) }
function rule(a,b,left,right) {
    # Run twice because neighboring matches can share one delimiter.
    cmd="s/\\(" left "\\)" a "\\(" right "\\)/\\1" b "\\2/g"
    print "/" a "/{"
    print cmd
    print cmd
    print "}"
}
BEGIN {
    print "# " (check ? "LC_ALL=C sed -n -f check.sed FILE" : "LC_ALL=C sed -f codespell.sed FILE")
    print "# Rules: CC BY-SA 3.0 https://creativecommons.org/licenses/by-sa/3.0/"
    print "# 272 local pairs. If extended with codespell: filtered and case-expanded sed rules."
    print "# codespell and English Wikipedia contributors, https://github.com/codespell-project/codespell"
    print "# See LICENSE and ATTRIBUTION.md for sources and changes."
    print "h"
    print "s/^/ /"
    print "s/$/ /"
}
{
    sub(/\r$/, "")
    sub(/->/," ")
    if (NF!=2 || $1 !~ /^[a-z][a-z]+$/ || $2 !~ /^[a-z]+$/ || $1==$2 || seen[$1]++) next
    rule($1,$2,"[^A-Za-z]","[^a-z]")
    rule(title($1),title($2),"[^A-Z]","[^a-z]")
    rule(toupper($1),toupper($2),"[^A-Za-z]","[^A-Za-z]")
}
END {
    print "s/^ //"
    print "s/ $//"
    if (check) {
        print "G"
        print "/^\\(.*\\)\\n\\1$/d"
        print "="
        print "x"
        print "p"
        print "x"
        print "P"
    }
}
