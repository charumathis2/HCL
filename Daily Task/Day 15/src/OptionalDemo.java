
import java.util.Optional;

public class OptionalDemo {

    public static void main(String[] args) {

        // 1. Optional.of()
        Optional<String> name = Optional.of("Charu");
        System.out.println("of(): " + name);

        // 2. Optional.ofNullable()
        String value = null;
        Optional<String> nullable = Optional.ofNullable(value);
        System.out.println("ofNullable(): " + nullable);

        // 3. Optional.empty()
        Optional<String> empty = Optional.empty();
        System.out.println("empty(): " + empty);

        // 4. map()
        Optional<String> upper = name.map(String::toUpperCase);
        System.out.println("map(): " + upper);

        // 5. flatMap()
        Optional<String> result = name.flatMap(
            n -> Optional.of(n.toLowerCase())
        );
        System.out.println("flatMap(): " + result);

        // 6. orElse()
        System.out.println("orElse(): " +
            nullable.orElse("Default Name"));

        // 7. orElseGet()
        System.out.println("orElseGet(): " +
            nullable.orElseGet(() -> "Generated Name"));

        // 8. orElseThrow()
        try {
            String username = empty.orElseThrow(
                () -> new IllegalArgumentException("Name not found")
            );
            System.out.println(username);
        } catch (IllegalArgumentException e) {
            System.out.println("Exception: " + e.getMessage());
        }
    }
}
