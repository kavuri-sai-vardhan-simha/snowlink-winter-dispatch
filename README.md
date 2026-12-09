# SnowLink: Winter Snow-Clearing Dispatch

**Student:** Sai Vardhan Simha Kavuri · **Course:** INFO 5100 / CSYE 6200 – Lab 10 Independent Lab (Final Project)

SnowLink is a Java Swing desktop application that connects **residents**, the city's **City Works Department** and a private **snow-removal contractor** (FrostLine Snow Services). Each winter hazard a resident reports becomes a tracked chain of work requests, from report to work order to plow crew to verified clearing. Everything is stored in **MySQL running in Docker** and accessed through **JDBC**.

![Hazard reports screen](screenshots/app/06_city_hazard_reports.png)

---

## 1. Problem statement

After a snowstorm, cities receive thousands of reports: icy sidewalks, unplowed side streets, bus stops buried under snow banks, hydrants covered by plow windrows. Many cities hire private contractors to do the clearing. That causes three problems:

1. **Reports get lost.** Residents phone in or e-mail a hazard and never hear back.
2. **City and contractor are not connected.** The city decides *what* gets cleared and in what order. The contractor owns the plows and crews that do the work. Without a shared system, work orders go out by phone or spreadsheet, and the city cannot see whether a job was done.
3. **Supplies run out during storms.** Road salt is stockpiled by the city but spread by the contractor, so every restock is another back-and-forth.

**SnowLink** gives every party a shared, auditable workflow. Each report has a status the resident can follow. The city prioritises and verifies the work. The contractor assigns crews and vehicles. Salt requests move through the same system.

## 2. The ecosystem: 2 enterprises, 4 organizations, 4 roles

| Enterprise | Why it is essential | Organizations | Roles |
|---|---|---|---|
| **City Works Department** | Owns the relationship with residents, decides priorities, pays for and **verifies** the work, controls the city's salt stockpile | Resident Services, Roads Operations | **Resident** (normal), **City Supervisor** (admin) |
| **FrostLine Snow Services** (contractor) | Owns the **plows, salters and operators** that physically clear the streets; without it no work order can be completed | Dispatch Centre, Field Crews | **Contractor Dispatcher** (admin), **Plow Operator** (normal) |

Neither enterprise can deliver the full value alone. The city cannot clear a street without the contractor's fleet, and the contractor has no work, priorities or salt without the city.

## 3. Work requests

| # | Work request | From → To | Crosses enterprises? | Life cycle |
|---|---|---|---|---|
| WR1 | **Hazard Report** | Resident → City Supervisor | (resident to city) | SUBMITTED → APPROVED / REJECTED → RESOLVED |
| WR2 | **Work Order** | City Supervisor → Contractor Dispatcher | ✅ **Yes** | SUBMITTED → ASSIGNED → IN_PROGRESS → COMPLETED → VERIFIED (or sent back: COMPLETED → ASSIGNED) |
| WR3 | **Crew Assignment** | Dispatcher → Plow Operator | (inside contractor) | ASSIGNED → IN_PROGRESS → COMPLETED |
| WR4 | **Salt Restock Request** | Contractor Dispatcher → City Supervisor | ✅ **Yes** | SUBMITTED → APPROVED / REJECTED |

The requests form a hierarchy: a report creates a work order (`parent_id`), and the work order creates a crew assignment. Events move along the chain:

- When the **operator completes** a job, the work order becomes COMPLETED and the vehicle is AVAILABLE again.
- When the **city verifies** it, the work order becomes VERIFIED and the resident's report becomes **RESOLVED**.
- If the city is **not satisfied**, it **sends the order back** with a reason: the work order and the crew job return to ASSIGNED for the same crew, and the vehicle goes back in service.

Steps that change several rows run in a single **database transaction**.

## 4. Diagrams

### Use case diagram
![Use case diagram](docs/use_case_diagram.png)

### Class diagram
![Class diagram](docs/class_diagram.png)

## 5. Features by role

