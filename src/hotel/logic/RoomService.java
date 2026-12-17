package hotel.logic;

import hotel.errors.ValidationException;
import hotel.rooms.Bungalow;
import hotel.rooms.FamilyRoom;
import hotel.rooms.Room;
import hotel.rooms.RoomStatus;
import hotel.rooms.StandardRoom;
import hotel.storage.DataStore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RoomService {
    private final DataStore store;

    public RoomService(DataStore store){
        this.store = store;
    }

    public Room addRoom(Session session, String type, String number, double price, double extra,
                        List<String> amenities) throws ValidationException{
        if (session == null || !session.isManager() || !session.getAccount().isActive()){
            throw new ValidationException("Only managers can add rooms.");
        }
        if (number == null || number.isBlank()){
            throw new ValidationException("Enter the room number.");
        }
        final String num = number.trim();
        if (this.store.findRoom(num) != null){
            throw new ValidationException("Room " + num + " already exists.");
        }
        checkPrice(price);
        if (extra<0){
            throw new ValidationException("Extra beds / cleaning fee can't be negative.");
        }
        Room room;
        if ("Family".equals(type)){
            room = new FamilyRoom(num,price,(int) extra);
        } else if ("Bungalow".equals(type)){
            room = new Bungalow(num,price,extra);
        } else {
            room = new StandardRoom(num,price);
        }
        room.setAmenities(amenities);
        this.store.getProperty().addRoom(room);
        this.store.save();
        return room;
    }

    public void updateRoom(Room room,double price,List<String> amenities) throws ValidationException{
        if (room == null){
            throw new ValidationException("Click a room first.");
        }
        checkPrice(price);
        room.setPrice(price);
        room.setAmenities(amenities);
        this.store.save();
    }

    public void deleteRoom(Room room,LocalDate today) throws ValidationException{
        if (room == null){
            throw new ValidationException("Click a room first.");
        }
        if (room.getStatus() == RoomStatus.OCCUPIED){
            throw new ValidationException("Room " + room.getRoomNumber() + " has a guest staying now.");
        }
        if (this.store.getCalendar().hasActiveBooking(room)){
            throw new ValidationException("Room " + room.getRoomNumber() + " still has bookings from " + today + " on, cancel them first.");
        }
        this.store.getProperty().removeRoom(room);
        this.store.save();
    }

    public List<String> splitAmenities(String text){
        final List<String> list = new ArrayList<>();
        if (text == null){
            return list;
        }
        for (String a : text.split(",")){
            if (!a.isBlank()){
                list.add(a.trim());
            }
        }
        return list;
    }

    private void checkPrice(double price) throws ValidationException{
        if (price <= 0){
            throw new ValidationException("Price must be more than 0.");
        }
    }

}
