package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class CreateClaimView extends JPanel {
    private JTextField txtFirstName, txtLastName, txtIncome;
    private JLabel lblCalculatedAmount;
    private JButton btnCalculate, btnSubmit, btnBack;

    public CreateClaimView() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(0, 102, 204));
        JLabel lblTitle = new JLabel("ยื่นคำขอรับเงินเยียวยา");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx=0; gbc.gridy=0; formPanel.add(new JLabel("ชื่อ:"), gbc);
        txtFirstName = new JTextField(20);
        txtFirstName.setEditable(false);
        txtFirstName.setBackground(new Color(240, 240, 240));
        gbc.gridx=1; formPanel.add(txtFirstName, gbc);

        gbc.gridx=0; gbc.gridy=1; formPanel.add(new JLabel("นามสกุล:"), gbc);
        txtLastName = new JTextField(20);
        txtLastName.setEditable(false);
        txtLastName.setBackground(new Color(240, 240, 240));
        gbc.gridx=1; formPanel.add(txtLastName, gbc);

        gbc.gridx=0; gbc.gridy=2; formPanel.add(new JLabel("รายได้ต่อเดือน (บาท):"), gbc);
        txtIncome = new JTextField(20);
        gbc.gridx=1; formPanel.add(txtIncome, gbc);

        // Calculate Button
        btnCalculate = new JButton("ตรวจสอบสิทธิ์และคำนวณเงิน");
        btnCalculate.setBackground(new Color(0, 123, 255));
        // btnCalculate.setForeground(Color.WHITE); <-- ลบออก
        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(btnCalculate, gbc);

        // Result Label
        lblCalculatedAmount = new JLabel("กรุณากรอกรายได้แล้วกดปุ่มคำนวณ");
        lblCalculatedAmount.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblCalculatedAmount.setForeground(Color.GRAY);
        gbc.gridy=4; 
        formPanel.add(lblCalculatedAmount, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Actions
        JPanel actionPanel = new JPanel(new FlowLayout());
        btnBack = new JButton("ย้อนกลับ");
        btnSubmit = new JButton("ยืนยันคำขอ");
        btnSubmit.setBackground(new Color(40, 167, 69));
        // btnSubmit.setForeground(Color.WHITE); <-- ลบออก
        btnSubmit.setEnabled(false);

        actionPanel.add(btnBack);
        actionPanel.add(btnSubmit);
        add(actionPanel, BorderLayout.SOUTH);
    }

    public String getFirstName() { return txtFirstName.getText(); }
    public String getLastName() { return txtLastName.getText(); }
    public String getIncome() { return txtIncome.getText(); }
    
    public void setClaimantInfo(String f, String l) {
        txtFirstName.setText(f);
        txtLastName.setText(l);
    }
    
    public void updateCalculatedAmount(double amount) {
        lblCalculatedAmount.setText(String.format("ยอดเงินที่จะได้รับ: %,.2f บาท", amount));
        lblCalculatedAmount.setForeground(new Color(0, 128, 0));
        btnSubmit.setEnabled(true);
    }
    
    public void addCalculateListener(ActionListener l) { btnCalculate.addActionListener(l); }
    public void addSubmitListener(ActionListener l) { btnSubmit.addActionListener(l); }
    public void addBackListener(ActionListener l) { btnBack.addActionListener(l); }
    
    public void clearForm() { 
        txtIncome.setText(""); 
        lblCalculatedAmount.setText("กรุณากรอกรายได้แล้วกดปุ่มคำนวณ");
        btnSubmit.setEnabled(false);
    }
}