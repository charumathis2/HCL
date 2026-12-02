
import java.util.*;
import java.util.function.*;

public class FilterEngine {

    public static void main(String[] args) {

        // 1. Product List
        List<Product> products = Arrays.asList(
            new Product(1, "Laptop", "Electronics", 55000, true),
            new Product(2, "Phone", "Electronics", 25000, true),
            new Product(3, "Headphones", "Electronics", 1500, false),
            new Product(4, "Shoes", "Fashion", 2000, true),
            new Product(5, "T-Shirt", "Fashion", 800, true),
            new Product(6, "Watch", "Accessories", 3000, false),
            new Product(7, "Bag", "Accessories", 1200, true),
            new Product(8, "Tablet", "Electronics", 18000, true)
        );

        // 2. Predicate - Filtering
        Predicate<Product> affordable =
                p -> p.getPrice() < 30000;

        Predicate<Product> electronics =
                p -> p.getCategory().equals("Electronics");

        Predicate<Product> available = Product::isInStock;

        // AND composition
        Predicate<Product> filteredProducts =
                affordable.and(electronics).and(available);

        System.out.println("=== Affordable Electronics In Stock ===");
        products.stream()
                .filter(filteredProducts)
                .forEach(System.out::println);

        // OR composition
        Predicate<Product> fashionOrAccessories =
                p -> p.getCategory().equals("Fashion")
                        || p.getCategory().equals("Accessories");

        System.out.println("\n=== Fashion or Accessories ===");
        products.stream()
                .filter(fashionOrAccessories)
                .forEach(System.out::println);

        // NEGATE
        System.out.println("\n=== Out of Stock Products ===");
        products.stream()
                .filter(available.negate())
                .forEach(System.out::println);

        // 3. Function - Transformation
        Function<Product, String> getName = Product::getName;

        Function<String, String> uppercase = String::toUpperCase;

        // andThen(): executes getName first, then uppercase
        Function<Product, String> productName =
                getName.andThen(uppercase);

        System.out.println("\n=== Product Names in Uppercase ===");
        products.stream()
                .map(productName)
                .forEach(System.out::println);

        // compose(): executes trimName first, then getLength
        Function<String, String> trimName = String::trim;

        Function<String, Integer> getLength = String::length;

        Function<String, Integer> nameLength =
                getLength.compose(trimName);

        System.out.println("\n=== Product Name Lengths ===");
        products.stream()
                .map(Product::getName)
                .map(nameLength)
                .forEach(System.out::println);

        // 4. Consumer - Performing an action
        Consumer<Product> display = System.out::println;

        System.out.println("\n=== All Products ===");
        products.forEach(display);

        // 5. Supplier - Providing a value
        Supplier<Product> defaultProduct =
                () -> new Product(
                        9, "Mouse", "Electronics", 700, true
                );

        System.out.println("\n=== Default Product ===");
        display.accept(defaultProduct.get());

        // 6. Custom Functional Interface
        ProductRule premiumProduct =
                p -> p.getPrice() > 10000;

        System.out.println("\n=== Premium Products ===");
        products.stream()
                .filter(premiumProduct::test)
                .forEach(System.out::println);

        // 7. Method References

        System.out.println("\n=== Method References ===");

        // Static method reference
        products.stream()
                .map(Product::getName)
                .map(String::valueOf)
                .forEach(System.out::println);

        // Instance method of a particular object
        Consumer<Product> printer = display;

        System.out.println("\n=== Instance Method Reference ===");
        products.stream()
                .limit(2)
                .forEach(printer);

        // Instance method of an arbitrary object
        System.out.println("\n=== Arbitrary Object Method Reference ===");
        products.stream()
                .map(Product::getName)
                .map(String::toLowerCase)
                .forEach(System.out::println);

        // Constructor reference
        Supplier<ArrayList<Product>> listSupplier =
                ArrayList::new;

        List<Product> newList = listSupplier.get();
        newList.addAll(products);

        System.out.println("\nCopied Product Count: "
                + newList.size());

        // 8. Effectively Final Variable Capture
        double minimumPrice = 1000;

        Predicate<Product> minimumPriceFilter =
                p -> p.getPrice() >= minimumPrice;

        System.out.println("\n=== Products Above Minimum Price ===");
        products.stream()
                .filter(minimumPriceFilter)
                .forEach(System.out::println);

        System.out.println("\n=== Filter Engine Completed ===");
    }
}
