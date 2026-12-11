package hotel.storage;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import hotel.finance.CardPayment;
import hotel.finance.CashPayment;
import hotel.finance.Payment;
import hotel.finance.TransferPayment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class JsonImporter<T> {
    private final String fileName;
    protected DataStore store;

    public JsonImporter(String fileName, DataStore store){
        this.fileName = fileName;
        this.store = store;
    }

    public String getFileName(){
        return this.fileName;
    }

    public List<T> importAll(Path dataDir,ImportReport report){
        final List<T> items = new ArrayList<>();
        final Path file = dataDir.resolve(this.fileName);
        String text;
        try {
            if (Files.exists(file)){
                text = Files.readString(file);
            } else {
                text = "";
            }
        } catch (IOException e){
            report.addError(new ItemError(this.fileName,-1,e.getMessage()));
            return items;
        }
        if (text.isBlank()){
            report.addLoaded(this.fileName, 0);
            return items;
        }
        JsonArray array;
        try {
            array = JsonParser.parseString(text).getAsJsonArray();
        } catch (RuntimeException e){
            report.addError(new ItemError(this.fileName, -1, "Not a JSON array"));
            return items;
        }
        for (int index = 0; index < array.size(); index++){
            try {
                final JsonObject object = array.get(index).getAsJsonObject();
                final T item = parseItem(object);
                addToStore(item);
                items.add(item);
            } catch (RuntimeException e){
                String message = e.getMessage();
                if (message == null){
                    message = e.toString();
                }
                report.addError(new ItemError(this.fileName, index, message));
            }
        }
        report.addLoaded(this.fileName, items.size());
        return items;
    }

    protected abstract T parseItem(JsonObject item);

    protected abstract void addToStore(T item);

    protected String text(JsonObject item, String key){
        JsonElement value = item.get(key);
        if (value == null || value.isJsonNull()){
            throw new IllegalArgumentException("Missing \"" + key + "\"");
        }
        return value.getAsString();
    }

    protected String text(JsonObject item,String key,String fallback){
        JsonElement value = item.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsString();
    }

    protected double number(JsonObject item, String key){
        return Double.parseDouble(text(item, key));
    }

    protected double number(JsonObject item, String key, double fallback){
        final JsonElement value = item.get(key);
        if (value == null || value.isJsonNull()){
            return fallback;
        }
        return value.getAsDouble();
    }

    protected int integer(JsonObject item,String key){
        return Integer.parseInt(text(item,key));
    }

    protected int integer(JsonObject item, String key, int fallback){
        final JsonElement value = item.get(key);
        if (value == null || value.isJsonNull()){
            return fallback;
        }
        return value.getAsInt();
    }

    protected boolean flag(JsonObject item,String key, boolean fallback){
        final JsonElement value = item.get(key);
        if (value == null || value.isJsonNull()){
            return fallback;
        }
        return value.getAsBoolean();
    }

    protected LocalDate date(JsonObject item, String key){
        return LocalDate.parse(text(item, key));
    }

    protected LocalDateTime dateTime(JsonObject item, String key){
        String value = text(item, key, null);
        return value == null ? null : LocalDateTime.parse(value);
    }

    protected Payment payment(JsonObject item){
        final String method = text(item, "method");
        final double amount = number(item, "amount");
        final String reference = text(item, "reference", "");
        Payment payment;
        if (method.equals("Cash")){
            double received = amount;
            if (!reference.isEmpty()){
                received = Double.parseDouble(reference);
            }
            payment = new CashPayment(amount, received);
        } else if (method.equals("Transfer")){
            payment = new TransferPayment(amount, reference);
        } else if (method.equals("Card")){
            payment = new CardPayment(amount, reference);
        } else {
            throw new IllegalArgumentException("Unknown payment method " + method);
        }
        payment.setPaidAt(dateTime(item, "paidAt"));
        return payment;
    }

}
