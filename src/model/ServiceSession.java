package model;

// One day of library service rendered by a blocked student (Figure 2: ServiceSession)
public class ServiceSession {
    private String sessionId;
    private String serviceDate;
    private int hoursRendered;
    private String verifiedBy;

    public ServiceSession(String sessionId, String serviceDate, int hoursRendered) {
        this.sessionId = sessionId;
        this.serviceDate = serviceDate;
        this.hoursRendered = hoursRendered;
        this.verifiedBy = "";
    }

    public String getSessionId() { return sessionId; }
    public String getServiceDate() { return serviceDate; }
    public int getHoursRendered() { return hoursRendered; }
    public String getVerifiedBy() { return verifiedBy; }

    // Librarian confirms the hours were really rendered
    public void verify(String librarianName) {
        this.verifiedBy = librarianName;
    }
}
