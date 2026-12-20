# Course Project Report — Library Management System

**Repository:** https://github.com/AvazCode/Course-Project-Final
**Technology:** Java 17, Maven, JUnit 5. No frameworks.
**Project period:** Sep 28, 2026 – Dec 27, 2026 (11 weeks)

---

## 1. Task Clarification

**Individual task:** build a standalone Java application with a multilayer architecture
(entity → DAO → service → controller → view → startup). It must have unit tests, follow OOP and SOLID
principles, use no side frameworks, and compile and run.

**Chosen subject area:** a library. Librarians manage the book catalogue, register readers, issue and accept
books, and track overdue loans and fines.

### Work plan (11 weeks)

| #  | Stage                     | Planned start | Planned end  | Expected result |
|----|---------------------------|---------------|--------------|-----------------|
| 1  | Task clarification        | 2026-09-28    | 2026-09-28   | Task agreed, work plan, empty repository with `report.md` |
| 2  | Analysis                  | 2026-09-29    | 2026-09-30   | MVP / additional / advanced functionality described |
| 3  | Use cases                 | 2026-10-01    | 2026-10-02   | Use cases from the user's point of view |
| 4  | Search for solutions      | 2026-10-05    | 2026-10-11   | Architecture chosen, storage format chosen, package structure |
| 5a | Development: entities + DAO | 2026-10-12  | 2026-10-25   | Entities, CSV DAO, DAO tests — **Checkpoint 1 (5%)** at the start of this stage |
| 5b | Development: services     | 2026-10-26    | 2026-11-08   | Business rules, validation, service tests — **Checkpoint 2 (35%)** |
| 5c | Development: controller + view | 2026-11-09 | 2026-11-22 | Command pattern controller, console menu — **Checkpoint 3 (70%)** |
| 5d | Development: startup, reports, polishing | 2026-11-23 | 2026-12-06 | Configuration, demo data, statistics, logging, integration test |
| 6  | Development completion    | 2026-12-07    | 2026-12-10   | Comparison of plan and result, demo scenario |
| 7  | Presentation              | 2026-12-11    | 2026-12-27   | 1-to-1 demonstration with the instructor |

---

## 2. Analysis

### Basic functionality (MVP)
* Book catalogue: add, list, search by title or author, remove.
* Members: register, list.
* Loans: issue a book to a member, return a book, list active loans.
* Data is saved between launches (CSV files).
* Console menu with input validation and clear error messages.

### Additional functionality (usability, reliability, security)
* Multiple copies per title, with available and total copy counts.
* Validation of ISBN-10/13, e-mail, phone, publication year and text length; unique ISBN and e-mail.
* Business rules: loan limit per member, no borrowing with an overdue book, no duplicate loan of the same title,
  inactive members cannot borrow, borrowed books cannot be removed.
* Fines for overdue days, loan extension, overdue loan list, member loan history.
* Write-through storage with atomic file replacement (temp file + move), and rollback of in-memory state on write failure.
* Configuration file (`application.properties`) and file logging.
* "Cancel input" with `!` in every form.

### Advanced functionality (future)
* Replace CSV with a relational database (only new DAO implementations are needed).
* Book reservations (queue) when no copies are available.
* User accounts with roles (librarian / reader) and authentication.
* E-mail reminders about due dates; payment of fines.
* GUI or REST API on top of the existing service layer.
* Export of reports to CSV/PDF.

---

## 3. Use Cases