| Role | Screen | What they can do (CRUD) |
|---|---|---|
| **Resident** | My Winter Hazard Reports | **Create** a report (ward, issue type, address, description), **read** its status and the city's response, **update** or **delete** (withdraw) it while it is still SUBMITTED |
| **City Supervisor** (admin) | Hazard Reports | Filter and **search** reports (address, issue type, resident or ward), set the priority, **approve** (sends a work order to the contractor) or **reject** with a reason |
| | Work Orders | Track every order and its crew and vehicle; **verify** completed work or **send it back** to the contractor with a reason; **export** the list to CSV |
| | Salt Requests | Approve or reject the contractor's salt releases |
| | Residents | Full **CRUD** on resident accounts |
| | Dashboard | Summary numbers and a bar chart of reports by ward, status, issue type or priority (data visualization); **export** the numbers to CSV |
| **Contractor Dispatcher** (admin) | Work Orders | Filter new orders, **assign** an operator and an available vehicle |
| | Fleet | Full **CRUD** on plows, salters and loaders |
| | Salt Restock | **Create / update / withdraw** salt requests to the city |
| | Plow Operators | Full **CRUD** on operator accounts |
| **Plow Operator** | My Assigned Jobs | **Start** a job and **complete** it with a completion note |
| **Every role** | Header bar | **Change password**: checks the current password, 6-40 characters, typed twice |

**Input checks and safety:**
- **Validation** for every input: masked phone field `###-###-####`, email format, username rules, date picker for dates (past dates blocked), spinner for quantities, and drop-downs for fixed choices.
- **Buttons follow the status:** a button is enabled only when its action is allowed, so for example a report cannot be approved twice.
- **Data stays consistent:** duplicate usernames, emails and plates are rejected, an account with history cannot be deleted, and a vehicle that is out on a job cannot be edited.
- **Passwords** are stored as SHA-256 hashes, and every user can change their own. All SQL uses `PreparedStatement`.

## 6. Design and OOP

| Concept | Where |
|---|---|
| **Inheritance / abstract classes** | `Enterprise` → `CityWorksEnterprise`, `ContractorEnterprise`; `Role` → 4 roles; `WorkRequest` → `FieldRequest` → `ComplaintRequest`, `WorkOrderRequest`, `CrewAssignmentRequest`; `WorkRequest` → `SaltRestockRequest` |
| **Interfaces** | `Approvable` (reports, salt requests), `Completable` (crew assignments), `ReadDao<T>` / `CrudDao<T>` (data access), `Refreshable` (tabs) |
| **Polymorphism** | `user.getRole().createWorkArea(user)` builds the right screen without any `if (role == ...)`; `RequestType.newRequest()` and `RoleType.createRole()` are factories |
| **Encapsulation** | Status changes only through methods such as `approve()` and `verify()`, which reject invalid transitions (`requireStatus`) |
| **Design patterns** | **Singleton** (`Session`), **Factory** (`Enterprise.of`, `RoleType.createRole`, `RequestType.newRequest`), **DAO** layer, **Service** layer with transactions |
| **Layers** | `model` (domain) → `dao` (JDBC) → `service` (workflow and rules) → `ui` (Swing) |

## 7. Course topics used

| Lab topic | In SnowLink |
|---|---|
| Java OOP, classes, interfaces (Labs 1–3) | Domain model and hierarchy above |
| Swing forms in the NetBeans **Design view** (Labs 2, 4) | All 16 screens have `.form` files: JFrame, JPanels, CardLayout, JTabbedPane, JTable, JComboBox, JSpinner, JDateChooser, JFormattedTextField |
| Input validation (Labs 2, 4) | `util/Validator.java`, masked fields, date picker |
| Docker (Lab 6) | MySQL 8.4 container via `docker-compose.yml` |
| JDBC + MySQL CRUD (Lab 7) | `dao` package, `DatabaseQueries.sql` |
| Data visualization (Lab 8) | Dashboard bar chart (`ui/common/BarChartPanel.java`, Java2D) |
| Unit testing | 41 JUnit 4 tests in `test/` for every work-request life cycle, the roles, validation, hashing and CSV export |
| File I/O | CSV export with `JFileChooser` and `java.nio.file` (`util/CsvWriter.java`) |
| Git / GitHub | Feature branches merged into `main` (see section 11) |

## 8. Project structure

```
SnowLink/
├── docker-compose.yml          MySQL 8.4 in Docker (port 3308)
├── DatabaseQueries.sql         Schema + CRUD queries
├── build.xml, nbproject/       NetBeans (Ant) project
├── lib/                        mysql-connector-j, jcalendar (JDateChooser), flatlaf (look and feel), junit + hamcrest (tests)
├── docs/                       Use case + class diagrams
├── screenshots/app/            Every screen of the running application
├── screenshots/workbench/      CRUD results in MySQL Workbench
└── src/
    ├── model/                  UserAccount, Ward, Vehicle
    │   ├── enterprise/         Enterprise (abstract), CityWorksEnterprise, ContractorEnterprise, Organization
    │   ├── role/               Role (abstract), RoleType, 4 role classes
    │   └── workrequest/        WorkRequest hierarchy, Approvable, Completable, RequestType, RequestStatus
    ├── dao/                    DatabaseConnector, ReadDao/CrudDao, 5 DAOs, DataSeeder
    ├── service/                Session (Singleton), AccountService, WorkflowService
    ├── util/                   PasswordUtil (SHA-256), Validator, CsvWriter
    └── ui/                     MainJFrame, LoginJPanel, ChangePasswordJPanel
        ├── resident/  city/  contractor/  operator/   (work areas, one .java + .form each)
        └── common/             Ui helpers, BarChartPanel, Refreshable, CsvExport
```

