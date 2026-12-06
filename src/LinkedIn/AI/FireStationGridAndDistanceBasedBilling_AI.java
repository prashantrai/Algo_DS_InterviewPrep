package LinkedIn.AI;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

public class FireStationGridAndDistanceBasedBilling_AI {

	public static void main(String[] args) {

		FireStationGridAndDistanceBasedBilling_AI service =
                new FireStationGridAndDistanceBasedBilling_AI();

        int[][] grid = {
            { 0, -1, -1, -1},
            {-1, -2, -1, -1},
            {-1, -1, -1, -1},
            {-1, -1, -2,  0}
        };

        int[][] dist =
                service.findNearestFireStation(grid);

        for (int[] row : dist) {
            System.out.println(Arrays.toString(row));
        }

        // Part 2 — Calculate the cost of fire truck service
        double basePrice = 100.0;

        // Part 2 — Calculate the cost of fire truck service
        double total =
                service.calculateTotalCost(dist, basePrice);

        // Part 2 — Calculate the cost of fire truck service
        System.out.printf("Total cost: $%.2f%n", total);

        // Part 2 — Calculate the cost of fire truck service
        // Independently validate pricing boundary cases.
        for (int d = 0; d <= 9; d++) {
            System.out.printf("Distance %d: $%.2f%n",
                    d, service.calculateCost(d, basePrice));
        }
    }
	
