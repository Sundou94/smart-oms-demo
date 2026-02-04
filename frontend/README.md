# Smart OMS Demo Frontend

로컬에서 Smart OMS 상태 조회 및 로그 스트림을 확인하는 React + Vite UI입니다.

## 요구 사항

- Node.js 18+
- Yarn

## 실행 방법

```bash
cd frontend
yarn install
yarn dev
```

브라우저에서 `http://localhost:5173`에 접속합니다.

## API 연결

모든 API 요청은 상대경로 `/api`를 사용합니다.

- 상태 조회: `GET /api/status`
- 로그 스트림: `GET /api/stream/logs` (SSE)

Vite 개발 서버는 `/api`를 `http://localhost:8080`으로 프록시하며, SSE 스트림도 그대로 전달됩니다.
