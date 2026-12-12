package hotel.ui;

import java.time.LocalDate;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;

final class BookingDates {
    static void configure(DatePicker checkIn, DatePicker checkOut){
        checkIn.setEditable(false);
        checkOut.setEditable(false);
        checkIn.setDayCellFactory(picker -> new DateCell(){
            @Override
            public void updateItem(LocalDate date, boolean empty){
                super.updateItem(date, empty);
                setDisable(empty || date == null || date.isBefore(LocalDate.now()));
            }
        });
        checkOut.setDayCellFactory(picker -> new DateCell(){
            @Override
            public void updateItem(LocalDate date, boolean empty){
                super.updateItem(date, empty);
                final LocalDate arrival = checkIn.getValue();
                setDisable(empty || date == null || date.isBefore(LocalDate.now())
                        || (arrival != null && !date.isAfter(arrival)));
            }
        });
        checkIn.valueProperty().addListener((observable, oldDate, arrival) -> {
            final LocalDate departure = checkOut.getValue();
            if (arrival != null && (departure == null || !departure.isAfter(arrival))){
                checkOut.setValue(arrival.plusDays(1));
            }
        });
    }

    static boolean isValid(LocalDate checkIn, LocalDate checkOut){
        return checkIn != null && checkOut != null && !checkIn.isBefore(LocalDate.now())
                && checkOut.isAfter(checkIn);
    }
}