	/**
	 Interview Script - Part 1 — Find the nearest fire station
	 A straightforward approach would be to run BFS from each fire station 
	 independently, but that would result in repeatedly traversing the same grid.
	 
	 Since we only need the distance to the nearest fire station, 
	 I'll use multi-source BFS, initializing a single queue with all fire stations 
	 at distance zero.
	 
	 I'll maintain a separate distance matrix that also acts as our visited matrix. 
	 Since BFS explores cells in increasing order of distance, the first time we 
	 reach a residence guarantees its shortest distance from any station.
	 
	 This allows us to solve the problem in O(R × C) time and space. I'll now 
	 use AI to generate a concise implementation plan based on this approach.
	  
	  
	 # Prompt 1 — Multi-source BFS
	 Implement multi-source BFS in Java using ArrayDeque. Initialize 
	 all fire stations at distance 0. Avoid lakes. Use a separate distance 
	 matrix as visited, preserve input, and leave unreachable residences 
	 as -1. Add concise comments and main tests. Validate edge cases.
	 
	 Plan version prompt (concise): 
		 Implement multi-source BFS in Java using ArrayDeque. Enqueue all 
		 stations at distance 0. Reuse distance matrix as visited, skip lakes, 
		 preserve input and leave unreachable residences as -1. Keep code 
		 simple with concise comments and main tests. Plan briefly with 
		 complexity and edge cases. Wait for approval.
	 
	 
	 # PART 2 #
		 Before prompting AI, confirm the business rules with the interviewer.
		 Before extending the implementation, I'd like to confirm the discount 
		 percentages for distances zero and one, the surcharge per additional 
		 unit of distance, and the maximum surcharge cap. Also, are we calculating 
		 the cost per residence or the total cost for all reachable residences?
	 
	 
	 Interview Script - Part 2 — Find the nearest fire station
		 We already have the shortest distance for every residence, so there's 
		 no need to modify or rerun the BFS for this requirement.
	
		 I'll isolate the pricing rules in a separate method that takes the 
		 distance and base price. I'll use configurable rates for the discounts, 
		 surcharge and maximum cap.
	
		 For the total cost, I'll reuse the existing distance matrix and aggregate 
		 the cost of reachable residences.
	
	 	 This keeps the billing logic independent of the distance calculation, 
	 	 makes it independently testable, and allows us to change pricing without 
	 	 modifying BFS. Our overall complexity remains O(R × C).
	 
	 
	 # Prompt 2 — Extend billing functionality
	 Extend existing code without changing BFS. Add reusable calculateCost 
	 and calculateTotalCost methods. Apply distance-based discounts, linear 
	 surcharge and maximum cap using configurable constants. Skip non-residential 
	 and unreachable cells. Add boundary tests and validate changes. Briefly 
	 explain validation.
	 
	 Plan version prompt (concise, use if needed):
	 	Extend existing code without changing BFS. Add calculateCost and 
	 	calculateTotalCost. Use configurable discounts, linear surcharge 
	 	and cap. Reuse distance matrix; skip stations, lakes and unreachable 
	 	cells. Keep changes minimal. Plan briefly with boundary tests and 
	 	complexity. Wait for approval.
	 	
	 Append the actual pricing rules provided by the interviewer. For example:
	 	D0: 20% discount, D1: 10% discount, D2: base price, 
	 	D3+: 10% additional surcharge per step beyond D2, capped at 50%.
	 
	 
	 Part 3 — Fire station assignment and billing aggregation
	 
	 - Interview script — Before prompting
		 Currently, our BFS gives us the shortest distance to a fire station, but 
		 it doesn't track which station serves each residence.
		 
		 I'll extend our existing multi-source BFS by introducing an owner matrix. 
		 Each fire station will have a unique ID, and whenever we discover a neighboring 
		 residence, we'll propagate the originating station's ID along with the distance.
		 
		 Once BFS completes, I'll reuse our existing pricing method and aggregate the 
		 residence count, total distance, average distance and service cost per station 
		 using a HashMap.
		 
		 For equal distances, I'll use station initialization order to ensure deterministic 
		 assignment. This requires minimal changes to our existing implementation and 
		 maintains O(R × C) time and space complexity.
	 
	 # Prompt 3 (plan mode) - Part 3 — Fire station assignment and billing aggregation	
	 Extend BFS with an owner matrix. Assign station IDs in row-major order and 
	 propagate ownership on first visit. Aggregate residence count, total/average 
	 distance and cost per station using HashMap. Reuse billing logic. Preserve 
	 existing behavior. Minimal changes. Brief plan, complexity and edge cases. 
	 Wait for approval.
	 
	 	Interview script — After reviewing the plan
		The plan correctly extends our existing BFS by propagating station ownership 
		alongside distance. It also reuses the existing billing logic rather than 
		duplicating it. The tie-breaking behavior is deterministic, and the overall 
		complexity remains unchanged. I'll proceed with the implementation.

		Possible follow-up: How do you handle two equally close fire stations?
		I'll initialize fire stations in row-major order and assign IDs in that same order. 
		Since BFS uses a FIFO queue and all sources start at distance zero, the lower-ID 
		station will discover an equally distant residence first. We assign ownership on 
		the first visit, which makes the result deterministic without requiring additional 
		comparisons.
	 
	
	 
	 Part 4 — Dynamic fire station updates
	 Interview script — Before prompting
		Since the grid can now change dynamically, I'll retain the original grid, 
		distance matrix and ownership information as part of the service state.

		Adding a station can only decrease existing shortest distances. So instead 
		of rerunning BFS from every station, I'll start BFS from the new station and 
		propagate updates wherever the new path improves the existing distance or wins 
		an equal-distance tie.

		Removing a station is more complicated because existing distances may become invalid. 
		I'll initially reuse our multi-source BFS to recompute distances and ownership, 
		prioritizing correctness and simplicity.
		
		I'll also keep the billing aggregates consistent after each update, allowing 
		distance, service cost and total cost queries to be served in constant time.
	 
	 
	 # Prompt 4 - Part 4 — Dynamic fire station updates
	 Extend service with dynamic add/remove station operations. Retain grid, distances, 
	 owners and billing totals. On add, run incremental BFS from new station, updating 
	 shorter distances and equal-distance ownership ties. On removal, reuse full 
	 multi-source BFS. Keep billing/stats consistent and queries O(1). Minimal changes. 
	 Brief plan, complexity and tests. Wait for approval.
	 
	 
	 - Approve implementation
	 Implement the approved plan with minimal changes. Preserve Part 1. 
	 Run existing and new tests if supported. Fix failures and briefly
	 summarize validation.
	 
	 
	 - When using PLAN mode append following to the prompt: 
	   
	   Keep the plan concise. Include approach, complexity, edge cases and tests. 
	   No code until approved.
	   
	 
	 - Once you review and approve the plan, use the following instruction 
	   when IMPLEMENTING, if needed:
	   
	   Proceed with the plan. Run tests if supported and briefly summarize 
	   validation results.
	   

	# --- Shorter PROMPTS if you are running out of time --- #
	
	# Prompt - Part 1 — Plan mode
	Java multi-source BFS using ArrayDeque. Enqueue all stations first. 
	Distance matrix as visited, preserve input, skip lakes, unreachable=-1. 
	Simple code, comments and tests. Brief plan, complexity, edge cases. 
	Wait for approval.

	# Prompt - Part 2 — Plan mode
	Extend with calculateCost and calculateTotalCost. Preserve BFS. 
	Reuse distances, configurable pricing, cap, skip non-residences and 
	unreachable. Minimal changes. Brief plan and boundary tests. 
	Wait for approval.
	
	# Prompt - Part 3 - Plan mode
	Extend BFS with owner matrix and deterministic station IDs. Aggregate count, 
	total/avg distance and cost per station. Reuse billing. Preserve existing behavior. 
	Minimal changes, brief plan, complexity and tests.

	# Prompt - Part 4 - Plan mode
	Add dynamic station add/remove APIs. Retain grid, distances and owners. Incremental 
	BFS on add, full BFS on remove. Handle distance/ownership changes and update billing 
	stats. O(1) queries. Reuse existing code. Brief plan, complexity and tests.

    # Prompt - Common implementation prompt — All parts
	Proceed. Run existing and new tests if supported, fix failures, 
	and briefly report validation.
	 
	 
	 ##### Follow-up questions
	  
	 Possible Follow-up questions:
	 Why not calculate the cost directly during BFS?
	 We could calculate the cost when we discover each residence during BFS, 
	 which would eliminate the additional traversal. However, that would 
	 couple the shortest-path algorithm with the business pricing rules.

	 I prefer keeping them separate because the distance matrix can be 
	 reused for multiple billing policies without rerunning BFS. Both 
	 approaches have the same asymptotic time complexity. 
	  
	 * */
	
