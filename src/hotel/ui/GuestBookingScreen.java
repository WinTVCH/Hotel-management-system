package hotel.ui;

import hotel.bookings.Booking;
import hotel.bookings.BookingChannel;
import hotel.errors.BookingConflictException;
import hotel.errors.ValidationException;
import hotel.finance.Payment;
import hotel.pricing.Promotion;
import hotel.rooms.Room;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class GuestBookingScreen extends Screen {
    private final DatePicker checkIn = new DatePicker(LocalDate.now());
    private final DatePicker checkOut = new DatePicker(this.checkIn.getValue().plusDays(1));
    private Spinner<Integer> guests = new Spinner<>(1, 6,2);
    private TableView<Room> roomTable = new TableView<>();
    private Label roomLabel = new Label("-");
    private Label lineLabel = new Label("-");
    private Label promoLabel = new Label("-");
    private Label totalLabel = new Label("-");
    private Label depositLabel = new Label("-");

    public GuestBookingScreen(ScreenManager app){
        super(app);
    }

    @Override
    public String getTitle(){
        return "Book a Room";
    }

    @Override
    public Node build(){
        BookingDates.configure(this.checkIn, this.checkOut);
        this.checkIn.valueProperty().addListener((observable, oldDate, newDate) -> clearSearch());
        this.checkOut.valueProperty().addListener((observable, oldDate, newDate) -> clearSearch());
        this.guests.valueProperty().addListener((observable, oldCount, newCount) -> clearSearch());
        final Button search = new Button("Search");
        search.setOnAction(e -> search());
        final VBox searchCard = card("Search", row(new Label("Check-in:"), this.checkIn, new Label("Check-out:"),this.checkOut,new Label("Guests:"), this.guests, search));

        roomTable.getColumns().add(column("Room Type", Room::getTypeName,120));
        this.roomTable.getColumns().add(column("Sleeps", Room::getCapacity,70));
        this.roomTable.getColumns().add(column("Rate / night (THB)",r -> money(r.calculateRate()), 140));
        this.roomTable.setPrefHeight(260);
        this.roomTable.setPlaceholder(new Label("No free rooms. Try other dates."));
        this.roomTable.getSelectionModel().selectedItemProperty().addListener((obs, old, room) -> updateSummary());
        VBox rooms = card("Free Rooms",this.roomTable);

        this.totalLabel.setStyle("-fx-font-weight: bold;");
        final GridPane summary = form();
        addRow(summary,0, "Room:", this.roomLabel);
        addRow(summary, 1, "Nights:",this.lineLabel);
        addRow(summary, 2, "Promotion:", this.promoLabel);
        addRow(summary, 3, "Total (THB):",this.totalLabel);
        addRow(summary,4, "Deposit now (50%):",this.depositLabel);
        final TextField requests = new TextField();
        requests.setPromptText("Late arrival, extra pillow...");
        final ComboBox<String> method = new ComboBox<>();
        method.getItems().addAll("Card", "Transfer");
        method.getSelectionModel().selectFirst();
        final TextField reference = new TextField();
        reference.setPromptText(referenceHint("Card"));
        method.valueProperty().addListener((obs, old, value) -> reference.setPromptText(referenceHint(value)));
        addRow(summary,5, "Requests:",requests);
        addRow(summary,6, "Pay with:",method);
        addRow(summary,7, "Reference:",reference);
        final Button book = new Button("Pay Deposit and Book");
        book.setDefaultButton(true);
        book.setOnAction(e -> book(method.getValue(), reference.getText(),requests.getText()));
        final Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> app.show("My Stays"));
        final VBox summaryCard = card("Booking Summary", summary, row(spacer(),book, cancel),caption("You can cancel a confirmed booking before its scheduled check-out date."));
        summaryCard.setPrefWidth(380);

        final HBox middle = new HBox(12, rooms, summaryCard);
        HBox.setHgrow(rooms, Priority.ALWAYS);
        final VBox root = new VBox(12, searchCard,middle);
        root.setPadding(new Insets(14));
        search();
        return root;
    }

    private void search(){
        try {
            this.roomTable.getItems().setAll(app.getBookings().cheapestFreeByType(this.checkIn.getValue(), this.checkOut.getValue(), this.guests.getValue()).values());
            this.roomTable.getSelectionModel().selectFirst();
            app.setStatus(this.roomTable.getItems().size() + " room types found");
        } catch (ValidationException e){
            this.roomTable.getItems().clear();
            app.error(e.getMessage());
        }
        updateSummary();
    }

    private void clearSearch(){
        this.roomTable.getItems().clear();
        updateSummary();
        this.app.setStatus("Search again for the new dates or guest count.");
    }

    private Booking quote(){
        final Room room = this.roomTable.getSelectionModel().getSelectedItem();
        if (room == null || !BookingDates.isValid(this.checkIn.getValue(), this.checkOut.getValue())){
            return null;
        }
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);
        final int nights = (int) java.time.temporal.ChronoUnit.DAYS.between(this.checkIn.getValue(),checkOut.getValue());
        final Promotion promotion = app.getBookings().bestLongStayPromotion(nights);
        return app.getBookings().quote(rooms, this.checkIn.getValue(), this.checkOut.getValue(), promotion);
    }

    private void updateSummary(){
        Booking quote = quote();
        if (quote == null){
            this.roomLabel.setText("-");
            this.lineLabel.setText("-");
            this.promoLabel.setText("-");
            this.totalLabel.setText("-");
            this.depositLabel.setText("-");
            return;
        }
        this.roomLabel.setText(quote.getRoomTypes());
        this.lineLabel.setText(quote.nights() + " nights, " + money(quote.subtotal()));
        final Promotion promotion = quote.getPromotion();
        String promotionText = "(none)";
        if (promotion != null){
            promotionText = promotion.getDescription() + " (-" + money(quote.discount()) + ")";
        }
        this.promoLabel.setText(promotionText);
        this.totalLabel.setText(money(quote.totalPrice()));
        this.depositLabel.setText(money(deposit(quote)));
    }

    private double deposit(Booking quote){
        return Math.round(quote.totalPrice() / 2 * 100) / 100.0;
    }

    private void book(String method,String reference,String requests){
        Booking quote = quote();
        if (quote == null){
            app.error("Choose a room type first.");
            return;
        }
        try {
            final double amount = deposit(quote);
            final Payment payment = app.getBilling().createPayment(method,amount,reference);
            if (!payment.processPayment()){
                app.error(app.getBilling().failureMessage(payment));
                return;
            }
            final Booking booking = app.getBookings().book(app.getSession().getGuest(), quote.getRooms(),quote.getCheckIn(), quote.getCheckOut(),BookingChannel.ONLINE, quote.getPromotion(), requests,null);
            app.getBookings().payDeposit(booking,payment);
            app.info("Purchased successfully", "Booking code: " + booking.getCode() + "\n" + booking.getRoomTypes() + ", " + booking.getCheckIn() + " to " + booking.getCheckOut() + "\nDeposit of " + money(amount) + " THB paid; " + money(booking.totalPrice() - amount) + " THB is due at check-out.\n(Demo app: no real payment was taken.)");
            app.show("My Stays");
        } catch (ValidationException | BookingConflictException e){
            app.error(e.getMessage());
        }
    }

}
