# typo-c

C11 と POSIX.1-2008 の読み取り専用スペルチェッカー。外部ライブラリ不要。
Apple Silicon Mac の場合、以下の ./typo は ./typo-macos-arm64 に置き換えても実行可能。
配布バイナリは未公証。起動を制限された場合はソースからビルドしてください。

## ビルドと実行

    make
    make test
    ./typo -s /path/to/project/src
    ./typo Main.java Another.java
    ./typo -e .c /path/to/project
    printf 'getUserNmae()\n' | ./typo

ディレクトリは既定で .java を再帰検索。-e で末尾を指定。個別ファイルは拡張子不問。
.git とシンボリックリンクはたどりません。入力省略時または - は標準入力。
ファイル名、行番号、行内のバイト位置（ともに1始まり）、誤記、辞書の候補を表示します。
-s は辞書件数と検出数を標準エラーに表示。終了値 0 は検出なし、1 は検出あり、2 はエラー。
-d FILE で辞書を差し替え可能。1行1件の typo->correction 形式、先頭 # はコメント。
通常は実行ファイルと同じ場所の dictionary.txt を使用。PATHから名前だけで実行する場合は
-d で辞書の絶対パスを指定してください。辞書は信頼できるテキストファイルを使用してください。

FNV-1a と線形探索によるハッシュテーブル。ASCIIの大文字小文字を区別せず、単語全体を優先し、
未登録なら camelCase、PascalCase、略語、数字、下線の境界で英字列を分割。
英字以外の大文字小文字変換、複合語の完全な照合、プログラミング言語の構文解析には非対応。
コメントや文字列も対象。候補は辞書表記のまま。1文字の語は除外。NUL以降の行は読み飛ばします。
公式codespellと検出結果は完全には一致しません。識別子の修正にはEclipseの名前変更を推奨。

## ベンチマーク

Apple Silicon macOS、Apple clang 21 -O3。各方式を交互に5回起動した所要時間の中央値（ms）。
起動、辞書読み込み、出力取得を含む。辞書抽出とコンパイルは除外。
各行は String message0 = getUserName(); // receive の連番。0から10行ごとに recieve に変更。
同じ件数の誤記と修正候補を確認。合成データのため実際のプロジェクトでは変動します。
AWKは比較用の簡易実装、Pythonは3.14.7でcodespellの公式ソースを辞書指定で実行。

|辞書|行数|C|AWK|Python|
|---|---:|---:|---:|---:|
|272|100|3.31|3.59|61.75|
|272|1000|3.46|9.45|63.39|
|272|10000|5.13|69.95|84.04|
|英小文字単一候補57320|100|8.25|89.86|94.27|
|英小文字単一候補57320|1000|8.48|95.92|96.12|
|英小文字単一候補57320|10000|12.61|189.82|137.23|
|全65102|100|9.01|—|—|
|全65102|1000|9.02|—|—|
|全65102|10000|13.41|—|—|

## Dictionary attribution

dictionary.txt is the unmodified codespell dictionary by codespell contributors,
derived from English Wikipedia by English Wikipedia contributors.
Licensed under Creative Commons Attribution-ShareAlike 3.0 Unported.
https://creativecommons.org/licenses/by-sa/3.0/
https://github.com/codespell-project/codespell/blob/main/codespell_lib/data/dictionary.txt
https://github.com/codespell-project/codespell#license
Git blob 59842b5f1fa3d9542aff5298cb659aaf09b8bc09
The C implementation is independent of the Python program.
