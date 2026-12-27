# プライバシーポリシー — TreadPsi

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (Maani Singh)  
**登録住所:** 89 Queens Head Road, Birmingham, United Kingdom  
**連絡先メール:** maanindersinghsidhu@gmail.com  
**パッケージID:** `com.northfield.treadpsi`

## 1. コアオフラインファーストのプライバシーの約束
TreadPsiは、タイヤ空気圧計算機、ギアインチケイデンスマトリックス、ホットメルトチェーンワックスオドメーターについて、100%オフラインで動作するように設計されています。
- **広告およびサードパーティ製アナリティクスSDKゼロ:** TreadPsiには、広告SDK、行動トラッカー、テレメトリービーコンは含まれていません。
- **機密ランタイム権限ゼロ:** TreadPsiは、位置情報、連絡先、マイク、カメラ、広範なストレージ権限を要求しません。オプションのPro AIタイヤサイドウォールスキャナー用の写真を取り込む際、TreadPsiは権限不要のAndroidフォトピッカーを使用するため、選択した単一の画像にのみアクセスが許可されます。

## 2. デバイスにローカル保存されるデータ
バイクプロファイル、ライダー/バイクの重量、リムおよびタイヤのジオメトリ、駆動系ギア歯数、チェーンワックスログ、および設定は、デバイス上のRoom SQLiteデータベースおよびJetpack DataStoreにローカルに保存されます。データをCSVまたはJSONバックアップとしてエクスポートしたり、いつでもアプリ内でバイクやログを削除することができます。

## 3. オプションのProサービス
オプションのTreadPsi Pro機能を使用する場合：
- **Google Play Billing:** サブスクリプションおよび買い切り購入はGoogle Playによって直接処理されます。TreadPsiが支払いカード番号を確認または保存することは一切ありません。
- **AI タイヤサイドウォール＆駆動系スキャナー (Pro):** 選択された写真は、アクティブなバイクプロファイルにタイヤおよび駆動系の仕様を抽出する目的でのみ、Firebase AI Logic (`gemini-2.5-flash`) に直接送信されます。
- **オプショナル クラウド同期 (Pro):** 設定画面でGoogle Credential Managerを使用して自主的にサインインした場合、ガレージプロファイルとワックスログは転送時に暗号化され、認証されたユーザーID（`/users/{uid}/...`）専用にスコープされたテナント分離型のCloud Firestoreデータベース（`fleet-03-maani` / `tread-psi`）に保存されます。いつでもサインアウトまたは同期を停止できます。

## 4. データの削除とサポート
オプションのクラウド同期レコードの削除依頼やプライバシーに関するご質問は、**maanindersinghsidhu@gmail.com** までご連絡いただくか、Northfield Software LTD (89 Queens Head Road, Birmingham, UK) までお問合せください。
