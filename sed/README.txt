codespell-sed（独自実装、簡易英語辞書272件）
展開したディレクトリで実行。Python不要。POSIX形式のテキストを対象とします。

sh check.sh /path/to/project/src
  ディレクトリは *.java を再帰検索。ファイル指定なら拡張子不問。
  行番号、元の行、修正候補を表示。検出件数は終了コードに反映しません。
LC_ALL=C sed -n -f check.sed Main.java
  sedのみで行番号、元の行、候補を3行ずつ表示。
LC_ALL=C sed -f codespell.sed Main.java > Main.fixed.txt
  全文を変換。出力先に元のファイルを指定すると内容が消えます。
diff -u Main.java Main.fixed.txt
  差分を確認。文字列やコメントも対象です。Javaの識別子はEclipseで名前変更を推奨。

辞書を追加するには dictionary.txt に小文字で「誤記 正記」を追記して sh build.sh を実行。
手元のcodespell形式の辞書も sh build.sh /絶対パス/dictionary.txt で追加可能。
英小文字のみの単一候補（誤記は2文字以上、例 recieve->receive）を採用。重複時は先頭優先。
大量のルールはsedの処理時間・実装上限に注意。sh build.sh で同梱辞書から再生成。
sh test.sh で同梱辞書の変換テスト。

英小文字・先頭大文字・全大文字に対応。camelCaseの大文字境界を簡易判定。
略語の直後や特殊な混在表記では見落としあり。日本語の校正、構文解析には非対応。
GNU sedで検証。BSD sed実機は未検証。長大な行は実装によって制限あり。
