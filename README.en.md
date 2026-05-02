# Second-Hand Trading Platform

A campus-based second-hand commodity trading platform built on a microservices architecture, supporting user identity verification, product listing, point-based transactions, order management, and credit evaluation.

## Technology Stack

- **Backend Framework**: Spring Cloud + Spring Boot
- **Service Governance**: Nacos + Gateway
- **Database**: MySQL + MyBatis Plus
- **Cache**: Redis
- **File Storage**: Alibaba Cloud OSS
- **Authentication & Authorization**: JWT

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      API Gateway (Gateway)                    │
└─────────────────────────────────────────────────────────────┘
            │                  │                  │
            ▼                  ▼                  ▼
┌──────────────────┐ ┌──────────────────┐ ┌──────────────────┐
│   User Center    │ │    Trade Service │ │  System Service  │
│  (user-service)  │ │ (trade-service)  │ │(system-service) │
│                  │ │                  │ │                  │
│ • User Registration/Login │ • Product Management     │ • Category Management │
│ • Identity Verification   │ • Category Management    │ • Product Management  │
│ • Credit System           │ • Order Management       │ • Order Query         │
│ • File Upload             │ • Point Account          │ • Point Management    │
│                          │ • Data Statistics        │ • User Management     │
└──────────────────┘ └──────────────────┘ └──────────────────┘
```

## Module Descriptions

### Common Modules

| Module | Description |
|--------|-------------|
| `second-hand-trading-platform-api` | Feign client interface definitions for inter-service calls |
| `second-hand-trading-platform-common-core` | Core utilities: R response, PageVO pagination, JWT, exception handling |
| `second-hand-trading-platform-common-mybatis` | MyBatis Plus automatic field filling configuration |
| `second-hand-trading-platform-common-redis` | Encapsulated Redis service |
| `second-hand-trading-platform-common-security` | Security module: Token interceptor, CORS, global exception handling |
| `second-hand-trading-platform-common-file` | OSS file upload service |
| `second-hand-trading-platform-common-swagger` | Swagger configuration |

### Business Services

| Module | Description |
|--------|-------------|
| `second-hand-trading-platform-gateway` | API Gateway: routing, permission validation, whitelist |
| `second-hand-trading-platform-user-center` | User Center: registration/login, identity verification, credit system |
| `second-hand-trading-platform-trade` | Trade Domain: products, categories, orders, points |
| `second-hand-trading-platform-system` | Admin Panel: product/order/point/user management, data overview |

## Core Features

### User Side (C-End)

- **User Registration/Login**: Login via student ID/email + password
- **Identity Verification**: Submit student ID, name, and student card photo; subject to admin approval
- **Product Browsing**: Search by category or title; only displays listed products
- **Product Listing**: Requires successful identity verification; supports image uploads
- **Point Transactions**: Points are frozen upon order placement and deducted upon confirmation of receipt
- **Order Management**: View "My Purchases" and "My Sales"
- **Credit Evaluation**: Mutual rating after order completion

### Admin Side (B-End)

- **Product Category Management**: Add, edit, delete, reorder categories
- **Product Management**: Force list/unlist or delete products
- **Order Query**: Full-order search
- **Point Management**: Manual adjustment and transaction history query
- **User Management**: Enable/disable users and approve identity verification
- **Data Overview**: Statistics for users, products, orders, and point transactions

## Quick Start

### Environment Requirements

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Nacos 2.x

### Configuration

Configure Nacos in each service’s `bootstrap.yml`:

```yaml
spring:
  cloud:
    nacos:
      server-addr: ${NACOS_SERVER:127.0.0.1:8848}
      namespace: ${NACOS_NAMESPACE:}
      config:
        group: ${NACOS_GROUP:DEFAULT_GROUP}
        file-extension: yaml
```

### Startup Order

1. Start Nacos
2. Start Redis and MySQL
3. Start services in sequence:
   - `second-hand-trading-platform-user-center`
   - `second-hand-trading-platform-trade`
   - `second-hand-trading-platform-system`
   - `second-hand-trading-platform-gateway`

### Service Ports

| Service | Port |
|---------|------|
| Gateway | 9200 |
| user-service | 9201 |
| trade-service | 9202 |
| system-service | 9203 |

## Database Tables

Core tables include:
- `tb_user` - User table
- `tb_user_certification` - Identity verification table
- `tb_goods_category` - Product category table
- `tb_goods` - Product table
- `tb_goods_image` - Product image table
- `tb_order` - Order table
- `tb_user_integral` - User point account
- `tb_integral_record` - Point transaction log
- `tb_credit_record` - Credit evaluation record
- `tb_sys_user` - Admin table
- `tb_sys_operation` - System operation audit log

Initial SQL scripts are located at `deploy/dev/sql/init.sql`.

## API Documentation

Detailed API documentation is available in the `docs/api/` directory:

- [User Center API](./docs/api/user-center/README.md)
- [Trade Domain API](./docs/api/trade/README.md)
- [Admin Panel API](./docs/api/system/README.md)

## Business Rules

1. **Product Listing**: Users must pass identity verification before listing products
2. **Point-Based Ordering**: Freeze buyer’s points → Create order → Mark product as ordered (within same transaction)
3. **Confirm Receipt**: Unfreeze and transfer points to seller → Create point transaction log → Mark order as completed
4. **Product Deletion**: Only delisted products may be deleted; administrators must ensure no associated orders exist
5. **Forced Listing/Unlisting**: Admins may override status, but products already ordered cannot be modified

## Point System

- **Initial Points**: 1000 points awarded upon successful identity verification
- **Income**: Earn points by selling products
- **Expense**: Spend points when purchasing products
- **Manual Adjustment**: Admins may manually adjust user point balances

## Credit System

- **Initial Credit Score**: 100 points
- **Positive Review**: +2 points
- **Negative Review**: -1 point
- **Review Limit**: Each user may rate a given order only once

## License

MIT