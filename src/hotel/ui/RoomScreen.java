package hotel.ui;

import hotel.rooms.Room;
import hotel.rooms.RoomRate;

import java.time.LocalDate;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import java.util.function.Function;

public class RoomScreen {
    private final ScreenManager manager;
    private final TableView<Room> table = new TableView<>();

    public RoomScreen(ScreenManager manager){
        this.manager = manager;
    }

    public Parent build(){
        this.table.getColumns().add(column("เลขห้อง", room -> room.getRoomNumber()));
        this.table.getColumns().add(column("ประเภท", room -> room.getTypeName()));
        this.table.getColumns().add(column("พักได้ (คน)", room -> String.valueOf(room.getCapacity())));
        this.table.getColumns().add(column("ราคา/คืน (บาท)", room -> String.format("%,.2f", room.calculateRate())));
        this.table.getColumns().add(column("วันนี้", room -> isFreeToday(room) ? "ว่าง" : "มีแขก"));
        this.table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        refresh();

        final StringBuilder rateText = new StringBuilder("ราคาตามช่วงเทศกาล:");
        for (final RoomRate rate : this.manager.getRates()){
            rateText.append("\n").append(rate.getName()).append("  ").append(rate.getFrom()).append(" ถึง ").append(rate.getTo()).append("  เพิ่ม ").append(rate.getPercent()).append("%");
        }

        final Label title = new Label("ห้องพักทั้งหมด");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        final VBox root = new VBox(10, title, this.table, new Label(rateText.toString()));
        root.setPadding(new Insets(16));
        return root;
    }

    public void refresh(){
        this.table.setItems(FXCollections.observableArrayList(this.manager.getRooms()));
        this.table.refresh();
    }

    private boolean isFreeToday(Room room){
        final LocalDate today = LocalDate.now();
        return this.manager.getCalendar().isFree(room, today, today.plusDays(1));
    }

    private TableColumn<Room, String> column(String title, Function<Room, String> value){
        final TableColumn<Room, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        return column;
    }
}
