package service;
import model.Administrator;
import model.ProblemType;
import model.RepairWorker;
import model.Resident;
// Test users and reports, created only the first time the program runs.
public class SampleData {
    public static void seed(AppContext ctx) {
        ctx.addUserEverywhere(new Resident("R001", "Test Resident", "0911000001", "1234", "Bole"));
        ctx.addUserEverywhere(new Administrator("A001", "Test Admin", "0911000002", "admin"));
        ctx.addUserEverywhere(new RepairWorker("W001", "Kebede", "0911000003", "work", "plumber"));
        ctx.addUserEverywhere(new RepairWorker("W002", "Almaz", "0911000004", "work", "technician"));
        ReportService reports = ctx.getReportService();
        reports.submitReport("R001", "Piassa", ProblemType.LEAKAGE, 5, 50);
        reports.submitReport("R001", "Bole", ProblemType.LOW_PRESSURE, 2, 5);
        reports.submitReport("R001", "Megenagna", ProblemType.NO_WATER, 4, 20);
    }
}