# FAX-2840 USB印刷: 固定署名への移行（v1.3.10）

ShareSAVE v1.4.1 と同じ PKCS#12 鍵、エイリアス sharesave を使用する。GitHub Actions の repository secrets に SHARESAVE_KEYSTORE_B64（既存鍵の Base64）、SHARESAVE_KEYSTORE_PASSWORD（既存パスワード）を登録する。新規鍵は発行しない。

公開証明書 SHA-256: 1c7780fff39be64cfce7c04e7a6840f2fce2a6d26c10f2e5d005bced3fbad24c

applicationId jp.local.fax2840usb を維持し、versionCode 25 / versionName 1.3.10 に更新した。印刷機能の回帰チェックを維持する。assembleRelease の未署名 APK を署名し、証明書と非デバッグ設定を検査してから Actions 成果物に保存する。旧デバッグ APK の Git への自動コミット配布は終了する。秘密鍵は Git に保存しない。

旧署名版との初回移行には、必要な設定・データを退避してから再インストールが必要となる場合がある。以降は同一鍵・applicationId と増加する versionCode を維持する。実機上書きと USB 印刷の確認は別途必要。
