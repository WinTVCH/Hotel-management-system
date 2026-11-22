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
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class RoomScreen extends Screen {
    private TableView<Room> list = new TableView<>();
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
        this.sort.getItems().addAll("Rate, low to high", "Room number");
        this.sort.getSelectionModel().selectFirst();
        this.sort.setOnAction(e -> loadRack());
        final HBox filters = new HBox(12, card("Room type",types), card("Sort",this.sort));
        this.list.getColumns().add(column("Room",Room::getRoomNumber,70));
        this.list.getColumns().add(column("Type",Room::getTypeName, 90));
        this.list.getColumns().add(column("Rate / night",r -> money(r.calculateRate()),100));
        this.list.getColumns().add(column("Sleeps",Room::getCapacity,60));
        this.list.getColumns().add(column("Status",r -> label(r.getStatus()), 110));
        this.list.getColumns().add(column("Amenities",Room::amenitiesText,260));
        this.list.getColumns().add(column("Note",r -> note(r),230));
        this.list.setPrefHeight(440);
        this.list.setPlaceholder(new Label("No rooms."));
        this.list.getSelectionModel().selectedItemProperty().addListener((obs, old, room) -> {
            this.selected = room;
            if (room == null){
                this.selectedLabel.setText("Click a room to select it.");
            } else {
                this.selectedLabel.setText("Selected: room " + room.getRoomNumber() + " (" + label(room.getStatus()) + ")");
            }
        });
        loadRack();
        final Button setStatus = new Button("Set Status...");
        setStatus.setOnAction(e -> changeStatus());
        final Button newTask = new Button("New Task...");
        newTask.setOnAction(e -> addTask());
        final HBox buttons = row(setStatus,newTask);
        if (app.getSession().isManager()){
            final Button add = new Button("Add Room...");
            add.setOnAction(e -> addRoom());
            final Button edit = new Button("Edit Room...");
            edit.setOnAction(e -> editRoom());
            final Button del = new Button("Delete Room");
            del.setOnAction(e -> deleteRoom());
            buttons.getChildren().addAll(new Label("   "),add,edit,del);
        }
        final VBox root = new VBox(12,filters,card("Rooms - " + app.getStore().getProperty().getName(), this.list, this.selectedLabel), buttons);
        root.setPadding(new Insets(14));
        return root;
    }

    private void loadRack(){
        String type = this.typeGroup.getSelectedToggle() == null ? "All" : (String) this.typeGroup.getSelectedToggle().getUserData();
        final List<Room> rooms = app.getStore().getProperty().roomsOfType(type.equals("All") ? null : type);
        MergeSorter<Room> sorter;
        if ("Room number".equals(this.sort.getValue())){
            sorter = new MergeSorter<>((a,b) -> a.getRoomNumber().compareTo(b.getRoomNumber()));
        } else {
            sorter = new MergeSorter<>((a, b) -> Double.compare(a.calculateRate(),b.calculateRate()));
        }
        final Room keep = this.selected;
        this.list.getItems().setAll(sorter.sort(rooms));
        this.list.refresh();
        if (keep != null && this.list.getItems().contains(keep)){
            this.list.getSelectionModel().select(keep);
        }
        app.setStatus(rooms.size() + " rooms shown");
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
        GridPane grid = form();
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

    private void addRoom(){
        askRoom(null);
    }

    private void editRoom(){
        if (this.selected == null){
            app.error("Click a room first.");
            return;
        }
        askRoom(this.selected);
    }

    private void deleteRoom(){
        if (this.selected == null){
            app.error("Click a room first.");
            return;
        }
        final Alert ask = new Alert(Alert.AlertType.CONFIRMATION,"Delete room " + this.selected.getRoomNumber() + "?",ButtonType.YES,ButtonType.NO);
        ask.setTitle("Delete Room");
        ask.setHeaderText(null);
        if (ask.showAndWait().orElse(ButtonType.NO) != ButtonType.YES){
            return;
        }
        try {
            final String num = this.selected.getRoomNumber();
            app.getRooms().deleteRoom(this.selected,app.getSession().today());
            this.selected = null;
            this.selectedLabel.setText("Click a room to select it.");
            app.info("Room deleted","Room " + num + " was removed.");
            loadRack();
        } catch (ValidationException ex){
            app.error(ex.getMessage());
        }
    }

    private Room askRoom(Room room){
        final boolean isNew = room == null;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Add Room" : "Edit Room");
        dialog.setHeaderText(isNew ? "New room" : "Room " + room.getRoomNumber() + " (" + room.getTypeName() + ")");
        final ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Standard","Family","Bungalow");
        type.setValue(isNew ? "Standard" : room.getTypeName());
        type.setDisable(!isNew);
        final TextField number = new TextField(isNew ? "" : room.getRoomNumber());
        number.setDisable(!isNew);
        final TextField price = new TextField(isNew ? "" : String.valueOf(room.getPrice()));
        final TextField extra = new TextField("0");
        extra.setDisable(!isNew);
        final Label extraLabel = new Label("Extra beds:");
        type.setOnAction(e -> extraLabel.setText("Bungalow".equals(type.getValue()) ? "Cleaning fee:" : "Extra beds:"));
        final TextField amenities = new TextField(isNew ? "" : String.join(", ",room.getAmenities()));
        amenities.setPromptText("Air conditioner, TV, Wi-Fi");
        GridPane grid = form();
        addRow(grid,0,"Type:",type);
        addRow(grid,1,"Room number:",number);
        addRow(grid,2,"Price / night:",price);
        grid.add(extraLabel,0,3);
        grid.add(extra,1,3);
        addRow(grid,4,"Amenities:",amenities);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK){
            return null;
        }
        try {
            final double p = Double.parseDouble(price.getText().trim());
            final List<String> am = app.getRooms().splitAmenities(amenities.getText());
            Room result;
            if (isNew){
                final double ex = extra.getText().isBlank() ? 0 : Double.parseDouble(extra.getText().trim());
                result = app.getRooms().addRoom(type.getValue(),number.getText(),p,ex,am);
                app.info("Room added","Room " + result.getRoomNumber() + " (" + result.getTypeName() + ") was added.");
            } else {
                app.getRooms().updateRoom(room,p,am);
                result = room;
                app.info("Room saved","Room " + room.getRoomNumber() + " was updated.");
            }
            this.selected = result;
            loadRack();
            return result;
        } catch (NumberFormatException ex){
            app.error("Price and extra must be numbers.");
        } catch (ValidationException ex){
            app.error(ex.getMessage());
        }
        return null;
    }

}