	private static final int FIRE_STATION = 0;
    private static final int RESIDENCE = -1;
    private static final int LAKE = -2;

    private static final int[][] DIRS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    // Part 2 — Calculate the cost of fire truck service
    // Keep pricing rules separate from the BFS logic,
    // making them easy to update in the future.
    private static final double DISCOUNT_ZERO = 0.20;
    private static final double DISCOUNT_ONE = 0.10;
    private static final double SURCHARGE = 0.10;
    private static final double MAX_SURCHARGE = 0.50;


    // PART 1: Existing BFS implementation (unchanged)
    public int[][] findNearestFireStation(int[][] grid) {

        if (grid == null || grid.length == 0
                || grid[0].length == 0) {
            return new int[0][0];
        }

        int R = grid.length;
        int C = grid[0].length;

        int[][] dist = new int[R][C];

        Queue<int[]> q = new ArrayDeque<>();

        // Initialize BFS with all fire stations.
        for (int r = 0; r < R; r++) {
            for (int c = 0; c < C; c++) {

                dist[r][c] = grid[r][c];

                if (grid[r][c] == FIRE_STATION) {
                    q.offer(new int[]{r, c});
                }
            }
        }

        // Expand simultaneously from all fire stations.
        while (!q.isEmpty()) {

            int[] curr = q.poll();

            int r = curr[0];
            int c = curr[1];

            for (int[] dir : DIRS) {

                int nr = r + dir[0];
                int nc = c + dir[1];

                if (nr < 0 || nr >= R ||
                    nc < 0 || nc >= C ||
                    dist[nr][nc] != RESIDENCE) {
                    continue;
                }

                dist[nr][nc] = dist[r][c] + 1;

                q.offer(new int[]{nr, nc});
            }
        }

        return dist;
    }


    // Part 2 — Calculate the cost of fire truck service
    // Isolate the pricing logic into a separate method
    // so it can be reused and tested independently.
    public double calculateCost(int d, double basePrice) {

        // Part 2 — Calculate the cost of fire truck service
        // Reject invalid distances and negative prices.
        if (d < 0 || basePrice < 0) {
            throw new IllegalArgumentException(
                    "Invalid distance or base price");
        }

        // Part 2 — Calculate the cost of fire truck service
        // Apply the discount for distance zero.
        if (d == 0) {
            return basePrice * (1 - DISCOUNT_ZERO);
        }

        // Part 2 — Calculate the cost of fire truck service
        // Apply the discount for distance one.
        if (d == 1) {
            return basePrice * (1 - DISCOUNT_ONE);
        }

        // Part 2 — Calculate the cost of fire truck service
        // Distance two pays the original base price.
        if (d == 2) {
            return basePrice;
        }

        // Part 2 — Calculate the cost of fire truck service
        // Calculate the surcharge for additional distance.
        double extra = (d - 2) * SURCHARGE;

        // Part 2 — Calculate the cost of fire truck service
        // Ensure the surcharge never exceeds the cap.
        extra = Math.min(extra, MAX_SURCHARGE);

        return basePrice * (1 + extra);
    }


