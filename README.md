# Учебная платформа (Learning Platform)

Веб-приложение на базе Spring Boot для управления учебными курсами, студентами, заданиями и тестами.

## Технологии

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Hibernate (JPA)**
- **PostgreSQL**
- **Gradle**
- **Lombok**

## Структура проекта

Проект содержит следующие основные компоненты:

### Модели данных (15 сущностей)

1. **User** - Пользователь системы (студент, преподаватель, администратор)
2. **Profile** - Профиль пользователя
3. **Category** - Категория курса
4. **Course** - Курс
5. **Module** - Модуль курса
6. **Lesson** - Урок
7. **Assignment** - Задание
8. **Submission** - Решение задания
9. **Enrollment** - Запись студента на курс
10. **Quiz** - Тест
11. **Question** - Вопрос теста
12. **AnswerOption** - Вариант ответа
13. **QuizSubmission** - Результат теста
14. **CourseReview** - Отзыв о курсе
15. **Tag** - Тег курса

### Связи между сущностями

- **One-to-One**: User ↔ Profile, Module ↔ Quiz
- **One-to-Many**: 
  - User → Courses (преподаватель), Enrollments, Submissions, QuizSubmissions, Reviews
  - Course → Modules, Enrollments, Reviews
  - Module → Lessons, Quiz
  - Lesson → Assignments
  - Assignment → Submissions
  - Quiz → Questions, QuizSubmissions
  - Question → AnswerOptions
- **Many-to-Many**: Course ↔ Tag

### Особенности

- Все связи с коллекциями используют **ленивую загрузку (LAZY)** по умолчанию
- Настроено каскадное удаление для связанных сущностей
- Использование **Spring Data JPA репозиториев** для доступа к данным
- **Сервисный слой** с бизнес-логикой
- **Интеграционные тесты** для проверки работы приложения

## Настройка базы данных

### PostgreSQL

1. Установите PostgreSQL (если еще не установлен)
2. Создайте базу данных:
   ```sql
   CREATE DATABASE learning_platform;
   ```

3. Настройте параметры подключения в `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/learning_platform
   spring.datasource.username=postgres
   spring.datasource.password=postgres
   ```

   Измените параметры на свои, если необходимо.

## Запуск приложения

### Требования

- Java 17 или выше
- PostgreSQL
- Gradle (или используйте Gradle Wrapper)
- Docker и Docker Compose (опционально, для упрощенного запуска)

### Способ 1: Запуск с Docker Compose (рекомендуется)

1. Убедитесь, что Docker и Docker Compose установлены

2. Запустите приложение:
   ```bash
   docker-compose up -d
   ```

3. Приложение будет доступно на `http://localhost:8080`
   - PostgreSQL запустится автоматически
   - При первом запуске в профиле `dev` автоматически создадутся демо-данные

4. Остановка:
   ```bash
   docker-compose down
   ```

### Способ 2: Локальный запуск

1. Настройте базу данных PostgreSQL:
   ```sql
   CREATE DATABASE learning_platform;
   ```

2. Настройте профиль в `src/main/resources/application.properties`:
   ```properties
   spring.profiles.active=dev
   ```

3. Запустите приложение:
   ```bash
   ./gradlew bootRun
   ```

4. Приложение запустится на `http://localhost:8080`

   **Примечания**:
   - При первом запуске Hibernate автоматически создаст схему базы данных
   - В профиле `dev` автоматически создадутся демо-данные (преподаватель, студенты, курс с модулями и уроками)
   - Для продакшена используйте профиль `prod`: `SPRING_PROFILES_ACTIVE=prod ./gradlew bootRun`

### Профили конфигурации

- **dev** - Разработка (автоматическое создание схемы, логирование SQL, предзаполнение данными)
- **prod** - Продакшен (валидация схемы, минимум логирования, параметры через переменные окружения)
- **test** - Тестирование (H2 in-memory база данных)

## Тестирование

### Запуск тестов

```bash
# Запуск всех тестов
./gradlew test

# Запуск только интеграционных тестов
./gradlew test --tests "*IntegrationTest*"

# Запуск только юнит-тестов
./gradlew test --tests "*ServiceTest*"
```

### Покрытие тестами

**Всего тестов: 112**
- **Интеграционные тесты:** 22 (проверка работы с БД H2)
- **Юнит-тесты:** 90 (проверка бизнес-логики с моками)

