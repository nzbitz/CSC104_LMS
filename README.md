# Library Management System — Caraga State University

**Members:** Wendell Mae L. Pedroso & Nicole E. Riveral
**Architecture:** Simple Java OOP (Lecture 6) + Java Swing (16 source files, no database)

Students **do not log in**. They go to the library desk, and the Librarian records every
transaction (borrow, return, service hours) in the system.

## How to Run
- Double-click **`run.bat`** in File Explorer, OR
- Open this folder in VS Code and run **`src/Main.java`**, OR
- Run in PowerShell: `.\run.ps1`

## Demo Login Accounts (staff only)
| Role | Username | Password | Pages |
|---|---|---|---|
| **Admin** | `alice.garcia` | `admin123` | All pages |
| **Librarian** | `carlo.reyes` | `librarian123` | All except Librarians and Reports & rules |

Usernames follow **firstname.lastname**. When the Admin adds a librarian, the username is made
from the name automatically (Lea Santos → `lea.santos`).

Demo students (records only): **Bob** `251-00001`, **Maria Santos** `241-00001`,
**Juan Dela Cruz** `261-00001` (overdue book, clearance **Blocked**).

Student IDs must look like `241-00001`, `251-00001` or `261-00001`: one of those three prefixes,
a dash, then 5 digits. The allowed prefixes are in `STUDENT_ID_PREFIXES` in `Library.java`.

## Lecture 6 OOP Defense Guide
1. **Class vs. Object & Encapsulation (`private` + getters/setters):** every class in `src/model/`.
2. **Constructors & `this` keyword:** every model class uses `this.field = field;`.
   `Book` and `Student` have overloaded constructors (one calls the other with `this(...)`).
3. **Inheritance (`extends`) & `super`:** `Admin` and `Librarian` extend `User` and call
   `super(userId, name, username, password)` and `super.displayInfo()`.
   `Student` does **not** extend `User` because students have no login.
4. **Method Overriding (`@Override`):** `getRole()` and `displayInfo()` in `Admin` and `Librarian`;
   `toString()` in `Book` and `Student`.
5. **Method Overloading:**
   - `User.login()` vs `User.login(String username, String password)`
   - `Admin.updateBook(lib, isbn, newTitle)` vs `Admin.updateBook(lib, isbn, newTitle, newAuthor)`
   - `Librarian.issueBook(lib, student, book)` vs `Librarian.issueBook(lib, student, book, borrowDate)`
   - `Librarian.processReturn(lib, book)` vs `Librarian.processReturn(lib, book, damageNotes, fee)`
   - `Library.searchByTitle(titleQuery)` vs `Library.searchByTitle(titleQuery, statusFilter)`
   - `Library.borrowBook(actor, student, book)` vs `Library.borrowBook(actor, student, book, borrowDate)`

## Figure 2 (Class Diagram) → Code
| Diagram class | Java file | Notes |
|---|---|---|
| User | `model/User.java` | parent class of Admin and Librarian |
| Admin | `model/Admin.java` | `addLibrarian/removeLibrarian`, `generateReport`, `backupData`, `setBorrowingRules`, book methods |
| Librarian | `model/Librarian.java` | `registerStudent`, `searchBook`, `issueBook`, `processReturn`, `trackOverdue`, `logServiceHours` |
| Student | `model/Student.java` | record only: `studentId`, `name`, `course`, `yearLevel` |
| Book | `model/Book.java` | `isAvailable()`, `updateDetails()` |
| BorrowRecord | `model/BorrowRecord.java` | `borrowDate`, `dueDate`, `returnDate`, `status`, `bookCondition`, `isOverdue()`, `markReturned()` |
| BorrowingPolicy | `model/BorrowingPolicy.java` | `loanDays`, `maxBooks`, `serviceHoursPerDay`, `updatePolicy()` |
| ClearanceHold | `model/ClearanceHold.java` | `block()`, `canUnblock()`, `unblock()` |
| ServiceSession | `model/ServiceSession.java` | `verify()` |
| DamageFee | `model/DamageFee.java` | `setAmount()`, `markPaid()` |

All the rules live in `data/Library.java` (the in-memory "database" made of `ArrayList`s).

## Figure 1 (Use Cases) → Screens (`ui/AdminUI.java`)
- *Dashboard* — counts, currently borrowed, recent activity.
- *Catalog* — Search books, Add / edit book, Remove book (only when it is not borrowed).
- *Borrowed books* — **Issue book** (student + book + borrow date; checks holds, unpaid fees, max books),
  **Return** → Inspect book condition → Collect damage fee.
- *Students* — Register student, Search student record, **View** (loans, clearance), **Edit**.
- *Clearance* — Track overdue → Block clearance, **Hours** (Assign + Log service hours), **Unblock**, damage fees (**Collect**).
- *Librarians* (Admin only) — Manage librarian accounts.
- *Reports & rules* (Admin only) — Generate reports, Set borrowing rules, Back up data (`backup` folder).

## Figure 3 (Activity Diagram) flow in the app
1. Student asks at the desk → Librarian searches the book → availability shown.
   Not available → the Librarian tells the student the book is out.
2. Librarian enters student, book and borrow date → system verifies record and holds →
   denied if blocked, unpaid fee or too many books → otherwise records the loan and due date.
3. Overdue → clearance **Blocked** (checked every time a page refreshes).
4. Student returns the book at the desk → Librarian inspects it → Damaged? → damage fee recorded.
5. Still on hold? → student renders 2+ hrs of service daily → Librarian logs hours →
   hours met → **Unblock** → loan closed, book available.

Updated diagrams: `diagrams/CSC104_Diagram_updated.pdf` (PNG copies in the same folder).
