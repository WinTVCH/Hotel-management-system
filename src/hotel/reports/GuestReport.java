package hotel.reports;

import hotel.bookings.Stay;
import hotel.people.Guest;
import hotel.storage.DataStore;
import hotel.structures.MergeSorter;
import java.time.LocalDate;
import java.util.List;

public class GuestReport extends Report {

    public GuestReport(DataStore store,LocalDate from,LocalDate to){
        super("Guests", store,from, to);
    }

    @Override
    public String render(){
        final StringBuilder text = new StringBuilder(header());
        final MergeSorter<Guest> sorter = new MergeSorter<>(
                (first, second) -> first.getName().compareToIgnoreCase(second.getName()));
        final List<Guest> guests = sorter.sort(this.store.getGuests());
        text.append("Check-ins are for the selected period. Stays and balances are lifetime totals.\n");
        text.append(String.format("%-8s %-24s %9s %6s %14s %14s %s%n",
                "ID", "Name", "Check-ins", "Stays", "Paid (THB)", "Due (THB)", "Account"));
        int totalCheckIns = 0;
        int repeat = 0;
        for (Guest guest : guests){
            double paid = 0;
            double due = 0;
            int checkIns = 0;
            for (Stay stay : guest.getStays()){
                if (stay.getCheckedInAt() != null){
                    final LocalDate arrival = stay.getCheckedInAt().toLocalDate();
                    if (!arrival.isBefore(getFrom()) && !arrival.isAfter(getTo())){
                        checkIns++;
                    }
                }
                if (stay.getInvoice() != null){
                    paid += stay.getInvoice().paid();
                    due += stay.getInvoice().outstanding();
                }
            }
            final int stayCount = guest.getStays().size();
            if (stayCount > 1){
                repeat++;
            }
            final String hasAccount = guest.hasAccount() ? "yes" : "no";
            totalCheckIns += checkIns;
            text.append(String.format("%-8s %-24s %9d %6d %14s %14s %s%n",
                    guest.getCode(), guest.getName(), checkIns, stayCount, money(paid), money(due), hasAccount));
        }
        text.append("-".repeat(56)).append("\n");
        text.append("Guests: ").append(guests.size()).append(", repeat guests: ").append(repeat).append("\n");
        text.append("Check-ins in selected period: ").append(totalCheckIns).append("\n");
        return text.toString();
    }

}
