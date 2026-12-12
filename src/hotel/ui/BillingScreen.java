package hotel.ui;

import hotel.bookings.Booking;
import hotel.bookings.BookingStatus;
import hotel.bookings.Stay;
import hotel.extras.LaundryService;
import hotel.extras.LocalPartner;
import hotel.extras.MealService;
import hotel.extras.TourActivity;
import hotel.extras.TourPackage;
import hotel.finance.CardPayment;
import hotel.finance.CashPayment;
import hotel.finance.Invoice;
import hotel.finance.InvoiceLine;
import hotel.finance.Payment;
import hotel.finance.TransferPayment;

import java.time.LocalDateTime;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class BillingScreen {
    private final ScreenManager manager;
    private final ComboBox<Booking> bookingInput = new ComboBox<>();
    private final Spinner<Integer> breakfastInput = new Spinner<>(0, 20, 0);
    private final Spinner<Integer> laundryInput = new Spinner<>(0, 20, 0);
    private final CheckBox expressInput = new CheckBox("ด่วน");
    private final CheckBox tourInput = new CheckBox("ทัวร์หมู่บ้าน (ไร่ชา + ล่องเรือ)");
    private final ComboBox<String> methodInput = new ComboBox<>();
    private final TextArea result = new TextArea();
    private int invoiceCount = 0;

    public BillingScreen(ScreenManager manager){
        this.manager = manager;
    }

    public Parent build(){
        this.bookingInput.setPromptText("ยังไม่มีการจอง");
        this.bookingInput.setConverter(new StringConverter<Booking>() {
            @Override
            public String toString(Booking booking){
                if (booking == null){
                    return "";
                }
                return booking.getCode() + "  " + booking.getDisplayName() + "  ห้อง " + booking.getRoomNumbers();
            }
            @Override
            public Booking fromString(String text){
                return null;
            }
        });
        this.methodInput.setItems(FXCollections.observableArrayList("เงินสด", "โอน", "บัตร"));
        this.methodInput.getSelectionModel().selectFirst();
        this.result.setEditable(false);
        this.result.setPrefRowCount(14);

        final GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("การจอง"), this.bookingInput);
        form.addRow(1, new Label("อาหารเช้า (ชุด)"), this.breakfastInput);
        form.addRow(2, new Label("ซักผ้า (ถุง)"), this.laundryInput, this.expressInput);
        form.addRow(3, new Label("ทัวร์"), this.tourInput);
        form.addRow(4, new Label("ชำระด้วย"), this.methodInput);

        final Button payButton = new Button("ออกบิลและชำระเงิน");
        payButton.setOnAction(e -> pay());

        final Label title = new Label("บิลและชำระเงิน");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        final VBox root = new VBox(10, title, form, payButton, this.result);
        root.setPadding(new Insets(16));
        return root;
    }

    public void refresh(){
        final Booking selected = this.bookingInput.getValue();
        this.bookingInput.setValue(null);
        this.bookingInput.getItems().clear();
        for (Booking booking : this.manager.getCalendar().getBookings()){
            if (booking.getStatus() != BookingStatus.CANCELLED){
                this.bookingInput.getItems().add(booking);
            }
        }
        if (this.bookingInput.getItems().contains(selected)){
            this.bookingInput.setValue(selected);
        }
    }

    private void pay(){
        final Booking booking = this.bookingInput.getValue();
        if (booking == null || booking.getStatus() == BookingStatus.CANCELLED){
            new Alert(Alert.AlertType.WARNING, "กรุณาเลือกการจองก่อน").showAndWait();
            return;
        }
        this.invoiceCount++;
        final Stay stay = new Stay(booking, LocalDateTime.now());
        final Invoice invoice = new Invoice(String.format("INV%03d", this.invoiceCount), stay);
        invoice.addLine(new InvoiceLine("ค่าห้อง " + booking.getRoomNumbers(), booking.nights(), 0, booking.totalPrice()));

        if (this.breakfastInput.getValue() > 0){
            final MealService breakfast = new MealService("M01", "อาหารเช้า", 150, "ชุดอาหารเช้า", "Breakfast");
            breakfast.setQuantity(this.breakfastInput.getValue());
            invoice.addCharge(breakfast);
        }
        if (this.laundryInput.getValue() > 0){
            final LaundryService laundry = new LaundryService("L01", "ซักผ้า", 80, "ซักอบพับ", this.expressInput.isSelected());
            laundry.setQuantity(this.laundryInput.getValue());
            invoice.addCharge(laundry);
        }
        if (this.tourInput.isSelected()){
            final LocalPartner partner = new LocalPartner("P01", "บ้านรักไทย", "0899999999", 10);
            final TourPackage tour = new TourPackage("T01", "ทัวร์หมู่บ้าน", 500, "ครึ่งวัน");
            tour.addActivity(new TourActivity("A01", "ไร่ชา", 90, 100, partner));
            tour.addActivity(new TourActivity("A02", "ล่องเรือ", 60, 150, partner));
            tour.setQuantity(1);
            invoice.addCharge(tour);
        }

        final Payment payment = makePayment(invoice.total());
        payment.processPayment();
        invoice.addPayment(payment);
        stay.setInvoice(invoice);

        final StringBuilder text = new StringBuilder("ใบแจ้งหนี้ " + invoice.getNumber() + "  (" + booking.getCode() + " " + booking.getDisplayName() + ")\n\n");
        for (final InvoiceLine line : invoice.getLines()){
            text.append(String.format("%-24s x%d   %,.2f%n", line.getItem(), line.getQuantity(), line.getAmount()));
        }
        text.append(String.format("%nยอดรวม     %,.2f%n", invoice.total()));
        text.append(String.format("ชำระแล้ว    %,.2f  (%s %s)%n", invoice.paid(), payment.getMethod(), payment.getReference()));
        if (payment instanceof CashPayment){
            text.append(String.format("เงินทอน     %,.2f%n", ((CashPayment) payment).change()));
        }
        String paidLabel = "";
        if (invoice.isPaid()){
            paidLabel = "ชำระครบแล้ว";
        }
        text.append(String.format("คงค้าง      %,.2f  %s", invoice.outstanding(), paidLabel));
        this.result.setText(text.toString());
    }

    private Payment makePayment(double amount){
        final String method = this.methodInput.getValue();
        if (method.equals("โอน")){
            return new TransferPayment(amount, "TRF" + System.currentTimeMillis() % 100000);
        }
        if (method.equals("บัตร")){
            return new CardPayment(amount, "4242");
        }
        return new CashPayment(amount, Math.ceil(amount / 1000) * 1000);
    }
}
