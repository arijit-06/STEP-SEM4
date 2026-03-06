import java.util.*;

/**
 * ============================================================
 * MAIN CLASS - UsernameAvailabilityApp
 * ============================================================
 *
 * Use Case 1: Application Entry & Welcome Message
 *
 * Description:
 * This class represents the entry point of the
 * Social Media Username Availability Checker.
 *
 * At this stage, the application:
 * - Starts execution from the main() method
 * - Displays a welcome message
 * - Shows application version
 *
 * The system simulates a username availability checker
 * used in large platforms like Twitter or Instagram.
 *
 * Key Features Implemented:
 * - O(1) username lookup using HashMap
 * - Suggest alternative usernames
 * - Track most attempted usernames
 * - Simulate high-frequency checks
 *
 * The goal is to demonstrate a scalable
 * real-time username checking system.
 *
 * @author Oreoz
 */

public class UserNameHash {

    public static void main(String[] args) {

        System.out.println("=====================================");
        System.out.println(" Social Media Username Checker v1.0 ");
        System.out.println("=====================================\n");

        UsernameService service = new UsernameService();

        service.registerUser("oreoz", 101);
        service.registerUser("admin", 1);
        service.registerUser("oreojitz", 102);

        System.out.println("Check 'oreoz': "
                + service.checkAvailability("oreoz"));

        System.out.println("Check 'jane_smith': "
                + service.checkAvailability("jane_smith"));

        System.out.println("\nSuggestions for 'john_doe':");
        System.out.println(service.suggestAlternatives("john_doe"));

        service.checkAvailability("admin");
        service.checkAvailability("admin");
        service.checkAvailability("admin");
        service.checkAvailability("john_doe");

        System.out.println("\nMost attempted username: "
                + service.getMostAttempted());
    }
}

/**
 * ============================================================
 * SERVICE CLASS - UsernameService
 * ============================================================
 *
 * Handles:
 * - Username lookup
 * - Username registration
 * - Suggestion generation
 * - Attempt frequency tracking
 *
 * Data Structures Used:
 * - HashMap<String, Integer> userDatabase
 * - HashMap<String, Integer> attemptFrequency
 *
 * Lookup Complexity: O(1)
 */

class UsernameService {

    private Map<String, Integer> userDatabase;

    private Map<String, Integer> attemptFrequency;

    public UsernameService() {
        userDatabase = new HashMap<>();
        attemptFrequency = new HashMap<>();
    }

    public void registerUser(String username, int userId) {
        userDatabase.put(username, userId);
    }

    public boolean checkAvailability(String username) {

        // Track attempts
        attemptFrequency.put(
                username,
                attemptFrequency.getOrDefault(username, 0) + 1
        );

        return !userDatabase.containsKey(username);
    }

    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            String candidate = username + i;
            if (!userDatabase.containsKey(candidate))
                suggestions.add(candidate);
        }

        if (username.contains("_")) {
            String candidate = username.replace("_", ".");
            if (!userDatabase.containsKey(candidate))
                suggestions.add(candidate);
        }

        String candidate = username + "2026";
        if (!userDatabase.containsKey(candidate))
            suggestions.add(candidate);

        return suggestions;
    }

    public String getMostAttempted() {

        String mostAttempted = null;
        int max = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + max + " attempts)";
    }
}