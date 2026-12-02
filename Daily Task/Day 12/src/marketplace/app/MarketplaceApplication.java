
package marketplace.app;

import marketplace.model.*;
import marketplace.service.MarketplaceService;
import marketplace.exception.*;

import java.util.Scanner;

public class MarketplaceApplication {

    private static final Scanner sc = new Scanner(System.in);
    private static final MarketplaceService service = new MarketplaceService();

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== FARMERS' CROP MARKETPLACE =====");
            System.out.println("1. Farmer Portal");
            System.out.println("2. Buyer Portal");
            System.out.println("3. View All Orders");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = readInt();

            try {
                switch (choice) {
                    case 1 -> farmerMenu();
                    case 2 -> buyerMenu();
                    case 3 -> service.getAllOrders().forEach(System.out::println);
                    case 4 -> {
                        System.out.println("Thank you for using the marketplace!");
                        return;
                    }
                    default -> System.out.println("Invalid choice!");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void farmerMenu() {
        System.out.println("\n--- FARMER PORTAL ---");
        System.out.println("1. Register Farmer");
        System.out.println("2. Add Crop");
        System.out.println("3. View All Crops");
        System.out.println("4. Update Crop");
        System.out.println("5. Remove Crop");
        System.out.print("Enter choice: ");

        int choice = readInt();

        switch (choice) {
            case 1 -> {
                System.out.print("Name: ");
                String name = sc.nextLine();
                System.out.print("Phone: ");
                String phone = sc.nextLine();
                System.out.print("Location: ");
                String location = sc.nextLine();

                System.out.println(service.registerFarmer(name, phone, location));
            }
            case 2 -> {
                System.out.print("Farmer ID: ");
                int farmerId = readInt();
                System.out.print("Crop Name: ");
                String name = sc.nextLine();
                System.out.print("Category: ");
                String category = sc.nextLine();
                System.out.print("Quantity (kg): ");
                double quantity = readDouble();
                System.out.print("Price per kg: ");
                double price = readDouble();

                System.out.println(service.addCrop(
                        farmerId, name, category, quantity, price));
            }
            case 3 -> service.getAvailableCrops().forEach(System.out::println);
            case 4 -> {
                System.out.print("Crop ID: ");
                int id = readInt();
                System.out.print("New quantity: ");
                double quantity = readDouble();
                System.out.print("New price: ");
                double price = readDouble();

                service.updateCrop(id, quantity, price);
                System.out.println("Crop updated successfully!");
            }
            case 5 -> {
                System.out.print("Crop ID: ");
                service.removeCrop(readInt());
                System.out.println("Crop removed successfully!");
            }
            default -> System.out.println("Invalid choice!");
        }
    }

    private static void buyerMenu() {
        System.out.println("\n--- BUYER PORTAL ---");
        System.out.println("1. Register Buyer");
        System.out.println("2. View Available Crops");
        System.out.println("3. Search Crops");
        System.out.println("4. Place Order");
        System.out.println("5. View My Orders");
        System.out.println("6. Update Order Status");
        System.out.print("Enter choice: ");

        int choice = readInt();

        switch (choice) {
            case 1 -> {
                System.out.print("Name: ");
                String name = sc.nextLine();
                System.out.print("Phone: ");
                String phone = sc.nextLine();
                System.out.print("Location: ");
                String location = sc.nextLine();

                System.out.println(service.registerBuyer(name, phone, location));
            }
            case 2 -> service.getAvailableCrops().forEach(System.out::println);
            case 3 -> {
                System.out.print("Enter crop name or category: ");
                String keyword = sc.nextLine();
                service.searchCrops(keyword).forEach(System.out::println);
            }
            case 4 -> {
                System.out.print("Buyer ID: ");
                int buyerId = readInt();
                System.out.print("Crop ID: ");
                int cropId = readInt();
                System.out.print("Quantity (kg): ");
                double quantity = readDouble();

                System.out.println(service.placeOrder(buyerId, cropId, quantity));
            }
            case 5 -> {
                System.out.print("Buyer ID: ");
                service.getBuyerOrders(readInt()).forEach(System.out::println);
            }
            case 6 -> {
                System.out.print("Order ID: ");
                int orderId = readInt();
                System.out.println("1.PLACED 2.CONFIRMED 3.REJECTED 4.COMPLETED 5.CANCELLED");
                int statusChoice = readInt();

                OrderStatus[] statuses = OrderStatus.values();

                if (statusChoice < 1 || statusChoice > statuses.length) {
                    System.out.println("Invalid status!");
                    return;
                }

                service.updateOrderStatus(orderId, statuses[statusChoice - 1]);
                System.out.println("Order status updated!");
            }
            default -> System.out.println("Invalid choice!");
        }
    }

    private static int readInt() {
        int value = sc.nextInt();
        sc.nextLine();
        return value;
    }

    private static double readDouble() {
        double value = sc.nextDouble();
        sc.nextLine();
        return value;
    }
}