    // Part 2 — Calculate the cost of fire truck service
    // Reuse the distance matrix to calculate the cost
    // of providing one service trip to each residence.
    public double calculateTotalCost(
            int[][] dist, double basePrice) {

        // Part 2 — Calculate the cost of fire truck service
        double total = 0;

        // Part 2 — Calculate the cost of fire truck service
        // Traverse the previously computed distance matrix.
        for (int r = 0; r < dist.length; r++) {
            for (int c = 0; c < dist[r].length; c++) {

                int d = dist[r][c];

                // Part 2 — Calculate the cost of fire truck service
                // Skip lakes, unreachable residences
                // and fire stations themselves.
                if (d <= 0) {
                    continue;
                }

                // Part 2 — Calculate the cost of fire truck service
                // Reuse the pricing method for each residence.
                total += calculateCost(d, basePrice);
            }
        }

        return total;
    }
	

}


/** Fire Station Grid + Distance-based Billing 

Part 1 — Find the nearest fire station
Given a 2D grid containing:
- 0 — Fire station
- -1 — Residential area
- -2 — Lake (obstacle)
For every residential area, find the shortest distance to its nearest fire station. 
Fire trucks cannot travel through lakes.

Expected approach: Multi-source BFS

Instead of running BFS separately from each fire station, initialize the queue 
with all fire stations at distance zero and perform one BFS.
- Time: O(R × C)
- Space: O(R × C)
- Data structure in Java: ArrayDeque

Part 2 — Calculate the cost of fire truck service
The city pays for each fire truck trip based on distance.

Distances 0 and 1 get a discount off a base price, distance 2 pays the base price, 
and from distance 3 on a percentage is added, up to a cap. The candidate didn't 
remember the exact rates. They talked it through with the AI and let it write the code.


Part 3 [Possible] — Fire station assignment and billing aggregation
Extend the existing implementation to identify which fire station serves each residential area.

For every fire station, calculate:
- Number of residences assigned to it.
- Total distance traveled to serve those residences.
- Total service cost generated by that station.
- Average service distance.

If two stations are equally close to a residence, assign it deterministically using 
the station's ID or coordinates.

	Expected approach
	Reuse multi-source BFS, but introduce an additional owner matrix to track 
	which fire station discovered each residence.


Part 4 [Possible] — Dynamic fire station updates
The city can dynamically open new fire stations or close existing ones.

Extend the system to support operations such as:
	addFireStation(int r, int c);
	
	removeFireStation(int r, int c);
	
	getNearestDistance(int r, int c);
	
	getServiceCost(int r, int c);
	
	getTotalCost();


When a new fire station opens, update the shortest distances and associated 
service costs efficiently without unnecessarily recomputing the entire grid.

Expected approach — Adding a fire station
We don't need to recompute distances from all existing fire stations.
Start BFS only from the newly added station and update a neighboring cell 
whenever the new path provides a shorter distance.

 */


/*
	Interview question: Why did you choose multi-source BFS instead of normal BFS?
	
	Interview-ready answer (30–40 seconds):
	Normal BFS starts from a single source. Since we have multiple fire stations, 
	we would need to run BFS independently from each station and explicitly compare 
	the distances to find the minimum for every residence.
	
	This would result in a time complexity of O(K × R × C), where K is the number 
	of fire stations.
	
	With multi-source BFS, we initialize a single queue with all fire stations 
	at distance zero and expand from them simultaneously.
	
	Since BFS processes cells in increasing order of distance, the first time 
	we reach a residence is guaranteed to be through the shortest path from any 
	fire station.
	
	This eliminates redundant traversals and explicit distance comparisons, 
	reducing the time complexity to O(R × C), while maintaining the same 
	space complexity.
	
	> If the interviewer asks: How does it guarantee the shortest distance?
	
	All fire stations start at the same distance of zero, and BFS explores cells 
	level by level. If a residence is two steps away from station A and five 
	steps away from station B, station A's expansion will reach it first, at 
	level two. Once visited, we don't need to process that residence again. 
	The BFS traversal order naturally determines the minimum distance.
	
	> If the interviewer asks: Is multi-source BFS fundamentally different 
	  from normal BFS?
	
	No. The underlying traversal algorithm remains exactly the same. 
	The only difference is that instead of initializing the queue with 
	a single source, we initialize it with all sources before starting 
	the traversal. This allows us to compute the shortest distance from 
	any source in a single pass.
 
 
 
 */