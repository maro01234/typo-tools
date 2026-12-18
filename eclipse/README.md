# Team Names 1.0.0 | Java 宣言名の仕様チェック

仕様書に書かれた名前を Eclipse JDT の宣言と照合します。スペルが正しい別名も検出します。外部サービスへの送信、ソースの自動修正、コミットの禁止は行いません。

## Eclipseへの導入

1. Java開発機能（JDT）のある Eclipse を終了します。動作確認対象は Eclipse 2026-06、Java 21 です。
2. ZIP を展開し、dropins 内の lab.names_1.0.0.jar を **Eclipse本体の dropins** にコピーします。Windows なら eclipse.exe の隣にある dropins、macOS の通常の配置なら Eclipse.app/Contents/Eclipse/dropins です。ワークスペースやプロジェクトの lib には入れません。
3. 再起動し、メニューバーの **Team Names** を確認します。表示されない場合は一度だけ起動引数 -clean を指定し、Help → About Eclipse IDE → Installation Details → Plug-ins で lab.names を検索します。自動検査には Preferences → General → Startup and Shutdown で Team Names の起動が必要です。
4. アンインストールは Eclipse 終了後にこの JAR を取り除きます。チームの仕様書は残ります。

## サンプルで試す

File → Import → General → Existing Projects into Workspace → Select root directory で demo を選択し、TeamNamesDemo をインポートします。Package Explorer でプロジェクトを選び、Team Names → Check Names を実行します。

|仕様書で承認済み|実際のコード|
|---|---|
|submitOrder()|sendOrder()|
|PAID|PAID_OUT|

Problems に合計4件の警告が出ます。Java側に「仕様外」が2件、仕様書側に「未検出」が2件です。警告をダブルクリックすると該当行に移動します。名前を承認済みのものに戻して保存すると消えます。Problems が見えないときは Window → Show View → Problems を開き、警告の表示フィルターを確認してください。

## チームで使う

1. レビュー済みのブランチで File → Save All。対象プロジェクトを選んで Team Names → Create Name Spec... を実行します。プロジェクト直下に UTF-8 の team-names.txt ができます。既存の仕様書は上書きしません。
2. 生成結果をレビューし、仕様書をソースと一緒に Git にコミットします。仕様書を手書きする場合も、そのプロジェクトで検査する全宣言を記載してください。
3. 各開発者がプラグインを導入します。仕様書があるプロジェクトだけを起動時、Javaや仕様書の保存後に再検査します。外部から取得したファイルはプロジェクトを選んで Refresh (F5) してください。自動検査の開始は変更から約0.6秒後です。
4. 手動検査は Check Names、一覧の保存は Export Findings... です。後者は再検査後、判定・宣言・相対パス・行を UTF-8 BOM付き TSV に書き出します。
5. 正式な改名は、影響範囲を確認し、仕様書の差分もレビューします。無断変更を防ぐには仕様書の変更に担当者の承認を求める運用を併用してください。ローカルの仕様書を一緒に書き換えた場合、このツールだけでは検知できません。

## 仕様書の書き方

    # Team Names v1
    class example.Order
    enum example.Order.Status
    constant example.Order.Status#OPEN
    constant example.Order.Status#PAID
    method example.Order#submitOrder()
    method example.Order#cancel(int)

1行1宣言。空行と行頭の # はコメントです。型の種類は class、enum、interface、record、annotation。大文字・小文字を区別し、型はパッケージと外側の型を含む名前で指定します。メソッドは引数型をカンマで区切り、空白を省きます。型名はJDTが返すソース表記に従うため、生成された行を基に編集してください。表記が異なると別の宣言として扱う場合があります。重複や基本書式の誤りがあると、先に仕様書の問題を表示します。

## 検査範囲と制約

- Javaソースフォルダーの通常の型、メンバー型、明示したメソッド（privateを含む）、enum定数を検査。テスト用ソースも対象です。派生扱いのファイル、コンストラクター、ローカル型、匿名型、通常のフィールド、呼び出し、継承だけのメソッドは対象外です。
- 戻り値、引数の変数名、可視性、実装内容は比較しません。改名と削除・追加の区別は人が確認します。親の型名を変更すると、そのメンバーにも差分が出ます。
- コードの構文エラーがある場合は先に修正してください。検査単位はプロジェクト全体です。編集中の未保存内容が一部JDTに反映される場合があるため、確認前に Save All を推奨します。
- クラス図の直接読み込みはありません。警告はこのプラグインのマーカーだけを更新します。

## ソースからビルド

JDK 21以上で ECLIPSE_PLUGINS に Eclipse の依存JARがあるフォルダー（共有インストールは .p2/pool/plugins）を設定し、Windows は build.cmd、macOS/Linux は sh build.sh を実行します。出力先は dropins/ です。
テスト用の test/headless.sh は macOS の Eclipse 2026-06 用です。ビルド後、ECLIPSE_HOME（Contents/Eclipse）、ECLIPSE_PLUGINS、JVM（java実行ファイル）を指定して実行します。build/ 内の専用ワークスペースを使用します。
