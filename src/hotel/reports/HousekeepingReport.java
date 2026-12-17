package hotel.reports;

import hotel.housekeeping.HousekeepingTask;
import hotel.housekeeping.SupplyItem;
import hotel.housekeeping.TaskPriority;
import hotel.storage.DataStore;
import hotel.structures.TaskHeap;
import java.time.LocalDate;
import java.util.List;

public class HousekeepingReport extends Report {

    public HousekeepingReport(DataStore store, LocalDate from, LocalDate to){
        super("Housekeeping",store, from,to);
    }

    @Override
    public String render(){
        final StringBuilder text = new StringBuilder(header());
        final TaskHeap open = new TaskHeap();
        int done = 0;
        int created = 0;
        int unassigned = 0;
        int urgent = 0;
        for (HousekeepingTask task : this.store.getTasks()){
            if (task.getCreatedAt() != null){
                final LocalDate day = task.getCreatedAt().toLocalDate();
                if (!day.isBefore(getFrom()) && !day.isAfter(getTo())){
                    created++;
                }
            }
            if (task.isDone()){
                done++;
            } else {
                open.push(task);
                if (task.getAssignee() == null){
                    unassigned++;
                }
                if (task.getPriority() == TaskPriority.URGENT){
                    urgent++;
                }
            }
        }
        text.append("Tasks created in selected period: ").append(created).append("\n\n");
        text.append("Current workload across all dates\n");
        text.append("Urgent open tasks: ").append(urgent).append("\n");
        text.append("Awaiting assignment: ").append(unassigned).append("\n");
        text.append("Open tasks, most urgent first: ").append(open.size()).append("\n");
        for (HousekeepingTask task : open.toOrderedList()){
            text.append(String.format("  %-7s %-5s %-32s %s%n", task.getPriority(),task.getRoom().getRoomNumber(),task.getJob(), task.getAssigneeName()));
        }
        text.append("Finished tasks: ").append(done).append("\n\n");
        text.append("Supplies to reorder\n");
        final List<SupplyItem> lowStock = this.store.getInventory().lowStock();
        if (lowStock.isEmpty()){
            text.append("  (none)\n");
        }
        for (SupplyItem item : lowStock){
            text.append(String.format("  %-28s %4d left (reorder at %d)%n", item.getName(),item.getQuantity(), item.getReorderLevel()));
        }
        return text.toString();
    }

}
