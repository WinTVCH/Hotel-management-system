package hotel.housekeeping;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private List<SupplyItem> items = new ArrayList<>();

    public List<SupplyItem> getItems(){
        return this.items;
    }

    public void addItem(SupplyItem item){
        this.items.add(item);
    }

    public SupplyItem find(String name){
        for (SupplyItem item : this.items){
            if (item.getName().equalsIgnoreCase(name)){
                return item;
            }
        }
        return null;
    }

    public boolean use(String name, int amount){
        final SupplyItem item = find(name);
        return item != null && item.use(amount);
    }

    public List<SupplyItem> lowStock(){
        final List<SupplyItem> result = new ArrayList<>();
        for (SupplyItem item : this.items){
            if (item.isLow()){
                result.add(item);
            }
        }
        return result;
    }

}
