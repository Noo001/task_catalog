# Task Catalog API

REST-сервис для управления задачами. Реализован на Kotlin + Spring Boot с использованием Reactor, JdbcClient и native SQL.

## Технологии

- Kotlin 2.2.21
- Spring Boot 4.0.5
- Spring WebFlux (Reactor)
- Spring Data JDBC (JdbcClient)
- H2 Database
- Gradle 9.4.1

## Требования

- JDK 21 или выше
- Gradle (можно использовать встроенный wrapper)

## Запуск проекта

### 1. Клонирование репозитория

```bash
git clone https://github.com/ВАШ_АККАУНТ/task-catalog.git
cd task-catalog
```
### 2. Сборка проекта
```bash
./gradlew clean build
```

### 3. Запуск приложения
```bash
./gradlew bootRun
```
Приложение запустится на порту 8081: http://localhost:8081
## API Endpoints

### Health check
```GET /api/health```
Ответ: ```OK```
### Создание задачи
```text
POST /api/tasks
Content-Type: application/json

{
    "title": "Название задачи",
    "description": "Описание (опционально)"
}
```
Ответ: ```201 Created``` с созданной задачей

### Получение задачи по ID
```
GET /api/tasks/{id}
```
Ответ: ```200 OK``` с задачей или ```404 Not Found```

### Получение списка задач (с пагинацией и фильтрацией)
```text
GET /api/tasks?page=0&size=10&status=NEW
```
Параметры: \
 -   ```page``` (обязательный) - номер страницы (начиная с 0) \
 -   ```size``` (обязательный) - количество элементов на странице \
 -   ```status``` (опциональный) - фильтр по статусу (NEW, IN_PROGRESS, DONE, CANCELLED)

Ответ:
```json
{
    "content": [ ],
    "page": 0,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1
}
```
### Обновление статуса задачи
```text
PATCH /api/tasks/{id}/status
Content-Type: application/json

{
    "status": "IN_PROGRESS"
}
```

### Удаление задачи
```text
DELETE /api/tasks/{id}
```
Ответ: ```204 No Content```
### Валидация
При создании задачи проверяются:
-    ```title``` не может быть пустым
-    ```title``` должен содержать от 3 до 100 символов

При ошибке валидации возвращается 400 Bad Request с деталями.
### База данных
Используется встроенная H2 Database. Данные хранятся в памяти и теряются при остановке приложения.

### Структура проекта
```text
src/main/kotlin/com/example/taskcatalog/
├── TaskCatalogApplication.kt    # Точка входа
├── Task.kt                       # Сущность и enum
├── TaskRepository.kt             # Слой доступа к данным (JdbcClient + native SQL)
├── TaskService.kt                # Бизнес-логика (Mono/Flux)
├── TaskController.kt             # REST контроллер
├── HealthController.kt           # Health check
└── exception/
    └── GlobalExceptionHandler.kt # Централизованная обработка ошибок

src/main/resources/
├── application.yaml              # Конфигурация
└── schema.sql                    # Создание таблицы TASKS

src/test/kotlin/
└── TaskCatalogApplicationTests.kt # Unit тесты
```
### Тестирование
```bash
./gradlew test
```
## Примеры запросов (curl)

### Создать задачу
```bash
curl -X POST http://localhost:8081/api/tasks \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Первая задача\",\"description\":\"Описание\"}"
```
### Получить все задачи
``` bash
curl "http://localhost:8081/api/tasks?page=0&size=10"
```

### Получить задачу по ID
```bash
curl http://localhost:8081/api/tasks/1
```
### Обновить статус
```bash
curl -X PATCH http://localhost:8081/api/tasks/1/status \
  -H "Content-Type: application/json" \
  -d "{\"status\":\"IN_PROGRESS\"}"
```

### Удалить задачу
```bash
curl -X DELETE http://localhost:8081/api/tasks/1
```
