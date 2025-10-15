@startuml LibroNova - Diagrama de Clases

' ===== DOMAIN LAYER =====
package "domain" {
    class User {
        - id: int
        - username: String
        - password: String
        - role: UserRole
        - active: boolean
        + User(id, username, password, role, active)
        + getId(): int
        + getUsername(): String
        + getPassword(): String
        + getRole(): UserRole
        + isActive(): boolean
        + setActive(boolean): void
    }

    enum UserRole {
        ADMIN
        LIBRARIAN
        MEMBER
    }

    class SessionContext <<Singleton>> {
        - instance: SessionContext {static}
        - currentUser: User
        - SessionContext()
        + getInstance(): SessionContext {static}
        + login(User): void
        + logout(): void
        + getCurrentUser(): User
        + isLoggedIn(): boolean
        + isAdmin(): boolean
        + isLibrarian(): boolean
        + isMember(): boolean
        + hasPermission(String): boolean
    }

    class Book {
        - id: int
        @startuml
        - title: String
        - author: String
        - genre: String
        - stock: int
        - availableStock: int
        + Book(...)
        + getId(): int
        + getIsbn(): String
        + getTitle(): String
        + getAuthor(): String
        + getGenre(): String
        + getStock(): int
        + getAvailableStock(): int
        + setAvailableStock(int): void
    }

    class Member {
        - id: int
        - membershipNumber: String
        - firstName: String
        - lastName: String
        - dni: String
        - phone: String
        - address: String
        - membershipDate: LocalDate
        - active: boolean
        - maxLoans: int
        + Member(...)
        + getId(): int
        + getMembershipNumber(): String
        + getFirstName(): String
        + getLastName(): String
        + getDni(): String
        + isActive(): boolean
        + getMaxLoans(): int
    }

    class Loan {
        - id: int
        - bookId: int
        - memberId: int
        - loanDate: LocalDate
        - dueDate: LocalDate
        - returnDate: LocalDate
        - status: LoanStatus
        - fine: double
        + Loan(...)
        + getId(): int
        + getBookId(): int
        + getMemberId(): int
        + getLoanDate(): LocalDate
        + getDueDate(): LocalDate
        + getReturnDate(): LocalDate
        + getStatus(): LoanStatus
        + getFine(): double
        + setStatus(LoanStatus): void
        + setReturnDate(LocalDate): void
    }

    enum LoanStatus {
        ACTIVE
        RETURNED
        OVERDUE
    }

    User --> UserRole
    SessionContext --> User
    Loan --> LoanStatus
}

' ===== SERVICE LAYER =====
package "service" {
    class AuthService {
        - userDao: UserDao
        + AuthService()
        + authenticate(username, password): User
        + logout(): void
    }

    class BookService {
        - bookDao: BookDao
        + BookService()
        + createBook(Book): Book
        + updateBook(Book): Book
        + deleteBook(int): void
        + findById(int): Book
        + findByIsbn(String): Book
        + findAll(): List<Book>
        + searchBooks(String): List<Book>
    }

    class MemberService {
        - memberDao: MemberDao
        + MemberService()
        + createMember(Member): Member
        + updateMember(Member): Member
        + deactivateMember(int): void
        + findById(int): Member
        + findByDni(String): Member
        + findAll(): List<Member>
        + searchMembers(String): List<Member>
    }

    class LoanService {
        - loanDao: LoanDao
        - bookDao: BookDao
        - memberDao: MemberDao
        + LoanService()
        + createLoan(Loan): Loan
        + returnLoan(int): Loan
        + findById(int): Loan
        + findActiveByMember(int): List<Loan>
        + findOverdueLoans(): List<Loan>
        + calculateFine(Loan): double
    }

    class ReportService {
        - loanDao: LoanDao
        - memberDao: MemberDao
        + ReportService()
        + generateOverdueReport(): String
        + generateMembershipReport(): String
        + generateLoansByPeriodReport(LocalDate, LocalDate): String
        + generateMemberLoansReport(int): String
    }
}

' ===== DAO LAYER =====
package "dao.impl" {
    interface Dao<T> {
        + save(T): T
        + update(T): T
        + delete(int): void
        + findById(int): T
        + findAll(): List<T>
    }

    class UserDao {
        + findByUsername(String): User
        + findByRole(UserRole): List<User>
    }

    class BookDao {
        + findByIsbn(String): Book
        + findByTitle(String): List<Book>
        + findByAuthor(String): List<Book>
        + search(String): List<Book>
        + updateStock(int, int): void
    }

    class MemberDao {
        + findByDni(String): Member
        + findByMembershipNumber(String): Member
        + search(String): List<Member>
        + findActive(): List<Member>
    }

    class LoanDao {
        + findByMemberId(int): List<Loan>
        + findByBookId(int): List<Loan>
        + findByStatus(LoanStatus): List<Loan>
        + findOverdueLoans(): List<Loan>
        + findByDateRange(LocalDate, LocalDate): List<Loan>
    }

    Dao <|.. UserDao
    Dao <|.. BookDao
    Dao <|.. MemberDao
    Dao <|.. LoanDao
}

