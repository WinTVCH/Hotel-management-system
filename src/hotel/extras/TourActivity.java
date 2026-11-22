package hotel.extras;

public class TourActivity {
    private String id,name;
    private int minutes;
    private double extraCost;
    private LocalPartner partner;

    public TourActivity(String id,String name, int minutes,double extraCost, LocalPartner partner){
        this.id = id;
        this.name = name;
        this.minutes = minutes;
        this.extraCost = extraCost;
        this.partner = partner;
    }

    public String getId(){
        return this.id;
    }

    public String getName(){
        return this.name;
    }

    public int getMinutes(){
        return this.minutes;
    }

    public double getExtraCost(){
        return this.extraCost;
    }

    public LocalPartner getPartner(){
        return this.partner;
    }

}
