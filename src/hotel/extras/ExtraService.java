package hotel.extras;

import hotel.finance.Chargeable;
import hotel.finance.InvoiceLine;

public abstract class ExtraService implements Chargeable {
    private String id,name;
    private double unitPrice;
    private String unit,description;
    private int quantity = 1;

    public ExtraService(String id, String name, double unitPrice, String unit,String description){
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.unit = unit;
        this.description = description;
    }

    public String getId(){
        return this.id;
    }

    public String getName(){
        return this.name;
    }

    public double getUnitPrice(){
        return this.unitPrice;
    }

    public String getUnit(){
        return this.unit;
    }

    public String getDescription(){
        return this.description;
    }

    public int getQuantity(){
        return this.quantity;
    }
    public void setQuantity(int quantity){
        this.quantity = Math.max(1, quantity);
    }

    public abstract double calculateCharge();

    public abstract String getCategory();

    public abstract String getDetails();

    @Override
    public InvoiceLine toInvoiceLine(){
        return new InvoiceLine(this.name, this.quantity, this.unitPrice,calculateCharge());
    }

    @Override
    public String toString(){
        return this.name;
    }

}
