# smart-oms-demo

smart oms test bed 입니다.

## Liquibase 기반 DDL 유틸리티 서비스

### 핵심 동작
1. Oracle DB 스키마를 읽고 Oracle/MySQL/MSSQL용 DDL을 생성합니다.
2. 생성된 DDL을 DB 테이블(`ddl_snapshots`)에 저장합니다.

### 실행 전 설정
- `src/main/resources/application.yml`에 Oracle 19c 접속 정보를 입력합니다.

### API
- `POST /api/ddl/generate`

요청 예시:
```json
{
  "schemaName": "OMS",
  "targetDatabases": ["oracle", "mysql", "mssql"]
}
```

응답은 생성/저장된 DDL 스냅샷 목록을 반환합니다.
