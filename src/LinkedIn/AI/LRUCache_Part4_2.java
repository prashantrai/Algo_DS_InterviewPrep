package LinkedIn.AI;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class LRUCache_Part4_2 {

    private static class Node {
        int key;
        int value;

        Node prev;
        Node next;

        // Part-4: TTL Support
        // Store the absolute expiration timestamp in milliseconds.
        long expirationTime;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Node> cache;

    private final Node head;
    private final Node tail;

    // Part 2: Metrics and Counters
    private long hits;
    private long misses;
    private long evictions;

    // Part-4: TTL Support
    private long expirations;

    // Part-4: TTL Support
    // Earliest expiring entry will always be at the top.
    private final PriorityQueue<Node> expirationHeap;

    public LRUCache_Part4_2(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                "Capacity must be positive"
            );
        }

        this.capacity = capacity;
        this.cache = new HashMap<>();

        head = new Node(0, 0);
        tail = new Node(0, 0);

        head.next = tail;
        tail.prev = head;

        // Part-4: TTL Support
        // Order entries by their expiration timestamps.
        expirationHeap = new PriorityQueue<>(
            (a, b) -> Long.compare(
                a.expirationTime, b.expirationTime
            )
        );
    }

    public int get(int key) {

        // Part-4: TTL Support
        // Remove expired entries before accessing the cache.
        removeExpiredEntries();

        Node node = cache.get(key);

        if (node == null) {
            misses++;
            return -1;
        }

        hits++;

        // Move the accessed node to the MRU position.
        removeNode(node);
        addToFront(node);

        return node.value;
    }

    // Part-4: TTL Support
    // Accept TTL in milliseconds for each entry.
    public void put(int key, int value, long ttlMillis) {

        if (ttlMillis <= 0) {
            throw new IllegalArgumentException(
                "TTL must be positive"
            );
        }

        // Part-4: TTL Support
        // Free expired entries before checking cache capacity.
        removeExpiredEntries();

        Node existing = cache.get(key);

        if (existing != null) {

            // Part-4: TTL Support
            // Remove the old node instead of modifying its
            // expiration time, because it is still in the heap.
            removeNode(existing);
            cache.remove(key);

        } else if (cache.size() == capacity) {

            Node lru = tail.prev;

            removeNode(lru);
            cache.remove(lru.key);

            evictions++;

            // Part-4: TTL Support
            // Leave the old node in the heap for lazy cleanup.
        }

        Node node = new Node(key, value);

        // Part-4: TTL Support
        // Calculate the absolute expiration timestamp.
        node.expirationTime =
            System.currentTimeMillis() + ttlMillis;

        cache.put(key, node);
        addToFront(node);

        // Part-4: TTL Support
        // Register the new expiration in the min-heap.
        expirationHeap.offer(node);

        // Part-4: TTL Support
        // Prevent stale heap entries from growing indefinitely.
        compactHeapIfNeeded();
    }

    // Part-4: TTL Support
    // Remove expired entries in expiration-time order.
    private void removeExpiredEntries() {

        long now = System.currentTimeMillis();

        while (!expirationHeap.isEmpty()) {

            Node node = expirationHeap.peek();

            // If the earliest entry is not expired,
            // no remaining heap entry can be expired.
            if (node.expirationTime > now) {
                break;
            }

            expirationHeap.poll();

            // Verify that this is still the active cache node.
            // It may have been updated or evicted earlier.
            if (cache.get(node.key) != node) {
                continue;
            }

            removeNode(node);
            cache.remove(node.key);

            expirations++;
        }
    }

    // Part-4: TTL Support
    // Periodically rebuild the heap using only active entries.
    private void compactHeapIfNeeded() {

        if (expirationHeap.size() > 2L * capacity) {
            expirationHeap.clear();
            expirationHeap.addAll(cache.values());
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

        node.prev = null;
        node.next = null;
    }

    // Part 2: Metrics and Counters
    public long getHits() {
        return hits;
    }

    public long getMisses() {
        return misses;
    }

    public long getEvictions() {
        return evictions;
    }

    // Part-4: TTL Support
    public long getExpirations() {
        return expirations;
    }

    // Part 3: Workload Analysis and Hit/Miss Ratio
    public double getHitRatio() {

        long total = hits + misses;

        return total == 0
            ? 0.0 : (double) hits / total;
    }

    public double getMissRatio() {

        long total = hits + misses;

        return total == 0
            ? 0.0 : (double) misses / total;
    }

    public int size() {

        // Part-4: TTL Support
        // Only report entries that are still valid.
        removeExpiredEntries();

        return cache.size();
    }
}