**Проверяемые сценарии:**
- ✅ Создание схемы БД
- ✅ CRUD операции для всех сущностей
- ✅ Каскадное удаление
- ✅ Ленивая загрузка
- ✅ Проверка уникальности (email, запись на курс, решение задания)
- ✅ Валидация данных
- ✅ Обработка ошибок
- ✅ Граничные случаи (не найдено, дублирование)

## Структура пакетов

```
com.eveiled/
├── model/          # JPA сущности (15 сущностей)
├── repository/     # Spring Data JPA репозитории (15 репозиториев)
├── service/        # Сервисный слой с бизнес-логикой (10 сервисов)
├── controller/     # REST контроллеры (6 контроллеров)
├── dto/            # DTO классы для REST API
├── exception/      # Обработка исключений
└── LearningPlatformApplication.java  # Главный класс приложения
```

## Основные возможности

### Управление пользователями
- Создание пользователей (студентов, преподавателей)
- Управление профилями
- Поиск пользователей по роли

### Управление курсами
- Создание курсов с категориями и тегами
- Создание модулей и уроков
- Добавление заданий к урокам
- Получение курсов по преподавателю

### Процесс обучения
- Запись студентов на курсы
- Выполнение заданий
- Прохождение тестов
- Оставление отзывов о курсах

### Оценка
- Оценивание решений заданий
- Автоматическая проверка тестов
- Расчет среднего рейтинга курсов

## REST API

Приложение предоставляет REST API для всех основных операций. Все эндпойнты доступны по адресу `/api/*`.

### Управление пользователями

- `POST /api/users` - Создать пользователя
  ```json
  {
    "name": "Ivan",
    "email": "ivan@example.com",
    "role": "STUDENT",
    "phoneNumber": "123456789"
  }
  ```

- `GET /api/users` - Получить всех пользователей
- `GET /api/users/{id}` - Получить пользователя по ID
- `GET /api/users/role/{role}` - Получить пользователей по роли (STUDENT, TEACHER, ADMIN)
- `PUT /api/users/{id}` - Обновить пользователя
- `DELETE /api/users/{id}` - Удалить пользователя

### Управление курсами

- `POST /api/courses` - Создать курс
  ```json
  {
    "title": "Java Fundamentals",
    "description": "Learn Java programming",
    "teacherId": 1,
    "categoryId": 1,
    "durationHours": 40,
    "startDate": "2025-09-01"
  }
  ```

- `GET /api/courses` - Получить все курсы
- `GET /api/courses/{id}` - Получить курс по ID
- `GET /api/courses/teacher/{teacherId}` - Получить курсы преподавателя
- `PUT /api/courses/{id}` - Обновить курс
- `DELETE /api/courses/{id}` - Удалить курс

### Модули и уроки

- `POST /api/courses/{courseId}/modules` - Создать модуль
  ```json
  {
    "title": "Программирование",
    "description": "Курсы по программированию и разработке ПО",
    "orderIndex": 1
  }
  ```

- `GET /api/courses/{courseId}/modules` - Получить модули курса
- `PUT /api/courses/{courseId}/modules/{id}` - Обновить модуль
- `DELETE /api/courses/{courseId}/modules/{id}` - Удалить модуль

- `POST /api/modules/{moduleId}/lessons` - Создать урок
  ```json
  {
    "title": "Переменные и типы данных",
    "content": "Изучение основных типов данных в Java: int, String, boolean и др.",
    "videoUrl": "http://example.com/video1",
    "orderIndex": 1
  }
  ```

- `GET /api/modules/{moduleId}/lessons` - Получить уроки модуля
- `PUT /api/modules/{moduleId}/lessons/{id}` - Обновить урок
- `DELETE /api/modules/{moduleId}/lessons/{id}` - Удалить урок

### Запись на курсы

- `POST /api/enrollments?studentId={studentId}&courseId={courseId}` - Записать студента на курс
- `GET /api/enrollments/student/{studentId}` - Получить записи студента
- `GET /api/enrollments/course/{courseId}` - Получить записи на курс
- `PUT /api/enrollments/{id}/status?status={status}` - Обновить статус записи (ACTIVE, COMPLETED, DROPPED)
- `DELETE /api/enrollments/{id}` - Отменить запись

### Задания и решения

- `GET /api/assignments/{id}` - Получить задание по ID
- `GET /api/assignments/lesson/{lessonId}` - Получить задания урока
- `POST /api/assignments/{id}/submit` - Отправить решение
  ```json
  {
    "studentId": 1,
    "content": "Решение",
    "filePath": "/path/to/file"
  }
  ```

