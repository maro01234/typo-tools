Team Names 動作確認サンプル（Java 17以上推奨）

1. Team Names プラグインをインストール済みの Eclipse で
   File → Import → General → Existing Projects into Workspace を開きます。
2. Select archive file で TeamNames-Samples.zip を選択し、2件とも選んで Finish。
3. Package Explorer で1プロジェクトずつ選び、Team Names → Check Names。
   仕様書は同梱済みです。Create Name Spec は使いません。
4. src/example/DeliveryDemo.java は両方とも Run As → Java Application で実行できます。

TeamNames-Approved は Team Names の指摘0件。
TeamNames-Changed は仕様外6件と未検出6件の計12件。
Problems では他プロジェクトの警告も出るため、Resource と Path を確認してください。

変更版で以下の名前を左から右へ戻すと指摘が消えます。
Windowsでは宣言の名前を選択し Alt+Shift+R で参照も一緒に変更し、Ctrl+S で保存してください。

send          → dispatch         メソッド        2件減少
PRIORITY      → EXPRESS          enum定数        2件減少
Shipment      → Parcel           クラス          2件減少
DeliveryState → DeliveryStatus   enum型          6件減少

enum型の変更では READY と DELIVERED の所属型名も変わります。
仕様書の team-names.txt は両プロジェクトで同一です。
