# ADR-0004: Контракт API-Football v3 (spike)

- **Статус:** Accepted
- **Дата:** 2026-12-09
- **Шаг:** 01 (spike API-Football)

## Контекст

Перед реализацией адаптера API-Football нужно было подтвердить реальный контракт API: доступность сезона на тарифе, структуру ответов, пагинацию, лимиты и формат ошибок. Ответы должны быть получены реальными запросами; ключ не хранится в git.

## Факты (проверено реальными запросами)

### Доступ и лимиты

- Base URL: `https://v3.football.api-sports.io`
- Авторизация: заголовок `x-apisports-key: <API_KEY>` (GET-запросы).
- `/status` (2026-12-09): план `Free`, подписка активна до `2027-12-01T00:00:00+00:00`, лимит `100` запросов/день, на момент проверки использован `1`.
- Полный ответ `/status` в репозиторий не сохранён (может содержать PII). Сохранён только redacted-файл `src/test/resources/apifootball/status-redacted.json`.

### Ограничение сезона (факт)

Запрос `GET /leagues?id=39&season=2026` на Free тарифе вернул:

```json
{"plan":"Free plans do not have access to this season, try from 2022 to 2024."}
```

Поэтому spike выполнен на сезоне `2024` (2024/25 EPL). Это зафиксировано в `docs/ASSUMPTIONS.md`.

### Эндпоинты и наблюдаемый контракт

Все запросы ниже выполнены с `league=39` (Premier League), `season=2024`.

| Запрос | Результат | Наблюдения |
|---|---:|---|
| `GET /leagues?id=39&season=2024` | `results=1`, paging `1/1` | `league.id=39`, `league.name="Premier League"`. В ответе 1 сезон: `year=2024`, `current=false`, `start=2024-08-16`, `end=2025-05-25`. |
| `GET /teams?league=39&season=2024` | `results=20`, paging `1/1` | 20 команд. `team`: `id,name,code,country,founded,national,logo`. `venue`: `id,name,address,city,capacity,surface,image`. |
| `GET /standings?league=39&season=2024` | `results=1`, paging `1/1` | `response[0].league.standings[0]` содержит 20 строк. Строка: `rank,team,points,goalsDiff,group,form,status,description,all,home,away,update`. `all/home/away`: `played,win,draw,lose,goals{for,against}`. |
| `GET /fixtures?league=39&season=2024&from=2024-11-01&to=2024-11-30` | `results=36`, paging `1/1` | Фикстура: `fixture,league,teams,goals,score`. `fixture`: `id,referee,timezone,date,timestamp,periods,venue,status`. `status`: `long,short,elapsed,extra`. `score`: `halftime/fulltime/extratime/penalty` (extra/penalty могут быть `null`). |
| `GET /players?league=39&season=2024&page=1` | `results=20`, paging `1/57` | Есть пагинация (`current=1,total=57`). Игрок: `player{id,name,firstname,lastname,age,birth,nationality,height,weight,injured,photo}`. Статистика: `team,league,games,substitutes,shots,goals,passes,tackles,duels,dribbles,fouls,cards,penalty`. |

### Формат сезона

- API принимает и отдаёт сезон как число года начала сезона: `2024` означает сезон 2024/25.
- Для EPL 2024 это период `2024-08-16` — `2025-05-25`.
- Отображаемый формат (`2024-2025` / `2024/2025`) — задача маппинга приложения (шаг 6), не формат API.

### Ошибки / наблюдения

- При недоступном сезоне на тарифе API вернул объект `errors` с сообщением плана (HTTP-запрос завершился успешно, ошибка в теле ответа).
- Контрактный тест проверяет отсутствие `errors` в сохранённых сэмплах.
- В сохранённых сэмплах есть `null`-поля (например `extratime`/`penalty` у завершённых матчей) — адаптер должен быть null-safe.

## Решение

- Для production-адаптера использовать base URL `https://v3.football.api-sports.io` и заголовок `x-apisports-key`.
- Не хардкодить сезон/тарифные предположения; сезон и лимиты читать из конфигурации/статуса.
- До шага 4 считать контракт подтверждённым только для проверенных эндпоинтов и сезона 2024 на Free тарифе.
- PII/ключи/полные ответы `/status` в репозиторий не коммитить.

## Последствия

- Есть реальные JSON-сэмплы для контрактных тестов маппинга в шаге 4.
- Нужен отдельный продуктовый выбор сезона/тарифа перед реальной синхронизацией.
- Paging игроков большой (`57` страниц на сезон) — в шаге 4 нужен контролируемый обход с учётом лимита.

## Источники

- Официальная документация API-Football: https://www.api-football.com/documentation-v3
- Практический пример запросов (league 39): https://www.api-football.com/news/post/how-to-get-all-data-from-a-league-with-api-football
- Реальные ответы сохранены в `src/test/resources/apifootball/` (2026-12-09).
