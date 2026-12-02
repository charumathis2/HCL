
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class TimeZoneDemo {

    public static void main(String[] args) {

        // Current time in IST
        ZonedDateTime ist = ZonedDateTime.now(
                ZoneId.of("Asia/Kolkata")
        );

        System.out.println("IST: " + ist);

        // Convert the same instant to UTC
        ZonedDateTime utc = ist.withZoneSameInstant(
                ZoneId.of("UTC")
        );

        System.out.println("UTC: " + utc);

        // Convert UTC back to IST
        ZonedDateTime convertedBack = utc.withZoneSameInstant(
                ZoneId.of("Asia/Kolkata")
        );

        System.out.println("Converted back to IST: " + convertedBack);

        // Add time in IST
        System.out.println("After 2 hours: " + ist.plusHours(2));

        // Display timezone
        System.out.println("Timezone: " + ist.getZone());
    }
}
