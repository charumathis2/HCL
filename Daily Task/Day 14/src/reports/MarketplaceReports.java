package reports;

import marketplace.model.Order;
import marketplace.model.OrderStatus;
import java.util.*;
import java.util.stream.Collectors;

public class MarketplaceReports {

    // 1. Revenue grouped by order status
    public static Map<OrderStatus, Double> revenueByStatus(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getStatus,
                        Collectors.summingDouble(Order::getTotalPrice)
                ));
    }

    // 2. Orders partitioned by completed status
    public static Map<Boolean, List<Order>> partitionByCompleted(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.partitioningBy(
                        order -> order.getStatus() == OrderStatus.COMPLETED
                ));
    }

    // 3. Total revenue
    public static double calculateTotalRevenue(List<Order> orders) {
        return orders.stream()
                .map(Order::getTotalPrice)
                .reduce(0.0, Double::sum);
    }

    // 4. Average order value
    public static double calculateAverageOrderValue(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.averagingDouble(Order::getTotalPrice));
    }

    // 5. Revenue by buyer
    public static Map<Integer, Double> revenueByBuyer(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getBuyerId,
                        Collectors.summingDouble(Order::getTotalPrice)
                ));
    }

    // 6. Order count by status
    public static Map<OrderStatus, Long> countByStatus(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getStatus,
                        Collectors.counting()
                ));
    }

    // 7. Convert orders into a map
    public static Map<Integer, Double> orderIdToTotal(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.toMap(
                        Order::getId,
                        Order::getTotalPrice
                ));
    }

    // 8. Join order IDs
    public static String joinedOrderIds(List<Order> orders) {
        return orders.stream()
                .map(order -> String.valueOf(order.getId()))
                .collect(Collectors.joining(", "));
    }

    // 9. Revenue summary
    public static DoubleSummaryStatistics revenueSummary(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.summarizingDouble(Order::getTotalPrice));
    }

    // 10. Top 3 buyers by revenue
    public static Map<Integer, Double> topThreeBuyers(List<Order> orders) {
        return revenueByBuyer(orders).entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