| # | Use case | Action | Result |
|---|----------|--------|--------|
| 1 | Get familiar with the program | Launch without parameters | Title, purpose and main menu are shown; sample data is created on the first launch; program waits for a choice |
| 2 | View the catalogue | Books → Show all books | Table with ID, ISBN, title, author, year, genre, available/total copies |
| 3 | Find a book | Books → Search, enter keyword | Books whose title or author contains the keyword (case-insensitive) |
| 4 | Add a book | Books → Add a book, fill the form | Book saved with a new ID. Invalid ISBN/year/copies or a duplicate ISBN → error message, nothing saved |
| 5 | Register a reader | Members → Register, enter name, e-mail, phone | Member created as active with today's date. A duplicate e-mail is rejected |
| 6 | Issue a book | Loans → Issue a book, enter book ID and member ID | Loan created with a due date (today + loan period), available copies decrease. Rejected if there are no copies, the limit is reached, the member has an overdue book or is inactive |
| 7 | Return a book | Loans → Return a book, enter loan ID | Loan closed, copy returned to the shelf, fine shown if the book is late |
| 8 | Extend a loan | Loans → Extend a loan | Due date moved by one loan period; overdue loans cannot be extended |
| 9 | Control debtors | Loans → Show overdue loans | Table of overdue loans with the current fine |
| 10 | See statistics | Reports → Library statistics / Most popular books | Totals of titles, copies, members, active/overdue loans, outstanding fines; ranking of books by loans |
| 11 | Cancel an operation | Type `!` in any input field | Operation cancelled, menu shown again |
| 12 | Wrong input | Type a letter instead of a menu number or ID | Friendly message, the program keeps working |
| 13 | Exit | Choose 0 in the main menu | All data is already saved; goodbye message; program ends |

---

## 4. Search for Solutions

* **Architecture:** classic layered architecture with dependency inversion. Each layer talks to the next only
  through interfaces. `ApplicationContext` is the single composition root (manual dependency injection),
  which replaces a DI framework.
* **Controller:** the *Command* pattern. `CommandName` → `Command` registry (`CommandProvider`),
  commands are grouped in modules (`BookCommands`, `MemberCommands`, ...). `FrontController` maps exceptions to responses.
* **View ↔ controller contract:** `Request(command, Map<String,String>)` and `Response(message, headers, rows)`.
  This is plain text only, so the view does not depend on entities or services.
* **Storage:** CSV files with an `EntityMapper` per entity and one generic `AbstractFileDao` (no copy-paste
  between DAOs). DAOs return defensive copies.
* **Error handling:** a checked exception hierarchy per layer. Errors are logged and never ignored silently.
* **Testability:** an injected `Clock`, in-memory test DAOs, `@TempDir` for file tests, and an injected
  reader/printer in the view.

Benefits of this architecture: low coupling (a layer can be replaced without touching the others), high cohesion
(each class has one responsibility), easy unit testing of each layer in isolation, and an easy path to a DB, GUI or web.

---

## 5. Progress Report

| # | Stage | Start date | End date | Comment |
|---|-------|------------|----------|---------|
| 1 | Task clarification | 2026-09-28 | 2026-09-28 | Subject area "Library" chosen; work plan written (section 1) |
| 2 | Analysis | 2026-09-29 | 2026-09-30 | MVP, additional and advanced features described (section 2) |
| 3 | Use cases | 2026-10-01 | 2026-10-02 | 13 use cases (section 3) |
| 4 | Search for solutions | 2026-10-05 | 2026-10-11 | Layered architecture + Command pattern + CSV storage chosen (section 4) |
| 5a | Entities and DAO | 2026-10-12 | 2026-10-25 | `Book`, `Member`, `Loan`, generic file DAO, mappers, CSV utility, DAO tests |
| 5b | Service layer | 2026-10-26 | 2026-11-08 | Book/Member/Loan/Report services, `Validator`, `LoanPolicy`, fines, service tests |
| 5c | Controller and view | 2026-11-09 | 2026-11-22 | `FrontController`, 20 commands, console menu with sub-menus, table renderer |
| 5d | Startup and polishing | 2026-11-23 | 2026-12-06 | `AppConfig`, `ApplicationContext`, demo data, logging to file, integration test |
| 6 | Development completion | 2026-12-07 | 2026-12-20 | Code reviewed against requirements; 86 tests pass; README and report finalized and pushed to GitHub |
| 7 | Presentation | — | 2026-12-27 | Demo scenario prepared (section 7) |

### Implementation status

| Functionality | Planned | Implemented | Notes |
|---------------|---------|-------------|-------|
| Basic (MVP) | 100% | 100% | All MVP features done |
| Additional | 100% | 100% | Validation, rules, fines, extension, reports, config, logging |
| Advanced | — | 0% (by design) | Left for future versions; the architecture is ready for a DB/GUI |

