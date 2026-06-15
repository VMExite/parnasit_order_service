## START UP
1. создать .env в корне и внести необходимые поля
2. docker-compose up

### .env поля
```text
DB_URL
DB_USER
DB_PASSWORD
RABBITMQ_USERNAME
RABBITMQ_PASSWORD
```

## Controllers

- POST /api/orders - создать новый заказ
- GET /api/orders - получить список всех заказов + реализована пагинация и сортировка
- GET /api/orders/{id} - получить информацию о заказе и товарах в нем
- PUT /api/orders/{id}/status - изменить статус задачи

при запуске приложения можно ознакомиться с api приложения по стандартному пути для swagger

### Примеры запросов
#### Создать заказ
```bash
curl -X POST http://localhost:8080/vexi/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "items": [
      {"productName": "Laptop", "quantity": 1, "price": 1200.00},
      {"productName": "Mouse", "quantity": 2, "price": 25.50}
    ]
  }'
```
Ответ: 201 CREATED
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "customerName": "John Doe",
  "orderDate": "2026-06-15T12:34:56.789012",
  "status": "CREATED",
  "items": [
    {
      "id": 1,
      "productName": "Laptop",
      "quantity": 1,
      "price": 1200.00
    },
    {
      "id": 2,
      "productName": "Mouse",
      "quantity": 2,
      "price": 25.50
    }
  ]
}
```
#### Получить список всех заказов
```bash
curl -X GET http://localhost:8080/vexi/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "status": "CREATED",
    "page": 0,
    "size": 10,
    "sort": "ORDER_DATE_DESC"
  }'
```

Ответ: 200 OK
```json
[
  {
    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "customerName": "John Doe",
    "orderDate": "2026-06-15T12:34:56.789012",
    "status": "CREATED",
    "items": null
  },
  {
    "id": "b2c3d4e5-f6a7-8901-bcde-f12345678901",
    "customerName": "Jane Smith",
    "orderDate": "2026-06-14T10:20:30.123456",
    "status": "CREATED",
    "items": null
  }
]
```
#### Получить заказ со всеми позициями по id
```bash
curl -X GET http://localhost:8080/vexi/api/orders/a1b2c3d4-e5f6-7890-abcd-ef1234567890
```
Ответ: 200 OK
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "customerName": "John Doe",
  "orderDate": "2026-06-15T12:34:56.789012",
  "status": "CREATED",
  "items": [
    {
      "id": 1,
      "productName": "Laptop",
      "quantity": 1,
      "price": 1200.00
    },
    {
      "id": 2,
      "productName": "Mouse",
      "quantity": 2,
      "price": 25.50
    }
  ]
}
```
Ответ: 404 NOT_FOUND
```json
{
  "status": 404,
  "message": "user not found"
}
```
#### Обновить статус заказа
```bash
curl -X PUT http://localhost:8080/vexi/api/orders/a1b2c3d4-e5f6-7890-abcd-ef1234567890/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "PROCESSING"
  }'
```

Ответ: 201 CREATED
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "customerName": "John Doe",
  "orderDate": "2026-06-15T12:34:56.789012",
  "status": "PROCESSING",
  "items": null
}
```
Ответ: 404 NOT_FOUND
```json
{
  "status": 404,
  "message": "user not found"
}
```

## DB
Подключены миграции с помощью Liquibase.
Схема данных:
![Схема данных](/data_schema.png)

## Тестирование
Написаны юнит тесты для сервиса бизнес-логики OrderService.
Написан интеграционный тест сохранения нового заказа в бд и отправку в брокер сообщений.
