import java.time.LocalDate;

public class Subscription {

    private final int subscriptionId;
    private final String customerName;
    private final LocalDate startDate;
    private final int validityDays;
    private final int gracePeriodDays;

    public Subscription(int subscriptionId, String customerName,
                        LocalDate startDate, int validityDays,
                        int gracePeriodDays) {

        if (subscriptionId <= 0 || customerName == null
                || startDate == null || validityDays <= 0
                || gracePeriodDays < 0) {
            throw new IllegalArgumentException("Invalid subscription details");
        }

        this.subscriptionId = subscriptionId;
        this.customerName = customerName;
        this.startDate = startDate;
        this.validityDays = validityDays;
        this.gracePeriodDays = gracePeriodDays;
    }

    public int getSubscriptionId() {
        return subscriptionId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public int getValidityDays() {
        return validityDays;
    }

    public int getGracePeriodDays() {
        return gracePeriodDays;
    }
}