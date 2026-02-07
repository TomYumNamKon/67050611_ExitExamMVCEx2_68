package model;

import java.io.*;
import java.util.*;

public class ClaimRepository {
    
    // Class สำหรับพักข้อมูลคน (Claimant)
    public static class ClaimantData {
        public String citizenId, password, fname, lname;
        public double income;
    }

    // --- 1. ฟังก์ชันสร้าง ID ใหม่ (แก้ใหม่ให้เสถียร) ---
    // ใช้วิธีโหลดข้อมูลเก่ามาดู ID สูงสุด แล้ว +1 (ชัวร์กว่าการอ่านไฟล์ดิบ)
    public String generateNewId() {
        List<Claim> allClaims = fetchAllClaims(); // โหลดที่มีอยู่ทั้งหมด
        long maxId = 10000000; // ค่าเริ่มต้น
        
        for (Claim c : allClaims) {
            try {
                long currentId = Long.parseLong(c.getId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                // ข้ามถ้า ID ไม่ใช่ตัวเลข
            }
        }
        return String.valueOf(maxId + 1);
    }

    // --- 2. ฟังก์ชันบันทึก (แก้ให้ Compensations ใช้ ID เดียวกับ Claim) ---
    public void saveClaimToJSON(Claim c) {
        // สร้าง ID ใหม่ แล้วยัดใส่ Object เลย
        String newId = generateNewId();
        c.setId(newId); 

        File f = new File("database.json");
        if (!f.exists()) return;

        try {
            // อ่านไฟล์เดิมทั้งหมดมาเก็บใน String
            StringBuilder sb = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
            br.close();
            
            String jsonContent = sb.toString();

            // --- A. เตรียม String ที่จะแทรก ---
            // 1. ส่วน Claims
            String newClaimEntry = String.format(
                "    { \"claim_id\": \"%s\", \"claimant_id\": \"%s\", \"submit_date\": \"%s\", \"status\": \"%s\" }",
                c.getId(), c.getCitizenId(), c.getSubmitDate(), c.getStatus()
            );

            // 2. ส่วน Compensations (ใช้ c.getId() ตัวเดียวกันเป๊ะ!)
            double amount = c.calculateCompensation();
            String newCompEntry = "";
            if (amount > 0) {
                newCompEntry = String.format(
                    "    { \"claim_id\": \"%s\", \"amount\": %.2f }",
                    c.getId(), amount
                );
            }

            // --- B. แทรก String ลงใน JSON ---
            // แทรก Claims
            int claimsKeyIndex = jsonContent.indexOf("\"claims\"");
            int claimsEndIndex = jsonContent.indexOf("]", claimsKeyIndex);
            jsonContent = insertIntoJsonArray(jsonContent, claimsEndIndex, newClaimEntry);

            // แทรก Compensations (ถ้ามีเงิน)
            if (!newCompEntry.isEmpty()) {
                int compKeyIndex = jsonContent.indexOf("\"compensations\"");
                int compEndIndex = jsonContent.indexOf("]", compKeyIndex);
                // หาตำแหน่ง ] ของ compensations ใหม่ เพราะความยาว string เปลี่ยนแล้ว
                jsonContent = insertIntoJsonArray(jsonContent, compEndIndex, newCompEntry);
            }

            // --- C. เขียนทับไฟล์ ---
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            bw.write(jsonContent);
            bw.close();
            System.out.println("Saved Claim ID: " + c.getId());

        } catch (Exception e) { 
            e.printStackTrace(); 
        }
    }

    // Helper: แทรกข้อความใน Array JSON (จัดการเรื่องลูกน้ำ , ให้)
    private String insertIntoJsonArray(String json, int closeBracketIndex, String newEntry) {
        String part1 = json.substring(0, closeBracketIndex);
        String part2 = json.substring(closeBracketIndex);
        
        // เช็คตัวอักษรก่อนหน้าวงเล็บปิด ]
        // ถ้าเป็น [ แสดงว่า array ว่าง ไม่ต้องใส่ลูกน้ำนำหน้า
        // ถ้าไม่ใช่ แสดงว่ามีข้อมูลอยู่แล้ว ต้องใส่ , นำหน้า
        if (part1.trim().endsWith("[")) {
            newEntry = "\n" + newEntry;
        } else {
            newEntry = ",\n" + newEntry;
        }
        return part1 + newEntry + "\n  " + part2;
    }

    // --- 3. ฟังก์ชัน Load (เหมือนเดิม) ---
    public List<Claim> fetchAllClaims() {
        List<Claim> claimsList = new ArrayList<>();
        File f = new File("database.json");
        if (!f.exists()) return claimsList;

        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;
            while ((line = br.readLine()) != null) sb.append(line.trim());
            br.close();
            String json = sb.toString();

            // Parse Claimants
            Map<String, ClaimantData> peopleMap = new HashMap<>();
            String[] claimantItems = extractArray(json, "claimants");
            for (String item : claimantItems) {
                Map<String, String> fields = parseFields(item);
                ClaimantData p = new ClaimantData();
                p.citizenId = fields.get("citizen_id");
                p.password = fields.get("password");
                p.fname = fields.get("first_name");
                p.lname = fields.get("last_name");
                p.income = Double.parseDouble(fields.getOrDefault("income", "0"));
                peopleMap.put(p.citizenId, p);
            }

            // Parse Compensations
            Map<String, Double> compMap = new HashMap<>();
            String[] compItems = extractArray(json, "compensations");
            for (String item : compItems) {
                Map<String, String> fields = parseFields(item);
                if(fields.containsKey("claim_id") && fields.containsKey("amount")) {
                    compMap.put(fields.get("claim_id"), Double.parseDouble(fields.get("amount")));
                }
            }

            // Parse Claims
            String[] claimItems = extractArray(json, "claims");
            for (String item : claimItems) {
                Map<String, String> fields = parseFields(item);
                String claimId = fields.get("claim_id");
                String claimantId = fields.get("claimant_id");
                String status = fields.get("status");
                String date = fields.get("submit_date");

                ClaimantData person = peopleMap.get(claimantId);
                if (person != null) {
                    Claim c;
                    if (person.income < 6500) {
                        c = new LowIncomeClaim(claimId, person.fname, person.lname, person.income, person.citizenId, status, date);
                    } else if (person.income >= 50000) {
                        c = new HighIncomeClaim(claimId, person.fname, person.lname, person.income, person.citizenId, status, date);
                    } else {
                        c = new GeneralClaim(claimId, person.fname, person.lname, person.income, person.citizenId, status, date);
                    }
                    
                    if (compMap.containsKey(claimId)) {
                        c.setCompensationAmount(compMap.get(claimId));
                    }
                    claimsList.add(c);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return claimsList;
    }

    public boolean authenticate(String citizenId, String password) {
        File f = new File("database.json");
        if(!f.exists()) return false;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
             StringBuilder sb = new StringBuilder();
             String line;
             while ((line = br.readLine()) != null) sb.append(line.trim());
             String[] claimantItems = extractArray(sb.toString(), "claimants");
             for (String item : claimantItems) {
                 Map<String, String> fields = parseFields(item);
                 if (fields.get("citizen_id") != null && 
                     fields.get("citizen_id").equals(citizenId) && 
                     fields.get("password").equals(password)) {
                     return true;
                 }
             }
        } catch(Exception e){}
        return false;
    }

    // Parsers
    private String[] extractArray(String json, String key) {
        int start = json.indexOf("\"" + key + "\":");
        if (start == -1) return new String[0];
        start = json.indexOf("[", start) + 1;
        int end = json.indexOf("]", start);
        if (end == -1) return new String[0];
        return json.substring(start, end).split("},");
    }

    private Map<String, String> parseFields(String item) {
        Map<String, String> map = new HashMap<>();
        item = item.replace("{", "").replace("}", "").replace("\"", "");
        String[] pairs = item.split(",");
        for (String pair : pairs) {
            String[] kv = pair.split(":");
            if (kv.length >= 2) map.put(kv[0].trim(), kv[1].trim());
        }
        return map;
    }
    public ClaimantData getClaimant(String citizenId) {
        File f = new File("database.json");
        if (!f.exists()) return null;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line.trim());
            
            String[] claimantItems = extractArray(sb.toString(), "claimants");
            for (String item : claimantItems) {
                Map<String, String> fields = parseFields(item);
                if (fields.get("citizen_id") != null && fields.get("citizen_id").equals(citizenId)) {
                    ClaimantData p = new ClaimantData();
                    p.citizenId = fields.get("citizen_id");
                    p.fname = fields.get("first_name");
                    p.lname = fields.get("last_name");
                    p.income = Double.parseDouble(fields.getOrDefault("income", "0"));
                    return p;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
}