# Модули приложения

Пакет `ru.mephi.finance` разделён на четыре слоя: `core` (правила), `infrastructure` (файлы и
криптография), `cli` (ввод-вывод) и `app` (сборка). Зависимости направлены внутрь: `cli` и
`infrastructure` знают про `core`, `core` не знает ни про кого.

## app

| Класс | Назначение |
|---|---|
| `Application` | точка входа: разбирает `--data` и `--help`, собирает зависимости, запускает CLI |

## cli

| Класс | Назначение |
|---|---|
| `ConsoleApplication` | цикл чтения команд, приглашение `login>`/`guest>`, обработка ошибок, сохранение при выходе |
| `CommandParser` | разбор строки на команду, аргументы и `--опции`, поддержка кавычек |
| `ParsedCommand` | разобранная команда: имя, аргументы, опции |
| `Command` | контракт команды: имя, синтаксис, описание, пример, выполнение |
| `CommandRegistry` | регистрация команд, псевдонимы `quit`/`?`, поиск и запуск |
| `CommandContext` | доступ команд к сервисам и выводу, флаг завершения |
| `OutputFormatter` | таблицы с выровненными колонками и уведомления `[INFO]`/`[WARNING]` |

### cli.commands

| Команда | Класс |
|---|---|
| `register`, `login`, `logout` | `RegisterCommand`, `LoginCommand`, `LogoutCommand` |
| `income`, `expense`, `history` | `IncomeCommand`, `ExpenseCommand`, `HistoryCommand` |
| `budget` | `BudgetCommand` (подкоманды `set`, `list`, `remove`) |
| `category` | `CategoryCommand` (подкоманды `add`, `list`, `rename`, `remove`) |
| `report` | `ReportCommand` (категории, `--from`, `--to`) |
| `transfer` | `TransferCommand` |
| `export`, `import` | `ExportCommand`, `ImportCommand` |
| `help`, `exit` | `HelpCommand`, `ExitCommand` |

## core.model

| Класс | Назначение |
|---|---|
| `Wallet` | агрегат кошелька: операции, категории, бюджеты, баланс, суммы по категориям |
| `Transaction` | неизменяемая операция: UUID, тип, категория, сумма, время, заметка |
| `TransactionType` | `INCOME`/`EXPENSE` и русские подписи |
| `Category` | категория с типом дохода или расхода |
| `Budget` | лимит по категории расходов |
| `Money` | разбор сумм (`1 234,56`), округление до копеек, форматирование, проценты |
| `Period` | границы периода по датам включительно |
| `Notification`, `NotificationLevel` | уведомление и его уровень |
| `User` | логин, соль и хеш пароля |

## core.service

| Класс | Назначение |
|---|---|
| `AuthService` | регистрация, вход, выход, активная сессия, загрузка кошелька |
| `WalletService` | доходы, расходы, история, категории, бюджеты, переводы, автосохранение |
| `ReportService` | сводки, разбивка по категориям, остатки бюджетов, фильтры |
| `NotificationRules` | правила предупреждений после операции |
| `LoginResult`, `OperationResult`, `Report` | результаты операций и отчёта |

## core.port

| Интерфейс | Назначение |
|---|---|
| `UserRepository` | чтение и сохранение пользователей, предупреждения загрузки |
| `WalletRepository` | чтение и сохранение кошелька по владельцу |
| `PasswordHasher` | соль, хеш и проверка пароля |

## core.validation

| Класс | Назначение |
|---|---|
| `Validation` | логин, пароль, имя категории, дата `YYYY-MM-DD` |

## core.exception

| Класс | Назначение |
|---|---|
| `DomainException` | нарушение правил; может нести строку использования команды |
| `StorageException` | ошибка чтения или записи файлов данных |

## infrastructure.persistence

| Класс | Назначение |
|---|---|
| `JsonUserRepository` | `users.json`: загрузка при старте, атомарная запись при регистрации |
| `JsonWalletRepository` | `wallets/<login>.json`: чтение при входе, запись после команд |
| `WalletMapper` | преобразование модели кошелька в DTO и обратно |
| `SnapshotService` | экспорт и импорт снимка кошелька с проверкой `formatVersion` |
| `dto.UsersFileDto`, `dto.WalletFileDto` | структура JSON-файлов |

## infrastructure.security

| Класс | Назначение |
|---|---|
| `Pbkdf2PasswordHasher` | PBKDF2-HMAC-SHA256, 10 000 итераций, соль 16 байт, Base64 |

## Форматы файлов

`users.json`:

```json
{
  "formatVersion": 1,
  "users": [
    { "login": "alice", "salt": "...", "passwordHash": "..." }
  ]
}
```

`wallets/<login>.json` и снимок экспорта:

```json
{
  "formatVersion": 1,
  "owner": "alice",
  "categories": [ { "name": "Еда", "type": "EXPENSE" } ],
  "transactions": [
    {
      "id": "5f2f...",
      "type": "EXPENSE",
      "category": "Еда",
      "amount": "300.00",
      "timestamp": "2026-11-14T12:00:00Z",
      "note": ""
    }
  ],
  "budgets": [ { "category": "Еда", "amount": "4000.00" } ]
}
```

Импорт принимает только `formatVersion = 1`; неизвестная версия и повреждённый JSON отклоняются с
сообщением, текущий кошелёк не меняется.