- `GET /api/assignments/{id}/submissions` - Получить решения задания
- `GET /api/assignments/student/{studentId}` - Получить решения студента
- `PUT /api/assignments/submissions/{id}/grade` - Оценить решение
  ```json
  {
    "score": 85,
    "feedback": "Good work!"
  }
  ```

### Отзывы о курсах

- `POST /api/courses/{courseId}/reviews` - Создать отзыв
  ```json
  {
    "studentId": 1,
    "rating": 5,
    "comment": "Мне понравилось!"
  }
  ```

- `GET /api/courses/{courseId}/reviews` - Получить отзывы курса
- `GET /api/courses/{courseId}/reviews/average-rating` - Получить средний рейтинг курса

### Обработка ошибок

API возвращает стандартные HTTP коды статуса:
- `200 OK` - Успешный запрос
- `201 Created` - Ресурс создан
- `400 Bad Request` - Неверный запрос
- `404 Not Found` - Ресурс не найден
- `500 Internal Server Error` - Внутренняя ошибка сервера

В случае ошибки возвращается JSON с описанием:
```json
{
  "error": "Resource Not Found",
  "message": "Course not found with id: 999"
}
```

## Важные замечания о ленивой загрузке

Все связи типа `OneToMany` и `ManyToMany` используют ленивую загрузку. Это означает, что:

1. Коллекции загружаются только при явном обращении к ним
2. При работе вне транзакции может возникнуть `LazyInitializationException`
3. Для работы с ленивыми коллекциями используйте:
   - Методы с `@Transactional`
   - `@EntityGraph` для явной загрузки
   - `JOIN FETCH` в JPQL запросах

Пример проблемы с ленивой загрузкой:
```java
// Это вызовет LazyInitializationException, если вызвать вне транзакции
Course course = courseRepository.findById(1L).orElseThrow();
List<Module> modules = course.getModules(); // Исключение!
```

Решение:
```java
@Transactional
public List<Module> getModulesForCourse(Long courseId) {
    Course course = courseRepository.findById(courseId).orElseThrow();
    return course.getModules(); // Работает в рамках транзакции
}
```

## Разработка

### Добавление новых сущностей

1. Создайте класс сущности в пакете `model` с аннотациями JPA
2. Создайте репозиторий, расширяющий `JpaRepository`
3. Создайте сервис для бизнес-логики
4. Добавьте тесты

### Рекомендации

- Используйте ленивую загрузку для коллекций
- Настройте каскадное удаление там, где это необходимо
- Используйте `@Transactional` в сервисном слое
- Пишите интеграционные тесты для проверки работы с БД

## Предзаполнение данными

При запуске в профиле `dev` автоматически создаются демо-данные:

- **Пользователи:**
  - Преподаватель: `teacher@example.com`
  - Студент 1: `student1@example.com`
  - Студент 2: `student2@example.com`

- **Курс:** "Основы Java и Spring Boot" с модулями и уроками
- **Записи:** Оба студента записаны на курс
- **Теги:** Java, Для начинающих

Данные создаются через `CommandLineRunner` в классе `DataInitializer`.

## Статистика проекта

- **Сущностей:** 15
- **Репозиториев:** 15
- **Сервисов:** 10
- **REST контроллеров:** 7
- **Тестов:** 112 (все проходят успешно)
  - **Интеграционные тесты:** 22
  - **Юнит-тесты:** 90

## Документация API

### Создать пользователя

**POST** `/users`

**Тело запроса:**
```json
{
  "name": "Петр Учеников",
  "email": "student2@example.com",
  "role": "STUDENT",
  "phoneNumber": "123456789"
}
```

**Роли:** `STUDENT`, `TEACHER`, `ADMIN`

**Ответ:** 201 Created
```json
{
  "id": 1,
  "name": "Анна Студентова",
  "email": "student1@example.com",
  "role": "STUDENT",
  "phoneNumber": "123456789"
}
```

### Получить всех пользователей

**GET** `/users`

**Ответ:** 200 OK
```json
[
  {
    "id": 1,
    "name": "Анна Студентова",
    "email": "student1@example.com",
    "role": "STUDENT"
  }
]
```

### Получить пользователя по ID

**GET** `/users/{id}`

**Ответ:** 200 OK или 404 Not Found

### Получить пользователей по роли

**GET** `/users/role/{role}`

**Пример:** `/users/role/STUDENT`

### Обновить пользователя

**PUT** `/users/{id}`

**Тело запроса:** аналогично созданию

### Удалить пользователя

**DELETE** `/users/{id}`