### Use case check
All 13 use cases work as described. Changes compared with the first idea:
* *Improved:* the exit no longer needs a "save" step, because every change is saved at once. This is safer if the program is closed suddenly.
* *Added:* loan extension and "most popular books" report (not in the first plan).
* *Abandoned:* sponsor information on exit (not relevant for this subject area).

### Layer summary

| Layer | Main classes | Tests |
|-------|--------------|-------|
| Entity | `BaseEntity`, `Book`, `Member`, `Loan`, `Genre`, `LoanStatus` | `BookTest`, `LoanTest` |
| DAO | `GenericDao`, `BookDao`, `MemberDao`, `LoanDao`, `AbstractFileDao`, `File*Dao`, `*Mapper` | `FileBookDaoTest`, `FileMemberAndLoanDaoTest`, `CsvUtilTest` |
| Service | `*Service`, `*ServiceImpl`, `AbstractService`, `Validator`, `LoanPolicy`, exceptions | `BookServiceImplTest`, `MemberServiceImplTest`, `LoanServiceImplTest`, `ReportServiceImplTest`, `ValidatorTest` |
| Controller | `Controller`, `FrontController`, `Request`, `Response`, `CommandProvider`, `*Commands`, `Parameters` | `FrontControllerTest`, `ParametersTest` |
| View | `ConsoleView`, `MenuFactory`, `MenuSection`, `MenuItem`, `InputField`, `TableRenderer` | `ConsoleViewTest`, `TableRendererTest` |
| Startup | `Main`, `ApplicationContext`, `AppConfig`, `DemoDataInitializer`, `LoggingConfigurer` | `ApplicationIntegrationTest` |

**Total: 86 unit tests, all passing (`mvn clean package`).**

---

## 6. Reflection (Development Completion)

* **What went well:** the clear layer contracts made each layer easy to test alone. The generic DAO and
  `AbstractService.withDao` removed repeated code. The `Clock` injection made it possible to test fines
  and overdue logic exactly.
* **What went less well:** most of the coding was done late in the schedule instead of being spread evenly over
  the eight development weeks, so intermediate commits are few. Next time I should commit after every finished layer.
* **What was unnecessary or missing:** the first idea of a "save on exit" step was unnecessary (write-through
  storage is simpler and safer). A database and user roles are still missing, and they are the next step.
* **What needs more time:** UI usability (for example, choosing a book from a list instead of typing its ID) and
  concurrency, if several users ever work at the same time.
* **Recommendations:** set up CI (GitHub Actions running `mvn package`), add a JDBC DAO implementation,
  and add a reservation queue.

---

## 7. Presentation Script

1. **Introduction (30 s).** "Library Management System is a console app for librarians: catalogue, readers, loans, fines.
   Plain Java 17, layered architecture, 86 unit tests."
2. **Architecture (1–2 min).** Show the diagram in the README. Explain the layers and the rule *"depend on interfaces of the layer below"*.
   - *How is low coupling achieved?* Interfaces between layers. A single composition root (`ApplicationContext`) is
     the only class that knows the implementations. The view talks to the controller only through `Request`/`Response`
     with plain text. Each layer has its own exceptions, translated at the boundaries.
   - *Benefits:* layers can be replaced (CSV → DB, console → GUI) without changing the rest; each layer is tested
     in isolation; responsibilities are easy to find.
3. **Live demo (3–4 min).**
   1. Start `java -jar target/library-management-1.0.0.jar`. Sample data is created.
   2. Books → Show all; Search "java".
   3. Add a book with a wrong ISBN → validation error; then a correct one.
   4. Members → Register a member; try the same e-mail again → rejected.
   5. Loans → Issue a book to the new member; Show active loans.
   6. Try to issue a book with 0 free copies → "Operation rejected".
   7. Return the book → "Returned on time, no fine".
   8. Reports → Statistics, Most popular books.
   9. Exit, start again → data is still there (CSV files in `data/`).
4. **Important code (1–2 min).** `AbstractFileDao` (generic, defensive copies, atomic write, rollback);
   `FrontController` (exception → response mapping); `LoanServiceImpl.checkCanBorrow` (business rules);
   `LoanServiceImplTest` with `MutableClock` (testing fines).
5. **Tests.** Run `mvn test` → 86 green tests.
6. **Weak points and next steps.** No DB or roles yet; plan: JDBC DAO, reservations, CI.
