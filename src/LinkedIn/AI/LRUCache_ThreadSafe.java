package LinkedIn.AI;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class LRUCache_ThreadSafe {
	
	/* Prompt: 
	 Make the existing LRU cache thread-safe using synchronized public 
	 methods. Protect the map, linked list, expiration heap and metrics 
	 under the same lock. Keep private helpers unchanged. Avoid advanced 
	 concurrency APIs. Mark all changes as "Part 5 - Thread-Safe". 
	 Validate concurrency edge cases and briefly summarize validation. 
	 
	 # Follow-up quetions about implementations: 
	 > Why not use ConcurrentHashMap instead of synchronized?
	 "ConcurrentHashMap only guarantees thread safety for individual 
	 map operations. Our cache also maintains a doubly linked list, 
	 min-heap and counters. A single cache operation modifies multiple 
	 structures, so I need synchronization across the entire operation 
	 to maintain consistency."
	 
	 > Why synchronize get() when it is a read operation?
	 "In an LRU cache, get is not purely a read operation. It moves 
	 the accessed entry to the MRU position, updates the hit or miss 
	 counter and performs expiration cleanup. All of these modify shared state."
	 
	 > How would you improve performance under heavy concurrency?
	 "The current implementation uses coarse-grained locking, which 
	 prioritizes correctness and simplicity. If profiling shows significant 
	 lock contention, I would consider partitioning the cache into independent 
	 shards based on the key's hash. Each shard would maintain its own HashMap, 
	 LRU list, expiration heap and lock, allowing operations on different shards 
	 to execute concurrently."
	 
	 * */

    private static class Node {
        int key;
        int value;

        Node prev;
        Node next;

        // Part-4: TTL Support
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
    private final PriorityQueue<Node> expirationHeap;

    public LRUCache_ThreadSafe(int capacity) {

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
        expirationHeap = new PriorityQueue<>(
            (a, b) -> Long.compare(
                a.expirationTime, b.expirationTime
            )
        );
    }

    // Part 5 - Thread-Safe
    // Lock the entire operation because get modifies
    // LRU ordering, expiration state and metrics.
    public synchronized int get(int key) {

        // Part-4: TTL Support
        removeExpiredEntries();

        Node node = cache.get(key);

        if (node == null) {
            misses++;
            return -1;
        }

        hits++;

        removeNode(node);
        addToFront(node);

        return node.value;
    }

    // Part-4: TTL Support
    // Part 5 - Thread-Safe
    // Make lookup, eviction, insertion and heap updates
    // one atomic operation with respect to other threads.
    public synchronized void put(
            int key, int value, long ttlMillis) {

        if (ttlMillis <= 0) {
            throw new IllegalArgumentException(
                "TTL must be positive"
            );
        }

        // Part-4: TTL Support
        removeExpiredEntries();

        Node existing = cache.get(key);

        if (existing != null) {

            // Part-4: TTL Support
            removeNode(existing);
            cache.remove(key);

        } else if (cache.size() == capacity) {

            Node lru = tail.prev;

            removeNode(lru);
            cache.remove(lru.key);

            evictions++;
        }

        Node node = new Node(key, value);

        // Part-4: TTL Support
        node.expirationTime =
            System.currentTimeMillis() + ttlMillis;

        cache.put(key, node);
        addToFront(node);

        // Part-4: TTL Support
        expirationHeap.offer(node);

        // Part-4: TTL Support
        compactHeapIfNeeded();
    }

    // Part-4: TTL Support
    // Part 5 - Thread-Safe
    // No additional synchronization is needed because
    // this method is called from synchronized methods.
    private void removeExpiredEntries() {

        long now = System.currentTimeMillis();

        while (!expirationHeap.isEmpty()) {

            Node node = expirationHeap.peek();

            if (node.expirationTime > now) {
                break;
            }

            expirationHeap.poll();

            // Ignore stale heap entries.
            if (cache.get(node.key) != node) {
                continue;
            }

            removeNode(node);
            cache.remove(node.key);

            expirations++;
        }
    }

    // Part-4: TTL Support
    // Part 5 - Thread-Safe
    // The caller already holds the cache object's lock.
    private void compactHeapIfNeeded() {

        if (expirationHeap.size() > 2L * capacity) {

            expirationHeap.clear();
            expirationHeap.addAll(cache.values());
        }
    }

    // Part 5 - Thread-Safe
    // Called only while the cache lock is held.
    private void addToFront(Node node) {

        node.prev = head;
        node.next = head.next;

        head.next.prev = node;
        head.next = node;
    }

    // Part 5 - Thread-Safe
    // Called only while the cache lock is held.
    private void removeNode(Node node) {

        node.prev.next = node.next;
        node.next.prev = node.prev;

        node.prev = null;
        node.next = null;
    }

    // Part 2: Metrics and Counters
    // Part 5 - Thread-Safe
    // Ensure visibility of updates from other threads.
    public synchronized long getHits() {
        return hits;
    }

    // Part 5 - Thread-Safe
    public synchronized long getMisses() {
        return misses;
    }

    // Part 5 - Thread-Safe
    public synchronized long getEvictions() {
        return evictions;
    }

    // Part-4: TTL Support
    // Part 5 - Thread-Safe
    public synchronized long getExpirations() {
        return expirations;
    }

    // Part 3: Workload Analysis and Hit/Miss Ratio
    // Part 5 - Thread-Safe
    // Read hits and misses under the same lock
    // to calculate a consistent ratio.
    public synchronized double getHitRatio() {

        long total = hits + misses;

        return total == 0
            ? 0.0 : (double) hits / total;
    }

    // Part 3: Workload Analysis and Hit/Miss Ratio
    // Part 5 - Thread-Safe
    public synchronized double getMissRatio() {

        long total = hits + misses;

        return total == 0
            ? 0.0 : (double) misses / total;
    }

    // Part 5 - Thread-Safe
    // Expiration cleanup modifies shared cache state.
    public synchronized int size() {

        removeExpiredEntries();

        return cache.size();
    }
}