import java.util.*;

/**
 * ============================================================
 * MAIN CLASS - SearchAutocompleteApp
 * ============================================================
 *
 * Description:
 * This class represents the entry point of a Search Engine
 * Autocomplete System similar to Google or Amazon search.
 *
 * The system stores millions of search queries and suggests
 * the most popular queries as the user types a prefix.
 *
 * Example:
 * User types: "jav"
 *
 * Suggestions:
 * 1. "java tutorial"
 * 2. "javascript"
 * 3. "java download"
 *
 * Core Features Implemented:
 * - Stores search queries with frequency counts
 * - Fast prefix lookup using Trie data structure
 * - Returns top 10 suggestions ranked by popularity
 * - Updates frequency when a query is searched again
 * - Uses Min Heap to maintain top-K suggestions
 *
 * Architecture Concepts:
 * - HashMap<String, Integer> for query frequencies
 * - Trie for efficient prefix matching
 * - Min Heap (PriorityQueue) for ranking results
 * - Optimized lookup for sub-50ms responses
 *
 * Performance Considerations:
 * - Prefix search complexity: O(P + K log N)
 * - HashMap lookup: O(1)
 * - Trie traversal: O(prefix length)
 *
 * Use Cases:
 * - Google Search Autocomplete
 * - Amazon Product Suggestions
 * - IDE Code Completion
 *
 * Data Structures Used:
 * HashMap<query, frequency>
 * TrieNode (prefix tree)
 * PriorityQueue for Top-K results
 *
 * @author Oreoz
 */

class TrieNode {

    Map<Character, TrieNode> children;
    List<String> queries;

    public TrieNode() {
        children = new HashMap<>();
        queries = new ArrayList<>();
    }
}

class AutocompleteSystem {

    private TrieNode root;
    private Map<String, Integer> frequencyMap;

    public AutocompleteSystem() {
        root = new TrieNode();
        frequencyMap = new HashMap<>();
    }

    public void addQuery(String query) {

        frequencyMap.put(query, frequencyMap.getOrDefault(query, 0) + 1);

        TrieNode node = root;

        for (char c : query.toCharArray()) {

            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);

            node.queries.add(query);
        }
    }

    public List<String> search(String prefix) {

        TrieNode node = root;

        for (char c : prefix.toCharArray()) {

            if (!node.children.containsKey(c)) {
                return new ArrayList<>();
            }

            node = node.children.get(c);
        }

        PriorityQueue<String> minHeap = new PriorityQueue<>(
                (a, b) -> frequencyMap.get(a) - frequencyMap.get(b)
        );

        for (String q : node.queries) {

            minHeap.offer(q);

            if (minHeap.size() > 10) {
                minHeap.poll();
            }
        }

        List<String> results = new ArrayList<>();

        while (!minHeap.isEmpty()) {
            results.add(minHeap.poll());
        }

        Collections.reverse(results);

        return results;
    }

    public void updateFrequency(String query) {

        frequencyMap.put(query, frequencyMap.getOrDefault(query, 0) + 1);

        addQuery(query);
    }
}

public class SearchAutocompleteApp {

    public static void main(String[] args) {

        AutocompleteSystem system = new AutocompleteSystem();

        system.addQuery("java tutorial");
        system.addQuery("javascript");
        system.addQuery("java download");
        system.addQuery("java 21 features");
        system.addQuery("java streams");
        system.addQuery("java tutorial");
        system.addQuery("javascript");

        List<String> suggestions = system.search("jav");

        System.out.println("Suggestions for prefix 'jav':");

        int rank = 1;

        for (String s : suggestions) {

            System.out.println(
                    rank + ". " + s +
                    " (" + system.frequencyMap.get(s) + " searches)"
            );

            rank++;
        }

        system.updateFrequency("java 21 features");

        System.out.println("\nUpdated Frequency:");
        System.out.println("java 21 features → " +
                system.frequencyMap.get("java 21 features"));
    }
}