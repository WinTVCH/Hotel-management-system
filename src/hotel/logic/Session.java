package hotel.logic;

import hotel.people.AccountType;
import hotel.people.Guest;
import hotel.people.Person;
import hotel.people.Role;
import hotel.people.Staff;
import hotel.people.UserAccount;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Session {
    private final UserAccount account;
    private final Person person;
    private final LocalDateTime startedAt;

    public Session(UserAccount account,Person person){
        this.account = account;
        this.person = person;
        this.startedAt = LocalDateTime.now();
    }

    public UserAccount getAccount(){
        return this.account;
    }

    public Person getPerson(){
        return this.person;
    }

    public LocalDateTime getStartedAt(){
        return this.startedAt;
    }

    public boolean isGuest(){
        return this.account.getType() == AccountType.GUEST;
    }

    public Guest getGuest(){
        return isGuest() ? (Guest) this.person : null;
    }

    public Staff getStaff(){
        return isGuest() ? null : (Staff) this.person;
    }

    public boolean isManager(){
        return !isGuest() && getStaff().hasRole("Manager");
    }

    public List<String> getMenuItems(){
        if (isGuest()){
            final List<String> items = new ArrayList<>();
            items.add("My Stays");
            items.add("Book a Room");
            return items;
        }
        return getStaff().getMenuItems();
    }

    public String getRoleLabel(){
        if (isGuest()){
            return "Guest";
        }
        final Role role = getStaff().getMainRole();
        if (role == null){
            return "Staff";
        }
        return role.getName();
    }

    public LocalDate today(){
        return LocalDate.now();
    }

}
