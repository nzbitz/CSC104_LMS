package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// Blocks a student's clearance because of an overdue book (Figure 2: ClearanceHold)
public class ClearanceHold {
    private String holdId;
    private Student student;
    private BorrowRecord record;     // the overdue loan that caused the hold
    private String status;           // "Blocked" or "Cleared"
    private int requiredHours;
    private int hoursRendered;
    private String clearedDate;
    private final ArrayList<ServiceSession> sessions = new ArrayList<>();

    public ClearanceHold(String holdId, Student student, BorrowRecord record, int requiredHours) {
        this.holdId = holdId;
        this.student = student;
        this.record = record;
        this.requiredHours = requiredHours;
        this.hoursRendered = 0;
        this.clearedDate = "";
        block();
    }

    public String getHoldId() { return holdId; }
    public Student getStudent() { return student; }
    public BorrowRecord getRecord() { return record; }
    public String getStatus() { return status; }
    public int getRequiredHours() { return requiredHours; }
    public int getHoursRendered() { return hoursRendered; }
    public String getClearedDate() { return clearedDate; }
    public ArrayList<ServiceSession> getSessions() { return sessions; }

    public boolean isBlocked() {
        return "Blocked".equals(status);
    }

    public int getRemainingHours() {
        return Math.max(0, requiredHours - hoursRendered);
    }

    public void setRequiredHours(int requiredHours) {
        if (requiredHours < 1) {
            throw new IllegalArgumentException("Required hours must be 1 or higher.");
        }
        this.requiredHours = requiredHours;
    }

    public void addSession(ServiceSession session) {
        sessions.add(session);
        hoursRendered += session.getHoursRendered();
    }

    public void block() {
        status = "Blocked";
    }

    public boolean canUnblock() {
        return hoursRendered >= requiredHours;
    }

    public void unblock() {
        if (!canUnblock()) {
            throw new IllegalStateException(student.getName() + " still needs " + getRemainingHours() + " service hour(s).");
        }
        status = "Cleared";
        clearedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
    }
}
