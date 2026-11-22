package hotel.housekeeping;

public class SupplyItem {
    private String name;
    private int quantity,reorderLevel;

    public SupplyItem(String name, int quantity, int reorderLevel){
        this.name = name;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
    }

    public String getName(){
        return this.name;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public int getReorderLevel(){
        return this.reorderLevel;
    }

    public boolean use(int amount){
        if (amount > this.quantity){
            return false;
        }
        quantity -= amount;
        return true;
    }

    public void restock(int amount){
        this.quantity += amount;
    }

    public boolean isLow(){
        return this.quantity <= reorderLevel;
    }

}
