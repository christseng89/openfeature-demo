# OpenFeature Simple Issue LC Demo

這是一個可在本機執行的 Angular + Spring Boot 示範，展示 OpenFeature 依不同使用者評估功能旗標：

- `swift`：SWIFT functions 1、2、3，以及 Issue LC。
- `document-checking`：Document checking 1、2、3。
- `extract-document-texts`：將文件文字帶入 Function Input。

## Demo users

| User | Enabled features |
|---|---|
| A | SWIFT |
| B | Document Checking |
| C | All three |
| D | Extract Document Texts + SWIFT |

## Run

### Backend

```powershell
cd backend
mvn spring-boot:run
```

API runs at `http://localhost:8080`.

### Frontend

```powershell
cd frontend
npm install
npm start
```

Open `http://127.0.0.1:4300`.

完整測試流程請參閱 [TESTING.md](TESTING.md)。

## API examples

```powershell
curl http://localhost:8080/api/v1/users/A/features
curl -X POST http://localhost:8080/api/v1/letters-of-credit `
  -H 'Content-Type: application/json' `
  -d '{"userId":"A","applicantName":"China Systems","beneficiaryName":"Example Supplier Ltd.","amount":100000,"currency":"USD","documentReference":"INV-DEMO-001"}'
```

## Important production boundary

The in-memory provider is intentionally simple for the demo. The backend creates the OpenFeature evaluation context from the selected demo user, but a production system must derive identity from a verified JWT/session and enforce authorization server-side. Feature flags are not a replacement for authentication, authorization, audit, or entitlement checks. A production deployment can replace `InMemoryUserFeatureProvider` with flagd or another OpenFeature provider without changing the UI contract.
