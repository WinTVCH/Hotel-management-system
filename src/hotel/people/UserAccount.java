package hotel.people;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserAccount {
    private String username,passwordHash;
    private AccountType type;
    private int ownerId;
    private boolean active;

    public UserAccount(String username, String passwordHash,AccountType type,int ownerId,boolean active){
        this.username = username;
        this.passwordHash = passwordHash;
        this.type = type;
        this.ownerId = ownerId;
        this.active = active;
    }

    public static UserAccount create(String username, String password, AccountType type,int ownerId){
        return new UserAccount(username,hash(password),type,ownerId, true);
    }

    public static String hash(String password){
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            final byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            final StringBuilder text = new StringBuilder();
            for (byte b : bytes){
                text.append(String.format("%02x", b));
            }
            return text.toString();
        } catch (NoSuchAlgorithmException e){
            throw new IllegalStateException(e);
        }
    }

    public boolean checkPassword(String password){
        return this.active && this.passwordHash.equals(hash(password));
    }

    public boolean changePassword(String oldPassword, String newPassword){
        if (!checkPassword(oldPassword)){
            return false;
        }
        this.passwordHash = hash(newPassword);
        return true;
    }

    public String getUsername(){
        return this.username;
    }

    public String getPasswordHash(){
        return this.passwordHash;
    }

    public AccountType getType(){
        return this.type;
    }

    public int getOwnerId(){
        return this.ownerId;
    }

    public boolean isActive(){
        return this.active;
    }
    public void setActive(boolean active){
        this.active = active;
    }

}
