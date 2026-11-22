package hotel.ui;

import hotel.bookings.Booking;
import hotel.bookings.Stay;
import hotel.errors.ValidationException;
import hotel.housekeeping.TaskPriority;
import hotel.rooms.Room;
import hotel.rooms.RoomStatus;
import hotel.structures.MergeSorter;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

public class RoomScreen extends Screen {
    private TilePane rack = new TilePane();
    private ToggleGroup typeGroup = new ToggleGroup();
    private ComboBox<String> sort = new ComboBox<>();
    private Label selectedLabel = caption("Click a room to select it.");
    private Room selected;

    public RoomScreen(ScreenManager app){
        super(app);
    }

    @Override
    public String getTitle(){
        return "Room Rack";
    }

    @Override
    public Node build(){
        final HBox types = row();
        for (String type : new String[] {"All", "Standard", "Family", "Bungalow"}){
            RadioButton button = new RadioButton(type);
            button.setUserData(type);
            button.setToggleGroup(this.typeGroup);
            button.setSelected(type.equals("All"));
            types.getChildren().add(button);
        }
        this.typeGroup.selectedToggleProperty().addListener((obs, old, value) -> loadRack());
        final HBox legend = row();
        for (RoomStatus status : RoomStatus.values()){
            final Region swatch = new Region();
            swatch.setPrefSize(12, 12);
            swatch.setStyle("-fx-background-color: " + color(status) + "; -fx-border-color: #8a8a8a;");
            legend.getChildren().addAll(swatch, new Label(label(status) + "   "));
        }
        this.sort.getItems().addAll("Rate, low to high", "Room number");
        this.sort.getSelectionModel().selectFirst();
        this.sort.setOnAction(e -> loadRack());
        final HBox filters = new HBox(12, card("Room type",types), card("Legend",legend), card("Sort",this.sort));
        this.rack.setHgap(8);
        this.rack.setVgap(8);
        this.rack.setPrefColumns(6);
        loadRack();
        final Button setStatus = new Button("Set Status...");
        setStatus.setOnAction(e -> changeStatus());
        final Button newTask = new Button("New Task...");
        newTask.setOnAction(e -> addTask());
        final VBox root = new VBox(12, filters, card("Rooms - " + app.getStore().getProperty().getName(), this.rack, this.selectedLabel), row(setStatus, newTask));
        root.setPadding(new Insets(14));
        return root;
    }

    private void loadRack(){
        final String type = this.typeGroup.getSelectedToggle() == null ? "All" : (String) this.typeGroup.getSelectedToggle().getUserData();
        final List<Room> rooms = app.getStore().getProperty().roomsOfType(type.equals("All") ? null : type);
        MergeSorter<Room> sorter;
        if ("Room number".equals(this.sort.getValue())){
            sorter = new MergeSorter<>((a,b) -> a.getRoomNumber().compareTo(b.getRoomNumber()));
        } else {
            sorter = new MergeSorter<>((a, b) -> Double.compare(a.calculateRate(),b.calculateRate()));
        }
        rack.getChildren().clear();
        for (Room room : sorter.sort(rooms)){
            this.rack.getChildren().add(cell(room));
        }
        app.setStatus(rooms.size() + " rooms shown");
    }

    private Button cell(Room room){
        final Label number = new Label(room.getRoomNumber());
        number.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        final VBox content = new VBox(2, number, new Label(room.getTypeName() + " - " + money(room.calculateRate())), new Label(label(room.getStatus())), caption(note(room)));
        content.setAlignment(Pos.TOP_LEFT);
        Button button = new Button();
        button.setGraphic(content);
        button.setPrefSize(160,92);
        button.setAlignment(Pos.TOP_LEFT);
        final String border = room == this.selected ? "#0096c9" : "#c8c8c8";
        button.setStyle("-fx-background-color: " + color(room.getStatus()) + "; -fx-border-color: " + border + "; -fx-border-width: " + (room == this.selected ? 2 : 1) + "; -fx-border-radius: 4; -fx-background-radius: 4;");
        button.setOnAction(e -> {
            this.selected = room;
            this.selectedLabel.setText("Selected: room " + room.getRoomNumber() + " (" + label(room.getStatus()) + ")");
            loadRack();
        });
        return button;
    }

    private String note(Room room){
        for (Stay stay : app.getStore().openStays()){
            if (stay.getBooking().getRooms().contains(room)){
                return stay.getBooking().getDisplayName() + ", dep. " + stay.getBooking().getCheckOut();
            }
        }
        for (Booking booking : app.getBookings().arrivals(app.getSession().today())){
            if (booking.isActive() && booking.getRooms().contains(room)){
                return "Arrival: " + booking.getDisplayName();
            }
        }
        if (app.getHousekeeping().hasOpenTask(room)){
            return "Cleaning task open";
        }
        return "-";
    }

    private String color(RoomStatus status){
        switch (status){
            case OCCUPIED:
                return "#e1ecfa";
            case DIRTY:
                return "#fcf1d2";
            case OUT_OF_SERVICE:
                return "#e4e4e4";
            default:
                return "#e3f5e1";
        }
    }

    private String label(RoomStatus status){
        switch (status){
            case OCCUPIED:
                return "Occupied";
            case DIRTY:
                return "Vacant dirty";
            case OUT_OF_SERVICE:
                return "Out of order";
            default:
                return "Vacant clean";
        }
    }

    private void changeStatus(){
        if (this.selected == null){
            app.error("Click a room first.");
            return;
        }
        ChoiceDialog<RoomStatus> dialog = new ChoiceDialog<>(this.selected.getStatus(),RoomStatus.values());
        dialog.setTitle("Set Status");
        dialog.setHeaderText("Room " + this.selected.getRoomNumber());
        dialog.setContentText("Status:");
        dialog.showAndWait().ifPresent(status -> {
            try {
                app.getHousekeeping().setRoomStatus(this.selected, status);
                loadRack();
            } catch (ValidationException ex){
                app.error(ex.getMessage());
            }
        });
    }

    private void addTask(){
        if (this.selected == null){
            app.error("Click a room first.");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("New Task");
        dialog.setHeaderText("Housekeeping task for room " + this.selected.getRoomNumber());
        final TextField job = new TextField();
        final ComboBox<TaskPriority> priority = new ComboBox<>();
        priority.getItems().addAll(TaskPriority.values());
        priority.setValue(TaskPriority.NORMAL);
        final GridPane grid = form();
        addRow(grid, 0, "Job:", job);
        addRow(grid,1, "Priority:",priority);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK){
            return;
        }
        try {
            app.getHousekeeping().createTask(this.selected, job.getText(), priority.getValue());
            app.info("Task added", "Room " + this.selected.getRoomNumber() + ": " + job.getText().trim());
            loadRack();
        } catch (ValidationException ex){
            app.error(ex.getMessage());
        }
    }

}
