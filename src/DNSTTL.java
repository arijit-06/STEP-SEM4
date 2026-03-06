import java.util.*;

/**
 * ============================================================
 * MAIN CLASS - DNSCacheApp
 * ============================================================
 *
 * Use Case 1: DNS Cache with TTL
 *
 * Description:
 * This application simulates a DNS resolver cache that stores
 * domain-to-IP mappings to reduce lookup latency.
 *
 * Features Implemented:
 * - Domain → IP mapping cache
 * - TTL based expiration
 * - Automatic removal of expired entries
 * - LRU eviction when cache is full
 * - Cache hit / miss statistics
 * - Upstream DNS query simulation
 *
 * The system reduces lookup time from ~100ms network queries
 * to sub-millisecond cache retrievals.
 *
 * @author Oreoz
 */

public class DNSTTL {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=======================================");
        System.out.println(" DNS Cache Resolver v1.0 ");
        System.out.println("=======================================\n");

        DNSCache cache = new DNSCache(3);

        cache.resolve("google.com");
        cache.resolve("google.com");

        cache.resolve("openai.com");
        cache.resolve("github.com");

        cache.resolve("stackoverflow.com");

        Thread.sleep(2000);

        cache.resolve("google.com");

        System.out.println("\nCache Statistics:");
        cache.getCacheStats();
    }
}

/**
 * ============================================================
 * CLASS - DNSEntry
 * ============================================================
 *
 * Represents a cached DNS record.
 */

class DNSEntry {

    String domain;
    String ipAddress;
    long timestamp;
    long expiryTime;

    public DNSEntry(String domain, String ipAddress, int ttlSeconds) {

        this.domain = domain;
        this.ipAddress = ipAddress;

        this.timestamp = System.currentTimeMillis();
        this.expiryTime = timestamp + ttlSeconds * 1000;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

/**
 * ============================================================
 * CLASS - DNSCache
 * ============================================================
 *
 * Handles DNS caching operations including:
 * - lookup
 * - TTL expiration
 * - LRU eviction
 * - statistics tracking
 */

class DNSCache {

    private int capacity;

    private LinkedHashMap<String, DNSEntry> cache;

    private int hits = 0;
    private int misses = 0;

    public DNSCache(int capacity) {

        this.capacity = capacity;

        cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {

            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > DNSCache.this.capacity;
            }
        };

        startCleanupThread();
    }

    public synchronized String resolve(String domain) {

        long start = System.nanoTime();

        DNSEntry entry = cache.get(domain);

        if (entry != null) {

            if (!entry.isExpired()) {

                hits++;

                long end = System.nanoTime();

                System.out.println(
                        "resolve(\"" + domain + "\") → Cache HIT → "
                                + entry.ipAddress + " (" + ((end - start) / 1e6) + " ms)"
                );

                return entry.ipAddress;
            }

            else {

                System.out.println("resolve(\"" + domain + "\") → Cache EXPIRED");

                cache.remove(domain);
            }
        }

        misses++;

        String ip = queryUpstreamDNS(domain);

        DNSEntry newEntry = new DNSEntry(domain, ip, 5);

        cache.put(domain, newEntry);

        System.out.println(
                "resolve(\"" + domain + "\") → Cache MISS → Query upstream → "
                        + ip + " (TTL: 5s)"
        );

        return ip;
    }

    private String queryUpstreamDNS(String domain) {

        Random r = new Random();

        return "172.217." + r.nextInt(255) + "." + r.nextInt(255);
    }


    public void getCacheStats() {

        int total = hits + misses;

        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);

        System.out.println("Cache Hits: " + hits);
        System.out.println("Cache Misses: " + misses);
        System.out.println("Hit Rate: " + String.format("%.2f", hitRate) + "%");
    }

    private void startCleanupThread() {

        Thread cleaner = new Thread(() -> {

            while (true) {

                try {

                    Thread.sleep(3000);

                    synchronized (this) {

                        Iterator<Map.Entry<String, DNSEntry>> it = cache.entrySet().iterator();

                        while (it.hasNext()) {

                            Map.Entry<String, DNSEntry> entry = it.next();

                            if (entry.getValue().isExpired()) {

                                it.remove();
                            }
                        }
                    }

                } catch (InterruptedException e) {

                    e.printStackTrace();
                }
            }

        });

        cleaner.setDaemon(true);
        cleaner.start();
    }
}