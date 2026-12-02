
import java.time.LocalDateTime;

public class DateTimeDemo {

    public static void main(String[] args) {

        // Current date and time
        LocalDateTime now = LocalDateTime.now();
        System.out.println("Current Date & Time: " + now);

        // Create a specific date and time
        LocalDateTime meeting = LocalDateTime.of(
                2026, 12, 10, 10, 30
        );
        System.out.println("Meeting: " + meeting);

        // Add hours
        System.out.println("After 5 hours: " + now.plusHours(5));

        // Add days
        System.out.println("After 2 days: " + now.plusDays(2));

        // Subtract minutes
        System.out.println("30 minutes earlier: " + now.minusMinutes(30));

        // Extract date and time
        System.out.println("Date: " + now.toLocalDate());
        System.out.println("Time: " + now.toLocalTime());

        // Compare date and time
        System.out.println("Is meeting after now? "
                + meeting.isAfter(now));
    }
}
