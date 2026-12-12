package hotel.ui;

import hotel.bookings.Booking;
import hotel.bookings.BookingChannel;
import hotel.bookings.BookingStatus;
import hotel.people.Guest;
import hotel.pricing.Promotion;
import hotel.rooms.Room;

import java.time.LocalDate;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BookingScreen {
    private final ScreenManager manager;
    private final TextField nameInput = new TextField();
    private final TextField phoneInput = new TextField();
    private final ComboBox<Room> roomInput = new ComboBox<>();
    private final DatePicker checkInInput = new DatePicker(LocalDate.now().plusDays(1));
    private final DatePicker checkOutInput = new DatePicker(LocalDate.now().plusDays(3));
    private final ComboBox<Promotion> promoInput = new ComboBox<>();
    private final ComboBox<BookingChannel> channelInput = new ComboBox<>();
    private final TextArea result = new TextArea();
    private final ComboBox<String> bookingsToCancel = new ComboBox<>();

    public BookingScreen(ScreenManager manager){
        this.manager = manager;
    }

    public Parent build(){
        BookingDates.configure(this.checkInInput, this.checkOutInput);
        this.roomInput.setItems(FXCollections.observableArrayList(this.manager.getRooms()));
        this.roomInput.getSelectionModel().selectFirst();
        this.promoInput.setItems(FXCollections.observableArrayList(this.manager.getPromotions()));
        this.promoInput.getSelectionModel().selectFirst();
        this.channelInput.setItems(FXCollections.observableArrayList(BookingChannel.values()));
        this.channelInput.getSelectionModel().selectFirst();
        this.result.setEditable(false);
        this.result.setPrefRowCount(14);

        final GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("ชื่อแขก"), this.nameInput);
        form.addRow(1, new Label("เบอร์โทร"), this.phoneInput);
        form.addRow(2, new Label("ห้อง"), this.roomInput);
        form.addRow(3, new Label("เช็กอิน"), this.checkInInput);
        form.addRow(4, new Label("เช็กเอาต์"), this.checkOutInput);
        form.addRow(5, new Label("โปรโมชัน"), this.promoInput);
        form.addRow(6, new Label("ช่องทาง"), this.channelInput);

        final Button priceButton = new Button("คำนวณราคา");
        priceButton.setOnAction(e -> showPrice());
        final Button bookButton = new Button("ยืนยันการจอง");
        bookButton.setOnAction(e -> confirm());

        final Label title = new Label("จองห้องพัก");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        final FlowPane bookingActions = new FlowPane(8, 8, PreviewScreens.action("ค้นหาการจอง"),
                PreviewScreens.action("เช็กอิน"), PreviewScreens.action("เช็กเอาต์"));
        this.bookingsToCancel.setPromptText("เลือกรหัสการจอง");
        final Button cancel = new Button("ยกเลิกการจอง");
        cancel.disableProperty().bind(this.bookingsToCancel.valueProperty().isNull());
        cancel.setOnAction(e -> cancelSelected());
        final HBox cancellation = new HBox(8, this.bookingsToCancel, cancel);
        refresh();
        final VBox root = new VBox(10, title, form, new HBox(10, priceButton, bookButton), bookingActions, cancellation, this.result);
        root.setPadding(new Insets(16));
        return root;
    }

    private Booking makeBooking(String code){
        final String guestName = this.nameInput.getText().trim();
        final String guestPhone = this.phoneInput.getText().trim();
        final Guest guest = new Guest(guestName, guestPhone, "", 0, "");
        final LocalDate checkIn = this.checkInInput.getValue();
        final LocalDate checkOut = this.checkOutInput.getValue();
        final BookingChannel channel = this.channelInput.getValue();
        final Booking booking = new Booking(code, guest, checkIn, checkOut, channel);
        booking.addRoom(this.roomInput.getValue());
        booking.setRates(this.manager.getRates());
        booking.setPromotion(this.promoInput.getValue());
        return booking;
    }

    private String check(){
        if (this.nameInput.getText().trim().isEmpty()){
            return "กรุณาใส่ชื่อแขก";
        }
        final LocalDate checkIn = this.checkInInput.getValue();
        final LocalDate checkOut = this.checkOutInput.getValue();
        if (checkIn == null || checkOut == null){
            return "กรุณาเลือกวันที่";
        }
        final LocalDate today = LocalDate.now();
        if (checkIn.isBefore(today) || checkOut.isBefore(today)){
            return "วันที่จองต้องไม่เป็นวันที่ผ่านมาแล้ว";
        }
        if (!BookingDates.isValid(checkIn, checkOut)){
            return "วันเช็กเอาต์ต้องอยู่หลังวันเช็กอิน";
        }
        final Room room = this.roomInput.getValue();
        if (!this.manager.getCalendar().isFree(room, checkIn, checkOut)){
            return "ห้อง " + room.getRoomNumber() + " ไม่ว่างในช่วงนี้";
        }
        return null;
    }

    private void showPrice(){
        final String problem = check();
        if (problem != null){
            this.result.setText(problem);
            return;
        }
        final Booking quote = makeBooking("-");
        this.result.setText(describe(quote));
    }

    private void confirm(){
        final String problem = check();
        if (problem != null){
            new Alert(Alert.AlertType.WARNING, problem).showAndWait();
            return;
        }
        final Booking booking = makeBooking(this.manager.nextBookingCode());
        this.manager.getCalendar().add(booking);
        refresh();
        this.bookingsToCancel.setValue(booking.getCode());
        this.result.setText("จองสำเร็จ รหัส " + booking.getCode() + "\n\n" + describe(booking));
        this.nameInput.clear();
        this.phoneInput.clear();
    }

    public void refresh(){
        final String selectedCode = this.bookingsToCancel.getValue();
        final LocalDate today = LocalDate.now();
        this.bookingsToCancel.setValue(null);
        this.bookingsToCancel.getItems().clear();
        for (Booking booking : this.manager.getCalendar().getBookings()){
            if (booking.canCancel(today)){
                this.bookingsToCancel.getItems().add(booking.getCode());
            }
        }
        if (this.bookingsToCancel.getItems().contains(selectedCode)){
            this.bookingsToCancel.setValue(selectedCode);
        }
    }

    private void cancelSelected(){
        final String code = this.bookingsToCancel.getValue();
        final LocalDate today = LocalDate.now();
        for (Booking booking : this.manager.getCalendar().getBookings()){
            if (booking.getCode().equals(code) && booking.canCancel(today)){
                final Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "ยืนยันการยกเลิกการจอง " + code + "?", ButtonType.YES, ButtonType.NO);
                if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES){
                    booking.setStatus(BookingStatus.CANCELLED);
                    refresh();
                    this.result.setText("ยกเลิกการจอง " + code + " แล้ว");
                }
                return;
            }
        }
        refresh();
    }

    private String describe(Booking booking){
        final Room room = booking.getRooms().get(0);
        final StringBuilder text = new StringBuilder();
        text.append("แขก ").append(booking.getGuest().getName()).append("  ห้อง ").append(room).append("\n");
        text.append(booking.nights()).append(" คืน\n");
        for (LocalDate night = booking.getCheckIn(); night.isBefore(booking.getCheckOut()); night = night.plusDays(1)){
            final double rate = booking.nightlyRate(room, night);
            text.append(String.format("  %s   %,.2f\n", night, rate));
        }
        text.append(String.format("ราคารวม   %,.2f%n", booking.subtotal()));
        text.append(String.format("ส่วนลด    %,.2f  (%s)%n", booking.discount(), booking.getPromotion().getDescription()));
        text.append(String.format("ยอดสุทธิ  %,.2f บาท", booking.totalPrice()));
        return text.toString();
    }
}