**Ответ:** 204 No Content

## Управление курсами

### Создать курс

**POST** `/courses`

**Тело запроса:**
```json
{
  "title": "Программирование",
  "description": "Курсы по программированию и разработке ПО",
  "teacherId": 1,
  "categoryId": 1,
  "durationHours": 40,
  "startDate": "2024-01-01"
}
```

### Получить все курсы

**GET** `/courses`

### Получить курс по ID

**GET** `/courses/{id}`

### Получить курсы преподавателя

**GET** `/courses/teacher/{teacherId}`

### Обновить курс

**PUT** `/courses/{id}`

### Удалить курс

**DELETE** `/courses/{id}`

## Модули

### Создать модуль

**POST** `/courses/{courseId}/modules`

**Тело запроса:**
```json
{
  "title": "Основы Java и Spring Boot",
  "description": "Изучите основы программирования на Java и фреймворк Spring Boot для создания веб-приложений",
  "orderIndex": 1
}
```

### Получить модули курса

**GET** `/courses/{courseId}/modules`

### Обновить модуль

**PUT** `/courses/{courseId}/modules/{id}`

### Удалить модуль

**DELETE** `/courses/{courseId}/modules/{id}`

## Уроки

### Создать урок

**POST** `/modules/{moduleId}/lessons`

**Тело запроса:**
```json
{
  "title": "Введение в Java",
  "content": "Основы языка программирования Java",
  "videoUrl": "http://example.com/video1",
  "orderIndex": 1
}
```

### Получить уроки модуля

**GET** `/modules/{moduleId}/lessons`

### Обновить урок

**PUT** `/modules/{moduleId}/lessons/{id}`

### Удалить урок

**DELETE** `/modules/{moduleId}/lessons/{id}`

## Записи на курсы

### Записать студента на курс

**POST** `/enrollments?studentId={studentId}&courseId={courseId}`

**Ответ:** 201 Created

### Получить записи студента

**GET** `/enrollments/student/{studentId}`

### Получить записи на курс

**GET** `/enrollments/course/{courseId}`

### Обновить статус записи

**PUT** `/enrollments/{id}/status?status={status}`

**Статусы:** `ACTIVE`, `COMPLETED`, `DROPPED`

### Отменить запись

**DELETE** `/enrollments/{id}`

## Задания и решения

### Получить задание

**GET** `/assignments/{id}`

### Получить задания урока

**GET** `/assignments/lesson/{lessonId}`

### Отправить решение

**POST** `/assignments/{id}/submit`

**Тело запроса:**
```json
{
  "studentId": 1,
  "content": "Решение",
  "filePath": "/path/to/file.pdf"
}
```

### Получить решения задания

**GET** `/assignments/{id}/submissions`

### Получить решения студента

**GET** `/assignments/student/{studentId}`

### Оценить решение

**PUT** `/assignments/submissions/{id}/grade`

**Тело запроса:**
```json
{
  "score": 85,
  "feedback": "Все правильно."
}
```

## Отзывы о курсах

### Создать отзыв

**POST** `/courses/{courseId}/reviews`

**Тело запроса:**
```json
{
  "studentId": 1,
  "rating": 5,
  "comment": "Мне понравилось."
}
```

**Рейтинг:** от 1 до 5

### Получить отзывы курса

**GET** `/courses/{courseId}/reviews`

### Получить средний рейтинг

**GET** `/courses/{courseId}/reviews/average-rating`

**Ответ:**
```json
{
  "averageRating": 4.5
}
```

## Примеры использования

### Сценарий: Создание курса и запись студента

1. Создать преподавателя:
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Иван Преподаватель",
    "email": "teacher@example.com",
    "role": "TEACHER",
    "phoneNumber": "123456789"
  }'
```

2. Создать студента:
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Анна Студентова",
    "email": "student1@example.com",
    "role": "STUDENT",
    "phoneNumber": "987654321"
  }'
```

3. Создать категорию (через сервис или напрямую в БД)

4. Создать курс:
```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Введение в Java",
    "description": "Основы языка программирования Java",
    "teacherId": 1,
    "categoryId": 1,
    "durationHours": 40,
    "startDate": "2024-01-01"
  }'
```

5. Записать студента на курс:
```bash
curl -X POST "http://localhost:8080/api/enrollments?studentId=2&courseId=1"
```

## Коды ошибок

- **400 Bad Request** - Неверный формат запроса или данные
- **404 Not Found** - Ресурс не найден
- **500 Internal Server Error** - Внутренняя ошибка сервера