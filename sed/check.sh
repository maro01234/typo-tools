#!/bin/sh
set -eu
export LC_ALL=C
base=$(dirname "$0")
if [ "$#" -eq 0 ]; then
    echo "Usage: sh check.sh FILE... | DIRECTORY... (recursive *.java)" >&2
    exit 2
fi
for path do
    case $path in -*) path=./$path;; esac
    if [ -d "$path" ]; then
        find "$path" -type f -name '*.java' -exec sh "$base/check.sh" {} +
    else
        sed -n -f "$base/check.sed" < "$path" |
        while IFS= read -r n && IFS= read -r old && IFS= read -r new; do
            printf '%s:%s\n- %s\n+ %s\n' "$path" "$n" "$old" "$new"
        done
    fi
done
