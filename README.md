# Task Tracker API

REST API для управления задачами с полноценной JWT-аутентификацией, ролевой моделью (USER/ADMIN) и документированием через Swagger.

## Технологический стек

- **Java 21**
- **Spring Boot 4**
- **Spring Security + JWT** (аутентификация и авторизация)
- **Spring Data JPA + Hibernate** (работа с БД)
- **PostgreSQL** (база данных)
- **JUnit 5 + Mockito** (тестирование)
- **Swagger / OpenAPI 3** (документация)

## Функциональность

- **Аутентификация:** Регистрация и логин с выдачей JWT-токена.
- **Пользователи:** CRUD-операции (доступны только администратору).
- **Задачи:** Создание, чтение, обновление статуса и удаление задач.
- **Права доступа:** Обычный пользователь видит и редактирует только свои задачи. Администратор видит все задачи.
- **Фильтрация и пагинация:** Поиск задач по статусу, приоритету и пользователю с поддержкой `Pageable`.

## Как запустить локально

1.  **Клонируйте репозиторий:**

```bash
git clone https://github.com/ваш-username/task-tracker-api.git
cd task-tracker-api
```

2. **Создайте базу данных PostgreSQL:**

```sql
CREATE DATABASE backend_course;
```

3. **Настройте переменные окружения** (или измените `application.properties`):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/backend_course
export DB_USER=postgres
export DB_PASSWORD=ваш_пароль
```

4. **Запустите приложение:**

```bash
mvn spring-boot:run
```

5. **Откройте Swagger UI:**

```text
http://localhost:8080/swagger-ui.html
```

## Тестирование

```bash
mvn test
```

Проект покрыт юнит-тестами (JUnit + Mockito) и интеграционными тестами (Spring Boot Test + MockMvc).

## Структура проекта

```text
src/main/java/com/example/springdemo/
├── config/          # Security, JWT, OpenAPI
├── controller/      # REST-контроллеры
├── dto/             # Data Transfer Objects
├── entity/          # JPA-сущности
├── exception/       # Кастомные исключения
├── handler/         # Глобальный обработчик ошибок
├── repository/      # Spring Data JPA репозитории
└── service/         # Бизнес-логика
```