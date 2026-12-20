# Library Management System

A standalone console application in plain Java 17 (no frameworks). It manages a library's
book catalogue, its readers (members) and book loans, with fines for overdue books.
It was built as the Java course project and uses a **layered architecture**.

## Features

| Area    | What the user can do |
|---------|----------------------|
| Books   | list all or only available books, search by title/author, add, edit, add copies, remove (blocked while borrowed) |
| Members | list, search by name, register (unique e-mail), update contacts, deactivate (only after all books are returned) |
| Loans   | issue a book, return it (fine is calculated automatically), extend a loan, list active/overdue loans, member loan history |
| Reports | library statistics (copies, loans, overdue, outstanding fines), most popular books |

Business rules: a member may hold at most *N* books, may not borrow while having an overdue book,
may not borrow two copies of the same title, and inactive members cannot borrow. The loan period,
the limit and the fine per overdue day are set in `application.properties`.

Data is saved to CSV files in the `data/` folder after every change. On the first start the library
is filled with sample data, so it can be demonstrated at once.

## Architecture

```
startup     Main, ApplicationContext (composition root, manual DI), AppConfig, DemoDataInitializer
   │ builds
view        ConsoleView, MenuFactory, TableRenderer          → knows only Controller / Request / Response
   │ Request(command, params) / Response(message, table)
controller  FrontController, CommandProvider, *Commands       → knows only service interfaces
   │
service     BookService, MemberService, LoanService, ReportService (+ impl, Validator, LoanPolicy)
   │                                                           → knows only DAO interfaces
dao         GenericDao, BookDao, MemberDao, LoanDao (+ file impl, mappers)
   │
entity      Book, Member, Loan, Genre, LoanStatus
```

* Every layer depends on the **interfaces** of the layer below, never on implementations.
* Only `ApplicationContext` creates concrete classes. Moving from CSV files to a database means writing new DAO
  classes and changing one line there.
* Each layer has its own exceptions: `DaoException` → `ServiceException` (`ValidationException`,
  `EntityNotFoundException`, `BusinessRuleException`) → `FrontController` turns them into error responses.
  The UI never crashes because of an error.
* The view gets plain text tables (`Response`), so it does not depend on entity classes.
* The date comes from an injected `java.time.Clock`, so tests can check overdue loans and fines.

## Build and run

Requirements: JDK 17+ and Maven 3.8+.

```bash
mvn clean package                              # compile + run the 86 unit tests + build the jar
java -jar target/library-management-1.0.0.jar # start the application
```

Settings can be overridden with system properties, e.g.
`java -Ddata.directory=/tmp/library -Ddemo.data.enabled=false -jar target/library-management-1.0.0.jar`.

Technical messages go to `library.log` so they do not mix with the console menu.

## Tests

JUnit 5 tests cover every layer: entities, CSV utilities, file DAOs (with `@TempDir`), all services
(with in-memory test DAOs and a movable test clock), parameter parsing, the front controller, the console view
(scripted input), and an integration test that wires all real layers together.

See [report.md](report.md) for the work plan, analysis, use cases and progress report.
