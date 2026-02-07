package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;

public class ClaimListView extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnGoToCreate;
    private JButton btnLogout;

    public ClaimListView() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 51, 102));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("รายการคำขอเยียวยา");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        btnLogout = new JButton("ออกจากระบบ");
        btnLogout.setBackground(new Color(220, 53, 69));
        // btnLogout.setForeground(Color.WHITE); 
        headerPanel.add(btnLogout, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"ID", "วันที่ยื่น", "ชื่อ-นามสกุล", "ประเภท", "รายได้", "เงินที่ได้รับ", "สถานะ"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Tahoma", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 14));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(Color.WHITE);
        btnGoToCreate = new JButton("+ ยื่นคำขอใหม่");
        btnGoToCreate.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnGoToCreate.setBackground(new Color(40, 167, 69));
        // btnGoToCreate.setForeground(Color.WHITE);
        btnGoToCreate.setPreferredSize(new Dimension(150, 40));
        
        footerPanel.add(btnGoToCreate);
        add(footerPanel, BorderLayout.SOUTH);
    }

    public void setTableData(Object[][] data) {
        tableModel.setRowCount(0);
        for (Object[] row : data) tableModel.addRow(row);
    }

    public void clearTable() { tableModel.setRowCount(0); }
    public void addCreateButtonListener(ActionListener l) { btnGoToCreate.addActionListener(l); }
    public void addLogoutListener(ActionListener l) { btnLogout.addActionListener(l); }

    // --- เพิ่มฟังก์ชันนี้ครับ: เพื่อสั่งซ่อน/แสดงปุ่มยื่นคำขอ ---
    public void setCreateButtonVisible(boolean visible) {
        btnGoToCreate.setVisible(visible);
    }
}