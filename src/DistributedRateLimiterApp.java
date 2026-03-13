import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 * MAIN CLASS - DistributedRateLimiterApp
 * ============================================================
 *
 * Description:
 * This class represents the entry point of a Distributed
 * Token Bucket Rate Limiter used in large-scale API gateways.
 *
 * The system simulates rate limiting behavior used in
 * production systems like:
 * - AWS API Gateway
 * - GitHub API
 * - Stripe API
 *
 * Each client (identified by API key or IP address) is allowed
 * a maximum of 1000 requests per hour.
 *
 * Core Responsibilities:
 * - Track request counts per client
 * - Allow burst traffic within bucket capacity
 * - Refill tokens based on time
 * - Enforce strict request limits
 * - Provide clear responses when limits are exceeded
 *
 * Architecture Concepts:
 * - Hash table (ConcurrentHashMap) for O(1) client lookup
 * - Token Bucket Algorithm for rate limiting
 * - Atomic operations for thread-safe counters
 * - Time-based token refill logic
 * - Designed for distributed API gateway environments
 *
 * Performance Considerations:
 * - Rate limit check executes in ~O(1)
 * - ConcurrentHashMap enables multi-threaded access
 * - Minimal locking ensures sub-millisecond responses
 *
 * Data Structures Used:
 * HashMap<clientId, TokenBucket>
 *
 * TokenBucket contains:
 * - tokens
 * - lastRefillTime
 * - maxTokens
 * - refillRate
 *
 * Example Usage:
 * checkRateLimit("abc123")
 * → Allowed (998 requests remaining)
 *
 * checkRateLimit("abc123")
 * → Denied (0 requests remaining, retry after 3540s)
 *
 * getRateLimitStatus("abc123")
 * → {used:1000, limit:1000, reset:timestamp}
 *
 * @author Oreoz
 */

class TokenBucket {

    private final int maxTokens;
    private final double refillRate; // tokens per second
    private AtomicInteger tokens;
    private long lastRefillTime;

    public TokenBucket(int maxTokens, double refillRate) {
        this.maxTokens = maxTokens;
        this.refillRate = refillRate;
        this.tokens = new AtomicInteger(maxTokens);
        this.lastRefillTime = System.currentTimeMillis();
    }

    public synchronized boolean allowRequest() {

        refill();

        if (tokens.get() > 0) {
            tokens.decrementAndGet();
            return true;
        }

        return false;
    }

    private void refill() {

        long now = System.currentTimeMillis();
        double seconds = (now - lastRefillTime) / 1000.0;

        int tokensToAdd = (int) (seconds * refillRate);

        if (tokensToAdd > 0) {

            int newTokens = Math.min(maxTokens, tokens.get() + tokensToAdd);
            tokens.set(newTokens);
            lastRefillTime = now;
        }
    }

    public int getRemainingTokens() {
        refill();
        return tokens.get();
    }

    public int getUsedTokens() {
        return maxTokens - getRemainingTokens();
    }

    public long getResetTimeSeconds() {

        if (tokens.get() > 0) return 0;

        return (long) (1 / refillRate);
    }
}

class RateLimiter {

    private static final int MAX_REQUESTS_PER_HOUR = 1000;
    private static final double REFILL_RATE = MAX_REQUESTS_PER_HOUR / 3600.0;

    private ConcurrentHashMap<String, TokenBucket> clients = new ConcurrentHashMap<>();

    private TokenBucket getBucket(String clientId) {

        return clients.computeIfAbsent(
                clientId,
                k -> new TokenBucket(MAX_REQUESTS_PER_HOUR, REFILL_RATE)
        );
    }

    public String checkRateLimit(String clientId) {

        TokenBucket bucket = getBucket(clientId);

        boolean allowed = bucket.allowRequest();

        if (allowed) {
            return "Allowed (" + bucket.getRemainingTokens() + " requests remaining)";
        } else {
            return "Denied (0 requests remaining, retry after "
                    + bucket.getResetTimeSeconds() + "s)";
        }
    }

    public String getRateLimitStatus(String clientId) {

        TokenBucket bucket = getBucket(clientId);

        int used = bucket.getUsedTokens();

        long reset = System.currentTimeMillis() / 1000 + bucket.getResetTimeSeconds();

        return "{used:" + used +
                ", limit:" + MAX_REQUESTS_PER_HOUR +
                ", reset:" + reset + "}";
    }
}

public class DistributedRateLimiterApp {

    public static void main(String[] args) {

        RateLimiter limiter = new RateLimiter();

        String client = "abc123";

        for (int i = 0; i < 5; i++) {
            System.out.println(limiter.checkRateLimit(client));
        }

        System.out.println(limiter.getRateLimitStatus(client));
    }
}