## 9. Setup and run

**Requirements:** JDK 21 or newer, Apache NetBeans, and Docker Desktop.

1. **Start MySQL in Docker** from the project folder:
   ```
   docker compose up -d
   ```
   This starts `snowlink-mysql` on **localhost:3308** (user `root`, password `snowlink_pw`).
2. **Open the project** in NetBeans with *File → Open Project* and select the `SnowLink` folder. The jars in `lib/` are already on the classpath.
3. **Run it** with **F6**. The main class is `ui.MainJFrame`. On the first run, SnowLink creates the tables and loads the demo data.
4. **Optional:** connect MySQL Workbench to `localhost:3308` and run the queries in `DatabaseQueries.sql`.
5. **Run the unit tests** with **Alt+F6** (*Test Project*). The 41 JUnit tests in `test/` do not need the database.

To start again with clean demo data, run `docker exec snowlink-mysql mysql -uroot -psnowlink_pw -e "DROP DATABASE snowlink;"` and restart the app.

### Troubleshooting

| Problem | Fix |
|---|---|
| "Could not connect to the SnowLink MySQL database" | Start Docker Desktop, then run `docker compose up -d` in the project folder and wait about 20 seconds for MySQL to start. |
| Port 3308 is already in use | Change `"3308:3306"` in `docker-compose.yml`, and run the app with `-Dsnowlink.db.url=jdbc:mysql://localhost:<port>/snowlink?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false`. |
| MySQL Workbench warns about server version 8.4 | Click **Continue Anyway**. Workbench 8.0 works with MySQL 8.4 for everything SnowLink needs. |
| Want the original demo data back | `docker exec snowlink-mysql mysql -uroot -psnowlink_pw -e "DROP DATABASE snowlink;"`, then start SnowLink again. |
| "Restricted method" warning in the console on JDK 22+ | The run configuration already passes `--enable-native-access=ALL-UNNAMED` (used by the FlatLaf look and feel). |

### Demo accounts (password `snow123`)

| Username | Role | Enterprise |
|---|---|---|
| `resident` | Resident (Liam Chen) | City Works Department |
| `supervisor` | City Supervisor **(admin)** | City Works Department |
| `dispatcher` | Contractor Dispatcher **(admin)** | FrostLine Snow Services |
| `operator` | Plow Operator (Marcus Reid) | FrostLine Snow Services |

Also available: residents `aisha` and `maria`, and operator `sofia`.

### Demo script (about 10 minutes)
1. **resident**: submit a report for an icy bus stop and watch it appear as SUBMITTED.
2. **supervisor → Hazard Reports**: set the priority to HIGH, write instructions and approve. A work order goes to FrostLine (inter-enterprise).
3. **dispatcher → Work Orders**: filter to "New", pick an operator and an available plow, and assign. The vehicle switches to IN_SERVICE.
4. **operator**: start the job, then complete it with a note. The work order becomes COMPLETED and the plow is AVAILABLE again.
5. **supervisor → Work Orders**: verify the order. The resident's report becomes RESOLVED.
6. **dispatcher → Salt Restock**: request 30 t for a depot. Then as **supervisor → Salt Requests**, approve it (inter-enterprise).
7. Show the CRUD screens (Residents, Fleet, Plow Operators) and the Dashboard.
8. **supervisor**: search the reports, send a completed work order back with a reason, export the work orders to CSV, and change the password from the header.
9. Show each change in MySQL Workbench.

## 10. Screenshots

### Application

