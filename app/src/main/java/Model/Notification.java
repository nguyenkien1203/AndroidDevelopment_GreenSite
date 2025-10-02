package Model;

public class Notification {
    public String ownerName;
    public String message;

    public Notification(String ownerName, String message) {
        this.ownerName = ownerName;
        this.message = message;
    }

    public Notification() {
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
