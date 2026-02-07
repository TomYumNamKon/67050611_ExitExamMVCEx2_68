import controller.ClaimController;
import view.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame view = new MainFrame();
            new ClaimController(view);
            view.setVisible(true);
        });
    }
}