# Citizen Reporting App — Documentation Outline

## 1. Project Topic Description
The **Citizen Reporting App** is a native Android mobile application (Java + XML + SQLite) built using the **MVC (Model-View-Controller)** architecture with a dedicated **DAO (Data Access Object)** persistence layer. It enables citizens to report local municipal incidents (such as road damage, broken streetlights, garbage overflow, and water leaks) with photographic evidence and GPS/manual location data, and to track resolution progress in real time. Municipal administrators can review all incoming reports, filter by status, update resolution statuses with official notes (triggering local Android notifications), and remove spam or duplicate entries.

---

## 2. Actors (List of Users)
1. **Citizen (Standard User):**
   - Registers a new account or logs in using existing credentials.
   - Submits incident reports with title, category, description, photo (Camera or Gallery), and location (GPS or manual address).
   - Views personal report history and tracks status (`Pending`, `In Progress`, `Resolved`, `Rejected`).
   - Views report details, opens the location on a map, shares a report summary, or calls the municipal hotline.
2. **Administrator (Municipal Staff):**
   - Logs in with privileged admin credentials.
   - Views all citizen reports across the city and filters them by status.
   - Opens any report to update its status, attach an official municipal note, and trigger a local notification.
   - Deletes spam or duplicate reports.

---

## 3. Use-Case Specifications

| ID | Use Case | Primary Actor | Preconditions | Main Flow | Postconditions |
|---|---|---|---|---|---|
| UC-01 | Authenticate / Register | Citizen, Admin | App launched | User enters email/password (or registers as Citizen). `UserDAO` validates against `users` table; `SessionManager` stores session. | User redirected to `CitizenHomeActivity` or `AdminDashboardActivity`. |
| UC-02 | Submit Incident Report | Citizen | Logged in as Citizen | Citizen fills title, category, description, attaches Camera/Gallery photo, captures GPS/address, and submits. `ReportDAO.insertReport()` saves to SQLite. | Report saved as `Pending`; `NotificationHelper` displays submission notification; `CitizenHomeActivity` refreshes via `onActivityResult`. |
| UC-03 | Track My Reports | Citizen | Logged in as Citizen | `CitizenHomeActivity` fetches user's reports via `ReportDAO.fetchReportsByUserCursor()` and binds them with `ReportCursorAdapter`. | List displays reports with color-coded status badges. |
| UC-04 | Inspect & Act on Report | Citizen, Admin | Report selected | `ReportDetailActivity` displays photo, metadata, and actions: View on Map (`ACTION_VIEW`), Share (`ACTION_SEND`), Call Hotline (`ACTION_CALL`/`ACTION_DIAL`). | External app launched safely after `resolveActivity()` check. |
| UC-05 | Manage & Update Report Status | Admin | Logged in as Admin | Admin filters reports by status, opens a report, selects new status + note, and saves via `ReportDAO.updateReportStatus()`. | Status updated in SQLite; local notification dispatched; `AdminDashboardActivity` refreshes. |
| UC-06 | Delete Spam Report | Admin | Logged in as Admin | Admin taps Delete on a report and confirms the `AlertDialog`. `ReportDAO.deleteReport()` removes the row. | Report removed from SQLite and dashboard list. |

---

## 4. Class Diagram (MVC + DAO)

```mermaid
classDiagram
    class User {
        -long id
        -String fullName
        -String email
        -String password
        -String role
        -String phone
        +isAdmin() boolean
    }

    class Report {
        -long id
        -long userId
        -String title
        -String category
        -String description
        -String photoUri
        -double latitude
        -double longitude
        -String address
        -String status
        -String adminNote
        -String createdAt
    }

    class DatabaseHelper {
        +onCreate(SQLiteDatabase)
        +onUpgrade(SQLiteDatabase, int, int)
        -seedInitialData(SQLiteDatabase)
    }

    class UserDAO {
        +open() UserDAO
        +close() void
        +insertUser(User) long
        +authenticate(String, String) User
        +emailExists(String) boolean
    }

    class ReportDAO {
        +open() ReportDAO
        +close() void
        +insertReport(Report) long
        +updateReportStatus(long, String, String) int
        +deleteReport(long) int
        +getReportById(long) Report
        +fetchReportsByUserCursor(long) Cursor
        +fetchAllReportsCursor(String) Cursor
    }

    class SessionManager {
        +createSession(User) void
        +isLoggedIn() boolean
        +isAdmin() boolean
        +clearSession() void
    }

    class NotificationHelper {
        +notifyReportSubmitted(long, String) void
        +notifyStatusUpdated(long, String, String) void
    }

    class ReportCursorAdapter {
        +bindView(View, Context, Cursor) void
    }

    class LoginClickListener {
        +onClick(View) void
    }

    class LoginActivity
    class RegisterActivity
    class CitizenHomeActivity
    class CreateReportActivity
    class AdminDashboardActivity
    class ReportDetailActivity
    class AboutAppActivity
    class StatusSyncService

    UserDAO --> DatabaseHelper
    ReportDAO --> DatabaseHelper
    UserDAO ..> User
    ReportDAO ..> Report
    LoginActivity --> LoginClickListener
    LoginActivity --> UserDAO
    LoginActivity --> SessionManager
    RegisterActivity --> UserDAO
    CitizenHomeActivity --> ReportDAO
    CitizenHomeActivity --> ReportCursorAdapter
    CitizenHomeActivity --> StatusSyncService
    CreateReportActivity --> ReportDAO
    CreateReportActivity --> NotificationHelper
    AdminDashboardActivity --> ReportDAO
    AdminDashboardActivity --> ReportCursorAdapter
    ReportDetailActivity --> ReportDAO
    ReportDetailActivity --> NotificationHelper
```

---

## 5. Database Design Diagram (Entity-Association Model)

```mermaid
erDiagram
    USERS {
        INTEGER _id PK
        TEXT full_name
        TEXT email UK
        TEXT password
        TEXT role
        TEXT phone
    }

    REPORTS {
        INTEGER _id PK
        INTEGER user_id FK
        TEXT title
        TEXT category
        TEXT description
        TEXT photo_uri
        REAL latitude
        REAL longitude
        TEXT address
        TEXT status
        TEXT admin_note
        TEXT created_at
    }

    USERS ||--o{ REPORTS : "submits (1 to N)"
```
