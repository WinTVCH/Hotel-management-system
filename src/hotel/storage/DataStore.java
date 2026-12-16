package hotel.storage;

import hotel.bookings.Booking;
import hotel.bookings.BookingCalendar;
import hotel.bookings.Stay;
import hotel.extras.ExtraService;
import hotel.extras.LocalPartner;
import hotel.extras.TourActivity;
import hotel.finance.Invoice;
import hotel.housekeeping.HousekeepingTask;
import hotel.housekeeping.Inventory;
import hotel.people.AccountType;
import hotel.people.Guest;
import hotel.people.Person;
import hotel.people.Staff;
import hotel.people.UserAccount;
import hotel.pricing.Promotion;
import hotel.rooms.Property;
import hotel.rooms.Room;
import hotel.rooms.RoomRate;
import hotel.structures.AvailabilityIndex;
import hotel.structures.BinarySearcher;
import hotel.structures.HashIndex;
import hotel.structures.MergeSorter;
import hotel.structures.NameTrie;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private Property property = new Property("Putter's Hotel", "Nakhon Ratchasima");
    private List<UserAccount> accounts = new ArrayList<>();
    private HashIndex<String,UserAccount> accountIndex = new HashIndex<>();
    private List<Guest> guests = new ArrayList<>();
    private NameTrie guestNames = new NameTrie();
    private List<Staff> staff = new ArrayList<>();
    private List<RoomRate> rates = new ArrayList<>();
    private List<Promotion> promotions = new ArrayList<>();
    private List<ExtraService> services = new ArrayList<>();
    private List<TourActivity> activities = new ArrayList<>();
    private List<LocalPartner> partners = new ArrayList<>();
    private BookingCalendar calendar = new BookingCalendar();
    private HashIndex<String, Booking> bookingIndex = new HashIndex<>();
    private List<Stay> stays = new ArrayList<>();
    private List<HousekeepingTask> tasks = new ArrayList<>();
    private Inventory inventory = new Inventory();
    private AvailabilityIndex availability = new AvailabilityIndex(property, calendar);
    private Path dataDir;

    public Property getProperty(){
        return this.property;
    }

    public List<UserAccount> getAccounts(){
        return this.accounts;
    }

    public List<Guest> getGuests(){
        return this.guests;
    }

    public List<Staff> getStaff(){
        return this.staff;
    }

    public List<RoomRate> getRates(){
        return this.rates;
    }

    public List<Promotion> getPromotions(){
        return this.promotions;
    }

    public List<ExtraService> getServices(){
        return this.services;
    }

    public List<TourActivity> getActivities(){
        return this.activities;
    }

    public List<LocalPartner> getPartners(){
        return this.partners;
    }

    public BookingCalendar getCalendar(){
        return this.calendar;
    }

    public List<Booking> getBookings(){
        return this.calendar.getBookings();
    }

    public List<Stay> getStays(){
        return this.stays;
    }

    public List<HousekeepingTask> getTasks(){
        return this.tasks;
    }

    public Inventory getInventory(){
        return this.inventory;
    }

    public AvailabilityIndex getAvailability(){
        return this.availability;
    }

    public void addAccount(UserAccount account){
        this.accounts.add(account);
        this.accountIndex.put(account.getUsername().toLowerCase(), account);
        final Person owner = ownerOf(account);
        if (owner != null){
            owner.setAccount(account);
        }
    }

    public UserAccount findAccount(String username){
        if (username == null){
            return null;
        }
        final String normalizedUsername = username.trim().toLowerCase();
        return this.accountIndex.get(normalizedUsername);
    }

    public Person ownerOf(UserAccount account){
        if (account.getType() == AccountType.GUEST){
            return findGuestById(account.getOwnerId());
        }
        return findStaff(account.getOwnerId());
    }

    private UserAccount accountFor(AccountType type,int ownerId){
        for (UserAccount account : this.accounts){
            if (account.getType() == type && account.getOwnerId() == ownerId){
                return account;
            }
        }
        return null;
    }

    public void addGuest(Guest guest){
        this.guests.add(guest);
        this.guestNames.insert(guest);
        UserAccount account = accountFor(AccountType.GUEST, guest.getGuestId());
        if (account != null){
            guest.setAccount(account);
        }
    }

    public void reindexGuest(Guest guest){
        this.guestNames.remove(guest);
        this.guestNames.insert(guest);
    }

    public List<Guest> guestsById(){
        return new MergeSorter<Guest>((a,b) -> Integer.compare(a.getGuestId(), b.getGuestId())).sort(this.guests);
    }

    public Guest findGuestById(int guestId){
        return new BinarySearcher<Guest>(Guest::getGuestId).find(guestsById(),guestId);
    }

    public List<Guest> searchGuests(String prefix){
        if (prefix == null || prefix.isBlank()){
            return new ArrayList<>();
        }
        return this.guestNames.startsWith(prefix);
    }

    public void addStaff(Staff member){
        this.staff.add(member);
        UserAccount account = accountFor(AccountType.STAFF, member.getStaffId());
        if (account != null){
            member.setAccount(account);
        }
    }

    public Staff findStaff(int staffId){
        for (Staff member : this.staff){
            if (member.getStaffId() == staffId){
                return member;
            }
        }
        return null;
    }

    public Room findRoom(String number){
        return this.property.findRoom(number);
    }

    public Promotion findPromotion(String code){
        for (Promotion promotion : this.promotions){
            if (promotion.getCode().equalsIgnoreCase(code)){
                return promotion;
            }
        }
        return null;
    }

    public ExtraService findService(String id){
        for (ExtraService service : this.services){
            if (service.getId().equals(id)){
                return service;
            }
        }
        return null;
    }

    public TourActivity findActivity(String id){
        for (TourActivity activity : this.activities){
            if (activity.getId().equals(id)){
                return activity;
            }
        }
        return null;
    }

    public LocalPartner findPartner(String id){
        for (LocalPartner partner : this.partners){
            if (partner.getId().equals(id)){
                return partner;
            }
        }
        return null;
    }

    public void addBooking(Booking booking){
        booking.setRates(this.rates);
        this.calendar.add(booking);
        this.bookingIndex.put(booking.getCode().toUpperCase(), booking);
    }

    public Booking findBooking(String code){
        if (code == null){
            return null;
        }
        final String normalizedCode = code.trim().toUpperCase();
        return this.bookingIndex.get(normalizedCode);
    }

    public void addStay(Stay stay){
        this.stays.add(stay);
        stay.getBooking().getGuest().addStay(stay);
    }

    public Stay findStay(Booking booking){
        for (Stay stay : this.stays){
            if (stay.getBooking() == booking){
                return stay;
            }
        }
        return null;
    }

    public List<Stay> openStays(){
        List<Stay> result = new ArrayList<>();
        for (Stay stay : this.stays){
            if (stay.isOpen()){
                result.add(stay);
            }
        }
        return result;
    }

    public List<Invoice> getInvoices(){
        List<Invoice> result = new ArrayList<>();
        for (Stay stay : this.stays){
            if (stay.getInvoice() != null){
                result.add(stay.getInvoice());
            }
        }
        return result;
    }

    public List<Booking> bookingsOf(Guest guest){
        List<Booking> result = new ArrayList<>();
        for (Booking booking : this.calendar.getBookings()){
            if (!booking.isDeleted() && booking.getGuest() == guest){
                result.add(booking);
            }
        }
        return result;
    }

    public void addTask(HousekeepingTask task){
        tasks.add(task);
    }

    public int nextGuestId(){
        int max = 0;
        for (Guest guest : guests){
            max = Math.max(max, guest.getGuestId());
        }
        return max + 1;
    }

    public String nextBookingCode(){
        int max = 24000;
        for (Booking booking : this.calendar.getBookings()){
            max = Math.max(max, Integer.parseInt(booking.getCode().substring(3)));
        }
        return "BK-" + (max + 1);
    }

    public String nextInvoiceNumber(){
        int max = 1000;
        for (Invoice invoice : getInvoices()){
            max = Math.max(max, Integer.parseInt(invoice.getNumber().substring(4)));
        }
        return "INV-" + (max+1);
    }

    public int nextTaskId(){
        int max = 0;
        for (HousekeepingTask task : this.tasks){
            max = Math.max(max,task.getId());
        }
        return max + 1;
    }

    public void setDataDir(Path dataDir){
        this.dataDir = dataDir;
    }

    public void saveBookings() throws IOException{
        if (this.dataDir != null){
            new DataSaver(this).saveBookings(this.dataDir);
        }
    }

    public void save(){
        if (this.dataDir != null){
            new DataSaver(this).saveAll(this.dataDir);
        }
    }

}
