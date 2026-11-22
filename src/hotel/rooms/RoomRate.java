package hotel.rooms;

import java.time.LocalDate;

public class RoomRate {
    private String name,roomType;
    private LocalDate from,to;
    private double percent;

    public RoomRate(String name,String roomType, LocalDate from, LocalDate to, double percent){
        this.name = name;
        this.roomType = roomType;
        this.from = from;
        this.to = to;
        this.percent = percent;
    }

    public String getName(){
        return this.name;
    }

    public String getRoomType(){
        return this.roomType;
    }

    public LocalDate getFrom(){
        return this.from;
    }

    public LocalDate getTo(){
        return this.to;
    }

    public double getPercent(){
        return this.percent;
    }

    public boolean appliesTo(Room room, LocalDate night){
        final boolean typeMatches = this.roomType.equals("All") || this.roomType.equals(room.getTypeName());
        return typeMatches && !night.isBefore(this.from) && !night.isAfter(this.to);
    }

    public double apply(double nightly){
        return nightly * (1 + this.percent / 100.0);
    }

}
