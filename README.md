# Pomodoro Bot

Telegram-бот для управления помодоро-таймером. Позволяет запускать рабочие сессии, отслеживать статистику и настраивать параметры таймера в чате.

## Возможности

- Запуск и остановка помодоро-таймера
- Пауза и возобновление сессии
- Уведомления об окончании рабочего времени и перерыва
- Просмотр статистики по периодам
- Настройка длительности работы и перерывов
- Два режима хранения данных: PostgreSQL или файловая система

## Стек

- Java 21
- Gradle
- [TelegramBots](https://github.com/rubenlagus/TelegramBots) 8.0.0
- PostgreSQL + Flyway (опционально)
- Lombok
- Docker / Docker Compose

## Запуск

### Через Docker Compose (рекомендуется)

Требования: [Docker](https://docs.docker.com/get-docker/) с плагином Compose.

```bash
# 1. Клонировать репозиторий
git clone https://github.com/Zipprey12/Pomodoro-Bot
cd Telegram_API

# 2. Создать файл .env и указать токен бота
cp .env.example .env
# отредактировать .env: вставить BOT_TOKEN

# 3. Запустить
docker compose up --build
```

Бот запустится вместе с PostgreSQL. Миграции применятся автоматически.

Чтобы остановить:
```bash
docker compose down
```

Чтобы остановить и удалить данные БД:
```bash
docker compose down -v
```

---

### Без Docker (файловый режим)

В этом режиме PostgreSQL не нужен — данные хранятся в файлах.

Требования: JDK 21, Gradle.

```bash
export BOT_TOKEN=ваш_токен
./gradlew run
```

---

### Без Docker (с PostgreSQL)

```bash
export BOT_TOKEN=ваш_токен
export DB_NAME=pomodoro_db
export DB_USER=pomodoro_user
export DB_PASSWORD=pomodoro_pass
export DB_PORT=5432
export SERVER_NAME=localhost   # опционально, по умолчанию localhost

./gradlew run
```

Миграции применятся автоматически при первом запуске.

---

### Из IntelliJ IDEA

1. Открыть проект: **File → Open** → выбрать папку `Telegram_API`
2. Дождаться индексации и импорта Gradle-зависимостей
3. Задать переменные среды: открыть **Run → Edit Configurations → App**,
   в поле **Environment variables** добавить:
   ```
   BOT_TOKEN=ваш_токен
   ```
   Для режима с БД добавить также `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_PORT`.
4. Запустить `App.main()`

## Переменные среды

| Переменная    | Обязательная | По умолчанию | Описание                 |
|---------------|--------------|--------------|--------------------------|
| `BOT_TOKEN`   | Да           | —            | Токен бота от @BotFather |
| `DB_NAME`     | Нет*         | —            | Название базы данных     |
| `DB_USER`     | Нет*         | —            | Пользователь БД          |
| `DB_PASSWORD` | Нет*         | —            | Пароль БД                |
| `DB_PORT`     | Нет          | `5432`       | Порт PostgreSQL          |
| `SERVER_NAME` | Нет          | `localhost`  | Хост PostgreSQL          |

\* Если хотя бы одна из DB-переменных не задана — бот автоматически переключается в файловый режим хранения данных.

## Структура проекта

```
src/main/java/pomodoro_app/
├── App.java                        # Точка входа
├── config/                         # Конфигурация и чтение env-переменных
├── bot/
│   ├── PomodoroBot.java
│   ├── load/                       # Сборка зависимостей (BotLoader)
│   ├── model/                      # Модели: сессия, настройки, периоды
│   └── services/                   # Команды, коллбэки, таймер, навигация
└── repository/
    ├── data_base/                  # JDBC-слой, QueryBuilder, миграции
    ├── sessions/                   # Чтение/запись сессий (БД и файлы)
    └── settings/                   # Чтение/запись настроек (БД и файлы)

src/main/resources/
└── migrations/
    ├── V1__create_main_tables.sql
    └── V2__create_settings_table.sql
```
