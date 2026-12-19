# Expense-Sharing Application (Splitwise Engine)

A low-level designed expense-sharing backend built in **Java** that helps groups split bills, track net balances, and settle up—designed with clean OOP principles and extensibility for a future Spring Boot REST layer.

## Core Features (v1 Scope)
- **Group-First Expenses:** Supports ongoing friend groups (a 2-person split is modeled as a `Group` of 2; solo expenses are out of scope).
- **Flexible Split Strategies:** Built using the **Strategy Pattern** supporting:
  - `EQUAL` — divides the bill evenly and handles rounding remainders deterministically so `sum(paidBy) == sum(owedBy)`.
  - `EXACT` — validates that individual shares sum exactly to the total bill amount.
  - `PERCENTAGE` — validates percentages sum to `100%` and converts them to exact currency amounts.
- **Exact Money Math:** Uses `BigDecimal` across all amounts and splits to avoid floating-point precision issues.
- **Multi-Payer Support:** Tracks both `paidBy` and `owedBy` as `Map<User, BigDecimal>` on every `Bill`.
- **Pre-Calculated Balance Sheet:** Maintains a nested `Map<User, Map<User, BigDecimal>>` (positive = is owed, negative = owes) for fast O(1) balance lookups, updated incrementally on bill creation/deletion.
- **Settlements:** Supports full and partial settlements between users.
- **CRUD Operations:** Manage Users, Groups, and Bills (add/delete).

## Design Decisions & Clarifying Questions
| Topic | Decision |
| --- | --- |
| **People** | Minimum 2 users; 2-person splits are modeled as a `Group` of 2 to avoid special-case logic. |
| **Split Rules** | `EQUAL`, `EXACT`, `PERCENTAGE` via the `SplitStrategy` interface. |
| **Currency & Rounding** | `BigDecimal` with currency field per bill; remainder paise/cents assigned deterministically to conserve total money. |
| **Balance Calculation** | Pre-calculated running `balanceSheet` (fast reads, rare edits/deletes reverse the single bill). |
| **Settlement** | Full and partial settlements supported via `settleUp(from, to, amount)`. |

## Planned Enhancements (v2)
- **Debt Simplification:** Graph-based algorithm to minimize the total number of settlement transactions in a group.
- **Spring Boot API & Persistence:** REST controllers, DTOs, and PostgreSQL schema.
- **Unit Testing:** Comprehensive JUnit 5 tests covering rounding edge cases and validation failures.

## Architecture
 
![img.png](resources/img.png)