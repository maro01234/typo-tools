#!/bin/sh
set -eu
t=$(mktemp -d)
trap 'rm -rf "$t"' EXIT
mkdir "$t/src"
printf 'getUserNmae();\r\nUSER_NMAE XMLMessege\n// 日本語 recieve\nfiel' > "$t/src/Test file.java"
cp "$t/src/Test file.java" "$t/original.txt"
cp "$t/original.txt" "$t/src/skip.txt"
ln -s "$t/src" "$t/src/loop"
status=0
./typo -s "$t/src" > "$t/out" 2>"$t/log" || status=$?
test "$status" = 1
grep -qx 'entries=65102 hits=5' "$t/log"
grep -q 'Test file.java:1:8: Nmae ==> name' "$t/out"
grep -q 'fiel ==> feel, field, file, phial' "$t/out"
cmp "$t/original.txt" "$t/src/Test file.java"
printf 'String message = getUserName();\n' | ./typo
printf 'nmae->name\n' > "$t/dict"
status=0
./typo -e .txt -d "$t/dict" "$t/src" > "$t/out" || status=$?
test "$status" = 1
test "$(wc -l < "$t/out")" -eq 2
status=0
./typo "$t/missing" 2>/dev/null || status=$?
test "$status" = 2
echo PASS