' ===== CONTROLLER LAYER =====
package "controller" {
    class AuthController {
        - authService: AuthService
        - sessionContext: SessionContext
        + AuthController()
        + login(username, password): HashMap<String, String>
        + logout(): HashMap<String, String>
    }

    class BookController {
        - bookService: BookService
        + BookController()
        + createBook(isbn, title, author, genre, stock): HashMap<String, String>
        + updateBook(id, isbn, title, author, genre, stock): HashMap<String, String>
        + deleteBook(id): HashMap<String, String>
        + findById(id): HashMap<String, String>
        + findByIsbn(isbn): HashMap<String, String>
        + listAllBooks(): HashMap<String, String>
        + searchBooks(query): HashMap<String, String>
    }

    class MemberController {
        - memberService: MemberService
        + MemberController()
        + createMember(membershipNumber, firstName, lastName, dni, phone, address, maxLoans): HashMap<String, String>
        + updateMember(id, firstName, lastName, phone, address, maxLoans): HashMap<String, String>
        + deactivateMember(id): HashMap<String, String>
        + findById(id): HashMap<String, String>
        + listAllMembers(): HashMap<String, String>
        + searchMembers(query): HashMap<String, String>
    }

    class LoanController {
        - loanService: LoanService
        + LoanController()
        + createLoan(bookId, memberId, loanDays): HashMap<String, String>
        + returnLoan(loanId): HashMap<String, String>
        + findById(loanId): HashMap<String, String>
        + findLoansByMember(memberId): HashMap<String, String>
        + findOverdueLoans(): HashMap<String, String>
    }

    class ReportController {
        - reportService: ReportService
        + ReportController()
        + generateOverdueReport(): HashMap<String, String>
        + generateMembershipReport(): HashMap<String, String>
        + generateLoansByPeriodReport(startDate, endDate): HashMap<String, String>
        + generateMemberLoansReport(memberId): HashMap<String, String>
    }

    AuthController --> AuthService
    AuthController --> SessionContext
    BookController --> BookService
    MemberController --> MemberService
    LoanController --> LoanService
    ReportController --> ReportService
}

' ===== VIEW LAYER =====
package "view" {
    class MainMenu {
        - bookView: BookView
        - loanView: LoanView
        - memberView: MemberView
        - reportView: ReportView
        - loginView: LoginView
        - sessionContext: SessionContext
        + MainMenu()
        + displayMainMenu(): void
        - showMenuByRole(): void
        - showAdminMenu(userName, userRole): void
        - showLibrarianMenu(userName, userRole): void
        - showMemberMenu(userName, userRole): void
        - handleMenuChoice(choice, totalOptions): void
        - handleMemberMenuChoice(choice): void
        - showAccessDenied(): void
        - confirmExit(): void
    }

    class LoginView {
        - authController: AuthController
        + LoginView()
        + showLogin(): boolean
        + showLogout(): void
        - performLogin(username, password): boolean
    }

    class BookView {
        - bookController: BookController
        - sessionContext: SessionContext
        + BookView()
        + showBookMenu(): void
        - showFullBookMenu(): void
        - showReadOnlyBookMenu(): void
        - createBook(): void
        - updateBook(): void
        - deleteBook(): void
        - searchBooks(): void
        - listAllBooks(): void
        - checkPermission(permission): boolean
    }

    class MemberView {
        - memberController: MemberController
        - sessionContext: SessionContext
        + MemberView()
        + showMemberMenu(): void
        - createMember(): void
        - updateMember(): void
        - deactivateMember(): void
        - searchMembers(): void
        - listAllMembers(): void
    }

    class LoanView {
        - loanController: LoanController
        - sessionContext: SessionContext
        + LoanView()
        + showLoanMenu(): void
        - createLoan(): void
        - returnLoan(): void
        - findLoansByMember(): void
        - findOverdueLoans(): void
    }

    class ReportView {
        - reportController: ReportController
        - sessionContext: SessionContext
        + ReportView()
        + showReportMenu(): void
        - generateOverdueReport(): void
        - generateMembershipReport(): void
        - generateLoansByPeriodReport(): void
        - generateMemberLoansReport(): void
    }

    MainMenu --> BookView
    MainMenu --> LoanView
    MainMenu --> MemberView
    MainMenu --> ReportView
    MainMenu --> LoginView
    MainMenu --> SessionContext
    
    LoginView --> AuthController
    BookView --> BookController
    MemberView --> MemberController
    LoanView --> LoanController
    ReportView --> ReportController
}

' ===== SERVICE TO DAO RELATIONSHIPS =====
AuthService --> UserDao
BookService --> BookDao
MemberService --> MemberDao
LoanService --> LoanDao
LoanService --> BookDao
LoanService --> MemberDao
ReportService --> LoanDao
ReportService --> MemberDao

@enduml
