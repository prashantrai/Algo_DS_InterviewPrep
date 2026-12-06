package LinkedIn.AI;
import java.util.HashMap;
import java.util.Map;

// Part 3 - Workload Analysis and Hit/Miss Ratio
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

// Part-4: TTL Support
// Allows us to inject a clock and test expiration
// without waiting or using Thread.sleep().
import java.util.function.LongSupplier;
import java.util.concurrent.TimeUnit;

class LRUCache_Part4_1 {

    // Part-4: TTL Support
    // Represents an entry that never expires.
    private static final long NO_EXPIRATION = Long.MAX_VALUE;

    private static class Node {
        int key;
        int value;
        Node prev;
        Node next;

        // Part-4: TTL Support
        // Store the absolute time at which the entry expires.
        long expireAt;

        // Part-4: TTL Support
        // Extend the constructor to initialize expiration time.
        Node(int key, int value, long expireAt) {
            this.key = key;
            this.value = value;
            this.expireAt = expireAt;
        }
    }

    private final int capacity;

    // Provides direct access to any cached node in O(1).
    private final Map<Integer, Node> map;

    private final Node head;
    private final Node tail;


    // Part 2 — Extend the LRU Cache with Metrics and Counters
    // (track cache hits, misses, and evictions)
    private long hitCount;
    private long missCount;
    private long evictionCount;

    // Part-4: TTL Support
    // Track expiration separately from capacity-based eviction.
    private long expiredCount;

    // Part-4: TTL Support
    // Abstract the time source so expiration can be tested
    // deterministically without real-time delays.
    private final LongSupplier clock;


    // Part-4: TTL Support
    // Preserve the original constructor for backward compatibility.
    // Use a monotonic clock to avoid wall-clock adjustments.
    public LRUCache_Part4_1(int capacity) {
        this(capacity, LRUCache_Part4_1::currentTimeMillis);
    }

