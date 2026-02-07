package controller;

import model.*;
import view.*;
import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimController {
    private MainFrame view;
    private ClaimRepository repository;
    private List<Claim> loadedClaims;
    
    private String currentRole = "";
    private String currentCitizenId = ""; 
    private String currentFirstName = ""; 
    private String currentLastName = "";
    private Claim tempClaim = null;

    public ClaimController(MainFrame view) {
        this.view = view;
        this.repository = new ClaimRepository();
        this.loadedClaims = new ArrayList<>();
        initListeners();
    }

    private void initListeners() {
        // --- Login Logic ---
        view.loginView.addLoginListener(e -> {
            String id = view.loginView.getCitizenId();
            String pass = view.loginView.getPassword();

            if (id.equals("admin") && pass.equals("admin")) {
                currentRole = "OFFICIAL";
                currentCitizenId = "admin";
                
                // --- เพิ่มบรรทัดนี้: Admin ไม่ต้องเห็นปุ่มยื่นคำขอ ---
                view.claimListView.setCreateButtonVisible(false); 
                
                loadData();
                refreshTable();
                view.showList();
            } 
            else if (repository.authenticate(id, pass)) {
                currentRole = "CITIZEN";
                currentCitizenId = id;
                
                // --- เพิ่มบรรทัดนี้: ชาวบ้านต้องเห็นปุ่มยื่นคำขอ ---
                view.claimListView.setCreateButtonVisible(true);

                ClaimRepository.ClaimantData user = repository.getClaimant(id);
                if (user != null) {
                    currentFirstName = user.fname;
                    currentLastName = user.lname;
                } else {
                    currentFirstName = "";
                    currentLastName = "";
                }

                loadData();
                refreshTable();
                view.showList();
            } else {
                JOptionPane.showMessageDialog(view, "เลขบัตรหรือรหัสผ่านไม่ถูกต้อง");
            }
        });

        // --- Logout ---
        view.claimListView.addLogoutListener(e -> {
            currentRole = "";
            currentCitizenId = "";
            currentFirstName = "";
            currentLastName = "";
            view.showLogin();
        });

        // --- Create Button Logic ---
        view.claimListView.addCreateButtonListener(e -> {
            view.createClaimView.clearForm();
            view.createClaimView.setClaimantInfo(currentFirstName, currentLastName);
            tempClaim = null;
            view.showCreate();
        });

        view.createClaimView.addBackListener(e -> view.showList());

        // --- Calculate Logic ---
        view.createClaimView.addCalculateListener(e -> {
           try {
               String fname = currentFirstName; 
               String lname = currentLastName;
               double income = Double.parseDouble(view.createClaimView.getIncome());

               java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
               String today = sdf.format(new java.util.Date());
               String tempId = "WAITING"; 

               if (income < 6500) {
                   tempClaim = new LowIncomeClaim(tempId, fname, lname, income, currentCitizenId, "รอตรวจสอบ", today);
               } else if (income >= 50000) {
                   tempClaim = new HighIncomeClaim(tempId, fname, lname, income, currentCitizenId, "รอตรวจสอบ", today);
               } else {
                   tempClaim = new GeneralClaim(tempId, fname, lname, income, currentCitizenId, "รอตรวจสอบ", today);
               }

               double result = tempClaim.calculateCompensation();
               view.createClaimView.updateCalculatedAmount(result);

           } catch (NumberFormatException ex) {
               JOptionPane.showMessageDialog(view, "กรุณากรอกรายได้เป็นตัวเลข");
           }
        });

        // --- Submit Logic ---
        view.createClaimView.addSubmitListener(e -> {
            if (tempClaim != null) {
                repository.saveClaimToJSON(tempClaim);
                loadData();
                refreshTable();
                JOptionPane.showMessageDialog(view, "บันทึกเรียบร้อย!");
                view.showList();
            }
        });
    }

    private void loadData() {
        loadedClaims = repository.fetchAllClaims();
    }

    private void refreshTable() {
        view.claimListView.clearTable();
        List<Object[]> rows = new ArrayList<>();
        
        for (Claim c : loadedClaims) {
            boolean show = false;
            if ("OFFICIAL".equals(currentRole)) {
                show = true;
            } else if (c.getCitizenId().equals(currentCitizenId)) {
                show = true;
            }

            if (show) {
                double amount = (c.getCompensationAmount() > 0) ? c.getCompensationAmount() : c.calculateCompensation();
                rows.add(new Object[]{
                    c.getId(),
                    c.getSubmitDate(),
                    c.getFirstName() + " " + c.getLastName(),
                    c.getType(),
                    String.format("%,.2f", c.getIncome()),
                    String.format("%,.2f", amount),
                    c.getStatus()
                });
            }
        }
        view.claimListView.setTableData(rows.toArray(new Object[0][]));
    }
}