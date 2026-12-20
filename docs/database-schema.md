
erDiagram
USERS ||--o{ INCOMES : owns
USERS ||--o{ EXPENSES : owns
USERS ||--o{ CATEGORIES : creates
USERS ||--o{ BUDGETS : manages
CATEGORIES ||--o{ INCOMES : classifies
CATEGORIES ||--o{ EXPENSES : classifies

    USERS {
        BIGINT id PK
        VARCHAR name
        VARCHAR email
        VARCHAR password
        DATETIME created_at
    }

    INCOMES {
        BIGINT id PK
        DECIMAL amount
        VARCHAR source
        VARCHAR description
        DATE income_date
        BIGINT category_id FK
        BIGINT user_id FK
    }

    EXPENSES {
        BIGINT id PK
        DECIMAL amount
        VARCHAR description
        DATE expense_date
        BIGINT category_id FK
        BIGINT user_id FK
    }

    CATEGORIES {
        BIGINT id PK
        VARCHAR name
        VARCHAR description
        VARCHAR type
        BIGINT user_id FK
        DA![img.png](img.png)![img_1.png](img_1.png)![img_2.png](img_2.png)TETIME created_at
    }

    BUDGETS {
        BIGINT id PK
        DECIMAL amount
        VARCHAR month
        INT year
        BIGINT user_id FK
        DATETIME created_at
    }
