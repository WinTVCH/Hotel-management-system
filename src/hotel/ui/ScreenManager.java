package hotel.ui;

import hotel.bookings.BookingCalendar;
import hotel.pricing.FixedAmountPromotion;
import hotel.pricing.LongStayPromotion;
import hotel.pricing.PercentPromotion;
import hotel.pricing.Promotion;
import hotel.rooms.Bungalow;
import hotel.rooms.FamilyRoom;
import hotel.rooms.Room;
import hotel.rooms.RoomRate;
import hotel.rooms.StandardRoom;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class ScreenManager {
    private final Stage stage;
    private final List<Room> rooms = new ArrayList<>();
    private final List<RoomRate> rates = new ArrayList<>();
    private final List<Promotion> promotions = new ArrayList<>();
    private final BookingCalendar calendar = new BookingCalendar();
    private int bookingCount = 0;

    public ScreenManager(Stage stage){
        this.stage = stage;
        this.rooms.add(new StandardRoom("101", 800));
        this.rooms.add(new StandardRoom("102", 800));
        this.rooms.add(new FamilyRoom("201", 1500, 1));
        this.rooms.add(new FamilyRoom("202", 1500, 0));
        this.rooms.add(new Bungalow("B1", 2500, 300));
        this.rooms.add(new Bungalow("B2", 2500, 300));
        this.rates.add(new RoomRate("ช่วงปีใหม่", "All", LocalDate.of(2026, 12, 29), LocalDate.of(2027, 1, 2), 20));
        this.promotions.add(new PercentPromotion("-", "ไม่ใช้โปรโมชัน", 0));
        this.promotions.add(new PercentPromotion("NEWYEAR", "ลด 10%", 10));
        this.promotions.add(new FixedAmountPromotion("SAVE500", "ลด 500 บาท", 500));
        this.promotions.add(new LongStayPromotion("STAY4", "พัก 4 คืนขึ้นไป ลด 15%", 4, 15));
    }

    public List<Room> getRooms(){
        return this.rooms;
    }
    public List<RoomRate> getRates(){
        return this.rates;
    }
    public List<Promotion> getPromotions(){
        return this.promotions;
    }
    public BookingCalendar getCalendar(){
        return this.calendar;
    }

    public String nextBookingCode(){
        this.bookingCount++;
        return String.format("BK%03d", this.bookingCount);
    }

    public void show(){
        final RoomScreen roomScreen = new RoomScreen(this);
        final BookingScreen bookingScreen = new BookingScreen(this);
        final BillingScreen billingScreen = new BillingScreen(this);
        final TabPane tabs = new TabPane();
        tabs.getTabs().add(new Tab("ห้องพัก", roomScreen.build()));
        tabs.getTabs().add(new Tab("จองห้อง", bookingScreen.build()));
        tabs.getTabs().add(new Tab("บิลและชำระเงิน", billingScreen.build()));
        final PreviewScreens previews = new PreviewScreens();
        tabs.getTabs().addAll(
                PreviewScreens.tab("หน้าหลัก", previews.dashboard()),
                PreviewScreens.tab("บริการ", previews.services()),
                PreviewScreens.tab("รายงาน", previews.reports()),
                PreviewScreens.tab("สำหรับแขก", previews.guestArea()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            roomScreen.refresh();
            bookingScreen.refresh();
            billingScreen.refresh();
        });
        this.stage.setTitle("Putter's Hotel");
        this.stage.setScene(new Scene(tabs, 1080, 660));
        this.stage.show();
    }
}
