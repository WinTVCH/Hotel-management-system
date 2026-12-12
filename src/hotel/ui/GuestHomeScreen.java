package hotel.ui;

import hotel.bookings.Booking;
import hotel.bookings.BookingStatus;
import hotel.errors.ValidationException;
import hotel.finance.Invoice;
import hotel.finance.InvoiceLine;
import hotel.finance.Payment;
import hotel.people.Guest;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class GuestHomeScreen extends Screen {

    public GuestHomeScreen(ScreenManager app){
        super(app);
    }

    @Override
    public String getTitle(){
        return "My Stays";
    }

    @Override
    public Node build(){
        final Guest guest = app.getSession().getGuest();
        final LocalDate today = app.getSession().today();
        final Booking current = app.getBookings().currentBookingOf(guest,today);
        final VBox root = new VBox(12);
        root.setPadding(new Insets(14));
        final Label welcome = new Label("Welcome, " + guest.getName());
        welcome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        root.getChildren().add(welcome);
        if (current == null){
            Button book = new Button("Book a Room");
            book.setDefaultButton(true);
            book.setOnAction(e -> app.show("Book a Room"));
            root.getChildren().add(card("Current Booking", caption("You have no upcoming booking."), book));
        } else {
            final VBox details = detailsCard(current);
            final VBox action = actionCard(current, today);
            final HBox top = new HBox(12, details, action);
            HBox.setHgrow(details,Priority.ALWAYS);
            HBox.setHgrow(action, Priority.ALWAYS);
            root.getChildren().add(top);
        }
        root.getChildren().add(otherBookings(guest, current));
        return root;
    }

    private VBox detailsCard(Booking booking){
        final boolean inside = booking.getStatus() == BookingStatus.CHECKED_IN;
        final GridPane grid = form();
        addRow(grid,0, "Booking code:", new Label(booking.getCode()));
        String roomDescription = booking.getRoomTypes();
        final String message;
        if (inside){
            roomDescription += " " + booking.getRoomNumbers();
            message = "You are checked in. Services you order are added to this stay.";
        } else {
            roomDescription += " (number given at check-in)";
            message = "Check in here on your arrival day to skip the front desk.";
        }
        addRow(grid, 1, "Room:", new Label(roomDescription));
        addRow(grid,2, "Check-in:", new Label(booking.getCheckIn() + ", from 14:00"));
        addRow(grid,3, "Check-out:",new Label(booking.getCheckOut() + ", by 12:00"));
        addRow(grid, 4, "Status:",new Label(booking.getStatus().name().replace('_', ' ')));
        return card("Current Booking", grid, caption(message));
    }

    private VBox actionCard(Booking booking, LocalDate today){
        if (booking.getStatus() == BookingStatus.CHECKED_IN){
            final Invoice invoice = app.getBilling().invoiceOf(booking);
            final TableView<InvoiceLine> lines = new TableView<>();
            lines.getColumns().add(column("Item", InvoiceLine::getItem,220));
            lines.getColumns().add(column("Amount", l -> money(l.getAmount()), 100));
            lines.getItems().addAll(invoice.getLines());
            lines.setPrefHeight(160);
            final Label balance = new Label("Paid: " + money(invoice.paid()) + "    Balance due: " + money(invoice.outstanding()) + " THB");
            balance.setStyle("-fx-font-weight: bold;");
            final Button checkOut = new Button(invoice.isPaid() ? "Check Out" : "Pay and Check Out");
            checkOut.setDefaultButton(true);
            checkOut.setOnAction(e -> {
                Payment payment = null;
                final double due = invoice.outstanding();
                if (!invoice.isPaid()){
                    payment = askPayment("Pay and Check Out", due,false);
                    if (payment == null){
                        return;
                    }
                }
                try {
                    app.getBookings().checkOut(booking,payment);
                    app.info("Payment successful", money(due) + " THB paid. You are checked out of room " + booking.getRoomNumbers() + ".\nThank you for staying at Putter's Hotel.\n(Demo app: no real payment was taken.)");
                    app.refresh();
                } catch (ValidationException ex){
                    app.error(ex.getMessage());
                }
            });
            return card("Check Out", lines,balance, row(spacer(), checkOut));
        }
        final Button cancel = new Button("Cancel Current Booking");
        cancel.setDisable(!booking.canCancel(today));
        cancel.setOnAction(e -> cancelBooking(booking));
        if (booking.canCheckIn(today)){
            final CheckBox confirm = new CheckBox("My ID card number on file is correct.");
            final Button checkIn = new Button("Check In Now");
            checkIn.setDefaultButton(true);
            checkIn.disableProperty().bind(confirm.selectedProperty().not());
            checkIn.setOnAction(e -> {
                try {
                    app.getBookings().checkIn(booking,today);
                    app.info("Checked in", "Welcome! Your room is " + booking.getRoomNumbers() + ".\nDoor code: " + doorCode(booking));
                    app.refresh();
                } catch (ValidationException ex){
                    app.error(ex.getMessage());
                }
            });
            return card("Check In", confirm, row(checkIn, cancel));
        }
        return card("Check In", caption("Check-in opens on " + booking.getCheckIn() + " at 14:00."), cancel);
    }

    private String doorCode(Booking booking){
        return String.format("%04d", Math.abs(booking.getCode().hashCode()) % 10000);
    }

    private VBox otherBookings(Guest guest,Booking current){
        final TableView<Booking> table = new TableView<>();
        table.getColumns().add(column("Code", Booking::getCode, 90));
        table.getColumns().add(column("Room", b -> b.getRoomTypes() + " " + b.getRoomNumbers(), 160));
        table.getColumns().add(column("Check-in",Booking::getCheckIn, 100));
        table.getColumns().add(column("Check-out", Booking::getCheckOut, 100));
        table.getColumns().add(column("Total",b -> money(b.totalPrice()),90));
        table.getColumns().add(column("Status", b -> b.getStatus().name().replace('_', ' '), 110));
        for (Booking booking : app.getBookings().bookingsOf(guest)){
            if (booking != current){
                table.getItems().add(booking);
            }
        }
        table.setPrefHeight(200);
        table.setPlaceholder(new Label("No other bookings"));
        final Button cancel = new Button("Cancel Booking");
        cancel.setOnAction(e -> cancelBooking(table.getSelectionModel().getSelectedItem()));
        Button book = new Button("New Booking...");
        book.setOnAction(e -> app.show("Book a Room"));
        return card("Other Bookings", table, row(cancel, book));
    }

    private void cancelBooking(Booking booking){
        if (booking == null || !this.app.confirm("Cancel booking " + booking.getCode() + "?")){
            return;
        }
        try {
            this.app.getBookings().cancel(booking, this.app.getSession().today());
            this.app.refresh();
        } catch (ValidationException ex){
            this.app.error(ex.getMessage());
        }
    }

}
