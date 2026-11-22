package hotel.rooms;

import java.util.ArrayList;
import java.util.List;

public abstract class Room {
    private String roomNumber;
    private double price;
    private RoomStatus status = RoomStatus.AVAILABLE;
    private List<String> amenities = new ArrayList<>();

    public Room(String roomNumber,double price){
        this.roomNumber = roomNumber;
        this.price = price;
    }

    public String getRoomNumber(){
        return this.roomNumber;
    }

    public double getPrice(){
        return this.price;
    }
    public void setPrice(double price){
        this.price = price;
    }

    public RoomStatus getStatus(){
        return this.status;
    }
    public void setStatus(RoomStatus status){
        this.status = status;
    }

    public List<String> getAmenities(){
        return this.amenities;
    }
    public void setAmenities(final List<String> amenities){
        this.amenities = amenities == null ? new ArrayList<>() : amenities;
    }

    public String amenitiesText(){
        if (this.amenities.isEmpty()){
            return "-";
        }
        return String.join(", ",this.amenities);
    }

    public boolean isBookable(){
        return status != RoomStatus.OUT_OF_SERVICE;
    }

    public abstract double calculateRate();

    public abstract String getTypeName();

    public abstract int getCapacity();

    @Override
    public String toString(){
        return this.roomNumber + " " + getTypeName();
    }

}
