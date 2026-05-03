# OTP Service

Простой и удобный backend-приложение для защиты операций с помощью временных кодов (OTP).

## Возможности

- 🔐 Регистрация и аутентификация пользователей с JWT токенами
- 📝 Генерирование одноразовых кодов (OTP)
- ✅ Валидация OTP кодов
- 💾 Сохранение кодов в файл
- ⏰ Автоматическое истечение просроченных кодов
- 👥 Управление пользователями (Admin)
- ⚙️ Настройка параметров OTP (Admin)
- 📊 Полное логирование всех операций

## Требования

- Java 17+
- Maven 3.6+
- PostgreSQL 17
- Docker (опционально для БД)

## Быстрый старт

### 1. Запуск БД в Docker

```bash
docker-compose up -d
```

База будет доступна на `localhost:5432`
- Пользователь: `otp_user`
- Пароль: `otp_password`
- БД: `otp_service`

### 2. Сборка проекта

```bash
mvn clean package
```

### 3. Запуск приложения

```bash
mvn exec:java -Dexec.mainClass="com.promo.OtpServiceApplication"
```

Сервис запустится на `http://localhost:8080`

Администратор по умолчанию:
- Логин: `admin`
- Пароль: `admin`

## API Endpoints

### Аутентификация

#### Регистрация
```bash
POST /auth/register
Content-Type: application/json

{
  "login": "user1",
  "password": "password123",
  "role": "USER"
}
```

#### Логин
```bash
POST /auth/login
Content-Type: application/json

{
  "login": "user1",
  "password": "password123"
}
```

**Ответ:**
```json
{
  "success": true,
  "message": "Login successful",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "role": "USER"
}
```

### Пользовательские операции

#### Генерирование OTP кода
```bash
POST /user/otp/generate
Authorization: Bearer {token}
```

**Ответ:**
```json
{
  "success": true,
  "message": "OTP code generated and saved to file",
  "code": "123456",
  "operationId": "uuid-xxx",
  "expiresIn": 300
}
```

#### Валидация OTP кода
```bash
POST /user/otp/validate
Authorization: Bearer {token}
Content-Type: application/json

{
  "code": "123456"
}
```

**Ответ:**
```json
{
  "success": true,
  "message": "OTP code validated successfully",
  "operationId": "uuid-xxx"
}
```

### Администраторские операции

#### Обновление конфигурации OTP
```bash
POST /admin/config/update
Authorization: Bearer {admin_token}
Content-Type: application/json

{
  "codeLength": 6,
  "ttlSeconds": 300
}
```

#### Получение списка пользователей
```bash
GET /admin/users
Authorization: Bearer {admin_token}
```

**Ответ:**
```json
{
  "success": true,
  "users": [
    {
      "id": 2,
      "login": "user1",
      "role": "USER",
      "createdAt": "2024-01-01T10:00:00"
    }
  ],
  "count": 1
}
```

#### Удаление пользователя
```bash
DELETE /admin/users/{userId}
Authorization: Bearer {admin_token}
```

## Структура проекта

```
src/main/java/com/promo/
├── handler/          # HTTP обработчики
│   ├── AuthHandler.java
│   ├── UserHandler.java
│   └── AdminHandler.java
├── service/          # Бизнес-логика
│   ├── AuthService.java
│   ├── OtpService.java
│   └── AdminService.java
├── dao/              # Работа с БД
│   ├── UserDAO.java
│   ├── OtpCodeDAO.java
│   └── OtpConfigDAO.java
├── model/            # Модели данных
│   ├── User.java
│   ├── OtpCode.java
│   └── OtpConfig.java
├── util/             # Утилиты
│   ├── JwtUtil.java
│   ├── PasswordUtil.java
│   ├── OtpGenerator.java
│   └── HttpUtil.java
├── config/           # Конфигурация
│   ├── DatabaseConfig.java
│   └── ServerConfig.java
├── OtpServiceApplication.java
└── OtpCleanupScheduler.java

src/main/resources/
├── application.properties
└── log4j2.xml
```

## Хранилище OTP кодов

Все сгенерированные коды сохраняются в файл `otp_codes.txt` в корне проекта:

```
[2024-01-01T10:00:00] User: user1 | Operation: uuid-xxx | Code: 123456
[2024-01-01T10:05:00] User: user1 | Operation: uuid-yyy | Code: 654321
```

## Логирование

Логи приложения выводятся в:
- **Console**: Все события уровня INFO и выше
- **File**: `logs/otp-service.log` - полный лог всех операций

Все API запросы логируются с указанием метода, пути и статуса.

## База данных

### Таблицы

**users** - хранит пользователей
```sql
- id (PRIMARY KEY)
- login (UNIQUE)
- password_hash
- role (ADMIN | USER)
- created_at
```

**otp_config** - конфигурация OTP (max 1 запись)
```sql
- id (PRIMARY KEY)
- code_length
- ttl_seconds
- updated_at
```

**otp_codes** - хранит OTP коды
```sql
- id (PRIMARY KEY)
- user_id (FOREIGN KEY)
- operation_id
- code
- status (ACTIVE | EXPIRED | USED)
- created_at
- expires_at
```

## Тестирование

### Полный сценарий

1. **Регистрация пользователя:**
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"login":"testuser","password":"pass123","role":"USER"}'
```

2. **Логин:**
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"testuser","password":"pass123"}'
```

3. **Генерирование OTP:**
```bash
curl -X POST http://localhost:8080/user/otp/generate \
  -H "Authorization: Bearer YOUR_TOKEN"
```

4. **Валидация OTP:**
```bash
curl -X POST http://localhost:8080/user/otp/validate \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"code":"123456"}'
```

## Примечания

- Пароли хешируются с использованием BCrypt
- JWT токены имеют время действия 1 час (по умолчанию)
- OTP коды по умолчанию: длина 6 цифр, время жизни 5 минут
- Все просроченные коды отмечаются каждую минуту
- Администратор не может быть удален через API

## Лицензия

MIT
