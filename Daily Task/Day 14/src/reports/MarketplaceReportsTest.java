package reports;

import marketplace.model.Order;
import marketplace.model.OrderStatus;
import java.util.List;

public class MarketplaceReportsTest {

    public static void main(String[] args) {

        List<Order> orders = List.of(
            new Order(1, 101, 1, 10, 500),
            new Order(2, 102, 2, 5, 300),
            new Order(3, 101, 3, 8, 400),
            new Order(4, 103, 1, 6, 600)
        );

        orders.get(0).setStatus(OrderStatus.COMPLETED);
        orders.get(1).setStatus(OrderStatus.CONFIRMED);
        orders.get(2).setStatus(OrderStatus.CANCELLED);
        orders.get(3).setStatus(OrderStatus.COMPLETED);

        System.out.println("Revenue by Status: "
                + MarketplaceReports.revenueByStatus(orders));

        System.out.println("Partition by Completed: "
                + MarketplaceReports.partitionByCompleted(orders));

        System.out.println("Total Revenue: "
                + MarketplaceReports.calculateTotalRevenue(orders));

        System.out.println("Average Order Value: "
                + MarketplaceReports.calculateAverageOrderValue(orders));

        System.out.println("Revenue by Buyer: "
                + MarketplaceReports.revenueByBuyer(orders));

        System.out.println("Count by Status: "
                + MarketplaceReports.countByStatus(orders));

        System.out.println("Order ID to Total: "
                + MarketplaceReports.orderIdToTotal(orders));

        System.out.println("Joined Order IDs: "
                + MarketplaceReports.joinedOrderIds(orders));

        System.out.println("Revenue Summary: "
                + MarketplaceReports.revenueSummary(orders));

        System.out.println("Top 3 Buyers: "
                + MarketplaceReports.topThreeBuyers(orders));
    }
}