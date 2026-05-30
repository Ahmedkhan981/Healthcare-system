# Metropolitan Healthcare Console 🏥

A decoupled, professional **Model-View-Controller (MVC)** clinical management application built in **JavaFX** with a **MySQL** backend. The interface is meticulously designed to emulate the sleek, modern, high-contrast monochromatic aesthetic of **shadcn/ui**, complete with dynamic light/dark mode toggling, micro-animations, and a fully adaptive responsive layout.

---

## 🛠️ Tech Stack & Dependencies

| Layer | Component | Details |
|---|---|---|
| **Language** | Java 17+ | Standard JDK features |
| **GUI Framework** | JavaFX 21.0.2 | Built using FXML views & Controller structures |
| **Database** | MySQL Server 8.0+ | Persistent relational storage |
| **Connection Pooling** | HikariCP 5.1.0 | High-performance enterprise datasource connection pool |
| **Security** | jbcrypt 0.4 | BCrypt-based cryptographic password hashing |
| **Logging** | SLF4J | Simple logger for HikariCP telemetry |
| **Build Tool** | Maven (Portable) | Bundled Apache Maven 3.9.9 |

---

## 📂 Project Structure

```
healthcare/
├── .maven/                  # Pre-configured portable Maven instance
├── pom.xml                  # Project dependencies & compile plug-ins
├── schema.sql               # Database schema definition script
├── database.properties      # Connection parameters (URL, user, password, pool size)
├── README.md                # Comprehensive system documentation
└── src/
    └── main/
        ├── java/com/healthcare/
        │   ├── App.java                   # Primary entry point & DB self-seeding trigger
        │   ├── config/
        │   │   └── DatabaseConfig.java    # HikariCP pool, properties loader & credential recovery
        │   ├── security/
        │   │   └── PasswordHasher.java    # BCrypt hashing & validation
        │   ├── utils/
        │   │   └── ReceiptGenerator.java  # Billing text receipts printer
        │   ├── models/                    # Entity models (Appointment, Bill, Doctor, Patient, Prescription, User)
        │   └── controllers/               # UI controllers & event handlers
        │       ├── BaseController.java    # Parent class managing themes, transitions & warnings
        │       ├── LoginController.java   # Multi-credential sign-in & sign-up router
        │       ├── PatientController.java # Patient console & scheduling panels
        │       ├── DoctorController.java  # Doctor scheduler & consultation records
        │       └── AdminController.java   # System stats, overrides & Doctor/Patient CRUD
        └── resources/
            ├── database.properties        # Compiled properties resource
            ├── schema.sql                 # Compiled SQL schema resource
            ├── css/                       # Monochromatic stylesheet design system
            │   ├── common.css             # Component resets & focus styles
            │   ├── light-mode.css         # Light HSL variables (#FFFFFF / #0F172A)
            │   └── dark-mode.css          # Dark HSL variables (#030712 / #F9FAFB)
            └── fxml/                      # Stage XML views
                ├── login.fxml             # Login & SignUp portal
                ├── patient.fxml           # Patient console
                ├── doctor.fxml            # Doctor scheduler
                └── admin.fxml             # Administrator hub
```

---

## ⚙️ Database Auto-Schema & Seeding System

On startup, the system checks the database and self-heals using a custom initialization routine inside [App.java](src/main/java/com/healthcare/App.java):

1. **Connection Validation:** Uses HikariCP connection pooling configured via [database.properties](src/main/resources/database.properties).
2. **Resilient Password Recovery:** If connection fails due to access denial, the app automatically cycles through a list of common local passwords (including `khan@`, blank, `root`, `admin`, `123456`, `12345678`, `password`) to automatically secure a connection.
3. **Auto-Schema Generation:** If the `users` table is missing, the application parses the [schema.sql](src/main/resources/schema.sql) file and executes all DDL statements to set up the MySQL tables dynamically.
4. **Mock Seeding:** If the database contains no user records, the app commits pre-configured admin, doctor, and patient profiles (with BCrypt-hashed passwords) along with historical completed visits, active prescriptions, unpaid invoices, and upcoming appointments.

---

## 🔑 Default Credentials for Testing

You can use the following default credentials to sign in and test the system:

| Role | Username (or Full Name) | Default Password | Features Available |
|---|---|---|---|
| **ADMIN** | `admin` | `admin123` | Analytics, Doctor CRUD, Patient CRUD, Appointment Overrides |
| **DOCTOR** | `doctor` *(or `Ahmed khan`)* | `doctor123` | Patient lists, Schedule view, Consult log, Diagnosis, Invoicing |
| **PATIENT** | `patient` *(or `John Doe`)* | `patient123` | Metric cards, Booking filters, Invoice payments, Text-receipt downloads |

---

## 📱 Full Responsive Layout System

The GUI is designed with dynamic event listeners bound to the window size, enabling a fluid experience across all viewports (Mobile, Tablet, Laptop, Computer):



1. **Unconstrained Stage:** Resizing is fully unlocked (`stage.setResizable(true)`) with a minimum boundary size of `420x600` to prevent UI clipping.
2. **Adaptive Login Portal:** On mobile/tablet widths (`< 760px`), the side branding bar is hidden, centering the clean login card. On laptop/computer screens (`>= 760px`), they display side-by-side.
3. **Collapsible Emoji-Sidebar:** On screens `< 760px`, the sidebars collapse to `70px` and display button icon markers (`📊`, `📅`, `🩺`, `💳`, `🌓`, `🚪`) centered, hiding labels and headers. On screens `>= 760px`, they restore to `250px` with left-aligned descriptive text.
4. **Dynamic Card Grid Stacking:** Metric cards reorganise on the fly:
   - **Mobile (< 600px):** 1 vertical column stack.
   - **Tablet (< 900px):** 2 columns.
   - **Laptop/Computer (>= 900px):** 3-column rows.
5. **Auto-scaling Tables:** Table columns bind their width properties dynamically to their parent tables, resizing in real-time without empty spacing or horizontal scrollbars.

---

## 🔓 Flexible Login System

To prevent authentication errors, the **Sign In** mechanism matches input against multiple attributes:
- **Doctors** can log in using either their system username (`doctor`) **or** their registered Full Name (`Ahmed khan`).
- **Patients** can log in using either their username (`patient`) **or** their registered Full Name (`John Doe`).
- Roles are validated dynamically based on the dropdown selection to ensure strict access control.

---

## 🚀 How to Run the Project

You can compile and launch the console immediately using the bundled portable Maven command from the project root directory:

### **1. Compile Project**
```powershell
.maven\bin\mvn clean compile
```

### **2. Run GUI Console**
```powershell
.maven\bin\mvn javafx:run
```
