package hotel.bookings;

import hotel.finance.Invoice;
import java.time.LocalDateTime;

public class Stay {
    private Booking booking;
    private LocalDateTime checkedInAt,checkedOutAt;
    private Invoice invoice;

    public Stay(Booking booking, LocalDateTime checkedInAt){
        this.booking = booking;
        this.checkedInAt = checkedInAt;
    }

    public Booking getBooking(){
        return this.booking;
    }

    public LocalDateTime getCheckedInAt(){
        return this.checkedInAt;
    }

    public LocalDateTime getCheckedOutAt(){
        return this.checkedOutAt;
    }
    public void setCheckedOutAt(LocalDateTime checkedOutAt){
        this.checkedOutAt = checkedOutAt;
    }

    public Invoice getInvoice(){
        return this.invoice;
    }
    public void setInvoice(Invoice invoice){
        this.invoice = invoice;
    }

    public boolean isOpen(){
        return this.checkedOutAt == null;
    }

    public void close(LocalDateTime time){
        this.checkedOutAt = time;
    }

    @Override
    public String toString(){
        return "Room " + this.booking.getRoomNumbers() + " - " + this.booking.getDisplayName();
    }

}
