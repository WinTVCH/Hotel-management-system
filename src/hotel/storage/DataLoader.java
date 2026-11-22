package hotel.storage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {
    private DataStore store;

    public DataLoader(DataStore store){
        this.store = store;
    }

    public ImportReport loadAll(Path dataDir){
        final ImportReport report = new ImportReport();
        final List<JsonImporter<?>> importers = new ArrayList<>();
        importers.add(new UserImporter(this.store));
        importers.add(new GuestImporter(this.store));
        importers.add(new StaffImporter(this.store));
        importers.add(new RoomImporter(this.store));
        importers.add(new RoomRateImporter(this.store));
        importers.add(new PromotionImporter(this.store));
        importers.add(new LocalPartnerImporter(this.store));
        importers.add(new TourActivityImporter(this.store));
        importers.add(new ServiceImporter(this.store));
        importers.add(new BookingImporter(this.store));
        importers.add(new StayImporter(this.store));
        importers.add(new HousekeepingTaskImporter(this.store));
        importers.add(new SupplyImporter(store));
        for (JsonImporter<?> importer : importers){
            importer.importAll(dataDir, report);
        }
        this.store.setDataDir(dataDir);
        return report;
    }

}
