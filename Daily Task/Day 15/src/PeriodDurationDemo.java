
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.Duration;

public class PeriodDurationDemo {

    public static void main(String[] args) {

        // PERIOD: Date-based calculation
        LocalDate startDate = LocalDate.of(2026, 1, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 3);

        Period period = Period.between(startDate, endDate);

        System.out.println("Period:");
        System.out.println("Years: " + period.getYears());
        System.out.println("Months: " + period.getMonths());
        System.out.println("Days: " + period.getDays());

        // DURATION: Time-based calculation
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(12, 30);

        Duration duration = Duration.between(startTime, endTime);

        System.out.println("\nDuration:");
        System.out.println("Hours: " + duration.toHours());
        System.out.println("Minutes: " + duration.toMinutes());
        System.out.println("Seconds: " + duration.toSeconds());

        // Additional Duration example
        Duration extra = Duration.ofMinutes(90);
        System.out.println("90 minutes in hours: " + extra.toHours());
    }
}
