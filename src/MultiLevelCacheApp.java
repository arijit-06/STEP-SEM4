import java.util.*;

/**
 * ============================================================
 * MAIN CLASS - MultiLevelCacheApp
 * ============================================================
 *
 * Description:
 * This program simulates a Multi-Level Cache Hierarchy used
 * by large-scale video streaming platforms such as Netflix.
 *
 * The system uses three cache levels:
 *
 * L1 Cache (Memory)
 * - Stores the 10,000 most frequently accessed videos
 * - Implemented using LinkedHashMap with LRU eviction
 * - Extremely fast access (~0.5ms)
 *
 * L2 Cache (SSD)
 * - Stores 100,000 frequently accessed videos
 * - Slightly slower (~5ms)
 * - Also uses LRU eviction
 *
 * L3 Storage (Database)
 * - Contains all videos
 * - Slow access (~150ms)
 *
 * Core Features:
 * - Multi-level cache lookup
 * - LRU eviction strategy
 * - Promotion of frequently accessed videos
 * - Cache invalidation when content updates
 * - Cache hit ratio statistics
 *
 * Data Structures Used:
 * LinkedHashMap<videoId, VideoData>  → L1 cache
 * LinkedHashMap<videoId, VideoData>  → L2 cache
 * HashMap<videoId, VideoData>        → L3 database
 * HashMap<videoId, accessCount>      → Access tracking
 *
 * Use Cases:
 * - Netflix video caching
 * - CDN edge caching
 * - Database query caching
 *
 * @author Oreoz
 */

class VideoData {

    String videoId;
    String content;

    public VideoData(String videoId, String content) {
        this.videoId = videoId;
        this.content = content;
    }
}

class LRUCache<K, V> extends LinkedHashMap<K, V> {

    private int capacity;

    public LRUCache(int capacity) {
        super(capacity, 0.75f, true);
        this.capacity = capacity;
    }

    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}

class MultiLevelCache {

    private LRUCache<String, VideoData> L1;
    private LRUCache<String, VideoData> L2;
    private Map<String, VideoData> L3;

    private Map<String, Integer> accessCount;

    private int l1Hits = 0;
    private int l2Hits = 0;
    private int l3Hits = 0;

    private int totalRequests = 0;

    public MultiLevelCache() {

        L1 = new LRUCache<>(10000);
        L2 = new LRUCache<>(100000);
        L3 = new HashMap<>();

        accessCount = new HashMap<>();

        // Simulate database with many videos
        for (int i = 0; i < 200000; i++) {
            String id = "video_" + i;
            L3.put(id, new VideoData(id, "VideoContent_" + i));
        }
    }

    public VideoData getVideo(String videoId) {

        totalRequests++;

        long start = System.currentTimeMillis();

        if (L1.containsKey(videoId)) {

            l1Hits++;

            System.out.println("L1 Cache HIT (0.5ms)");

            updateAccess(videoId);

            return L1.get(videoId);
        }

        System.out.println("L1 Cache MISS (0.5ms)");

        if (L2.containsKey(videoId)) {

            l2Hits++;

            System.out.println("L2 Cache HIT (5ms)");

            VideoData data = L2.get(videoId);

            promoteToL1(videoId, data);

            updateAccess(videoId);

            return data;
        }

        System.out.println("L2 Cache MISS (5ms)");

        if (L3.containsKey(videoId)) {

            l3Hits++;

            System.out.println("L3 Database HIT (150ms)");

            VideoData data = L3.get(videoId);

            L2.put(videoId, data);

            updateAccess(videoId);

            return data;
        }

        System.out.println("Video not found.");

        return null;
    }

    private void updateAccess(String videoId) {

        accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);

        if (accessCount.get(videoId) > 5 && L2.containsKey(videoId)) {

            promoteToL1(videoId, L2.get(videoId));
        }
    }

    private void promoteToL1(String videoId, VideoData data) {

        L1.put(videoId, data);
        L2.remove(videoId);

        System.out.println("Promoted " + videoId + " to L1 cache");
    }

    public void invalidate(String videoId) {

        L1.remove(videoId);
        L2.remove(videoId);

        System.out.println("Cache invalidated for " + videoId);
    }

    public void getStatistics() {

        double l1Rate = (l1Hits * 100.0) / totalRequests;
        double l2Rate = (l2Hits * 100.0) / totalRequests;
        double l3Rate = (l3Hits * 100.0) / totalRequests;

        System.out.println("\nCache Statistics:");

        System.out.println("L1: Hit Rate " + String.format("%.2f", l1Rate) + "% Avg Time: 0.5ms");
        System.out.println("L2: Hit Rate " + String.format("%.2f", l2Rate) + "% Avg Time: 5ms");
        System.out.println("L3: Hit Rate " + String.format("%.2f", l3Rate) + "% Avg Time: 150ms");

        double overall = ((l1Hits + l2Hits) * 100.0) / totalRequests;

        System.out.println("Overall Hit Rate: " + String.format("%.2f", overall) + "%");
    }
}

public class MultiLevelCacheApp {

    public static void main(String[] args) {

        MultiLevelCache cache = new MultiLevelCache();

        cache.getVideo("video_123");
        cache.getVideo("video_123");

        cache.getVideo("video_99999");

        cache.getStatistics();

        cache.invalidate("video_123");
    }
}