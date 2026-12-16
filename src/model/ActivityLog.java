package model;

// Represents a single Recent Activity entry on the Admin Dashboard
public class ActivityLog {
    private String message;
    private String actorInfo;

    public ActivityLog(String message, String actorInfo) {
        this.message = message;
        this.actorInfo = actorInfo;
    }

    public String getMessage() { return message; }
    public String getActorInfo() { return actorInfo; }
}
