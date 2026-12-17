package hotel.bookings;

import hotel.rooms.Room;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingCalendar {
    private List<Booking> bookings = new ArrayList<>();

    public List<Booking> getBookings(){
        return this.bookings;
    }

    public void add(Booking booking){
        this.bookings.add(booking);
    }

    public void remove(Booking booking){
        this.bookings.remove(booking);
    }

    public boolean isFree(Room room, LocalDate from, LocalDate to){
        for (Booking booking : this.bookings){
            if (booking.isActive() && booking.getRooms().contains(room) && booking.overlaps(from, to)){
                return false;
            }
        }
        return true;
    }

    public boolean hasActiveBooking(Room room){
        for (Booking b : this.bookings){
            if (b.isActive() && b.getRooms().contains(room)){
                return true;
            }
        }
        return false;
    }

    public List<Booking> arrivalsOn(LocalDate day){
        List<Booking> result = new ArrayList<>();
        for (Booking booking : this.bookings){
            if (!booking.isDeleted() && booking.getCheckIn().equals(day) && booking.getStatus() != BookingStatus.CANCELLED){
                result.add(booking);
            }
        }
        return result;
    }

    public List<Booking> departuresOn(LocalDate day){
        List<Booking> result = new ArrayList<>();
        for (Booking booking : this.bookings){
            if (booking.getCheckOut().equals(day) && booking.isActive()){
                result.add(booking);
            }
        }
        return result;
    }

    public int occupiedRoomsOn(LocalDate day){
        return occupiedRoomsOn(day, null);
    }

    public int occupiedRoomsOn(LocalDate day, String roomType){
        int count = 0;
        for (Booking booking : this.bookings){
            final boolean stayed = booking.getStatus() == BookingStatus.CHECKED_IN || booking.getStatus() == BookingStatus.CHECKED_OUT;
            if (stayed && booking.overlaps(day, day.plusDays(1))){
                for (Room room : booking.getRooms()){
                    if (roomType == null || room.getTypeName().equals(roomType)){
                        count++;
                    }
                }
            }
        }
        return count;
    }

}
