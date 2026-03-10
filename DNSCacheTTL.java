import java.util.*;

class DNSEntry {
    String domain;
    String ipAddress;
    long expiryTime;

    DNSEntry(String domain, String ipAddress, long ttl) {
        this.domain = domain;
        this.ipAddress = ipAddress;
        this.expiryTime = System.currentTimeMillis() + ttl * 1000;
    }

    boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

public class DNSCacheTTL {

    private HashMap<String, DNSEntry> cache;
    private LinkedHashMap<String, DNSEntry> lru;
    private int capacity;
    private int hits;
    private int misses;

    public DNSCacheTTL(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.lru = new LinkedHashMap<>(capacity, 0.75f, true);
    }

    private String queryUpstream(String domain) {
        Random r = new Random();
        return "172.217.14." + (r.nextInt(200) + 1);
    }

    public String resolve(String domain, int ttl) {

        if (cache.containsKey(domain)) {
            DNSEntry entry = cache.get(domain);

            if (!entry.isExpired()) {
                hits++;
                lru.get(domain);
                return "Cache HIT -> " + entry.ipAddress;
            } else {
                cache.remove(domain);
                lru.remove(domain);
            }
        }

        misses++;

        String ip = queryUpstream(domain);

        if (cache.size() >= capacity) {
            String oldest = lru.keySet().iterator().next();
            cache.remove(oldest);
            lru.remove(oldest);
        }

        DNSEntry entry = new DNSEntry(domain, ip, ttl);
        cache.put(domain, entry);
        lru.put(domain, entry);

        return "Cache MISS -> " + ip;
    }

    public void getCacheStats() {
        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0) / total;
        System.out.println("Hit Rate: " + hitRate + "%");
    }

    public static void main(String[] args) throws Exception {

        DNSCacheTTL dns = new DNSCacheTTL(5);

        System.out.println(dns.resolve("google.com", 5));
        System.out.println(dns.resolve("google.com", 5));

        Thread.sleep(6000);

        System.out.println(dns.resolve("google.com", 5));

        dns.getCacheStats();
    }
}