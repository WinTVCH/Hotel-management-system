package hotel.storage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ImportReport {
    private Map<String,Integer> loaded = new LinkedHashMap<>();
    private List<ItemError> errors = new ArrayList<>();

    public void addLoaded(String fileName, int count){
        this.loaded.put(fileName,count);
    }

    public void addError(ItemError error){
        this.errors.add(error);
    }

    public boolean hasErrors(){
        return !this.errors.isEmpty();
    }

    public List<ItemError> getErrors(){
        return this.errors;
    }

    public int totalLoaded(){
        int total = 0;
        for (int count : this.loaded.values()){
            total += count;
        }
        return total;
    }

    public String summary(){
        final StringBuilder text = new StringBuilder();
        text.append("Loaded ").append(totalLoaded()).append(" records from ").append(this.loaded.size()).append(" files");
        for (ItemError error : this.errors){
            text.append("\n").append(error);
        }
        return text.toString();
    }

}
