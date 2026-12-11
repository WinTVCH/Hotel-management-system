package hotel.extras;

import java.util.ArrayList;
import java.util.List;

public class TourPackage extends ExtraService {
    private List<TourActivity> activities = new ArrayList<>();

    public TourPackage(String id,String name, double unitPrice, String description){
        super(id,name,unitPrice, "person", description);
    }

    public List<TourActivity> getActivities(){
        return this.activities;
    }

    public void addActivity(TourActivity activity){
        this.activities.add(activity);
    }

    public int totalMinutes(){
        int minutes = 0;
        for (TourActivity activity : this.activities){
            minutes += activity.getMinutes();
        }
        return minutes;
    }

    @Override
    public double calculateCharge(){
        double perPerson = getUnitPrice();
        for (TourActivity activity : this.activities){
            perPerson += activity.getExtraCost();
        }
        return perPerson * getQuantity();
    }

    @Override
    public String getCategory(){
        return "Tours";
    }

    @Override
    public String getDetails(){
        final List<String> partners = new ArrayList<>();
        for (TourActivity activity : this.activities){
            final LocalPartner localPartner = activity.getPartner();
            String partner = "Hotel";
            if (localPartner != null){
                partner = localPartner.getName();
            }
            if (!partners.contains(partner)){
                partners.add(partner);
            }
        }
        return this.activities.size() + " activities, " + (totalMinutes() / 60.0) + " h, " + String.join(", ", partners);
    }

}
