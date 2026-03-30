# Anyframe SQL Parser Offline Build & TS Wrapper

## Summary of Changes
1. **Offline Dependency Support**:
   - [build.gradle](file:///c:/Users/s-wpa/Desktop/anyframe-sql-parser/build.gradle) was modified to use only local directories (`libs/` and `test-libs/`).
   - We ran custom gradle tasks to download all required runtime and test dependencies into these local folders.
   - The build is completely independent of external repositories like `mavenCentral()`.
2. **TypeScript-Consumable JSON CLI Wrapper**:
   - Added `Gson` to easily handle JSON requests and outputs.
   - Implemented `com.anyframe.sql.parser.Main`. It reads standard input in a structured JSON format and outputs valid JSON objects containing the extraction/binding result.
   - The JAR is generated with a `Class-Path` manifest entry, making the execution of `java -jar build/libs/anyframe-sql-parser-*.jar` possible out of the box.

## How It Was Verified
1. **Automated Offline Build**:
   - Ran `gradle build --offline` to ensure the compilation and testing logic executes successfully without an internet connection using solely the existing `libs/` data. All tasks executed properly.
2. **Manual CLI Execution**:
   - We passed a JSON command object mapping the [extract](file:///c:/Users/s-wpa/Desktop/anyframe-sql-parser/src/main/java/com/anyframe/sql/parser/AnyframeSqlParser.java#8-16) action to the [Main](file:///c:/Users/s-wpa/Desktop/anyframe-sql-parser/src/main/java/com/anyframe/sql/parser/Main.java#16-62) jar.
   - **Command:** `echo {"action":"extract","sql":"SELECT * FROM user WHERE id = :id"} | java -jar build\libs\anyframe-sql-parser-1.0.0-SNAPSHOT.jar`
   - **Result:** `{"result":["id"]}`
   - The payload format acts as a unified integration contract for TypeScript child processes to spawn logic over this parser without complex bindings.
