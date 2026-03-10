import java.util.*;

class TokenBucket {

    int tokens;
    int maxTokens;
    long lastRefillTime;

    TokenBucket(int maxTokens) {
        this.maxTokens = maxTokens;
        this.tokens = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
    }

    synchronized boolean allowRequest() {

        long currentTime = System.currentTimeMillis();

        if (currentTime - lastRefillTime >= 3600000) {
            tokens = maxTokens;
            lastRefillTime = currentTime;
        }

        if (tokens > 0) {
            tokens--;
            return true;
        }

        return false;
    }

    int remaining() {
        return tokens;
    }
}

public class DistributedRateLimiter {

    private HashMap<String, TokenBucket> clients = new HashMap<>();
    private int limit = 1000;

    public String checkRateLimit(String clientId) {

        clients.putIfAbsent(clientId, new TokenBucket(limit));

        TokenBucket bucket = clients.get(clientId);

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.remaining() + " requests remaining)";
        } else {
            return "Denied (0 requests remaining)";
        }
    }

    public void getRateLimitStatus(String clientId) {

        if (!clients.containsKey(clientId)) {
            System.out.println("No usage yet");
            return;
        }

        TokenBucket bucket = clients.get(clientId);

        int used = limit - bucket.remaining();

        System.out.println("{used: " + used + ", limit: " + limit + "}");
    }

    public static void main(String[] args) {

        DistributedRateLimiter limiter = new DistributedRateLimiter();

        System.out.println(limiter.checkRateLimit("abc123"));
        System.out.println(limiter.checkRateLimit("abc123"));

        for (int i = 0; i < 998; i++) {
            limiter.checkRateLimit("abc123");
        }

        System.out.println(limiter.checkRateLimit("abc123"));

        limiter.getRateLimitStatus("abc123");
    }
}