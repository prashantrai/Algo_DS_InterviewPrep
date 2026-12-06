package LinkedIn.AI;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LRUCache_AI {

	public static void main(String[] args) {

        LRUCache cache = new LRUCache(2);

        cache.put(1, 10);
        cache.put(2, 20);

        System.out.println(cache.get(1)); // 10

        cache.put(3, 30);                 // Evicts 2

        System.out.println(cache.get(2)); // -1

        cache.put(4, 40);                 // Evicts 1

        System.out.println(cache.get(1)); // -1
        System.out.println(cache.get(3)); // 30
        System.out.println(cache.get(4)); // 40
        
        /** Part 2 */
        // Part 2 — Extend the LRU Cache with Metrics and Counters (track cache hits, misses, and evictions)
        // Validate metrics after executing the existing
        // Part 1 operations.
        System.out.println(cache.getStats());

        // Expected:
        // Hits      = 3
        // Misses    = 2
        // Evictions = 2
        // Requests  = 5
        // Hit Rate  = 60%
        // Miss Rate = 40%


        // Part 2 — Extend the LRU Cache with Metrics and Counters
        // (track cache hits, misses, and evictions)
        // Verify that updating an existing entry does not
        // increment hits, misses, or evictions.
        cache.put(4, 400);

        System.out.println(cache.getStats());

        // Expected: All metrics remain unchanged.


        // Part 2 — Extend the LRU Cache with Metrics and Counters
        // (track cache hits, misses, and evictions)
        // Verify that an empty cache handles hit/miss rate
        // calculation without division by zero.
        LRUCache emptyCache = new LRUCache(2);

        System.out.println(emptyCache.getStats());

        // Expected: All counters and rates are zero.
        
        
        
    }
	
	/**
	 * NOTE: Start in plan mode for first part/base question, for 
	 * rest parts just use edit directly after explaining the approach.  
	 * 
	 # AI prompt — Part 1 | LRU Cache with Capacity #
	 Implement Java LRU cache using HashMap + doubly linked list with 
	 dummy head/tail. O(1) average get/put. Separate addToFront, removeNode, 
	 moveToFront and evictLRU helpers. Keep it extensible for metrics, 
	 TTL and thread safety. No lambdas. Add concise comments and main tests. 
	 Validate edge cases and briefly summarize checks.
	 
	 # AI prompt — Part 2 | Cache Metrics and Counters #
	 Extend existing LRU with long hit, miss, eviction counters and immutable 
	 getStats() snapshot. Derive request count and hit/miss rates; handle 
	 zero requests. Count only get() lookups and capacity evictions. 
	 Preserve existing logic and complexity. Mark changes as Part 2. 
	 Add tests, validate edge cases, briefly summarize.
	 
	 # AI prompt — Part 3 | Workload Analysis and Hit/Miss Ratio #
	 Reuse existing LRU and metrics. Add simulateWorkload(capacity, requests): 
	 fresh cache, get each key, fetch and put on miss. Add MRU-to-LRU snapshot. 
	 Test repeated, sequential, cyclic, hot/cold workloads and different capacities. 
	 Assert expected metrics. Preserve core code. Mark additions Part 3. 
	 Validate and briefly summarize.
	 
	 # AI prompt — Part 4 | Time-To-Live (TTL) Support #
	 
	 V1: 
	 Extend existing LRU with per-entry TTL. Add expireAt, overloaded 
	 put(key,value,ttl), lazy expiration on get, expiredCount. Reclaim 
	 expired entries before capacity eviction. Refresh TTL on writes, not reads. 
	 Reuse removal logic, preserve previous APIs and tests. Inject clock for 
	 deterministic tests. Mark changes 'Part-4: TTL Support'. Validate edge cases 
	 and state complexity briefly.
	 
	 V2: 
	 Extend the existing LRU with per-entry TTL in milliseconds using 
	 long timestamps and a min-heap. Purge expired entries before get/put. 
	 Handle stale heap records using node identity and track expirations 
	 separately. Preserve existing metrics. Avoid LongSupplier and TimeUnit. 
	 Validate edge cases and briefly summarize validation.
	 
	 Why don't we refresh TTL on every get()/read?
	 "We're implementing expiration after write, where the TTL represents data freshness. 
	 Refreshing TTL on reads could allow frequently accessed but stale data to remain 
	 cached indefinitely. If the requirement were expiration after access, I would 
	 update the expiration timestamp during successful reads."
	 
	 
	 # AI prompt — Part 5 | Thread-Safe LRU Cache      #
	 Make existing LRU thread-safe using synchronized instance methods only. 
	 Synchronize get, both put methods, getStats and getCacheOrder. 
	 Preserve TTL, metrics and existing logic. No ConcurrentHashMap, AtomicLong 
	 or advanced locks. Add simple Thread/Runnable tests. Mark changes 
	 'Part 5 - Thread-Safe'. Validate correctness and briefly summarize.
	  
	 
	 # Updated shorter version of prompt with a short, reusable instruction 
	 # to control the quality of the generated plan and implementation.
	 
	 - Part 1 Interview Script - Base LRU Cache:
	 "I'll use a HashMap combined with a doubly linked list to achieve O(1) 
	 get and put operations. The HashMap provides direct access to cache entries, 
	 while the doubly linked list maintains the order of recently accessed entries.
     Whenever an entry is accessed or updated, I'll move it to the front. 
     When the cache reaches capacity, I'll evict the entry from the tail.
     I'll also use dummy head and tail nodes to simplify insertion and removal logic."

	 	Complexity: O(1) get/put, O(N) space. 
	 
	 Part 1 — Base LRU Cache
	 Implement LRU in Java using HashMap and doubly linked list with O(1) 
	 get/put. Use simple code, reusable helpers and brief comments. 
	 Cover edge cases and add main tests. Keep plan concise and validate 
	 implementation.
	 
	 
	 - Part 2 Interview Script - Metrics and Counters:
	 I'll extend the existing implementation by adding three counters to track 
	 cache hits, misses, and evictions. A successful get increments hits, 
	 an unsuccessful get increments misses, and removing an entry due to capacity 
	 increments evictions. I'll expose these metrics through getters without 
	 changing the existing cache behavior or its complexity."
	 
	 Part 2 — Metrics and Counters
	 Extend existing LRU to track hits, misses and capacity evictions. 
	 Use simple counters and getters. Preserve existing behavior. 
	 Minimize changes, mark Part 2 changes, validate and summarize.
	 
	 
	 - Part 3 Interview Script - Workload Analysis and Hit/Miss Ratio:
	 Since we're already tracking hits and misses, I can calculate both ratios 
	 using the total number of get requests.
	 I'll handle the zero-request case to avoid division by zero.
	 I'll also test different access patterns, such as repeated access 
	 to the same keys, sequential access exceeding capacity, and mixed workloads, 
	 to understand how the cache behaves under different conditions.
	 
	 Part 3 — Workload Analysis and Hit/Miss Ratio
	 Extend existing LRU with hit/miss ratios and workload tests. 
	 Handle zero requests and avoid integer division. Preserve existing 
	 behavior. Minimize changes, mark Part 3 changes, validate and summarize.
	 
	 
	 - Part 4 Interview Script - TTL Support:
	 I'll add an expiration timestamp to each cache entry using the current time 
	 plus its TTL. To avoid scanning the entire cache for expired entries, 
	 I'll use a Min-Heap ordered by expiration time and perform expiration 
	 cleanup before get and put operations. For updated or evicted entries, 
	 I'll use lazy deletion to avoid expensive arbitrary heap removals. 
	 I'll validate node identity during cleanup to ensure stale records don't 
	 remove active entries. I'll also periodically compact the heap to prevent 
	 unbounded memory growth and track expirations separately from capacity evictions.
	 
	 Part 4 — TTL Support
	 Extend LRU with per-entry TTL using long timestamps and a min-heap. 
	 Purge expired entries before get/put. Use lazy deletion with node 
	 identity and bounded heap compaction. Track expirations separately. 
	 Avoid LongSupplier and TimeUnit. Minimize changes, mark Part 4 changes, 
	 validate and summarize.
	 
	 
	 
	 - Part 5 Interview Script - Thread Safety:
	 A single cache operation can modify multiple shared data structures, 
	 including the HashMap, linked list, expiration heap, and metrics counters.
	 Making only the HashMap thread-safe wouldn't guarantee consistency across 
	 these structures. I'll use synchronized public methods to protect the entire 
	 operation under a single shared lock. This keeps the implementation simple 
	 and ensures atomicity and memory visibility.
	 The trade-off is reduced concurrency under contention, but we can explore 
	 finer-grained locking or sharding if necessary."
	 
	 Part 5 — Thread Safety
	 Make existing LRU thread-safe using synchronized public methods. 
	 Protect map, list, heap and metrics under one lock. Avoid advanced 
	 concurrency APIs. Minimize changes, mark Part 5 changes, add concurrent 
	 tests, validate and summarize.
 
	  
	 * */
	
	
	
	static class LRUCache {

		// Each node stores the cached data and pointers
	    // to maintain the access order.
	    private class Node {
	        int key, value;
	        Node prev, next;

	        Node(int key, int value) {
	            this.key = key;
	            this.value = value;
	        }
	    }

	    private final int capacity;

	    // Provides direct access to any cached node in O(1).
	    private final Map<Integer, Node> map;

	    // Dummy nodes simplify insertion and removal
	    // by eliminating boundary checks.
	    private final Node head, tail;
	    
	    // Part 2 — Extend the LRU Cache with Metrics and Counters (track cache hits, misses, and evictions)
	    // Maintain independent counters to track cache performance.
	    // Use long instead of int to support large request volumes.
	    private long hitCount, missCount, evictionCount;

	    public LRUCache(int capacity) {

	        if (capacity <= 0) {
	            throw new IllegalArgumentException(
	                "Capacity must be positive");
	        }

	        this.capacity = capacity;
	        this.map = new HashMap<>();

	        head = new Node(0, 0);
	        tail = new Node(0, 0);

	        // Initially, the cache is empty.
	        head.next = tail;
	        tail.prev = head;
	    }

	    // O(1)
	    public int get(int key) {

	        // Use the map to locate the node directly.
	        Node node = map.get(key);

	        // If the key doesn't exist, return a cache miss.
	        if (node == null) {
	        	
	        	// Part 2 — Extend the LRU Cache with Metrics and Counters (track cache hits, misses, and evictions)
	            // The requested key doesn't exist, so record a miss.
	            missCount++;
	        	
	            return -1;
	        }

	        // Part 2 — Extend the LRU Cache with Metrics and Counters (track cache hits, misses, and evictions)
	        // The requested key exists, so record a successful lookup.
	        hitCount++;
	        
	        // Since this entry was just accessed,
	        // it becomes the most recently used entry.
	        moveToFront(node);

	        return node.value;
	    }

	    // O(1)
	    public void put(int key, int value) {

	        Node node = map.get(key);

	        // If the key already exists, update the same
	        // node instead of creating a duplicate entry.
	        if (node != null) {
	            node.value = value;

	            // Updating also counts as recent usage.
	            moveToFront(node);
	            return;
	        }

	        // Create a node for the new cache entry.
	        node = new Node(key, value);

	        // Register it in the map for O(1) lookups.
	        map.put(key, node);

	        // A newly inserted entry is the most recently used.
	        addToFront(node);

	        // If we exceed capacity, evict the least
	        // recently used entry.
	        if (map.size() > capacity) {
	            evictLRU();
	        }
	    }

	    private void addToFront(Node node) {

	        // Insert the node immediately after the dummy head,
	        // making it the most recently used entry.
	        node.prev = head;
	        node.next = head.next;

	        head.next.prev = node;
	        head.next = node;
	    }

	    private void removeNode(Node node) {

	        // Connect the previous and next nodes directly,
	        // removing this node from the linked list.
	        node.prev.next = node.next;
	        node.next.prev = node.prev;
	    }

	    private void moveToFront(Node node) {

	        // Reuse the existing helper methods to reposition
	        // the accessed node without duplicating logic.
	        removeNode(node);
	        addToFront(node);
	    }

	    private void evictLRU() {

	        // The node immediately before the dummy tail
	        // is always the least recently used entry.
	        Node lru = tail.prev;

	        // Remove it from both data structures
	        // to keep the cache state consistent.
	        removeNode(lru);
	        map.remove(lru.key);
	        
	        // Part 2 — Extend the LRU Cache with Metrics and Counters (track cache hits, misses, and evictions)
	        // Increment only after successfully removing an entry
	        // due to capacity constraints.
	        evictionCount++;
	    }
	    
	    /** Part 2 */
	    // Part 2 — Extend the LRU Cache with Metrics and Counters (track cache hits, misses, and evictions)
	    // Encapsulate all metrics in an immutable object so callers
	    // cannot accidentally modify the cache's internal counters.
	    public static class CacheStats {

	        public final long hitCount, missCount;
	        public final long evictionCount, requestCount;

	        public final double hitRate, missRate;

	        public CacheStats(long hitCount, long missCount,
	                          long evictionCount) {

	            this.hitCount = hitCount;
	            this.missCount = missCount;
	            this.evictionCount = evictionCount;

	            // Derive the total request count rather than
	            // maintaining a separate redundant counter.
	            this.requestCount = hitCount + missCount;

	            // Avoid division by zero when no requests
	            // have been made to the cache.
	            this.hitRate = requestCount == 0
	                    ? 0.0
	                    : (double) hitCount / requestCount * 100;

	            this.missRate = requestCount == 0
	                    ? 0.0
	                    : (double) missCount / requestCount * 100;
	        }
	        
	    }

	    // Part 2 — Extend the LRU Cache with Metrics and Counters (track cache hits, misses, and evictions)
	    // Return an immutable snapshot of the current metrics
	    // without exposing or modifying the internal cache state.
	    public CacheStats getStats() {
	        return new CacheStats(hitCount, missCount, evictionCount);
	    }
	    
	    /** Part 3 */
	    // Part 3 - Workload Analysis and Hit/Miss Ratio
	    // Expose the current cache order for workload analysis
	    // without changing the cache state or metrics.
	    public List<Integer> getCacheOrder() {

	        List<Integer> order = new ArrayList<>();

	        // Start from the most recently used entry.
	        Node curr = head.next;

	        // Traverse until the dummy tail, collecting keys
	        // in order from most recently to least recently used.
	        while (curr != tail) {

	            order.add(curr.key);
	            curr = curr.next;
	        }

	        // Return a separate list so callers cannot
	        // modify the internal cache structure.
	        return order;
	    }


	    // Part 3 - Workload Analysis and Hit/Miss Ratio
	    // Simulate an underlying data source.
	    // For this exercise, the value is always positive,
	    // so it cannot conflict with our -1 miss indicator.
	    private static int fetchFromSource(int key) {
	        return 1;
	    }

	    // Part 3 - Workload Analysis and Hit/Miss Ratio
	    // Reusable method to execute any request pattern
	    // against a cache of a given capacity.
	    public static CacheStats simulateWorkload(
	            int capacity, int[] requests) {

	        // Create a fresh cache for each workload so that
	        // previous executions cannot affect the results.
	        LRUCache cache = new LRUCache(capacity);

	        // Process requests in their given access order.
	        for (int key : requests) {

	            // Reuse get() from Part 2, which automatically
	            // updates hit/miss counters and LRU ordering.
	            int value = cache.get(key);

	            if (value == -1) {

	                // Simulate retrieving data from the source
	                // only when the requested key is missing.
	                value = fetchFromSource(key);

	                // Populate the cache for subsequent requests.
	                // Existing put() handles capacity and eviction.
	                cache.put(key, value);
	            }
	        }

	        // Reuse the existing metrics API rather than
	        // calculating hits and misses independently.
	        CacheStats stats = cache.getStats();

	        // Display workload details and final cache state.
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
	    // Validate actual metrics against manually predicted
	    // results to ensure the implementation is correct.
	    private static void validateStats( CacheStats stats,
	            long expectedHits, long expectedMisses, long expectedEvictions) {

	        if (stats.hitCount != expectedHits ||
	            stats.missCount != expectedMisses ||
	            stats.evictionCount != expectedEvictions) {

	            throw new AssertionError(
	                    "Unexpected cache metrics: " + stats);
	        }

	        // Every request must be either a hit or a miss.
	        if (stats.requestCount !=
	                expectedHits + expectedMisses) {

	            throw new AssertionError(
	                    "Incorrect request count");
	        }

	        // Validate the calculated rates independently.
	        long total = expectedHits + expectedMisses;

	        double expectedHitRate = total == 0
	                ? 0.0
	                : expectedHits * 100.0 / total;

	        double expectedMissRate = total == 0
	                ? 0.0
	                : expectedMisses * 100.0 / total;

	        // Use a tolerance for floating-point comparisons.
	        if (Math.abs(stats.hitRate - expectedHitRate) > 0.000001 ||
	            Math.abs(stats.missRate - expectedMissRate) > 0.000001) {

	            throw new AssertionError("Incorrect cache rates");
	        }

	        System.out.println("Validation PASSED");
	        System.out.println("--------------------------");
	    }
	    
	    
	}
	
	

}
