import java.util.concurrent.locks.ReentrantLock;

public class Synchronize_Simulation {
    
 static String productName = "Wireless Headphones";
    static int stock = 3;
    static int totalCustomers = 5;

    static int initialStock = stock;
    static boolean[] purchaseResults = new boolean[totalCustomers];

    // Create a shared mutex lock
    static ReentrantLock lock = new ReentrantLock();

    static long startTime;

    // Milliseconds since the program started (used for log timestamps)
    static long elapsed() {
        return (System.nanoTime() - startTime) / 1_000_000;
    }

    static void purchase(int customerId) {

        System.out.println("[" + elapsed() + " ms] Customer " + customerId
                + " is waiting for the lock.");

        lock.lock();

        try {

            System.out.println("[" + elapsed() + " ms] Customer " + customerId
                    + " acquired the lock. Stock: " + stock);

            if (stock > 0) {

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                stock--;

                purchaseResults[customerId - 1] = true;

                System.out.println("[" + elapsed() + " ms] Customer " + customerId
                        + " purchased successfully. Stock is now " + stock + ".");

            } else {

                System.out.println("[" + elapsed() + " ms] Customer " + customerId
                        + " failed: Out of stock.");
            }

        } finally {

            System.out.println("[" + elapsed() + " ms] Customer " + customerId
                    + " released the lock.");

            lock.unlock();
        }
    }

    static void printSummary() {

        int successfulPurchases = 0;

        for (int i = 0; i < totalCustomers; i++) {

            if (purchaseResults[i]) {
                successfulPurchases++;
            }
        }

        int failedPurchases = totalCustomers - successfulPurchases;

        int oversoldQuantity = Math.max(0,
                successfulPurchases - initialStock);

        // Stock must match the purchases AND can never be negative
        boolean isConsistent =
                stock >= 0 && stock == initialStock - successfulPurchases;

        System.out.println("================================");
        System.out.println("      TRANSACTION SUMMARY");
        System.out.println("================================");

        System.out.println("Initial Stock        : " + initialStock);
        System.out.println("Total Customers      : " + totalCustomers);
        System.out.println("Successful Purchases : " + successfulPurchases);
        System.out.println("Failed Purchases     : " + failedPurchases);
        System.out.println("Final Stock          : " + stock);
        System.out.println("Oversold Quantity    : " + oversoldQuantity);
        System.out.println("Inventory Consistent : "
                + (isConsistent ? "YES" : "NO"));
        System.out.println("Total Time           : " + elapsed() + " ms");

        System.out.println("================================");

        if (oversoldQuantity > 0 || !isConsistent) {
            System.out.println("System Status: FAILED");
            System.out.println("Warning: Race condition detected!");
        } else {
            System.out.println("System Status: PASSED");
        }
    }

    public static void main(String[] args) {

        System.out.println("Online Shopping System");
        System.out.println("With Synchronization");
        System.out.println("----------------------------");

        System.out.println("Product: " + productName);
        System.out.println("Initial Stock: " + stock);
        System.out.println("Total Customers: " + totalCustomers);

        System.out.println("----------------------------");

        startTime = System.nanoTime();

        // Create and start customer threads
        Thread[] customers = new Thread[totalCustomers];

        for (int i = 0; i < totalCustomers; i++) {

            final int customerId = i + 1;

            customers[i] = new Thread(() -> {
                purchase(customerId);
            });

            customers[i].start();
        }

        // Wait for all customer threads to finish
        for (int i = 0; i < totalCustomers; i++) {

            try {
                customers[i].join();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        printSummary();
    }
}
