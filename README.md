# EPL Tracker

Учебный проект: данные Премьер-лиги (таблица, команды, игроки, матчи, итоги сезонов).

Backend — Java 21 + Spring Boot, гексагональная архитектура. Frontend — React + TypeScript + Vite (добавляется в шаге 11).

## Быстрый старт

1. Скопируйте `.env.example` в `.env` и заполните пароль PostgreSQL. `.env` в git не попадает.
2. `docker compose up -d postgres`
3. `./mvnw spring-boot:run` — приложение поднимается на `http://localhost:8080`, health: `GET /actuator/health`.

## Проверки

```powershell
.\mvnw.cmd verify
docker compose --env-file .env.example config -q
```

## Документация

- Планы шагов: `docs/plans/`
- Архитектурные решения (ADR): `docs/adr/`
- Отчёты ревью: `docs/reviews/`
- Допущения и вопросы: `docs/ASSUMPTIONS.md`
- Журнал изменений ИИ: `docs/CHANGELOG-AI.md`
