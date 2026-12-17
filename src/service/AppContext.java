package service;
import database.Database;
import model.ProblemReport;
import model.RepairWorker;
import model.Resident;
import model.User;
// Holds the objects the whole program shares, so every screen sees the same data.
public class AppContext {
    private final UserManager userManager = new UserManager();
    private final ReportService reportService = new ReportService();
    private final PriorityCalculator priorityCalculator = new PriorityCalculator();
    private final WorkerAssigner workerAssigner = new WorkerAssigner();
    private final StatisticsService statisticsService = new StatisticsService();
    private final Database database;          // null = no saving (used in tests)
    public AppContext(Database database) {
        this.database = database;
    }
    // Normal start: open the database, load saved data, or create sample data the first time.
    public static AppContext create() {
        AppContext ctx = new AppContext(new Database());
        ctx.loadFromDatabase();
        if (ctx.userManager.getAllUsers().isEmpty()) {
            SampleData.seed(ctx);
            ctx.save();
        }
        return ctx;
    }
    // For tests: nothing is saved.
    public static AppContext createInMemory() {
        AppContext ctx = new AppContext(null);
        SampleData.seed(ctx);
        return ctx;
    }
    // For tests with a chosen database file.
    public static AppContext createWith(Database database) {
        AppContext ctx = new AppContext(database);
        ctx.loadFromDatabase();
        return ctx;
    }
    private void loadFromDatabase() {
        if (database == null || !database.isAvailable()) {
            return;
        }
        for (User u : database.loadUsers()) {
            addUserEverywhere(u);
        }
        for (ProblemReport r : database.loadReports()) {
            reportService.addReport(r);
        }
    }
    // A worker must be known by both UserManager (login) and WorkerAssigner (jobs).
    public boolean addUserEverywhere(User user) {
        boolean added = userManager.addUser(user);
        if (added && user instanceof RepairWorker) {
            workerAssigner.addWorker((RepairWorker) user);
        }
        return added;
    }
    public Resident registerResident(String name, String phone, String password, String address) {
        return userManager.registerResident(name, phone, password, address);
    }
    public RepairWorker registerWorker(String name, String phone, String password, String trade) {
        RepairWorker worker = userManager.registerWorker(name, phone, password, trade);
        workerAssigner.addWorker(worker);
        return worker;
    }
    // Call this after every change.
    public synchronized void save() {
        if (database != null && database.isAvailable()) {
            database.saveAll(userManager.getAllUsers(), reportService.getAllReports());
        }
    }
    public boolean isSaving() {
        return database != null && database.isAvailable();
    }
    public UserManager getUserManager() { return userManager; }
    public ReportService getReportService() { return reportService; }
    public PriorityCalculator getPriorityCalculator() { return priorityCalculator; }
    public WorkerAssigner getWorkerAssigner() { return workerAssigner; }
    public StatisticsService getStatisticsService() { return statisticsService; }
}