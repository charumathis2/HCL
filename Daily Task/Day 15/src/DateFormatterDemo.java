
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateFormatterDemo {

    public static void main(String[] args) {

        // Current date
        LocalDate today = LocalDate.now();

        // Format date
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy");

        String formattedDate = today.format(formatter);

        System.out.println("Formatted Date: " + formattedDate);

        // Parse String into LocalDate
        LocalDate parsedDate =
                LocalDate.parse("25-12-2026", formatter);

        System.out.println("Parsed Date: " + parsedDate);

        // Format date and time
        LocalDateTime now = LocalDateTime.now();

        DateTimeFormatter dateTimeFormatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.println("Formatted DateTime: "
                + now.format(dateTimeFormatter));

        // Another format
        DateTimeFormatter readable =
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

        System.out.println("Readable Date: " + today.format(readable));
    }
}