    // Part-4: TTL Support
    // Returns monotonic time expressed in milliseconds.
    private static long currentTimeMillis() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
    }

    // Part-4: TTL Support
    // Additional constructor allows us to inject a test clock.
    public LRUCache_Part4_1(int capacity, LongSupplier clock) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                "Capacity must be positive");
        }

        this.capacity = capacity;
        this.map = new HashMap<>();

        // Part-4: TTL Support
        this.clock = clock;

        // Part-4: TTL Support
        // Dummy nodes never expire.
        head = new Node(0, 0, NO_EXPIRATION);
        tail = new Node(0, 0, NO_EXPIRATION);

        head.next = tail;
        tail.prev = head;
    }


    public int get(int key) {

        Node node = map.get(key);

        if (node == null) {

            // Part 2 — Extend the LRU Cache with Metrics and Counters
            // (track cache hits, misses, and evictions)
            missCount++;

            return -1;
        }

        // Part-4: TTL Support
        // The key may exist in the map but may no longer be valid.
        // Check expiration before counting it as a cache hit.
        if (isExpired(node, clock.getAsLong())) {

            // Remove the expired entry from both data structures.
            removeExpiredEntry(node);

            // An expired entry is also an unsuccessful lookup.
            missCount++;

            return -1;
        }

        // Part 2 — Extend the LRU Cache with Metrics and Counters
        // (track cache hits, misses, and evictions)
        hitCount++;

        // A successful lookup still updates the LRU ordering.
        moveToFront(node);

        // Part-4: TTL Support
        // Reading an entry does not refresh its expiration time.
        return node.value;
    }


    // Part-4: TTL Support
    // Preserve the original put API so existing Part 1,
    // Part 2 and Part 3 callers continue to work.
    public void put(int key, int value) {

        putInternal(key, value, NO_EXPIRATION,
                    clock.getAsLong());
    }


    // Part-4: TTL Support
    // Overloaded put method allows callers to specify
    // the lifetime of an individual cache entry.
    public void put(int key, int value, long ttlMillis) {

        // Reject invalid TTL values.
        if (ttlMillis <= 0) {
            throw new IllegalArgumentException(
                "TTL must be positive");
        }

        // Capture the current time once for this operation.
        long now = clock.getAsLong();

        // Convert the relative TTL into an absolute expiration
        // timestamp. Detect overflow instead of wrapping around.
        long expireAt = Math.addExact(now, ttlMillis);

        // Long.MAX_VALUE is reserved for non-expiring entries.
        if (expireAt == NO_EXPIRATION) {
            throw new IllegalArgumentException(
                "Expiration exceeds supported range");
        }

        // Delegate to a common insertion method to avoid
        // duplicating the existing LRU implementation.
        putInternal(key, value, expireAt, now);
    }


    // Part-4: TTL Support
    // Move the original put implementation into a common helper
    // so both put methods can reuse the same insertion logic.
    private void putInternal(int key, int value,
                             long expireAt, long now) {

        Node node = map.get(key);

        // Part-4: TTL Support
        // If the existing key has expired, remove it first.
        // The incoming value will be treated as a fresh entry.
        if (node != null && isExpired(node, now)) {

            removeExpiredEntry(node);
            node = null;
        }

        if (node != null) {

            node.value = value;

            // Part-4: TTL Support
            // Updating an existing entry replaces its previous TTL.
            node.expireAt = expireAt;

            moveToFront(node);
            return;
        }

        // Part-4: TTL Support
        // Reclaim expired entries before evicting valid entries.
        // Only scan when capacity is exhausted.
        if (map.size() >= capacity) {

            removeExpiredEntries(now);
        }

        // Part-4: TTL Support
        // Create the new entry with its expiration timestamp.
        node = new Node(key, value, expireAt);

        map.put(key, node);

        addToFront(node);

        // If the cache still exceeds capacity after reclaiming
        // expired entries, perform normal LRU eviction.
        if (map.size() > capacity) {
            evictLRU();
        }
    }


    private void addToFront(Node node) {

        node.prev = head;
        node.next = head.next;

        head.next.prev = node;
        head.next = node;
    }


    private void removeNode(Node node) {

        node.prev.next = node.next;
        node.next.prev = node.prev;
    }


    private void moveToFront(Node node) {

        removeNode(node);
        addToFront(node);
    }


    // Part-4: TTL Support
    // Centralize expiration checking to ensure all cache
    // operations use the same expiration rule.
    private boolean isExpired(Node node, long now) {

        // Entries without TTL should never expire.
        // Entries with TTL expire when now reaches expireAt.
        return node.expireAt != NO_EXPIRATION &&
               now >= node.expireAt;
    }


    // Part-4: TTL Support
    // Centralize permanent removal from both data structures.
    // Reuse this method for expiration and capacity eviction.
    private void removeEntry(Node node) {

        removeNode(node);
        map.remove(node.key);
    }


    // Part-4: TTL Support
    // Remove an expired entry and increment only
    // the expiration counter, not the eviction counter.
    private void removeExpiredEntry(Node node) {

        removeEntry(node);

        expiredCount++;
    }


    // Part-4: TTL Support
    // Scan for expired entries when additional capacity is needed.
    // Expiration order is independent of LRU access order,
    // so we cannot assume the expired entries are near the tail.
    private void removeExpiredEntries(long now) {

        Node curr = tail.prev;

        while (curr != head) {

            // Save the previous node before removing the
            // current node so traversal can safely continue.
            Node prev = curr.prev;

            if (isExpired(curr, now)) {

                removeExpiredEntry(curr);
            }

            curr = prev;
        }
    }


    private void evictLRU() {

        Node lru = tail.prev;

        // Part-4: TTL Support
        // Reuse centralized removal instead of separately
        // removing from the map and linked list.
        removeEntry(lru);

        // Part 2 — Extend the LRU Cache with Metrics and Counters
        // (track cache hits, misses, and evictions)
        evictionCount++;
    }


    // Part 2 — Extend the LRU Cache with Metrics and Counters
    // (track cache hits, misses, and evictions)
    public static class CacheStats {

        public final long hitCount;
        public final long missCount;
        public final long evictionCount;
        public final long requestCount;

        // Part-4: TTL Support
        // Include expiration-related removals in the snapshot.
        public final long expiredCount;

        public final double hitRate;
        public final double missRate;

        // Part-4: TTL Support
        // Extend the constructor to include expiredCount.
        public CacheStats(long hitCount,
                          long missCount,
                          long evictionCount,
                          long expiredCount) {

            this.hitCount = hitCount;
            this.missCount = missCount;
            this.evictionCount = evictionCount;

            // Part-4: TTL Support
            this.expiredCount = expiredCount;

            this.requestCount = hitCount + missCount;

            this.hitRate = requestCount == 0
                    ? 0.0
                    : (double) hitCount / requestCount * 100;

            this.missRate = requestCount == 0
                    ? 0.0
                    : (double) missCount / requestCount * 100;
        }
        
    }


    // Part 2 — Extend the LRU Cache with Metrics and Counters
    // (track cache hits, misses, and evictions)
    public CacheStats getStats() {

        // Part-4: TTL Support
        // Include the expiration counter in the metrics snapshot.
        return new CacheStats(
                hitCount, missCount,
                evictionCount, expiredCount);
    }


    // Part 3 - Workload Analysis and Hit/Miss Ratio
    public List<Integer> getCacheOrder() {

        List<Integer> order = new ArrayList<>();

        Node curr = head.next;

        // Part-4: TTL Support
        // Capture the current time once for consistent filtering.
        long now = clock.getAsLong();

        while (curr != tail) {

            // Part-4: TTL Support
            // Exclude expired entries from the diagnostic output.
            // This method does not remove entries or update metrics.
            if (!isExpired(curr, now)) {
                order.add(curr.key);
            }

            curr = curr.next;
        }

        return order;
    }


    // Part 3 - Workload Analysis and Hit/Miss Ratio
    private static int fetchFromSource(int key) {
        return 1;
    }


    // Part 3 - Workload Analysis and Hit/Miss Ratio
    public static CacheStats simulateWorkload(
            int capacity, int[] requests) {

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(capacity);

        for (int key : requests) {

            int value = cache.get(key);

            if (value == -1) {

                value = fetchFromSource(key);

                cache.put(key, value);
            }
        }

        CacheStats stats = cache.getStats();

        System.out.println("Capacity: " + capacity);

        System.out.println("Requests: " +
                Arrays.toString(requests));

        System.out.println(stats);

        System.out.println("Cache order (MRU -> LRU): " +
                cache.getCacheOrder());

        System.out.println();

        return stats;
    }


    // Part 3 - Workload Analysis and Hit/Miss Ratio
    private static void validateStats(
            CacheStats stats,
            long expectedHits,
            long expectedMisses,
            long expectedEvictions) {

        if (stats.hitCount != expectedHits ||
            stats.missCount != expectedMisses ||
            stats.evictionCount != expectedEvictions) {

            throw new AssertionError(
                    "Unexpected cache metrics: " + stats);
        }

        if (stats.requestCount !=
                expectedHits + expectedMisses) {

            throw new AssertionError(
                    "Incorrect request count");
        }

        long total = expectedHits + expectedMisses;

        double expectedHitRate = total == 0
                ? 0.0
                : expectedHits * 100.0 / total;

        double expectedMissRate = total == 0
                ? 0.0
                : expectedMisses * 100.0 / total;

        if (Math.abs(stats.hitRate - expectedHitRate) > 0.000001 ||
            Math.abs(stats.missRate - expectedMissRate) > 0.000001) {

            throw new AssertionError("Incorrect cache rates");
        }

        System.out.println("Validation PASSED");
        System.out.println("--------------------------");
    }


    // Part-4: TTL Support
    // Overload the previous validation method to also validate
    // the expiration counter without duplicating existing logic.
    private static void validateStats(
            CacheStats stats,
            long expectedHits,
            long expectedMisses,
            long expectedEvictions,
            long expectedExpired) {

        if (stats.expiredCount != expectedExpired) {

            throw new AssertionError(
                    "Incorrect expiration count: " + stats);
        }

        validateStats(stats, expectedHits,
                      expectedMisses, expectedEvictions);
    }


    // Part-4: TTL Support
    // A controllable clock allows us to advance time manually.
    // This makes TTL tests fast, reliable and deterministic.
    private static class TestClock implements LongSupplier {

        private long now;

        @Override
        public long getAsLong() {
            return now;
        }

        public void advance(long millis) {
            now += millis;
        }
    }


    // Part-4: TTL Support
    // Reusable helper to verify actual cached values.
    private static void validateValue(
            int actual, int expected) {

        if (actual != expected) {
            throw new AssertionError(
                    "Expected: " + expected +
                    ", actual: " + actual);
        }
    }


    // Part-4: TTL Support
    // Test expiration independently from normal LRU behavior.
    private static void testTTL() {

        System.out.println("Test: Basic TTL expiration");

        TestClock clock = new TestClock();

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(2, clock);

        // Current time = 0 ms.
        cache.put(1, 10, 5000);
        cache.put(2, 20, 10000);

        // Current time = 3000 ms.
        clock.advance(3000);

        validateValue(cache.get(1), 10);

        // Current time = 6000 ms.
        clock.advance(3000);

        // Key 1 has expired.
        validateValue(cache.get(1), -1);

        // Key 2 is still valid.
        validateValue(cache.get(2), 20);

        cache.put(3, 30, 5000);

        // Repeatedly accessing the already removed key
        // must not increment expiredCount again.
        validateValue(cache.get(1), -1);

        System.out.println(cache.getStats());

        // Hits = 2, Misses = 2, Evictions = 0, Expired = 1.
        validateStats(cache.getStats(), 2, 2, 0, 1);
    }


    // Part-4: TTL Support
    // Validate that expired entries are reclaimed before
    // evicting any valid entry, even when expired entries are MRU.
    private static void testExpirationBeforeEviction() {

        System.out.println("Test: Expiration before eviction");

        TestClock clock = new TestClock();

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(2, clock);

        cache.put(1, 10, 10000);
        cache.put(2, 20, 2000);

        // Key 2 is MRU, but it will expire first.
        clock.advance(3000);

        // Reclaim expired key 2 instead of evicting valid key 1.
        cache.put(3, 30, 5000);

        validateValue(cache.get(1), 10);
        validateValue(cache.get(2), -1);
        validateValue(cache.get(3), 30);

        System.out.println(cache.getStats());

        // Hits = 2, Misses = 1, Evictions = 0, Expired = 1.
        validateStats(cache.getStats(), 2, 1, 0, 1);
    }


    // Part-4: TTL Support
    // Validate that updating an existing entry resets its TTL.
    private static void testTTLRefresh() {

        System.out.println("Test: TTL refresh on update");

        TestClock clock = new TestClock();

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(2, clock);

        // Expires at 5000 ms.
        cache.put(1, 10, 5000);

        clock.advance(3000);

        // New expiration time = 3000 + 5000 = 8000 ms.
        cache.put(1, 100, 5000);

        clock.advance(3000);

        // Current time = 6000 ms.
        // Entry must remain valid beyond its original TTL.
        validateValue(cache.get(1), 100);

        clock.advance(2000);

        // Current time = 8000 ms.
        // Entry expires exactly at the expiration boundary.
        validateValue(cache.get(1), -1);

        System.out.println(cache.getStats());

        validateStats(cache.getStats(), 1, 1, 0, 1);
    }


    // Part-4: TTL Support
    // Validate that regular reads do not extend TTL.
    private static void testReadDoesNotRefreshTTL() {

        System.out.println("Test: Read does not refresh TTL");

        TestClock clock = new TestClock();

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(2, clock);

        cache.put(1, 10, 5000);

        clock.advance(4000);

        validateValue(cache.get(1), 10);

        clock.advance(1000);

        // Must expire at 5000 ms despite the recent read.
        validateValue(cache.get(1), -1);

        validateStats(cache.getStats(), 1, 1, 0, 1);
    }


    // Part-4: TTL Support
    // Validate that normal LRU eviction still works when
    // all cached entries are valid.
    private static void testNormalEvictionWithTTL() {

        System.out.println("Test: Normal LRU eviction with TTL");

        TestClock clock = new TestClock();

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(2, clock);

        cache.put(1, 10, 10000);
        cache.put(2, 20, 10000);

        cache.put(3, 30, 10000);

        // Key 1 was evicted due to capacity, not expiration.
        validateValue(cache.get(1), -1);

        validateStats(cache.getStats(), 0, 1, 1, 0);
    }


    // Part-4: TTL Support
    // Validate replacing an expired key with a fresh value.
    private static void testUpdateExpiredKey() {

        System.out.println("Test: Update expired key");

        TestClock clock = new TestClock();

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(2, clock);

        cache.put(1, 10, 2000);

        clock.advance(3000);

        // Old entry has expired; insert a fresh entry.
        cache.put(1, 100, 5000);

        validateValue(cache.get(1), 100);

        // put() does not count as a hit or miss.
        validateStats(cache.getStats(), 1, 0, 0, 1);
    }


    // Part-4: TTL Support
    // Verify entries inserted without TTL never expire.
    private static void testNoExpiration() {

        System.out.println("Test: Non-expiring entries");

        TestClock clock = new TestClock();

        LRUCache_Part4_1 cache = new LRUCache_Part4_1(2, clock);

        cache.put(1, 10);

        clock.advance(1000000);

        validateValue(cache.get(1), 10);

        validateStats(cache.getStats(), 1, 0, 0, 0);
    }


    public static void main(String[] args) {

        CacheStats stats;

        // Part 3 - Workload Analysis and Hit/Miss Ratio
        System.out.println("Workload 1: Frequently accessed keys");

        int[] requests1 = {
            1, 2, 3, 1, 2, 3, 1, 2, 3
        };

        stats = simulateWorkload(3, requests1);
        validateStats(stats, 6, 3, 0);


        // Part 3 - Workload Analysis and Hit/Miss Ratio
        System.out.println("Workload 2: Sequential access");

        int[] requests2 = {
            1, 2, 3, 4, 5, 6, 7, 8, 9
        };

        stats = simulateWorkload(3, requests2);
        validateStats(stats, 0, 9, 6);


        // Part 3 - Workload Analysis and Hit/Miss Ratio
        System.out.println("Workload 3: Working set exceeds capacity");

        int[] requests3 = {
            1, 2, 3, 4, 1, 2, 3, 4
        };

        stats = simulateWorkload(3, requests3);
        validateStats(stats, 0, 8, 5);


        // Part 3 - Workload Analysis and Hit/Miss Ratio
        System.out.println("Workload 4: Hot and cold keys");

        int[] requests4 = {
            1, 2, 1, 3, 1, 4, 1, 5, 1, 2, 1
        };

        stats = simulateWorkload(3, requests4);
        validateStats(stats, 5, 6, 3);


        // Part 3 - Workload Analysis and Hit/Miss Ratio
        System.out.println("Workload 5: Changing capacity");

        stats = simulateWorkload(2, requests3);
        validateStats(stats, 0, 8, 6);

        stats = simulateWorkload(3, requests3);
        validateStats(stats, 0, 8, 5);

        stats = simulateWorkload(4, requests3);
        validateStats(stats, 4, 4, 0);


        // Part 3 - Workload Analysis and Hit/Miss Ratio
        System.out.println("Workload 6: Empty workload");

        stats = simulateWorkload(3, new int[0]);
        validateStats(stats, 0, 0, 0);


        // Part-4: TTL Support
        // Execute TTL-specific tests after validating
        // that all previous workload tests still pass.
        testTTL();
        testExpirationBeforeEviction();
        testTTLRefresh();
        testReadDoesNotRefreshTTL();
        testNormalEvictionWithTTL();
        testUpdateExpiredKey();
        testNoExpiration();
    }
}