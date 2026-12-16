package model;

// Borrowing rules set by the Admin (Figure 2: BorrowingPolicy)
public class BorrowingPolicy {
    private int loanDays;
    private int maxBooks;
    private int serviceHoursPerDay;

    public BorrowingPolicy(int loanDays, int maxBooks, int serviceHoursPerDay) {
        this.loanDays = loanDays;
        this.maxBooks = maxBooks;
        this.serviceHoursPerDay = serviceHoursPerDay;
    }

    public int getLoanDays() { return loanDays; }
    public int getMaxBooks() { return maxBooks; }
    public int getServiceHoursPerDay() { return serviceHoursPerDay; }

    public void updatePolicy(int loanDays, int maxBooks, int serviceHoursPerDay) {
        if (loanDays < 1 || maxBooks < 1 || serviceHoursPerDay < 1) {
            throw new IllegalArgumentException("Every borrowing rule must be 1 or higher.");
        }
        this.loanDays = loanDays;
        this.maxBooks = maxBooks;
        this.serviceHoursPerDay = serviceHoursPerDay;
    }

    @Override
    public String toString() {
        return loanDays + "-day loan, max " + maxBooks + " books, " + serviceHoursPerDay + " service hrs/day";
    }
}
