package hotel.reports;

import hotel.bookings.Booking;
import hotel.finance.Invoice;
import hotel.finance.InvoiceLine;
import hotel.finance.Payment;
import hotel.storage.DataStore;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class RevenueReport extends Report {

    public RevenueReport(DataStore store,LocalDate from, LocalDate to){
        super("Revenue", store, from, to);
    }

    private boolean inPeriod(Payment payment){
        if (payment.getPaidAt() == null){
            return false;
        }
        final LocalDate day = payment.getPaidAt().toLocalDate();
        return !day.isBefore(getFrom()) && !day.isAfter(getTo());
    }

    @Override
    public String render(){
        final StringBuilder text = new StringBuilder(header());
        final Map<String, Double> byMethod = new LinkedHashMap<>();
        byMethod.put("Cash", 0.0);
        byMethod.put("Transfer",0.0);
        byMethod.put("Card",0.0);
        double rooms = 0;
        double services = 0;
        double discounts = 0;
        double outstanding = 0;
        int unpaidInvoices = 0;
        int paymentCount = 0;
        int invoiceCount = 0;
        for (Invoice invoice : this.store.getInvoices()){
            invoiceCount++;
            if (!invoice.isPaid()){
                unpaidInvoices++;
                outstanding += invoice.outstanding();
            }
            for (InvoiceLine line : invoice.getLines()){
                if (line.getAmount() < 0){
                    discounts += line.getAmount();
                } else if (line.getItem().startsWith("Room ")){
                    rooms += line.getAmount();
                } else {
                    services += line.getAmount();
                }
            }
            for (Payment payment : invoice.getPayments()){
                if (inPeriod(payment)){
                    addPaymentTotal(byMethod, payment);
                    paymentCount++;
                }
            }
        }
        for (Booking booking : store.getBookings()){
            final Payment deposit = booking.getDeposit();
            if (deposit != null && inPeriod(deposit) && store.findStay(booking) == null){
                addPaymentTotal(byMethod, deposit);
                paymentCount++;
            }
        }
        text.append("All invoices to date: ").append(invoiceCount).append("\n");
        text.append(String.format("  %-24s %14s%n", "Rooms",money(rooms)));
        text.append(String.format("  %-24s %14s%n", "Extra services", money(services)));
        text.append(String.format("  %-24s %14s%n", "Discounts",money(discounts)));
        text.append(String.format("  %-24s %14s%n", "Net charges (THB)", money(rooms + services + discounts)));
        text.append(String.format("  %-24s %14s%n", "Outstanding (THB)", money(outstanding)));
        text.append("Unpaid invoices: ").append(unpaidInvoices).append("\n");
        text.append("\nPayments in selected period: ").append(paymentCount).append("\n");
        double total = 0;
        for (Map.Entry<String,Double> entry : byMethod.entrySet()){
            text.append(String.format("  %-24s %14s%n",entry.getKey(),money(entry.getValue())));
            total += entry.getValue();
        }
        text.append("-".repeat(56)).append("\n");
        text.append(String.format("  %-24s %14s%n", "Total received (THB)", money(total)));
        return text.toString();
    }

    private void addPaymentTotal(Map<String, Double> byMethod, Payment payment){
        final String method = payment.getMethod();
        final Double previousTotal = byMethod.get(method);
        double total = payment.getAmount();
        if (previousTotal != null){
            total = previousTotal + total;
        }
        byMethod.put(method, total);
    }

}
