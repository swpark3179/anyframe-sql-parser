# Anyframe SQL Parser Offline Build & TS Wrapper

## 개요
이 프로젝트는 Anyframe 기반의 SQL 쿼리 파서 유틸리티입니다. 오프라인 환경에서도 독립적으로 빌드 및 실행이 가능하도록 설계되었으며, TypeScript와 같은 외부 프로세스에서 JSON 기반의 CLI 인터페이스를 통해 쉽게 활용할 수 있습니다.

## 주요 기능
1. **오프라인 빌드 지원**:
   - `build.gradle`에서 `libs/` 및 `test-libs/`와 같은 로컬 디렉토리만을 의존성 저장소로 사용합니다.
   - 인터넷 연결 없이도 `gradle build --offline` 명령어를 통해 완전한 독립 실행형(fat jar) 빌드가 가능합니다.

2. **JSON 기반 CLI 인터페이스**:
   - `Gson` 라이브러리를 활용하여 표준 입력(stdin)으로 JSON 형태의 요청을 받고, 결과를 JSON으로 출력합니다.
   - 메인 클래스(`com.anyframe.sql.parser.Main`)를 통해 SQL 변수 추출(`extract`) 및 바인딩(`bind`) 기능을 제공합니다.
   - TypeScript 등의 외부 자식 프로세스에서 복잡한 바인딩 없이 쉽게 통합할 수 있는 구조입니다.

## 빌드 방법
프로젝트 루트 디렉토리에서 아래 명령어를 실행하여 외부 네트워크 의존성 없이 빌드할 수 있습니다:
```bash
gradle build --offline
```
빌드가 완료되면 `build/libs/` 경로에 실행 가능한 JAR 파일(`anyframe-sql-parser-*.jar`)이 생성됩니다.

## 사용 예시 (CLI)
빌드된 JAR 파일에 JSON 형식의 명령을 전달하여 사용할 수 있습니다.

**1. SQL 변수 추출 (`extract`)**
```bash
echo {"action":"extract","sql":"SELECT * FROM user WHERE id = :id"} | java -jar build/libs/anyframe-sql-parser-1.0.0-SNAPSHOT-all.jar
```
**결과:**
```json
{"result":["id"]}
```

**2. SQL 변수 바인딩 (`bind`)**
```bash
echo {"action":"bind","sql":"SELECT * FROM user WHERE id = :id", "params":{"id": 123}} | java -jar build/libs/anyframe-sql-parser-1.0.0-SNAPSHOT-all.jar
```
**결과:**
```json
{"result":"SELECT * FROM user WHERE id = 123"}
```
