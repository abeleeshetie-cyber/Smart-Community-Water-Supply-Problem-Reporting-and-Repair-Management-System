# Smart Community Water Supply Problem Reporting and Repair Management System
Course: Object-Oriented Programming (CS 2010) - Group 2
## What it does
A Java desktop application (Swing) for a community water office.- **Residents** register, report water problems (leak, no water, low pressure) and follow
the repair. The system warns when a similar report already exists.- **The administrator** sees all problems ranked by urgency, assigns a suitable repair worker,
manages the workers and reads simple statistics.- **Repair workers** see their jobs, start a repair, add maintenance notes and mark the job resolved.- All data is saved in a SQLite database and is still there after a restart.
## How to run
1. Install Java 21 (JDK) and IntelliJ IDEA.
2. Add the library `org.xerial:sqlite-jdbc:3.36.0.3`
   (File > Project Structure > Libraries > + > From Maven).
3. Run `src/Main.java`.
4. Run `src/FullFlowTest.java` to check the whole system without windows.
## Test accounts (created on the first run)
| Role | User ID | Password |
|---|---|---|
| Resident | R001 | 1234 |
| Administrator | A001 | admin |
| Repair worker (plumber) | W001 | work |
| Repair worker (technician) | W002 | work |
## Project structure- `src/model` - User (abstract), Resident, Administrator, RepairWorker, ProblemReport,
RepairAssignment, MaintenanceRecord, enums- `src/service` - UserManager, ReportService, DuplicateDetector, PriorityCalculator,
WorkerAssigner, StatisticsService, AppContext- `src/database` - Database, DatabaseConnection, UserDAO, WorkerDAO, ReportDAO- `src/ui` - LoginFrame, DashboardFrame, ResidentPanel, AdminPanel, StatisticsPanel,
WorkerPanel, WorkersTab- `database/schema.sql` - the database tables
## Team- Abel Endalamaw Eshetie (team leader)- Bonsa Tsegaye Teklehana- Amin Mohammed Kasim- Abduba Roba Adi- Murad Abduljebar Sefan