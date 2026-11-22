package hotel.extras;

public class LocalPartner {
    private String id,name,phone;
    private double commission;

    public LocalPartner(String id, String name, String phone, double commission){
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.commission = commission;
    }

    public String getId(){
        return this.id;
    }

    public String getName(){
        return this.name;
    }

    public String getPhone(){
        return this.phone;
    }

    public double getCommission(){
        return this.commission;
    }

    public double commissionOn(double amount){
        return amount * this.commission / 100.0;
    }

}
