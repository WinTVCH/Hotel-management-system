package hotel.ui;

import hotel.bookings.Booking;
import hotel.bookings.BookingChannel;
import hotel.bookings.BookingStatus;
import hotel.errors.BookingConflictException;
import hotel.errors.ValidationException;
import hotel.finance.Invoice;
import hotel.finance.Payment;
import hotel.people.Guest;
import hotel.pricing.Promotion;
import hotel.rooms.Room;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class BookingScreen extends Screen {
    private TableView<Booking> bookingTable = new TableView<>();
    private TableView<Room> roomTable = new TableView<>();
    private ComboBox<String> sort = new ComboBox<>();
    private DatePicker checkIn = new DatePicker();
    private DatePicker checkOut = new DatePicker();
    private ComboBox<String> promotion = new ComboBox<>();
    private Label total = new Label();
    private Guest selectedGuest;

    public BookingScreen(ScreenManager app){
        super(app);
    }

    @Override
    public String getTitle(){
        return "Bookings";
    }

    @Override
    public Node build(){
        final HBox root = new HBox(12, findCard(), newBookingCard());
        root.setPadding(new Insets(14));
        HBox.setHgrow(root.getChildren().get(0),Priority.ALWAYS);
        return root;
    }

    private VBox findCard(){
        TextField code = new TextField();
        code.setPromptText("e.g. BK-24055");
        code.setPrefWidth(130);
        final Button find = new Button("Find");
        find.setOnAction(e -> {
            Booking booking = app.getBookings().findByCode(code.getText());
            if (booking == null){
                app.error("No booking with code " + code.getText().trim() + ".");
                return;
            }
            this.bookingTable.getSelectionModel().select(booking);
            this.bookingTable.scrollTo(booking);
            app.setStatus("Found " + booking.getCode());
        });
        this.sort.getItems().addAll("Check-in date", "Guest name", "Total price");
        this.sort.getSelectionModel().selectFirst();
        this.sort.setOnAction(e -> loadBookings());
        this.bookingTable.getColumns().add(column("Code",Booking::getCode, 80));
        this.bookingTable.getColumns().add(column("Guest Name", Booking::getDisplayName, 150));
        this.bookingTable.getColumns().add(column("Check-in",Booking::getCheckIn, 90));
        this.bookingTable.getColumns().add(column("Check-out", Booking::getCheckOut,90));
        this.bookingTable.getColumns().add(column("Room", Booking::getRoomNumbers, 70));
        this.bookingTable.getColumns().add(column("Channel", b -> b.getChannel().name().replace('_', ' '), 70));
        this.bookingTable.getColumns().add(column("Status", b -> b.getStatus().name().replace('_', ' '), 90));
        this.bookingTable.getColumns().add(column("Total", b -> money(b.totalPrice()), 80));
        this.bookingTable.setPrefHeight(470);
        this.bookingTable.setRowFactory(table -> bookingRow());
        loadBookings();
        final Button checkInButton = new Button("Check In");
        checkInButton.setOnAction(e -> checkIn(selectedBooking()));
        final Button checkOutButton = new Button("Check Out...");
        checkOutButton.setOnAction(e -> checkOut(selectedBooking()));
        final Button cancel = new Button("Cancel Booking");
        cancel.setOnAction(e -> cancelBooking(selectedBooking()));
        final Button delete = new Button("Delete Booking...");
        delete.setOnAction(e -> deleteBooking(selectedBooking()));
        return card("Find Booking", row(new Label("Booking code:"), code, find, spacer(),
                new Label("Sort by:"), this.sort), this.bookingTable,
                row(checkInButton, checkOutButton, cancel, delete));
    }

    private Booking selectedBooking(){
        return this.bookingTable.getSelectionModel().getSelectedItem();
    }

    private TableRow<Booking> bookingRow(){
        final TableRow<Booking> row = new TableRow<>();
        row.setOnContextMenuRequested(event -> {
            if (row.isEmpty()){
                return;
            }
            final Booking booking = row.getItem();
            this.bookingTable.getSelectionModel().clearAndSelect(row.getIndex());
            final ContextMenu menu = quickActions(booking);
            menu.show(row, event.getScreenX(), event.getScreenY());
            event.consume();
        });
        return row;
    }

    private ContextMenu quickActions(Booking booking){
        final LocalDate today = this.app.getSession().today();
        final MenuItem checkIn = new MenuItem("Check In");
        checkIn.setDisable(!booking.canCheckIn(today));
        checkIn.setOnAction(e -> checkIn(booking));
        final MenuItem checkOut = new MenuItem("Check Out...");
        checkOut.setDisable(!booking.canCheckOut());
        checkOut.setOnAction(e -> checkOut(booking));
        final MenuItem cancel = new MenuItem("Cancel Booking");
        cancel.setDisable(!booking.canCancel(today));
        cancel.setOnAction(e -> cancelBooking(booking));
        final MenuItem delete = new MenuItem("Delete Booking...");
        delete.setDisable(booking.getStatus() == BookingStatus.CHECKED_IN);
        delete.setOnAction(e -> deleteBooking(booking));
        return new ContextMenu(checkIn, checkOut, cancel, new SeparatorMenuItem(), delete);
    }

    private void checkIn(Booking booking){
        try {
            this.app.getBookings().checkIn(booking, this.app.getSession().today());
            this.app.info("Checked in", booking.getDisplayName() + " is checked in to room " + booking.getRoomNumbers() + ".");
            loadBookings();
            loadRooms();
        } catch (ValidationException ex){
            this.app.error(ex.getMessage());
        }
    }

    private void cancelBooking(Booking booking){
        if (booking == null || !this.app.confirm("Cancel booking " + booking.getCode() + "?")){
            return;
        }
        try {
            this.app.getBookings().cancel(booking, this.app.getSession().today());
            loadBookings();
            loadRooms();
        } catch (ValidationException ex){
            this.app.error(ex.getMessage());
        }
    }

    private void deleteBooking(Booking booking){
        if (booking == null){
            this.app.error("Choose a booking.");
            return;
        }
        if (booking.getStatus() == BookingStatus.CHECKED_IN){
            this.app.error("Check the guest out before deleting this booking.");
            return;
        }
        final String message = "Delete booking " + booking.getCode() + " for " + booking.getDisplayName()
                + "?\nIt will disappear from staff and guest booking lists. Stay and payment history will be kept.";
        if (!this.app.confirm(message)){
            return;
        }
        try {
            this.app.getBookings().delete(booking, this.app.getSession());
            this.bookingTable.getSelectionModel().clearSelection();
            loadBookings();
            loadRooms();
            this.app.setStatus("Deleted booking " + booking.getCode());
        } catch (ValidationException ex){
            this.app.error(ex.getMessage());
        }
    }

    private void checkOut(Booking booking){
        if (booking == null){
            app.error("Choose a booking.");
            return;
        }
        final Invoice invoice = app.getBilling().invoiceOf(booking);
        Payment payment = null;
        if (invoice != null && !invoice.isPaid()){
            payment = askPayment("Check Out " + booking.getCode(),invoice.outstanding(),true);
            if (payment == null){
                return;
            }
        }
        try {
            final Invoice paid = app.getBookings().checkOut(booking,payment);
            app.info("Payment recorded successfully", booking.getDisplayName() + " is checked out. Invoice " + paid.getNumber() + " is paid in full.");
            loadBookings();
            loadRooms();
        } catch (ValidationException ex){
            app.error(ex.getMessage());
        }
    }

    private void loadBookings(){
        String order = this.sort.getValue();
        if (order == null){
            order = "Check-in date";
        }
        final List<Booking> bookings = this.app.getBookings().sorted(order);
        this.bookingTable.getItems().setAll(bookings);
    }

    private VBox newBookingCard(){
        final TextField guestField = new TextField();
        guestField.setPromptText("Type a guest name");
        final ListView<Guest> matches = new ListView<>();
        matches.setPrefHeight(90);
        final Label chosen = caption("No guest chosen");
        guestField.textProperty().addListener((obs,old, text) -> matches.getItems().setAll(app.getBookings().searchGuests(text)));
        matches.getSelectionModel().selectedItemProperty().addListener((obs, old,guest) -> {
            if (guest != null){
                this.selectedGuest = guest;
                chosen.setText("Guest: " + guest.getName() + " (" + guest.getCode() + ")");
            }
        });
        final Button newGuest = new Button("New Guest...");
        newGuest.setOnAction(e -> {
            final Guest guest = askNewGuest();
            if (guest != null){
                this.selectedGuest = guest;
                chosen.setText("Guest: " + guest.getName() + " (" + guest.getCode() + ")");
            }
        });
        final Button editGuest = new Button("Edit Guest...");
        editGuest.setOnAction(e -> {
            if (askEditGuest(this.selectedGuest)){
                chosen.setText("Guest: " + this.selectedGuest.getName() + " (" + this.selectedGuest.getCode() + ")");
                matches.getItems().setAll(app.getBookings().searchGuests(guestField.getText()));
                loadBookings();
            }
        });
        newGuest.setMinWidth(Region.USE_PREF_SIZE);
        editGuest.setMinWidth(Region.USE_PREF_SIZE);
        this.checkIn.setValue(LocalDate.now());
        this.checkOut.setValue(LocalDate.now().plusDays(1));
        BookingDates.configure(this.checkIn, this.checkOut);
        this.checkIn.valueProperty().addListener((obs,old, value) -> loadRooms());
        this.checkOut.valueProperty().addListener((obs, old,value) -> loadRooms());
        final ComboBox<BookingChannel> channel = new ComboBox<>();
        channel.getItems().addAll(BookingChannel.values());
        channel.getSelectionModel().selectFirst();
        this.promotion.getItems().add("(none)");
        for (Promotion promo : app.getStore().getPromotions()){
            this.promotion.getItems().add(promo.getCode());
        }
        this.promotion.getSelectionModel().selectFirst();
        this.promotion.setOnAction(e -> updateTotal());
        final TextField groupName = new TextField();
        groupName.setPromptText("Only for group bookings");
        final TextField requests = new TextField();
        GridPane grid = form();
        addRow(grid,0, "Check-in:",this.checkIn);
        addRow(grid, 1, "Check-out:", this.checkOut);
        addRow(grid, 2, "Channel:", channel);
        addRow(grid, 3, "Promotion:",this.promotion);
        addRow(grid,4, "Group name:", groupName);
        addRow(grid,5, "Requests:", requests);
        this.roomTable.getColumns().add(column("Room", Room::getRoomNumber, 60));
        this.roomTable.getColumns().add(column("Type", Room::getTypeName, 90));
        this.roomTable.getColumns().add(column("Guests", Room::getCapacity,60));
        this.roomTable.getColumns().add(column("Rate / night", r -> money(r.calculateRate()), 100));
        roomTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        this.roomTable.getSelectionModel().getSelectedItems().addListener((javafx.collections.ListChangeListener<Room>) change -> updateTotal());
        this.roomTable.setPrefHeight(150);
        this.roomTable.setPlaceholder(new Label("No free rooms for these dates"));
        loadRooms();
        this.total.setStyle("-fx-font-weight: bold;");
        final Button save = new Button("Save Booking");
        save.setDefaultButton(true);
        save.setOnAction(e -> {
            List<Room> rooms = new ArrayList<>(this.roomTable.getSelectionModel().getSelectedItems());
            try {
                Booking booking = app.getBookings().book(this.selectedGuest, rooms,this.checkIn.getValue(),this.checkOut.getValue(), channel.getValue(), selectedPromotion(),requests.getText(), groupName.getText());
                app.info("Booking saved", "Booking code: " + booking.getCode() + "\nTotal: " + money(booking.totalPrice()) + " THB");
                app.refresh();
            } catch (ValidationException | BookingConflictException ex){
                app.error(ex.getMessage());
            }
        });
        final Button clear = new Button("Clear");
        clear.setOnAction(e -> app.refresh());
        final VBox box = card("New Booking", row(new Label("Guest:"), guestField, newGuest, editGuest),matches,chosen,grid, new Label("Free rooms (hold Ctrl to pick several):"),this.roomTable, this.total,row(spacer(),save,clear));
        box.setPrefWidth(400);
        box.setMinWidth(360);
        return box;
    }

    private Promotion selectedPromotion(){
        String code = this.promotion.getValue();
        if (code == null || code.equals("(none)")){
            return null;
        }
        return this.app.getStore().findPromotion(code);
    }

    private void loadRooms(){
        try {
            this.roomTable.getItems().setAll(app.getBookings().findFreeRooms(this.checkIn.getValue(),this.checkOut.getValue(), 1));
        } catch (ValidationException e){
            this.roomTable.getItems().clear();
        }
        updateTotal();
    }

    private void updateTotal(){
        List<Room> rooms = new ArrayList<>(this.roomTable.getSelectionModel().getSelectedItems());
        if (rooms.isEmpty() || !BookingDates.isValid(this.checkIn.getValue(), this.checkOut.getValue())){
            this.total.setText("Total (THB): 0.00");
            return;
        }
        final Booking quote = app.getBookings().quote(rooms,this.checkIn.getValue(), this.checkOut.getValue(),selectedPromotion());
        this.total.setText(quote.nights() + " nights, subtotal " + money(quote.subtotal()) + ", total (THB): " + money(quote.totalPrice()));
    }

    private Guest askNewGuest(){
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("New Guest");
        dialog.setHeaderText("Add a walk-in guest");
        TextField name = new TextField();
        TextField phone = new TextField();
        TextField email = new TextField();
        TextField idNumber = new TextField();
        GridPane grid = form();
        addRow(grid, 0, "Full name:", name);
        addRow(grid, 1, "Phone:", phone);
        addRow(grid, 2, "E-mail:", email);
        addRow(grid,3, "ID / passport:", idNumber);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK){
            return null;
        }
        try {
            return app.getBookings().addGuest(name.getText(), phone.getText(),email.getText(), idNumber.getText());
        } catch (ValidationException e){
            app.error(e.getMessage());
            return null;
        }
    }

    private boolean askEditGuest(Guest guest){
        if (guest == null){
            app.error("Choose a guest first.");
            return false;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Guest");
        dialog.setHeaderText("Guest " + guest.getCode());
        final TextField name = new TextField(guest.getName());
        final TextField phone = new TextField(guest.getPhone());
        final TextField email = new TextField(guest.getEmail());
        final TextField idNumber = new TextField(guest.getIdNumber());
        GridPane grid = form();
        addRow(grid,0,"Full name:",name);
        addRow(grid,1,"Phone:",phone);
        addRow(grid,2,"E-mail:",email);
        addRow(grid,3,"ID / passport:",idNumber);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK){
            return false;
        }
        try {
            app.getBookings().updateGuest(guest,name.getText(),phone.getText(),email.getText(),idNumber.getText());
            app.info("Guest saved",guest.getName() + " was updated.");
            return true;
        } catch (ValidationException e){
            app.error(e.getMessage());
            return false;
        }
    }

}
