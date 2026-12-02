
import java.util.*;
import java.util.stream.Collectors;

public class SalesAnalytics {

    public static void main(String[] args) {

        List<Order> orders = new ArrayList<>();

        String[] customers = {"Arun", "Priya", "Kavin", "Meena", "Ravi"};
        String[] categories = {"Electronics", "Clothing", "Grocery", "Books"};
        String[] statuses = {"PLACED", "COMPLETED", "CANCELLED"};

        Random random = new Random(42);

        for (int i = 1; i <= 1000; i++) {
            List<String> products = Arrays.asList(
                "Product" + random.nextInt(10),
                "Product" + random.nextInt(10)
            );

            orders.add(new Order(
                i,
                customers[random.nextInt(customers.length)],
                categories[random.nextInt(categories.length)],
                products,
                100 + random.nextDouble() * 9000,
                statuses[random.nextInt(statuses.length)]
            ));
        }

        // 1. Total revenue by category
        System.out.println("\nRevenue by Category:");

        Map<String, Double> revenueByCategory = orders.stream()
            .collect(Collectors.groupingBy(
                Order::getCategory,
                Collectors.summingDouble(Order::getTotalAmount)
            ));

        revenueByCategory.forEach((category, revenue) ->
            System.out.printf("%s: ₹%.2f%n", category, revenue)
        );

        // 2. Top 3 customers by revenue
        System.out.println("\nTop 3 Customers:");

        orders.stream()
            .collect(Collectors.groupingBy(
                Order::getCustomerName,
                Collectors.summingDouble(Order::getTotalAmount)
            ))
            .entrySet()
            .stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(3)
            .forEach(System.out::println);

        // 3. Partition orders by status
        System.out.println("\nOrders Partitioned by Status:");

        Map<Boolean, List<Order>> partitioned = orders.stream()
            .collect(Collectors.partitioningBy(
                order -> order.getStatus().equals("COMPLETED")
            ));

        System.out.println("Completed: " + partitioned.get(true).size());
        System.out.println("Not completed: " + partitioned.get(false).size());

        // 4. Average basket size
        double averageBasketSize = orders.stream()
            .mapToInt(order -> order.getProducts().size())
            .average()
            .orElse(0);

        System.out.println("\nAverage Basket Size: " + averageBasketSize);

        // 5. Comma-joined product list
        String productList = orders.stream()
            .flatMap(order -> order.getProducts().stream())
            .distinct()
            .sorted()
            .collect(Collectors.joining(", "));

        System.out.println("\nProducts: " + productList);

        // 6. Summary statistics
        System.out.println("\nRevenue Summary:");

        DoubleSummaryStatistics summary = orders.stream()
            .collect(Collectors.summarizingDouble(Order::getTotalAmount));

        System.out.println(summary);

        // 7. Other stream operations
        long completedCount = orders.stream()
            .filter(order -> order.getStatus().equals("COMPLETED"))
            .count();

        boolean hasCancelled = orders.stream()
            .anyMatch(order -> order.getStatus().equals("CANCELLED"));

        System.out.println("\nCompleted Orders: " + completedCount);
        System.out.println("Has Cancelled Orders: " + hasCancelled);

        // 8. Sequential vs Parallel processing
        long start = System.nanoTime();

        double sequential = orders.stream()
            .mapToDouble(order -> cpuHeavyCalculation(order.getTotalAmount()))
            .sum();

        long sequentialTime = System.nanoTime() - start;

        start = System.nanoTime();

        double parallel = orders.parallelStream()
            .mapToDouble(order -> cpuHeavyCalculation(order.getTotalAmount()))
            .sum();

        long parallelTime = System.nanoTime() - start;

        System.out.println("\nSequential Result: " + sequential);
        System.out.println("Parallel Result: " + parallel);
        System.out.println("Sequential Time: " + sequentialTime / 1_000_000.0 + " ms");
        System.out.println("Parallel Time: " + parallelTime / 1_000_000.0 + " ms");
    }

    private static double cpuHeavyCalculation(double amount) {
        double result = amount;

        for (int i = 0; i < 10000; i++) {
            result = Math.sqrt(result * result + 1);
        }

        return result;
    }
}
