## Console ATM System (Java, SQLite)

This is a simple console ATM system written in Java.  
It shows OOP, basic data structures, JDBC with SQLite, and unit testing.

### Features

- **Login**: username and password with basic hashing.
- **Accounts**: cheque and savings accounts using inheritance.
- **Balance**: check current account balance.
- **Deposits and withdrawals**: with input checks and overdraft protection.
- **Transactions**: view recent transactions stored in SQLite.
- **Currencies**: default ZAR with support for USD, EUR, GBP and JPY.
- **Menus**: text‑based menu with logout and exit.

### Tech overview

- **Language**: Java 17.
- **Build tool**: Maven.
- **Database**: SQLite (file `database/atm.db`).
- **Patterns**: DAO, Singleton (database connection), simple strategy‑style currency handling.
- **Data structures**: `ArrayList`, `HashMap`, basic loops and sorting.
- **Testing**: JUnit 5, Mockito, AssertJ.

### Project layout

- `src/main/java/com/atm/models` – user, account, transaction, enums.
- `src/main/java/com/atm/dao` – DAOs for users, accounts, transactions.
- `src/main/java/com/atm/services` – authentication, ATM logic, currency service, interfaces.
- `src/main/java/com/atm/utils` – database connection, input validation, password hashing, currency formatting.
- `src/main/java/com/atm/Main.java` – console UI and menus.
- `src/test/java/com/atm` – unit tests for services, utils and DAO.
- `database/schema.sql` – table creation script.
- `database/sample_data.sql` – sample users, accounts and transactions (ZAR).

### Database setup (SQLite)

1. Make sure you have SQLite installed (`sqlite3` on the path).
2. From the project root, create the `database` file:

```bash
mkdir -p database
sqlite3 database/atm.db < database/schema.sql
sqlite3 database/atm.db < database/sample_data.sql
```

The sample data creates two users (`alice`, `bob`) both with password `1234` and ZAR accounts.

### Build and run

- **Build the project**:

```bash
mvn clean compile
```

- **Run the console ATM**:

```bash
mvn exec:java
```

Follow the prompts to log in, select an account, and perform operations.

### Running tests and coverage

- **Run all tests**:

```bash
mvn test
```

This runs:

- `AuthenticationServiceTest`
- `ATMServiceTest`
- `CurrencyServiceTest`
- `InputValidatorTest`
- `AccountDAOTest` (uses in‑memory SQLite for simple integration checks)

- **Coverage report** (JaCoCo):

After `mvn test`, open:

- `target/site/jacoco/index.html`

in a browser to view coverage. The aim is at least 80% on the service and utility classes.

### Currency behaviour

- Default currency is **ZAR**.
- Supported codes: **ZAR, USD, EUR, GBP, JPY**.
- Rates are fixed in `CurrencyService` for demo purposes.
- Amounts are formatted via `CurrencyFormatter`, with ZAR shown as `R 1,234.56`.

### Notes and possible extensions

- Passwords use a simple Base64 hash for demo only (not for production).
- More account types and limits can be added later.
- TODO comments in the code mark easy places to extend functionality.

