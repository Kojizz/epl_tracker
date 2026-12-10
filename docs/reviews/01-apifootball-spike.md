# Ревью шага 01 — Spike API-Football

- **Дата:** 2026-12-09
- **Ветка:** `step/01-apifootball-spike`
- **Уровень:** L3 (внешний контракт API, ADR, тестовые ресурсы)
- **Статус:** ожидает решения человека («ревью принято» / правки / отклонено)

## Что сделано

- Подготовлен и утверждён план `docs/plans/01-apifootball-spike.md` (сезон spike — `2024` из-за ограничения Free тарифа).
- Добавлен контрактный тест `src/test/java/com/epltracker/apifootball/ApiFootballSampleContractTest.java` (TDD: red перед данными, green после сохранения сэмплов).
- Выполнены реальные запросы к API-Football v3 (`league=39`, `season=2024`). Ключ брался из user env `API_FOOTBALL_KEY`, значение не выводилось.
- Сохранены redacted/контрактные JSON-сэмплы в `src/test/resources/apifootball/`.
- Зафиксирован ADR `docs/adr/0004-apifootball.md`.

## Фактические результаты проверок

| Проверка | Фактический результат |
|---|---|
| `mvnw -B -ntp -Dtest=ApiFootballSampleContractTest test` (перед данными, red) | **FAIL** — Tests run: 5, Failures: 5, Errors: 0 (ресурсы отсутствуют) |
| `mvnw -B -ntp -Dtest=ApiFootballSampleContractTest test` (после данных) | **BUILD SUCCESS** — Tests run: 5, Failures: 0, Errors: 0 |
| `mvnw -B -ntp verify` (первый запуск, Docker не запущен) | **BUILD FAILURE** — Tests run: 16, Failures: 0, Errors: 1 (`PostgresContainerSmokeTest` — нет Docker environment) |
| `mvnw -B -ntp verify` (после запуска Docker, 2026-12-09) | **BUILD SUCCESS**, EXIT=0 — suites=5, tests=16, failures=0, errors=0, skipped=0 |
| Проверка JSON на `x-apisports-key/API_FOOTBALL_KEY/email/token` | совпадений не найдено |
| `git diff --cached` (секреты) | секретов не обнаружено |

## Факты по API (наблюдаемые)

- `/status`: Free, 100 запросов/день, активна до 2027-12-01.
- `season=2026` на Free тарифе: ошибка в теле ответа — `Free plans do not have access to this season, try from 2022 to 2024.`
- `leagues?id=39&season=2024`: 1 результат, сезон 2024 `current=false`, `2024-08-16..2025-05-25`, coverage включает standings/players/fixtures/injuries; odds=false.
- `teams?league=39&season=2024`: 20 команд.
- `standings?league=39&season=2024`: 20 строк, есть home/away/all, form, goalsDiff.
- `fixtures?league=39&season=2024&from=2024-11-01&to=2024-11-30`: 36 матчей, paging 1/1.
- `players?league=39&season=2024&page=1`: 20 игроков, paging 1/57.

## Ограничения / известные долги

1. Spike выполнен на сезоне 2024, а не 2026: ограничение Free тарифа подтверждено реальным ответом API.
2. Сохранена только первая страница игроков; пагинация подтверждена полем `paging`, но полный обход сезона не выполнялся (лимит запросов/объём данных).
3. Production-клиент/маппинг/QuotaGuard не реализованы — это шаг 4.
4. Полный `/status` не сохранён из-за возможного PII; сохранён только redacted вариант.

## Риски

- **Тариф/сезон:** продукт может потребовать сезон, недоступный на Free плане.
- **Лимит 100/день:** полный сбор игроков (57 страниц) и других сущностей потребует контроля квоты.
- **Null-поля:** `extratime/penalty` и другие поля могут быть null — маппер должен быть null-safe.
- **Документация API:** часть сведений подтверждена наблюдением на samples; при изменении API контракт нужно перепроверить.

## Безопасность

- Ключ API не печатался, не сохранялся в JSON, не попадал в git.
- PII из `/status` не сохранён.
- Новые зависимости не добавлялись.

## Отклонения от плана

- Сезон spike изменён с `2026` на `2024` по фактическому ограничению Free тарифа; изменение согласовано с человеком до получения данных.
- Диапазон fixtures изменён на `2024-11-01..2024-11-30` (внутри сезона 2024).

## Проверка готовности к merge

- [x] План одобрен человеком.
- [x] Реальные API-ответы получены и сохранены без секретов/PII.
- [x] Контрактный тест зелёный.
- [x] Полный `verify` зелёный.
- [x] ADR-0004 создан.
- [ ] Ревью принято человеком. 

## Рекомендация

**Готово к ревью.** Следующий шаг после принятия: Шаг 2 — доменная модель/правила (без JPA/Spring). Перед шагом 4 нужно отдельно решить вопрос тарифa/сезона для production-синхронизации.