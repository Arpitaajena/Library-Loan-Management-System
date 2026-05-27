# Library Loan Management System
**End-to-End JDBC Application with Transaction Management & Performance Evaluation (Apache Derby)**

## Project Overview
A console-driven Java application demonstrating explicit JDBC transaction management, ACID compliance, savepoint-based partial rollback, and empirical benchmarking of multiple JDBC strategies using Apache Derby embedded database.

## Prerequisites
| Dependency | Version |
|------------|---------|
| Java JDK   | 11+     |
| Apache Derby | 10.16+ |

## Project Structure
```
LibraryLoanSystem/
├── src/main/java/com/library/
│   ├── connection/   ConnectionManager.java
│   ├── transaction/  TransactionService.java
│   ├── business/     BusinessLogic.java
│   ├── benchmark/    PerformanceEvaluator.java
│   └── ui/           MainApp.java
├── lib/              derby.jar
├── README.md
└── .gitignore
```

## Setup & Run

### Step 1 – Download Derby
Download `derby.jar` from https://db.apache.org/derby/derby_downloads.html  
Place it in the `lib/` folder.

### Step 2 – Compile
```bash
javac -cp lib/derby.jar -d out \
  src/main/java/com/library/connection/ConnectionManager.java \
  src/main/java/com/library/transaction/TransactionService.java \
  src/main/java/com/library/business/BusinessLogic.java \
  src/main/java/com/library/benchmark/PerformanceEvaluator.java \
  src/main/java/com/library/ui/MainApp.java
```

### Step 3 – Run
```bash
java -cp out:lib/derby.jar com.library.ui.MainApp
# Windows:
java -cp "out;lib/derby.jar" com.library.ui.MainApp
```

## Sample CLI Session
```
==================================================
   Library Loan Management System
==================================================
 1. Register Member
 2. Add Book
 3. Process Loan
 4. Process Return
 5. List Active Loans
...
Enter choice: 3
Book ID   : 1
Member ID : 1
[TX] Loan processed and committed.
```

## Key Features
- **Explicit Transaction Management** – auto-commit disabled; all writes use commit/rollback
- **Savepoints** – partial rollback if member update fails after loan insert
- **ACID Demonstration** – constraint violation triggers full rollback; data integrity verified
- **Benchmarks** – Individual vs Batch INSERT, Full-scan vs Index lookup, Statement vs PreparedStatement, Per-op vs Batched commit

## GitHub
https://github.com/Arpitaajena
