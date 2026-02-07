package model;

public class HighIncomeClaim extends Claim {
    public HighIncomeClaim(String id, String f, String l, double i, String cid, String status, String date) { 
    super(id, f, l, i, cid, status, date); 
    }   
    
    @Override
    public double calculateCompensation() {
        return Math.min(income / 5.0, 20000.00);
    }
    
    @Override
    public String getType() { return "รายได้สูง"; }
}