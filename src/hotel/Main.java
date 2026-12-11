package hotel;

import hotel.bookings.*;
import hotel.extras.*;
import hotel.finance.*;
import hotel.people.*;
import hotel.pricing.*;
import hotel.rooms.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args){
        final List<Room> rooms = new ArrayList<>();
        rooms.add(new StandardRoom("101", 800));
        rooms.add(new FamilyRoom("201", 1500, 1));
        rooms.add(new Bungalow("B1", 2500, 300));

        System.out.println("=== Rooms ===");
        for (final Room room : rooms){
            System.out.println(room.getRoomNumber() + "  " + room.getTypeName() + "  sleeps " + room.getCapacity() + "  rate/night " + room.calculateRate());
        }

        final LocalDate checkIn = LocalDate.of(2026, 12, 24);
        final LocalDate checkOut = LocalDate.of(2026, 12, 28);
        final List<RoomRate> rates = new ArrayList<>();
        rates.add(new RoomRate("Christmas", "Bungalow", LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 26), 20));

        final Guest guest = new Guest("Somchai Jaidee", "0812345678", "somchai@example.com", 1, "1100000000001");
        final Booking booking = new Booking("BK001", guest, checkIn, checkOut, BookingChannel.PHONE);
        booking.addRoom(rooms.get(2));
        booking.setRates(rates);
        booking.setPromotion(new LongStayPromotion("STAY4", "4 nights or more", 4, 10));

        System.out.println();
        System.out.println("=== Booking " + booking.getCode() + " ===");
        System.out.println("Guest     " + guest.getName());
        System.out.println("Room      " + booking.getRoomNumbers() + " (" + booking.getRoomTypes() + ")");
        System.out.println("Nights    " + booking.nights());
        for (LocalDate night = checkIn; night.isBefore(checkOut); night = night.plusDays(1)){
            System.out.println("  " + night + "  " + booking.nightlyRate(rooms.get(2), night));
        }
        System.out.println("Subtotal  " + booking.subtotal());
        System.out.println("Discount  " + booking.discount() + " (" + booking.getPromotion().getCode() + ")");
        System.out.println("Total     " + booking.totalPrice());

        final BookingCalendar calendar = new BookingCalendar();
        calendar.add(booking);
        System.out.println();
        System.out.println("=== Calendar ===");
        System.out.println("B1 free 25-27 Dec? " + calendar.isFree(rooms.get(2), LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 27)));
        System.out.println("101 free 25-27 Dec? " + calendar.isFree(rooms.get(0), LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 27)));

        final Stay stay = new Stay(booking, LocalDateTime.of(2026, 12, 24, 14, 0));
        final Invoice invoice = new Invoice("INV001", stay);
        invoice.addLine(new InvoiceLine("Room " + booking.getRoomNumbers(), booking.nights(), 0, booking.totalPrice()));

        final MealService breakfast = new MealService("M01", "Breakfast", 150, "Thai breakfast set", "Breakfast");
        breakfast.setQuantity(4);
        invoice.addCharge(breakfast);
        final LaundryService laundry = new LaundryService("L01", "Laundry", 80, "Wash and fold", true);
        laundry.setQuantity(2);
        invoice.addCharge(laundry);
        final TourPackage tour = new TourPackage("T01", "Village tour", 500, "Half-day tour");
        final LocalPartner partner = new LocalPartner("P01", "Ban Rak Thai", "0899999999", 10);
        tour.addActivity(new TourActivity("A01", "Tea farm", 90, 100, partner));
        tour.addActivity(new TourActivity("A02", "Boat ride", 60, 150, partner));
        tour.setQuantity(1);
        invoice.addCharge(tour);

        System.out.println();
        System.out.println("=== Invoice " + invoice.getNumber() + " ===");
        for (final InvoiceLine line : invoice.getLines()){
            System.out.println("  " + line.getItem() + "  x" + line.getQuantity() + "  " + line.getAmount());
        }
        System.out.println("Total        " + invoice.total());

        final CashPayment cash = new CashPayment(5000, 6000);
        cash.processPayment();
        invoice.addPayment(cash);
        System.out.println("Paid cash     " + cash.getAmount() + "  change " + cash.change());
        final Payment transfer = new TransferPayment(invoice.outstanding(), "KBANK-12345");
        transfer.processPayment();
        invoice.addPayment(transfer);
        System.out.println("Paid transfer " + transfer.getAmount() + "  ref " + transfer.getReference());
        System.out.println("Outstanding  " + invoice.outstanding() + "  paid in full? " + invoice.isPaid());
    }
}
