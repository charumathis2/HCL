
import java.util.concurrent.*;

public class PriceAggregator {

    public static double fetchPrice(String supplier, double price) {

        System.out.println(supplier + " fetching price...");

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        if (supplier.equals("Supplier B")) {
            throw new RuntimeException("Supplier B unavailable");
        }

        System.out.println(supplier + " price: " + price);
        return price;
    }

    public static void main(String[] args) {

        long start = System.currentTimeMillis();

        CompletableFuture<Double> supplierA =
                CompletableFuture.supplyAsync(
                        () -> fetchPrice("Supplier A", 499.99));

        CompletableFuture<Double> supplierB =
                CompletableFuture.supplyAsync(
                        () -> fetchPrice("Supplier B", 459.99))
                        .exceptionally(ex -> {
                            System.out.println("Supplier B failed. Using fallback.");
                            return 0.0;
                        });

        CompletableFuture<Double> supplierC =
                CompletableFuture.supplyAsync(
                        () -> fetchPrice("Supplier C", 479.99));

        CompletableFuture<Void> allSuppliers =
                CompletableFuture.allOf(supplierA, supplierB, supplierC);

        allSuppliers.thenRun(() -> {

            double totalPrice =
                    supplierA.join() +
                    supplierB.join() +
                    supplierC.join();

            System.out.println("\nCombined supplier price: " + totalPrice);

            CompletableFuture<Double> gstPrice =
                    CompletableFuture.completedFuture(totalPrice)
                            .thenApply(price -> price * 1.18);

            CompletableFuture<Double> delivery =
                    CompletableFuture.supplyAsync(() -> 50.0);

            double finalAmount = gstPrice
                    .thenCombine(delivery, (price, charge) -> price + charge)
                    .join();

            System.out.printf("Final amount including GST and delivery: %.2f%n",
                    finalAmount);

        }).join();

        System.out.println("Total execution time: "
                + (System.currentTimeMillis() - start) + " ms");
    }
}
