# MessageRecord

Android 通知攔截與紀錄 App，使用 Kotlin、Jetpack Compose、Room 與 DataStore。需授予通知存取權限，才會記錄系統實際送達的通知。

## 下載

[下載 v1.0.11-preview.1](https://github.com/goldshoot0720/MessageRecordMobile/releases/tag/v1.0.11-preview.1) 提供 Android 8.0 以上可用的 APK、App 圖示與 SHA-256 校驗碼。

v1.0.9-preview.1 和 v1.0.10-preview.1 可直接更新。**從更早版本升級前請先匯出重要紀錄。** v1.0.9-preview.1 沿用 `com.notiguard.preview`，改用專用簽章。已安裝 v1.0.8-preview.1 的使用者須先解除安裝舊版，這會移除本機紀錄與規則。重新安裝後請再次授予通知存取權。

## 通知紀錄

- 通知送達後儲存於装置本機；攔截會移出通知欄，但保留紀錄。
- 群組摘要不另存為訊息，仍依設定攔截；常駐通知一律放行。
- 以通知識別碼、來源訊息時間及內容的穩定雜湊去重，避免同一通知更新時重複新增。
- 不同通知識別碼、不同訊息時間或內容仍會分別保存。來源未提供訊息時間時退回系統發送時間，避免誤合併新訊息。
- 首頁可捲動查看所選時間範圍的通知總數和按日分組的紀錄，並可切換到「應用程式」彙整。常用應用（LINE、Messenger、Instagram、Facebook、WhatsApp、Telegram、微信、Threads、Gmail、YouTube、蝦皮、Dcard）在應用程式清單上方。已安裝的排在前面；未安裝的仍可點進去預先設定攔截。
- 清單、則數與搜尋預設只看一週之內，可改為一個月、三個月、半年、一年或全部。選擇會記住，首頁、應用程式頁與搜尋共用。
- 介面會跟隨系統切換淺色與深色模式。
- 可從首頁搜尋全部已儲存通知，也可在單一應用程式頁搜尋；支援 App 名稱、套件名稱、標題與內容，並可篩選全部、已攔截或已允許。
- 搜尋為獨立頁面，進入後自動聚焦輸入框並開啟鍵盤。空白時列出最近搜尋，最多 10 筆，可再搜或單筆刪除。
- 搜尋關鍵字以一般文字比對，`%`、`_` 與引號不會被當成 SQL 萬用字元或指令。
- 可從應用程式詳情頁匯出該應用程式的紀錄為跨平台 JSON。
- 舊版重複紀錄保留，因為缺少原始摘要旗標與訊息時間，無法安全自動清理。
- Room 1 → 2 遷移只刪除舊版示範資料，保留真實紀錄與規則。

## 建置與驗證

需要 JDK 17 與 Android SDK 35，設定 `ANDROID_HOME` 或 `android/local.properties` 的 `sdk.dir`。

```powershell
cd android
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
cd ..
python tests/test_real_data_migration.py
```

通知回歸測試透過 Robolectric 呼叫實際監聽服務並檢查 Room 資料，涵蓋摘要、更新、不同訊息、服務重啟、並行回呼、撤回及攔截行為。搜尋測試涵蓋中文、英文大小寫、應用程式範圍、攔截狀態與特殊字元。

## 原始碼

- `android/app/src/main/java/com/notiguard/service/`：通知接收與攔截。
- `android/app/src/main/java/com/notiguard/data/`：本機資料與規則。
- `android/app/src/main/java/com/notiguard/ui/`：Compose 介面。
- `android/app/src/test/`：通知回歸測試。
- `shared/`：紀錄資料格式。
- `release/`：版本說明與校驗碼；APK 放在 GitHub Release 附件。

預覽版使用 Debug 簽章。

## 自動發布預覽版

調高 `android/app/build.gradle.kts` 的 versionCode 和 versionName，將對應的 `release/MessageRecord-v版本號-notes.md` 一起推送至 main。GitHub Actions 會測試、建置、簽署並核對憑證，發布 `v版本號-preview.1` 預覽版，附上 APK、圖示和 SHA-256 校驗檔。也可在 main 手動執行 Android preview release。

簽章使用 GitHub Actions Secret `PREVIEW_KEYSTORE_BASE64`。缺少金鑰時略過發布，簽章不符時流程失敗。請勿將金鑰提交至版本庫。
