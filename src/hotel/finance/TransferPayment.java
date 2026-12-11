package hotel.finance;

public class TransferPayment extends Payment {
    private String bankRef;

    public TransferPayment(double amount, String bankRef){
        super(amount);
        if (bankRef == null){
            this.bankRef = "";
        } else {
            this.bankRef = bankRef.trim();
        }
    }

    @Override
    public boolean processPayment(){
        if (this.bankRef.length() < 4){
            return false;
        }
        return complete();
    }

    @Override
    public String getMethod(){
        return "Transfer";
    }

    @Override
    public String getReference(){
        return this.bankRef;
    }

}
