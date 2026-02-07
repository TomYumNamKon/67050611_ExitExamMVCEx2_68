package model;

public class GeneralClaim extends Claim {
    public GeneralClaim(String id, String f, String l, double i, String cid, String status, String date) { 
    super(id, f, l, i, cid, status, date); 
    }   
    
    @Override
    public double calculateCompensation() {
        return Math.min(income, 20000.00); 
    }
    
    @Override
    public String getType() { return "ทั่วไป"; }
}