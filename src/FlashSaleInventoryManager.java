import java.util.*;
import java.util.concurrent.*;

/**
 * ============================================================
 * MAIN CLASS - FlashSaleInventoryApp
 * ============================================================
 *
 * Use Case 1: Flash Sale Inventory Management System
 *
 * Description:
 * This application simulates an inventory manager used
 * during high traffic flash sales such as Amazon Prime Day
 * or concert ticket releases.
 *
 * Features Implemented:
 * - Real-time stock tracking
 * - O(1) inventory lookup using HashMap
 * - Thread-safe purchase handling
 * - FIFO waiting list when stock runs out
 * - Instant stock availability checks
 *
 * The goal is to prevent overselling when thousands of
 * customers attempt to purchase limited stock simultaneously.
 *
 * @author Oreoz
 */

public class FlashSaleInventoryManager {
    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" Flash Sale Inventory Manager v1.0 ");
        System.out.println("========================================\n");

        InventoryManager manager = new InventoryManager();

        manager.addProduct("IPHONE15_256GB", 100);

        System.out.println(manager.checkStock("IPHONE15_256GB"));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));

        for(int i=1;i<=105;i++)
        {
            manager.purchaseItem("IPHONE15_256GB", 10000+i);
        }

        System.out.println("\nWaiting list:");
        manager.printWaitingList("IPHONE15_256GB");
    }
}

/**
 * ============================================================
 * SERVICE CLASS - InventoryManager
 * ============================================================
 *
 * Responsible for:
 * - Managing product stock
 * - Handling purchase requests
 * - Maintaining waiting lists
 *
 * Thread Safety:
 * Uses synchronized blocks to ensure atomic stock updates
 * under concurrent purchase attempts.
 */

class InventoryManager {

    private ConcurrentHashMap<String, Integer> stockMap;

    private ConcurrentHashMap<String, Queue<Integer>> waitingList;

    public InventoryManager()
    {
        stockMap = new ConcurrentHashMap<>();
        waitingList = new ConcurrentHashMap<>();
    }

    public void addProduct(String productId, int stock)
    {
        stockMap.put(productId, stock);
        waitingList.put(productId, new LinkedList<>());
    }

    public String checkStock(String productId)
    {
        int stock = stockMap.getOrDefault(productId, 0);
        return productId + " → " + stock + " units available";
    }

    public synchronized String purchaseItem(String productId, int userId)
    {
        int stock = stockMap.getOrDefault(productId, 0);

        if(stock > 0)
        {
            stock--;
            stockMap.put(productId, stock);

            return "User " + userId + " → Purchase Success, "
                    + stock + " units remaining";
        }
        else
        {
            Queue<Integer> queue = waitingList.get(productId);
            queue.add(userId);

            return "User " + userId + " → Added to waiting list, position #"
                    + queue.size();
        }
    }

    public void printWaitingList(String productId)
    {
        Queue<Integer> queue = waitingList.get(productId);

        if(queue.isEmpty())
        {
            System.out.println("No users waiting.");
            return;
        }

        int pos = 1;
        for(Integer user : queue)
        {
            System.out.println("Position " + pos + " → User " + user);
            pos++;
        }
    }
}