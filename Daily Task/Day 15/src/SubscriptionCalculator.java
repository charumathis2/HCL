
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SubscriptionCalculator {

    public static LocalDate calculateExpiryDate(Subscription subscription) {
        return subscription.getStartDate()
                .plusDays(subscription.getValidityDays());
    }

    public static long calculateDaysRemaining(Subscription subscription) {
        LocalDate today = LocalDate.now();
        LocalDate expiry = calculateExpiryDate(subscription);

        return ChronoUnit.DAYS.between(today, expiry);
    }

    public static LocalDate calculateGracePeriodEnd(Subscription subscription) {
        return calculateExpiryDate(subscription)
                .plusDays(subscription.getGracePeriodDays());
    }

    public static boolean isActive(Subscription subscription) {
        LocalDate today = LocalDate.now();
        return !today.isAfter(calculateExpiryDate(subscription));
    }

    public static void main(String[] args) {

        Subscription subscription = new Subscription(
                101,
                "Arun",
                LocalDate.now(),
                30,
                7
        );

        System.out.println("Customer: "
                + subscription.getCustomerName());

        System.out.println("Start Date: "
                + subscription.getStartDate());

        System.out.println("Expiry Date: "
                + calculateExpiryDate(subscription));

        System.out.println("Days Remaining: "
                + calculateDaysRemaining(subscription));

        System.out.println("Grace Period Ends: "
                + calculateGracePeriodEnd(subscription));

        System.out.println("Active: "
                + isActive(subscription));
    }
}
