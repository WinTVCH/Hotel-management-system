package hotel.bookings;

import hotel.finance.Payment;
import hotel.people.Guest;
import hotel.pricing.Promotion;
import hotel.rooms.Room;
import hotel.rooms.RoomRate;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Booking {
    private String code;
    private Guest guest;
    private List<Room> rooms = new ArrayList<>();
    private LocalDate checkIn,checkOut;
    private BookingStatus status = BookingStatus.CONFIRMED;
    private boolean deleted;
    private BookingChannel channel;
    private Promotion promotion;
    private String requests = "";
    private Payment deposit;
    private List<RoomRate> rates = new ArrayList<>();

    public Booking(String code, Guest guest,LocalDate checkIn,LocalDate checkOut, BookingChannel channel){
        this.code = code;
        this.guest = guest;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.channel = channel;
    }

    public String getCode(){
        return this.code;
    }

    public Guest getGuest(){
        return this.guest;
    }

    public List<Room> getRooms(){
        return this.rooms;
    }

    public void addRoom(Room room){
        this.rooms.add(room);
    }

    public LocalDate getCheckIn(){
        return this.checkIn;
    }

    public LocalDate getCheckOut(){
        return this.checkOut;
    }

    public BookingStatus getStatus(){
        return this.status;
    }
    public void setStatus(BookingStatus status){
        this.status = status;
    }

    public boolean isDeleted(){
        return this.deleted;
    }

    public void setDeleted(boolean deleted){
        this.deleted = deleted;
    }

    public BookingChannel getChannel(){
        return this.channel;
    }

    public Promotion getPromotion(){
        return this.promotion;
    }
    public void setPromotion(Promotion promotion){
        this.promotion = promotion;
    }

    public String getRequests(){
        return this.requests;
    }
    public void setRequests(String requests){
        if (requests == null){
            this.requests = "";
        } else {
            this.requests = requests;
        }
    }

    public Payment getDeposit(){
        return this.deposit;
    }
    public void setDeposit(Payment deposit){
        this.deposit = deposit;
    }

    public void setRates(List<RoomRate> rates){
        this.rates = rates;
    }

    public int nights(){
        return (int) ChronoUnit.DAYS.between(this.checkIn, this.checkOut);
    }

    public double nightlyRate(Room room, LocalDate night){
        double nightly = room.calculateRate();
        for (RoomRate rate : this.rates){
            if (rate.appliesTo(room, night)){
                nightly = rate.apply(nightly);
            }
        }
        return nightly;
    }

    public double roomSubtotal(Room room){
        double sum = 0;
        for (LocalDate night = this.checkIn; night.isBefore(this.checkOut); night = night.plusDays(1)){
            sum += nightlyRate(room, night);
        }
        return sum;
    }

    public double subtotal(){
        double sum = 0;
        for (Room room : this.rooms){
            sum += roomSubtotal(room);
        }
        return sum;
    }

    public double totalPrice(){
        double total = subtotal();
        if (this.promotion != null){
            total = this.promotion.applyTo(total,nights());
        }
        return Math.max(0,total);
    }

    public double discount(){
        return subtotal() - totalPrice();
    }

    public boolean overlaps(LocalDate from, LocalDate to){
        return this.checkIn.isBefore(to) && from.isBefore(checkOut);
    }

    public boolean isActive(){
        return this.status == BookingStatus.CONFIRMED || this.status == BookingStatus.CHECKED_IN;
    }

    public boolean canCheckIn(LocalDate today){
        return this.status == BookingStatus.CONFIRMED && !today.isBefore(this.checkIn) && today.isBefore(this.checkOut);
    }

    public boolean canCheckOut(){
        return this.status == BookingStatus.CHECKED_IN;
    }

    public boolean canCancel(LocalDate today){
        return this.status == BookingStatus.CONFIRMED && today.isBefore(this.checkOut);
    }

    public String getRoomNumbers(){
        final List<String> numbers = new ArrayList<>();
        for (Room room : this.rooms){
            numbers.add(room.getRoomNumber());
        }
        return String.join(", ",numbers);
    }

    public String getRoomTypes(){
        final List<String> types = new ArrayList<>();
        for (Room room : this.rooms){
            if (!types.contains(room.getTypeName())){
                types.add(room.getTypeName());
            }
        }
        return String.join(", ", types);
    }

    public String getDisplayName(){
        return this.guest.getName();
    }

}
