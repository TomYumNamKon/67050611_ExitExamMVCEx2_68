package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class LoginView extends JPanel {
    private JTextField txtCitizenId;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginView() {
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 248, 255));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("ระบบเยียวยาประชาชน");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblTitle.setForeground(new Color(0, 102, 204));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblTitle, gbc);

        // Citizen ID
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        card.add(new JLabel("เลขบัตรประชาชน:"), gbc);
        txtCitizenId = new JTextField(15);
        txtCitizenId.setFont(new Font("Tahoma", Font.PLAIN, 14));
        gbc.gridx = 1;
        card.add(txtCitizenId, gbc);

        // Password
        gbc.gridy = 2; gbc.gridx = 0;
        card.add(new JLabel("รหัสผ่าน:"), gbc);
        txtPassword = new JPasswordField(15);
        gbc.gridx = 1;
        card.add(txtPassword, gbc);

        // Button
        btnLogin = new JButton("เข้าสู่ระบบ");
        btnLogin.setBackground(new Color(0, 123, 255));
        // btnLogin.setForeground(Color.WHITE); <-- ลบอันนี้ออก เพื่อให้ตัวหนังสือเป็นสีดำ (อ่านง่ายชัวร์)
        btnLogin.setFont(new Font("Tahoma", Font.BOLD, 14));
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        card.add(btnLogin, gbc);

        // Hint
        JLabel lblHint = new JLabel("<html><center>Admin: admin / admin<br>User: 1100700000001 / 123</center></html>");
        lblHint.setForeground(Color.GRAY);
        lblHint.setFont(new Font("Tahoma", Font.PLAIN, 12));
        gbc.gridy = 4;
        card.add(lblHint, gbc);

        add(card);
    }

    public String getCitizenId() { return txtCitizenId.getText(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    public void addLoginListener(ActionListener l) { btnLogin.addActionListener(l); }
}