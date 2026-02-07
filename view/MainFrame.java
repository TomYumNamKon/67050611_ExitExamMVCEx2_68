package view;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    public LoginView loginView;
    public ClaimListView claimListView;
    public CreateClaimView createClaimView;

    public MainFrame() {
        // --- ส่วนที่ 1: บังคับใช้ Font Tahoma (รองรับไทย) ทั้งระบบ ---
        // ต้องเรียกใช้ก่อนสร้างหน้าจออื่นๆ
        setUIFont(new javax.swing.plaf.FontUIResource("Tahoma", Font.PLAIN, 14));
        // -------------------------------------------------------

        setTitle("ระบบบริหารจัดการเงินเยียวยา (Government Compensation System)");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // พยายามใช้ Theme ของระบบ (Windows/Mac)
        try { 
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            // เรียก setUIFont อีกรอบกัน Theme มันล้างค่า
            setUIFont(new javax.swing.plaf.FontUIResource("Tahoma", Font.PLAIN, 14));
        } catch (Exception e) {}

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // สร้างหน้าจอต่างๆ
        loginView = new LoginView();
        claimListView = new ClaimListView();
        createClaimView = new CreateClaimView();

        mainPanel.add(loginView, "LOGIN");
        mainPanel.add(claimListView, "LIST");
        mainPanel.add(createClaimView, "CREATE");

        add(mainPanel);
    }

    public void showLogin() { cardLayout.show(mainPanel, "LOGIN"); }
    public void showList() { cardLayout.show(mainPanel, "LIST"); }
    public void showCreate() { cardLayout.show(mainPanel, "CREATE"); }

    // --- ส่วนที่ 2: ฟังก์ชันสำหรับวนลูปแก้ Font ทุกอย่างใน UIManager ---
    public static void setUIFont(javax.swing.plaf.FontUIResource f) {
        java.util.Enumeration keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) {
                UIManager.put(key, f);
            }
        }
    }
}