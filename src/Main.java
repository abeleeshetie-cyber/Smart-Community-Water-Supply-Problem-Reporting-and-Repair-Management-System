import service.AppContext;
import ui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look is fine too
        }
        AppContext ctx = AppContext.create();      // opens the database or creates sample data
        if (!ctx.isSaving()) {
            System.out.println("Running WITHOUT saving (SQLite library not found).");
        }
        SwingUtilities.invokeLater(() -> new LoginFrame(ctx).setVisible(true));
    }
}