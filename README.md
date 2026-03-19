# Polymarket AI Analyst — MCP Сервер

> Solo Hackathon (AI Assessment Session)

## Описание

MCP (Model Context Protocol) сервер на Java/Spring, предоставляющий AI-агентам инструменты для поиска и глубокой аналитики успешных торговых ботов на платформе предиктивного рынка [Polymarket](https://polymarket.com).

## Инструменты

### 1. `find_top_traders`
Находит топ-N прибыльных трейдеров-ботов за указанный период с детекцией признаков автоматизированной торговли.

**Параметры:**
- `limit` (integer, 1–50) — количество трейдеров
- `timeframe` (string: `"7d"`, `"30d"`, `"all_time"`) — временной период

**Пример ответа:**
```json
[
  { "profile_id": "0x12345...", "pnl": 14650.25, "is_bot": true }
]
```

---

### 2. `analyze_trader_strategy`
Анализирует историю сделок конкретного профиля и возвращает профиль стратегии.

**Параметры:**
- `profile_id` (string) — адрес кошелька `0x...` или логин `@handle`

**Пример ответа:**
```json
{
  "strategy_description": "До 500 символов.",
  "risk_level": "High",
  "risk_justification": "Обоснование риска.",
  "success_score": 8,
  "is_bot": true
}
```

`risk_level` — enum: `Low`, `Medium`, `High`
`success_score` — 1–10, сложность повторения стратегии

---

### 3. `generate_batch_report`
Формирует сравнительный отчёт для массива адресов.

**Параметры:**
- `profile_ids` (array of strings)

**Пример ответа:**
```json
[
  { "profile_id": "0x...", "pnl": 0.0, "risk_level": "Low", "success_score": 5, "is_bot": true }
]
```

---

## Обязательные файлы

| Файл | Описание |
|------|----------|
| `test_run.json` | Лог тестового запуска с реальными данными по 3+ ботам |
| `performance_report.json` | Замеры latency для каждого эндпоинта |
| `my_report.json` | Описание архитектуры каждого инструмента |

## Запуск

```bash
./mvnw spring-boot:run
```

## Стек

- **Язык:** Java 21
- **Фреймворк:** Spring Boot
- **Протокол:** MCP (Model Context Protocol)
- **Источник данных:** Polymarket Public API
- **Анализ стратегий:** Claude API (LLM-классификация паттернов)