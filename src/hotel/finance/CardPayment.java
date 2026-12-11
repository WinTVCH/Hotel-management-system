package hotel.finance;

public class CardPayment extends Payment {
    private String last4;

    public CardPayment(double amount, String last4){
        super(amount);
        if (last4 == null){
            this.last4 = "";
        } else {
            this.last4 = last4.trim();
        }
    }

    @Override
    public boolean processPayment(){
        if (!this.last4.matches("\\d{4}")){
            return false;
        }
        return complete();
    }

    @Override
    public String getMethod(){
        return "Card";
    }

    @Override
    public String getReference(){
        return this.last4;
    }

}
