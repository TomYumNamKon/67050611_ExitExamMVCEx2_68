package model;

public abstract class Claim {
    protected String id;        
    protected String firstName; 
    protected String lastName;  
    protected double income;    
    protected String citizenId;   
    protected String status;
    protected String submitDate; // วันที่ยื่น
    protected double compensationAmount; 

    public Claim(String id, String f, String l, double i, String citizenId, String status, String date) {
        this.id = id;
        this.firstName = f;
        this.lastName = l;
        this.income = i;
        this.citizenId = citizenId;
        this.status = status;
        this.submitDate = date;
        this.compensationAmount = 0.0;
    }

    public abstract double calculateCompensation();
    public abstract String getType();

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; } // **สำคัญ: ต้องมี Setter นี้**
    
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public double getIncome() { return income; }
    public String getCitizenId() { return citizenId; }
    public String getStatus() { return status; }
    public String getSubmitDate() { return submitDate; }
    
    public double getCompensationAmount() { return compensationAmount; }
    public void setCompensationAmount(double amount) { this.compensationAmount = amount; }
}