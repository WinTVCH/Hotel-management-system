package hotel.storage;

public class ItemError {
    private String fileName;
    private int index;
    private String message;

    public ItemError(String fileName,int index, String message){
        this.fileName = fileName;
        this.index = index;
        this.message = message;
    }

    public String getFileName(){
        return this.fileName;
    }

    public int getIndex(){
        return this.index;
    }

    public String getMessage(){
        return this.message;
    }

    @Override
    public String toString(){
        if (this.index < 0){
            return this.fileName + ": " + this.message;
        }
        return this.fileName + " item " + this.index + ": " + this.message;
    }

}
