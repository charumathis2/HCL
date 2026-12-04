import java.util.List;
import java.util.Map;
import java.util.Set;

sealed interface Shape permits Circle, Rectangle, Triangle {
}

record Circle(double radius) implements Shape {
    Circle {
        if (radius <= 0) {
            throw new IllegalArgumentException("Radius must be positive");
        }
    }
}

record Rectangle(double length, double width) implements Shape {
    Rectangle {
        if (length <= 0 || width <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
    }
}

record Triangle(double base, double height) implements Shape {
    Triangle {
        if (base <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
    }
}
record Invoice(int invoiceId, String customerName, double amount) {
}

public class ModernJavaLab {

    static double calculateArea(Shape shape) {
        return switch (shape) {
            case Circle c -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.length() * r.width();
            case Triangle t -> 0.5 * t.base() * t.height();
        };
    }
    static String generateInvoiceEmail(Invoice invoice) {

    return """
            Hello %s,

            Your invoice has been generated successfully.

            Invoice ID: %d
            Amount: Rs. %.2f

            Thank you for your purchase!
            """.formatted(
                invoice.customerName(),
                invoice.invoiceId(),
                invoice.amount()
            );
}

static void demonstrateStringMethods() {

    String name = "   Charu   ";

    // Remove leading and trailing whitespace
    System.out.println("Name: " + name.strip());

    // Check whether a string contains only whitespace
    String input = "     ";
    System.out.println("Is input blank? " + input.isBlank());

    // Split text into individual lines
    String message = """
            Welcome to Java
            Learning Modern Java
            Day 17 Task
            """;

    message.lines().forEach(System.out::println);

    // Repeat a string
    System.out.println("Java ".repeat(3));
}

static void demonstrateModernJava() {

    // var: local variable type inference
    var productName = "Laptop";
    var quantity = 5;

    System.out.println("Product: " + productName);
    System.out.println("Quantity: " + quantity);

    // Pattern matching with instanceof
    Object value = "Welcome to Modern Java";

    if (value instanceof String text) {
        System.out.println(text.toUpperCase());
    }
}



    public static void main(String[] args) {

    Shape circle = new Circle(5);
    Shape rectangle = new Rectangle(10, 5);
    Shape triangle = new Triangle(8, 6);

    System.out.println("Circle Area: " + calculateArea(circle));
    System.out.println("Rectangle Area: " + calculateArea(rectangle));
    System.out.println("Triangle Area: " + calculateArea(triangle));

    Invoice invoice = new Invoice(101, "Charu", 2500.50);

    System.out.println("\n--- INVOICE EMAIL ---");
    System.out.println(generateInvoiceEmail(invoice));
    // Immutable List
    List<String> products = List.of("Laptop", "Mobile", "Tablet");

    System.out.println("\nProducts: " + products);
  

    // Immutable Set
    Set<Integer> productIds = Set.of(101, 102, 103);

    System.out.println("Product IDs: " + productIds);

    // Immutable Map
    Map<Integer, String> productMap = Map.of(
        101, "Laptop",
        102, "Mobile",
        103, "Tablet"
    );

    System.out.println("Product Map: " + productMap);
    System.out.println("\n--- STRING METHODS ---");
    demonstrateStringMethods();
    System.out.println("\n--- VAR AND PATTERN MATCHING ---");
    demonstrateModernJava();
}
}
