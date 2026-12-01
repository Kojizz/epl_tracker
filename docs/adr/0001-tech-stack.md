# ADR-0001: Технологический стек и версии

- **Статус:** Accepted
- **Дата:** 2026-12-01
- **Шаг:** 00 (каркас проекта)

## Контекст

ТЗ требует зафиксировать актуальные стабильные версии по официальным источникам, не выдумывая их. Проверено 2026-12-01.

## Решение

| Компонент | Версия | Источник проверки |
|---|---|---|
| Java | 21.0.13.1 LTS (Temurin) | Adoptium API `binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse`; установлен локально в `.jdks/temurin-21` |
| Spring Boot | 4.2.0 GA | [spring.io/projects/spring-boot](https://spring.io/projects/spring-boot), [анонс от 2026-11-19](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now/) |
| Совместимость Boot 4.2.0 | Java 17–27, Maven 3.6.3+ | [system-requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Maven | 3.10.2 | [maven.apache.org/download.cgi](https://maven.apache.org/download.cgi), страница обновлена 2026-11-28 |
| Maven Wrapper | 3.3.4 | [maven.apache.org/wrapper](https://maven.apache.org/wrapper/) |
| PostgreSQL (Docker image) | 16-alpine | `docker manifest inspect postgres:16-alpine` |
| PostgreSQL JDBC | 42.7.14 | Spring Boot 4.2.0 dependency management |
| Flyway | 13.13.0 | Maven Central `org/flywaydb/flyway-core/maven-metadata.xml` |
| Caffeine | 3.3.1 | Maven Central `com/github/ben-manes/caffeine/caffeine/maven-metadata.xml` |
| Testcontainers | 2.0.5 | Spring Boot 4.2.0 dependency management (testcontainers-bom). В 2.x модуль PostgreSQL называется `testcontainers-postgresql`, JUnit-поддержка — `testcontainers-junit-jupiter` (проверено по BOM 2.0.5) |
| Spring Boot WebMVC Test | 4.2.0 | В Boot 4 `AutoConfigureMockMvc` переехал в `org.springframework.boot.webmvc.test.autoconfigure`; подключён через `spring-boot-starter-webmvc-test` 4.2.0, импорт подтверждён успешной компиляцией в BUILD шага 00 |
| ArchUnit | 1.5.1 | Maven Central `com/tngtech/archunit/archunit-junit5/maven-metadata.xml` |
| JaCoCo | 0.8.16 | Maven Central `org/jacoco/jacoco-maven-plugin/maven-metadata.xml` |
| React / React DOM | 19.3.1 | npm registry, `npm view react version` |
| Vite | 8.4.0 | npm registry, `npm view vite version` |
| Vitest | 5.1.2 | npm registry, `npm view vitest version` |
| TypeScript | 7.0.2 | npm registry, `npm view typescript version` |
| @vitejs/plugin-react | 6.3.0 | npm registry, `npm view @vitejs/plugin-react version` |
| Node (локально) | 24.11.1 | `node --version` |

Фронтенд-версии нужны в шаге 11; требования Vite/Vitest к версии Node будут дополнительно проверены там.

## Последствия

- В `pom.xml` используется родитель `spring-boot-starter-parent:4.2.0`, `maven.compiler.release=21`.
- Версии, управляемые Spring Boot BOM (Testcontainers, PostgreSQL JDBC), в `pom.xml` не дублируются.
- Maven Wrapper (`only jar`-вариант) зафиксирован с контрольной суммой `wrapperSha256Sum`.
- H2 в тестах не используется: PostgreSQL через Testcontainers.

## Альтернативы

- Spring Boot 3.x — отклонено: ТЗ требует актуальную стабильную версию.
- Maven 4.0.0-rc-7 — отклонено: preview, не рекомендован Apache для прода (страница загрузки прямо указывает "NOT safe for production").
