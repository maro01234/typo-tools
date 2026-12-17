typo-c Windows x64 / PowerShell
ZIPを展開し、typo.exe のあるフォルダーでターミナルを開きます。
実行に必要なファイルは typo.exe だけです。読み取り専用の CLI です。

  .\typo.exe -s .\sample
  .\typo.exe -s "C:\pleiades\workspace\SampleProject\src"
  .\typo.exe "C:\work\Main.java"
  .\typo.exe -e .c C:\work
  'getUserNmae()' | .\typo.exe -
  .\typo.exe --license

sample では Nmae と recieve の2件を検出します。簡易確認用に .\test.cmd も付属。
出力はファイル名、行、バイト位置（1始まり）、誤記、候補。-s で辞書件数と検出数。
終了コード 0 検出なし、1 検出あり、2 エラー。元ファイルの自動修正なし。
フォルダー指定は .java を再帰検索し、.git と再解析ポイントを除外。-e で拡張子変更。
OneDrive等の再解析ポイントは対象外となる場合があります。通常のローカルフォルダーで使用してください。
UTF-8のソースを想定。ASCII英単語、camelCase、下線区切り等を検査。日本語の校正には非対応。
コメントや文字列も検査します。公式Python版とは分割方法や検出範囲が異なります。
従来版の外部辞書 -d は非搭載。入力行は最大64 MiB。標準出力のリダイレクト時はUTF-8。
Eclipseの外部ツール（プログラム）から呼ぶ場合はロケーションにtypo.exeの絶対パス、
引数に -s "${project_loc}\src" と指定。srcの場所はプロジェクトに合わせて変更してください。

未署名。Windows実機での起動は未検証。MacでPE構造と辞書、検索ロジックを確認。
SHA256.txt はEXEのハッシュ。PowerShellで Get-FileHash .\typo.exe を実行して比較可能。
再ビルドはmacOSのclangとPython 3で src に移動し、次の順で実行。
  python3 embed.py
  sh compile.sh
  python3 link.py
link.py は本ソース専用の単一COFFオブジェクト用PE生成ツール。

dictionary.txt and its embedded copy: codespell contributors and English Wikipedia contributors.
Derived from English Wikipedia. CC BY-SA 3.0 Unported.
https://creativecommons.org/licenses/by-sa/3.0/
https://github.com/codespell-project/codespell/blob/main/codespell_lib/data/dictionary.txt
Git blob 59842b5f1fa3d9542aff5298cb659aaf09b8bc09
Unmodified UTF-8 dictionary embedded in the executable. Trailing suggestion delimiters
are trimmed for display. The scanner is an independent C implementation.
