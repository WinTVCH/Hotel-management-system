package hotel.rooms;

import java.util.ArrayList;
import java.util.List;

public class Property {
    private String name,address;
    private List<Room> rooms = new ArrayList<>();

    public Property(String name, String address){
        this.name = name;
        this.address = address;
    }

    public String getName(){
        return this.name;
    }

    public String getAddress(){
        return this.address;
    }

    public List<Room> getRooms(){
        return this.rooms;
    }

    public void addRoom(Room room){
        this.rooms.add(room);
    }

    public void removeRoom(Room room){
        this.rooms.remove(room);
    }

    public Room findRoom(String roomNumber){
        for (Room room : this.rooms){
            if (room.getRoomNumber().equalsIgnoreCase(roomNumber)){
                return room;
            }
        }
        return null;
    }

    public int countByStatus(RoomStatus status){
        int count = 0;
        for (Room room : this.rooms){
            if (room.getStatus() == status){
                count++;
            }
        }
        return count;
    }

    public List<Room> roomsOfType(String typeName){
        final List<Room> result = new ArrayList<>();
        for (Room room : this.rooms){
            if (typeName == null || room.getTypeName().equals(typeName)){
                result.add(room);
            }
        }
        return result;
    }

}
