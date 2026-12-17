#!/bin/sh
set -eu
export LC_ALL=C
cd "$(dirname "$0")"
awk -f generate.awk dictionary.txt "$@" > codespell.sed
awk -v check=1 -f generate.awk dictionary.txt "$@" > check.sed
