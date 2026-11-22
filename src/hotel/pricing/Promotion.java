package hotel.pricing;

public abstract class Promotion {
    private String code,description;

    public Promotion(String code, String description){
        this.code = code;
        this.description = description;
    }

    public String getCode(){
        return this.code;
    }

    public String getDescription(){
        return this.description;
    }

    public abstract double applyTo(double amount, int nights);

    public abstract String getType();

    public abstract double getValue();

    @Override
    public String toString(){
        return this.description;
    }

}
