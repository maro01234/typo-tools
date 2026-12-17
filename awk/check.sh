#!/bin/sh
set -eu
export LC_ALL=C
base=$(dirname "$0")
if [ "$#" -eq 0 ]; then echo 'Usage: sh awk/check.sh FILE|DIR ...' >&2; exit 2; fi
for path do
  case $path in -*) path=./$path;; esac
  if [ -d "$path" ]; then
    find "$path" -type f -name '*.java' -exec awk -f "$base/check.awk" "$base/../c/dictionary.txt" {} +
  else
    case $path in /*) ;; *) path=./$path;; esac
    awk -f "$base/check.awk" "$base/../c/dictionary.txt" "$path"
  fi
done
