package hotel.reports;

import hotel.storage.DataStore;
import java.time.LocalDate;

public class OccupancyReport extends Report {

    public OccupancyReport(DataStore store,LocalDate from, LocalDate to){
        super("Occupancy",store, from,to);
    }

    @Override
    public String render(){
        final StringBuilder text = new StringBuilder(header());
        final int totalRooms = store.getProperty().getRooms().size();
        int occupiedRoomNights = 0;
        int days = 0;
        for (LocalDate day = getFrom(); !day.isAfter(getTo()); day = day.plusDays(1)){
            final int occupied = store.getCalendar().occupiedRoomsOn(day);
            double percent = 0;
            if (totalRooms > 0){
                percent = occupied * 100.0 / totalRooms;
            }
            text.append(String.format("%-12s %3d / %-3d %6.1f%%%n",day, occupied, totalRooms, percent));
            occupiedRoomNights += occupied;
            days++;
        }
        double average = 0;
        if (days != 0 && totalRooms != 0){
            final int availableRoomNights = days * totalRooms;
            average = occupiedRoomNights * 100.0 / availableRoomNights;
        }
        text.append("-".repeat(56)).append("\n");
        text.append(String.format("Average occupancy: %.1f%%%n",average));
        return text.toString();
    }

}
