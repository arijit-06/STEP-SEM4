import java.util.*;

/**
 * ============================================================
 * MAIN CLASS - FinancialTransactionAnalyzerApp
 * ============================================================
 *
 * Description:
 * This program simulates a Financial Transaction Analysis
 * System used by payment processors and fraud detection
 * engines to identify suspicious transaction patterns.
 *
 * The system processes large volumes of financial transactions
 * and performs multiple analytical checks including:
 *
 * 1. Classic Two-Sum
 *    Detects two transactions whose amounts sum to a
 *    specific target value.
 *
 * 2. Two-Sum with Time Window
 *    Detects pairs that sum to target but occurred
 *    within a specific time window (e.g., 1 hour).
 *
 * 3. K-Sum Transactions
 *    Detects K transactions whose amounts sum to
 *    a given target.
 *
 * 4. Duplicate Detection
 *    Identifies transactions with the same amount and
 *    merchant but different accounts (possible fraud).
 *
 * Core Data Structures Used:
 * - HashMap for O(1) complement lookup
 * - HashMap for grouping transactions
 * - Lists for storing transaction history
 *
 * Performance Considerations:
 * - Two-Sum lookup: O(n)
 * - HashMap lookup: O(1)
 * - K-Sum: recursive backtracking
 *
 * Use Cases:
 * - Fraud detection systems
 * - Cryptocurrency transaction monitoring
 * - Tax evasion analysis
 * - Duplicate payment detection
 *
 * @author Oreoz
 */

class Transaction {

    int id;
    double amount;
    String merchant;
    String account;
    long timestamp;

    public Transaction(int id, double amount, String merchant, String account, long timestamp) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.timestamp = timestamp;
    }
}

class TransactionAnalyzer {

    List<Transaction> transactions;

    public TransactionAnalyzer() {
        transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    /**
     * Classic Two-Sum Detection
     */
    public List<String> findTwoSum(double target) {

        Map<Double, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {

            double complement = target - t.amount;

            if (map.containsKey(complement)) {

                Transaction other = map.get(complement);

                result.add("(" + other.id + ", " + t.id + ")");
            }

            map.put(t.amount, t);
        }

        return result;
    }

    /**
     * Two-Sum with Time Window
     */
    public List<String> findTwoSumWithinWindow(double target, long windowMillis) {

        Map<Double, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {

            double complement = target - t.amount;

            if (map.containsKey(complement)) {

                Transaction other = map.get(complement);

                long diff = Math.abs(t.timestamp - other.timestamp);

                if (diff <= windowMillis) {
                    result.add("(" + other.id + ", " + t.id + ")");
                }
            }

            map.put(t.amount, t);
        }

        return result;
    }

    /**
     * K-Sum Detection
     */
    public List<List<Integer>> findKSum(int k, double target) {

        List<List<Integer>> result = new ArrayList<>();

        kSumHelper(0, k, target, new ArrayList<>(), result);

        return result;
    }

    private void kSumHelper(int index, int k, double target,
                            List<Integer> path,
                            List<List<Integer>> result) {

        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(path));
            return;
        }

        if (k <= 0 || index >= transactions.size())
            return;

        for (int i = index; i < transactions.size(); i++) {

            Transaction t = transactions.get(i);

            path.add(t.id);

            kSumHelper(i + 1, k - 1, target - t.amount, path, result);

            path.remove(path.size() - 1);
        }
    }

    /**
     * Duplicate Detection
     */
    public List<String> detectDuplicates() {

        Map<String, Set<String>> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {

            String key = t.amount + "_" + t.merchant;

            map.putIfAbsent(key, new HashSet<>());

            map.get(key).add(t.account);
        }

        for (String key : map.keySet()) {

            Set<String> accounts = map.get(key);

            if (accounts.size() > 1) {

                String[] parts = key.split("_");

                result.add(
                        "{amount:" + parts[0] +
                        ", merchant:" + parts[1] +
                        ", accounts:" + accounts + "}"
                );
            }
        }

        return result;
    }
}

public class FinancialTransactionAnalyzerApp {

    public static void main(String[] args) {

        TransactionAnalyzer analyzer = new TransactionAnalyzer();

        long baseTime = System.currentTimeMillis();

        analyzer.addTransaction(new Transaction(1, 500, "Store A", "acc1", baseTime));
        analyzer.addTransaction(new Transaction(2, 300, "Store B", "acc2", baseTime + 1000));
        analyzer.addTransaction(new Transaction(3, 200, "Store C", "acc3", baseTime + 2000));
        analyzer.addTransaction(new Transaction(4, 500, "Store A", "acc4", baseTime + 3000));

        System.out.println("Two-Sum (Target 500):");
        System.out.println(analyzer.findTwoSum(500));

        System.out.println("\nTwo-Sum within 1 hour:");
        System.out.println(analyzer.findTwoSumWithinWindow(500, 3600000));

        System.out.println("\nK-Sum (k=3, target=1000):");
        System.out.println(analyzer.findKSum(3, 1000));

        System.out.println("\nDuplicate Transactions:");
        System.out.println(analyzer.detectDuplicates());
    }
}