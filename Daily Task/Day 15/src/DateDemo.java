
import java.time.LocalDate;

public class DateDemo {

    public static void main(String[] args) {

        // Current date
        LocalDate today = LocalDate.now();
        System.out.println("Today: " + today);

        // Create a specific date
        LocalDate joiningDate = LocalDate.of(2026, 1, 15);
        System.out.println("Joining Date: " + joiningDate);

        // Add days
        System.out.println("After 30 days: " + today.plusDays(30));

        // Add months
        System.out.println("After 3 months: " + today.plusMonths(3));

        // Subtract days
        System.out.println("Yesterday: " + today.minusDays(1));

        // Compare dates
        System.out.println("Is today after joining date? "
                + today.isAfter(joiningDate));

        // Calculate days between dates
        long daysRemaining = java.time.temporal.ChronoUnit.DAYS
                .between(today, today.plusDays(30));

        System.out.println("Days remaining: " + daysRemaining);
    }
}
