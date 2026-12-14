# 測試說明

本文件使用 Git Bash 指令。請先確認 Java 21、Maven、Node.js、npm 與 Git Bash 已安裝，並先進入 clone 後的 demo 根目錄，也就是本文件所在目錄。

## 1. 安裝前端套件

```bash
cd frontend
npm install
```

專案已固定使用 Angular 21.0.5、Angular CLI 21.0.5、TypeScript 5.9.3，避免 Angular 工具鏈的 peer dependency 衝突。

## 2. 執行後端自動化測試

```bash
cd backend
mvn -Dmaven.repo.local="$PWD/.m2-local" test
```

成功條件：Maven 結束碼為 `0`。測試會驗證 User A、B、C、D 的 Feature Flag 矩陣，以及未知使用者的預設行為。

## 3. 建置 Angular 前端

```bash
cd frontend
npm run build
```

成功條件：顯示 `Application bundle generation complete`，輸出位於 `frontend/dist/openfeature-lc-ui`。

## 4. 啟動後端

```bash
cd backend
mvn -Dmaven.repo.local="$PWD/.m2-local" spring-boot:run
```

後端位於 `http://localhost:8080`。請保持此 Git Bash 視窗執行。

## 5. 測試 Feature Flag API

在另一個 Git Bash 視窗執行：

```bash
curl http://localhost:8080/api/v1/users/A/features
curl http://localhost:8080/api/v1/users/B/features
curl http://localhost:8080/api/v1/users/C/features
curl http://localhost:8080/api/v1/users/D/features
```

預期結果：

- A：只有 `swift` 為 `true`。
- B：只有 `document-checking` 為 `true`。
- C：三個旗標皆為 `true`。
- D：`swift` 與 `extract-document-texts` 為 `true`。

## 6. 測試 Issue LC API

```bash
body='{"userId":"A","applicantName":"China Systems","beneficiaryName":"Example Supplier Ltd.","amount":100000,"currency":"USD","documentReference":"INV-DEMO-001"}'
curl -X POST http://localhost:8080/api/v1/letters-of-credit \
  -H 'Content-Type: application/json' \
  --data-raw "$body"
```

預期結果：HTTP 200，`status` 為 `ISSUED`。

使用 User B 測試：

```bash
body='{"userId":"B","applicantName":"China Systems","beneficiaryName":"Example Supplier Ltd.","amount":100000,"currency":"USD","documentReference":"INV-DEMO-001"}'
curl -i -X POST http://localhost:8080/api/v1/letters-of-credit \
  -H 'Content-Type: application/json' \
  --data-raw "$body"
```

預期結果：HTTP 403，因為 User B 沒有 SWIFT feature。

## 7. 啟動 Angular UI

```bash
cd frontend
npm start
```

瀏覽 `http://127.0.0.1:4300`，依序選擇 User A、B、C、D，確認：

1. Feature Flags 顯示符合矩陣。
2. Issue LC 只有 A、C、D 可按下。
3. SWIFT functions 只有 A、C、D 可用。
4. Document checking 只有 B、C 可用。
5. Extract document texts 只有 C、D 可用。

## 8. 注意事項

這是示範專案。SWIFT、文件檢查與文件文字擷取目前是模擬功能；Feature Flag 也不是正式的身份驗證或授權機制。正式環境必須使用已驗證的 JWT/session、後端授權、audit log 與真正的 OpenFeature provider。

## 9. Playwright 瀏覽器測試

先啟動後端與前端，再執行：

```bash
cd frontend
npx playwright install chromium
npm run e2e
```

Playwright 會驗證後端回傳 User A/B/C/D、User A 的 SWIFT UI 狀態，以及切換 User B 後 Issue LC 與 Document Checking 的按鈕狀態。
