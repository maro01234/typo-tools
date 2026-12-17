#!/bin/sh
set -eu
export LC_ALL=C
cd "$(dirname "$0")"
awk '{print $1, toupper($1), "get" toupper(substr($1,1,1)) substr($1,2)}' dictionary.txt | sed -f codespell.sed | awk 'NR==FNR {a[NR]=$2; next} {w=a[FNR]; if ($0!=w " " toupper(w) " get" toupper(substr(w,1,1)) substr(w,2)) {print w,$0; fail=1}} END{exit (fail || FNR!=expected)}' expected="$(awk 'END{print NR}' dictionary.txt)" dictionary.txt -
echo OK