| Screen | |
|---|---|
| Login | ![](screenshots/app/01_login.png) |
| Resident: my reports | ![](screenshots/app/02_resident_my_reports.png) |
| Resident: new report form | ![](screenshots/app/03_resident_new_report_form.png) |
| Resident: report submitted | ![](screenshots/app/04_resident_report_submitted.png) |
| Resident: report in the table | ![](screenshots/app/05_resident_report_in_table.png) |
| City: hazard reports (approve) | ![](screenshots/app/06_city_hazard_reports.png) |
| City: work order sent to contractor | ![](screenshots/app/07_city_report_approved_work_order_sent.png) |
| City: work orders | ![](screenshots/app/08_city_work_orders_completed.png) |
| City: salt requests | ![](screenshots/app/09_city_salt_requests.png) |
| City: resident accounts (CRUD) | ![](screenshots/app/10_city_residents_crud.png) |
| City: dashboard by ward | ![](screenshots/app/11_city_dashboard_by_ward.png) |
| City: dashboard by issue | ![](screenshots/app/12_city_dashboard_by_issue.png) |
| Dispatcher: incoming work orders | ![](screenshots/app/13_dispatcher_incoming_work_orders.png) |
| Dispatcher: crew assigned | ![](screenshots/app/14_dispatcher_crew_assigned.png) |
| Dispatcher: fleet (CRUD) | ![](screenshots/app/15_dispatcher_fleet_crud.png) |
| Dispatcher: salt restock request | ![](screenshots/app/16_dispatcher_salt_restock_form.png) |
| Dispatcher: plow operators (CRUD) | ![](screenshots/app/17_dispatcher_operators_crud.png) |
| Operator: my jobs | ![](screenshots/app/18_operator_my_jobs.png) |
| Operator: job completed | ![](screenshots/app/19_operator_job_completed.png) |
| City: verify completion | ![](screenshots/app/20_city_verify_completion.png) |
| City: search hazard reports | ![](screenshots/app/21_city_report_search.png) |
| City: send a work order back (reason) | ![](screenshots/app/22_city_send_back_reason.png) |
| City: work order sent back | ![](screenshots/app/23_city_work_order_sent_back.png) |
| City: order back to ASSIGNED with the note | ![](screenshots/app/24_city_work_order_reassigned.png) |
| City: export work orders to CSV | ![](screenshots/app/25_city_work_orders_export_csv.png) |
| City: work orders exported | ![](screenshots/app/26_city_work_orders_exported.png) |
| City: dashboard exported | ![](screenshots/app/27_city_dashboard_exported.png) |
| Any role: change password | ![](screenshots/app/28_change_password.png) |
| Operator: job sent back by the city | ![](screenshots/app/29_operator_job_sent_back.png) |

### CRUD in MySQL Workbench

Each step was done in SnowLink, then the change was checked with a query in MySQL Workbench (queries in [`docs/workbench_crud_queries.sql`](docs/workbench_crud_queries.sql)).

| CRUD | What changed in the database | |
|---|---|---|
| **Read** | All demo accounts in `user_account` (schema tables on the left) | ![](screenshots/workbench/01_read_user_accounts.png) |
| **Create** | Resident's new hazard report #19 inserted as SUBMITTED | ![](screenshots/workbench/02_create_hazard_report.png) |
| **Update + Create** | Supervisor approved #19: it became APPROVED and work order #20 was inserted for the contractor | ![](screenshots/workbench/03_update_report_approved_work_order_created.png) |
| **Update + Create** | Dispatcher assigned the crew: crew assignment #21 inserted, work order ASSIGNED, plow FL-102 IN_SERVICE | ![](screenshots/workbench/04_update_crew_assigned_vehicle_in_service.png) |
| **Update** | Operator completed the job and the city verified it: job COMPLETED, order VERIFIED, report RESOLVED | ![](screenshots/workbench/05_update_job_completed_report_resolved.png) |
| **Create** | Dispatcher added vehicle FL-104 | ![](screenshots/workbench/06_create_vehicle.png) |
| **Update** | FL-104 set to MAINTENANCE | ![](screenshots/workbench/07_update_vehicle_maintenance.png) |
| **Delete** | FL-104 removed from the fleet | ![](screenshots/workbench/08_delete_vehicle.png) |
| **Delete** | Resident withdrew report #7 (it no longer appears) | ![](screenshots/workbench/09_delete_report_withdrawn.png) |
| **Read** | Salt restock requests from the contractor and the city's decisions | ![](screenshots/workbench/10_read_salt_restock_requests.png) |

## 11. Git workflow

Development was split into feature branches, each merged into `main` with a merge commit:

`feature/project-setup` · `feature/domain-model` · `feature/database-layer` · `feature/services` · `feature/login-ui` · `feature/resident-ui` · `feature/city-supervisor-ui` · `feature/dashboard` · `feature/contractor-ui` · `feature/operator-ui` · `docs/diagrams` · `docs/screenshots` · `docs/readme`
