package hotel.finance;

public class InvoiceLine {
    private String item;
    private int quantity;
    private double unitPrice,amount;

    public InvoiceLine(String item, int quantity, double unitPrice,double amount){
        this.item = item;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = amount;
    }

    public String getItem(){
        return this.item;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public double getUnitPrice(){
        return this.unitPrice;
    }

    public double getAmount(){
        return this.amount;
    }

}
