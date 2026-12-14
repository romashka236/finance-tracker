# Personal Finance Tracker REST API

Был создан Backend-сервис для учёта личных доходов, расходов и контроля баланса с транзакциями.

## Технологии
* **Java 21**, **Spring Boot** (Web, Data JPA, Validation)
* **Hibernate** (ORM, Lazy Loading)
* **MySQL 8**
* **Maven**

## Архитектура сервиса
* **Слоистая архитектура:** `Controller` -> `Service` -> `Repository` -> `Entity`.
* **Изоляция модели БД:** обмен данными через плоские входные и выходные `DTO` (`UserCreateDto`, `TransactionResponseDto` и др.), что исключает утечку внутренних полей сущностей и ошибки `LazyInitializationException`.
* **Точность и целостность данных:** денежные величины хранятся и вычисляются через `BigDecimal`; операции изменения баланса и записи транзакции обернуты в `@Transactional`.
* **Валидация и обработка ошибок:** декларативная проверка входных DTO (`@Valid`) и централизованный перехват исключений через `@RestControllerAdvice` с единым форматом ответа `ErrorResponseDto`.
  
## Основные операции

### Пользователи (`/api/users`)
* `POST /api/users` — создание пользователя с начальным балансом.
* `GET /api/users` — получение списка всех пользователей.

### Категории (`/api/categories`)
* `POST /api/categories` — добавление категории (`INCOME` или `EXPENSE`).
* `GET /api/categories` — получение списка категорий.

### Транзакции и аналитика (`/api/transactions`)
* `POST /api/transactions` — проведение дохода или расхода с автоматическим пересчётом баланса и проверкой достаточности средств.
* `GET /api/transactions/users/{userId}` — история операций пользователя (от новых к старым).
* `GET /api/transactions/users/{userId}/summary` — сводка по общим доходам, расходам и текущему балансу.

## Запуск проекта
1. Необходимо создать базу данных `finance_tracker` в MySQL.
2. Далее указать параметры подключения к БД в `src/main/resources/application.properties`.
3. После чего запустить приложение через `FinanceTrackerApplication` и отправлять запросы через терминал.
