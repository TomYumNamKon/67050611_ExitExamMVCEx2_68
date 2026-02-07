package model;

public class LowIncomeClaim extends Claim {
    public LowIncomeClaim(String id, String f, String l, double i, String cid, String status, String date) { 
    super(id, f, l, i, cid, status, date); 
    }
    
    @Override
    public double calculateCompensation() {
        return 6500.00; 
    }
    
    @Override
    public String getType() { return "รายได้น้อย"; }
}