# typo-tools

## Team Names 1.0.0 · Eclipse プラグイン

[導入手順とソースコード](eclipse/) · [JAR・サンプルのダウンロード](https://github.com/maro01234/typo-tools/releases/tag/team-names-v1.0.0)

Java の宣言をチームで承認した `team-names.txt` と照合します。
たとえば `dispatch(String)` を `send(String)` に変えると、コンパイルが通っても
Java 側に「仕様外」、仕様書側に「未検出」の警告が出ます。
保存後の自動検査と TSV 出力に対応しています。プラグインは辞書を使わず、[MIT](eclipse/LICENSE) で配布しています。

## 英語のタイポを検出するコマンド

Javaのクラス名・変数名・コメントなどに含まれる英語のタイポを探す4種類のコマンドです。
同梱サンプルでは `getUserNmae` と `recieve` の2か所を検出します。

| 方式 | 辞書 | リポジトリ直下での実行例 |
|---|---:|---|
| [sed](sed/) | 272組 | `sh sed/check.sh windows/sample` |
| [AWK](awk/) | 65,102件 | `sh awk/check.sh windows/sample` |
| [C / POSIX](c/) | 65,102件 | `make -C c && ./c/typo -s windows/sample` |
| [Windows x64](windows/) | 65,102件内蔵 | `.\windows\typo.exe -s .\windows\sample` |

サンプルのパスをプロジェクトの src に変えると、配下の .java ファイルを再帰検索します。
単一ファイルの指定も可能です。4つの例は入力を変更しません。Javaの識別子はEclipseの「名前変更」で修正できます。
各版で単語の分割や候補表示が異なります。日本語の校正には対応していません。

## Windows と Eclipse

[typo.exe](windows/typo.exe) は未署名のWindows x64版です。辞書を含み、PythonやWSLは不要です。
[SHA-256](windows/SHA256.txt) と [手順](windows/README.txt) を確認してください。
Eclipseで外部ツールのプログラムにEXEのパスを設定し、引数に `-s "${project_loc}\src"` を指定します。
C版とEXE版の終了コードは0が検出なし、1が検出あり、2がエラーです。
MacでPE構造と検索処理を検証済みです。Windowsでの起動は未検証です。

## テストと辞書の拡張

- `sh sed/test.sh` と `make -C c test` で変換と検出をテストできます。
- AWKは `c/dictionary.txt` を参照します。辞書とスクリプトの相対位置を維持してください。
- `sh sed/build.sh ../c/dictionary.txt` はsed版に公式辞書の単一候補を追加し、両sedファイルを再生成します。大規模な規則は低速です。`sh sed/build.sh` で標準に戻せます。
- Windowsでは `.\windows\test.cmd` でサンプルを確認できます。

## 出典・ライセンス

**codespell contributors / English Wikipedia contributors** による
[公式辞書](https://github.com/codespell-project/codespell/blob/main/codespell_lib/data/dictionary.txt)
を利用しています。辞書、EXE内の辞書データ、改変辞書および生成したsed規則は
[CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/deed.ja) で配布します。
原本は変更せず、検索時の表記統一、表示用区切りの除去、EXEへの埋め込みを行いました。
独自プログラム部分はMITです。[変更点と継承条件](ATTRIBUTION.md)・[LICENSE](LICENSE) を参照してください。
