package hotel.reports;

import hotel.rooms.Property;
import hotel.rooms.Room;
import hotel.storage.DataStore;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class OccupancyReport extends Report {

    public OccupancyReport(DataStore store,LocalDate from, LocalDate to){
        super("Occupancy",store, from,to);
    }

    @Override
    public String render(){
        final StringBuilder text = new StringBuilder(header());
        final Property property = this.store.getProperty();
        final List<String> types = new ArrayList<>();
        for (Room room : property.getRooms()){
            if (!types.contains(room.getTypeName())){
                types.add(room.getTypeName());
            }
        }

        final long days = ChronoUnit.DAYS.between(getFrom(), getTo()) + 1;
        final StringBuilder daily = new StringBuilder();
        daily.append("Daily occupancy (occupied / total rooms)\n");
        daily.append(String.format("%-12s", "Date"));
        for (String type : types){
            daily.append(String.format("%14s", type));
        }
        daily.append(String.format("%14s %10s%n", "All rooms", "Rate"));

        final int totalRooms = property.getRooms().size();
        final int[] roomsByType = new int[types.size()];
        final long[] nightsByType = new long[types.size()];
        for (int i = 0; i < types.size(); i++){
            roomsByType[i] = property.roomsOfType(types.get(i)).size();
        }
        long occupiedNights = 0;
        for (LocalDate day = getFrom(); !day.isAfter(getTo()); day = day.plusDays(1)){
            daily.append(String.format("%-12s", day));
            for (int i = 0; i < types.size(); i++){
                final int count = this.store.getCalendar().occupiedRoomsOn(day, types.get(i));
                nightsByType[i] += count;
                daily.append(String.format("%14s", count + " / " + roomsByType[i]));
            }
            final int occupied = this.store.getCalendar().occupiedRoomsOn(day);
            occupiedNights += occupied;
            daily.append(String.format("%14s %9.1f%%%n", occupied + " / " + totalRooms, percent(occupied, totalRooms)));
        }

        text.append("Room nights for the selected period\n");
        text.append(String.format("%-16s %7s %10s %10s %10s %10s%n",
                "Room type", "Rooms", "Occupied", "Vacant", "Capacity", "Rate"));
        for (int i = 0; i < types.size(); i++){
            appendSummary(text, types.get(i), roomsByType[i], nightsByType[i], days);
        }
        appendSummary(text, "All rooms", totalRooms, occupiedNights, days);
        text.append("\n").append(daily);
        text.append(String.format("%nAverage occupancy: %.1f%%%n", percent(occupiedNights, days * totalRooms)));
        text.append("Counts checked-in and checked-out bookings using the current room inventory.\n");
        return text.toString();
    }

    private void appendSummary(StringBuilder text, String type, int rooms, long occupied, long days){
        final long capacity = rooms * days;
        text.append(String.format("%-16s %7d %10d %10d %10d %9.1f%%%n",
                type, rooms, occupied, capacity - occupied, capacity, percent(occupied, capacity)));
    }

    private double percent(long occupied, long capacity){
        if (capacity == 0){
            return 0;
        }
        return occupied * 100.0 / capacity;
    }
}
