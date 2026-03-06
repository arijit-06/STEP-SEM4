import java.util.*;

/**
 * ============================================================
 * MAIN CLASS - plagiarismDetector
 * ============================================================
 *
 * Use Case 1: Academic Plagiarism Detection System
 *
 * Description:
 * This program simulates a plagiarism detection system
 * used by universities to compare student essays against
 * a database of previously submitted documents.
 *
 * Features:
 * - Breaks documents into n-grams
 * - Stores n-grams using a hash table
 * - Finds matching n-grams between documents
 * - Calculates similarity percentage
 * - Detects suspicious plagiarism
 *
 * The system uses hashing for fast lookup so that
 * comparisons run in O(n) time instead of O(n²).
 *
 * @author Oreoz
 */

public class PlagiarismDetector {

    private int n;

    private Map<String, Set<String>> ngramIndex;

    private Map<String, List<String>> documentNgrams;

    public PlagiarismDetector(int n) {
        this.n = n;
        ngramIndex = new HashMap<>();
        documentNgrams = new HashMap<>();
    }

    public static void main(String[] args) {

        System.out.println("=========================================");
        System.out.println(" Plagiarism Detection System v1.0 ");
        System.out.println("=========================================\n");

        PlagiarismDetector detector = new PlagiarismDetector(5);

        detector.addDocument("essay_089.txt",
                "machine learning is transforming modern technology and data science");

        detector.addDocument("essay_092.txt",
                "machine learning is transforming modern technology and data science with powerful algorithms");

        detector.analyzeDocument("essay_123.txt",
                "machine learning is transforming modern technology and data science");
    }

    public void addDocument(String docId, String content) {

        List<String> ngrams = generateNgrams(content);

        documentNgrams.put(docId, ngrams);

        for (String gram : ngrams) {

            ngramIndex.putIfAbsent(gram, new HashSet<>());

            ngramIndex.get(gram).add(docId);
        }
    }

    public void analyzeDocument(String docId, String content) {

        List<String> ngrams = generateNgrams(content);

        System.out.println("Analyzing: " + docId);
        System.out.println("Extracted " + ngrams.size() + " n-grams\n");

        Map<String, Integer> matchCounts = new HashMap<>();

        for (String gram : ngrams) {

            if (ngramIndex.containsKey(gram)) {

                for (String existingDoc : ngramIndex.get(gram)) {

                    matchCounts.put(existingDoc,
                            matchCounts.getOrDefault(existingDoc, 0) + 1);
                }
            }
        }

        for (String doc : matchCounts.keySet()) {

            int matches = matchCounts.get(doc);

            double similarity = (matches * 100.0) / ngrams.size();

            System.out.println(
                    "Found " + matches + " matching n-grams with \"" + doc + "\"");

            System.out.println(
                    "Similarity: " + String.format("%.2f", similarity) + "%");

            if (similarity > 50)
                System.out.println("PLAGIARISM DETECTED\n");

            else if (similarity > 10)
                System.out.println("Suspicious similarity\n");

            else
                System.out.println("Safe\n");
        }
    }

    private List<String> generateNgrams(String text) {

        List<String> grams = new ArrayList<>();

        String[] words = text.toLowerCase().split("\\s+");

        for (int i = 0; i <= words.length - n; i++) {

            StringBuilder gram = new StringBuilder();

            for (int j = 0; j < n; j++) {

                gram.append(words[i + j]);

                if (j != n - 1)
                    gram.append(" ");
            }

            grams.add(gram.toString());
        }

        return grams;
    }
}