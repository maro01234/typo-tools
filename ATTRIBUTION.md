# 辞書の出典と変更履歴 / Dictionary attribution

**dictionary.txt** by **codespell contributors** and **English Wikipedia contributors**.
The codespell project identifies its dictionaries as derivative works of English Wikipedia.

- [Original dictionary](https://github.com/codespell-project/codespell/blob/main/codespell_lib/data/dictionary.txt)
- [Upstream license notice](https://github.com/codespell-project/codespell#license)
- [English Wikipedia](https://en.wikipedia.org/) · [Dictionary contributor history](https://github.com/codespell-project/codespell/commits/main/codespell_lib/data/dictionary.txt)
- Git blob SHA-1: `59842b5f1fa3d9542aff5298cb659aaf09b8bc09` (65,102 entries)
- [Creative Commons Attribution-ShareAlike 3.0 Unported](https://creativecommons.org/licenses/by-sa/3.0/) · [Legal code](https://creativecommons.org/licenses/by-sa/3.0/legalcode)

## 収録内容と変更点

| 対象 | 変更内容 |
|---|---|
| c/dictionary.txt と windows/src/dictionary.txt | 上流の辞書をバイト単位で変更なく収録。 |
| awk/check.awk | C版と同じ辞書を読み込み、検索時にASCIIの大小を統一し、表示用に候補末尾の区切りを除去。 |
| c/typo.c | メモリ上でキーの大小を統一し、候補末尾の区切りを除去。 |
| windows/typo.exe | 辞書をC文字列に変換して埋め込み。EXE内に原本と同じバイト列を収録。実行時の処理はC版と同様。 |
| sed/dictionary.txt | 独自に用意した272組。公式辞書から抽出したものではありません。 |
| sed/check.sed と sed/codespell.sed | 小文字、先頭大文字、全大文字の置換規則を生成。公式辞書を追加した場合は英小文字の単一候補を抽出し、重複を除き、同様に展開。 |

辞書、埋め込みデータ、改変辞書とその変更部分、生成したsed規則はすべて
[CC BY-SA 3.0（表示・継承）](https://creativecommons.org/licenses/by-sa/3.0/deed.ja)
で配布します。再配布時は著作者・出典とライセンスへのリンクを保持し、改変した場合は
変更内容を明記して同じライセンスを継承してください。独自プログラム部分のMITライセンスは辞書には適用しません。
配布時は [LICENSE](LICENSE) とこの文書を同梱してください。上流のPythonプログラムは含みません。

All dictionary adaptations, including generated rules, are released under CC BY-SA 3.0.
Changes include in-memory case normalization, display delimiter trimming, and C string
embedding. The default sed rules use a separate local word list. Optional codespell
import filters, deduplicates and expands case forms. No upstream endorsement is implied.
