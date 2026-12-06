package LinkedIn.AI;

import java.util.*;

public class FireTruckDistancesAndChargesForEveryResidence {

	public static void main(String[] args) {

	    // Test 1: Lakes force a detour; charges are capped.
	    int[][] g1 = {
	        { 0, -1, -1},
	        {-2, -2, -1},
	        {-1, -1, -1}
	    };

	    System.out.println(fireStationCharges(
	        g1, new int[]{80, 100, 120, 130}));

	    // Test 2: Multiple fire stations.
	    int[][] g2 = {
	        {-1, -1,  0},
	        { 0, -2, -1},
	        {-1, -1, -1}
	    };

	    System.out.println(fireStationCharges(
	        g2, new int[]{50, 70}));

	    // Test 3: Unreachable residence.
	    int[][] g3 = {{-1, -2, 0, -1}};

	    System.out.println(fireStationCharges(
	        g3, new int[]{5, 9}));

	    // Test 4: No fire station.
	    int[][] g4 = {{-1, -1}};

	    System.out.println(fireStationCharges(
	        g4, new int[]{50}));

	    // Test 5: No residence.
	    int[][] g5 = {{0, -2, 0}};

	    System.out.println(fireStationCharges(
	        g5, new int[]{50}));

	    // Test 6: Only one charge entry.
	    int[][] g6 = {{0, -1, -1, -1}};

	    System.out.println(fireStationCharges(
	        g6, new int[]{100}));
	}

	
	
	/* Interview Script: 
	 * 
	 * Since we are looking for the shortest distance in an
	 * unweighted grid with multiple starting points, I would use Multi-Source BFS.
	 * 
	 * First, I'll create a distance matrix initialized to minus one, representing
	 * cells that haven't been reached. This also serves as my visited tracker, so I
	 * don't need a separate visited matrix.
	 * 
	 * Next, I'll scan the grid, identify all fire stations, set their distances to
	 * zero, and add them to a queue.
	 * 
	 * I'll then perform BFS from all these fire stations simultaneously. For each
	 * cell, I'll explore its four adjacent neighbors, skipping out-of-bound cells,
	 * lakes, and previously visited cells.
	 * 
	 * Whenever I discover a valid neighbor, I'll assign it the current cell's
	 * distance plus one and add it to the queue. Since BFS processes cells in
	 * increasing order of distance, the first visit guarantees the shortest
	 * distance from any fire station.
	 * 
	 * Once BFS is complete, I'll scan the original grid in row-major order. For
	 * every residence, I'll retrieve its distance and calculate its charge using
	 * the pricing table, capped at the last available entry.
	 * 
	 * If a residence remains unreachable, I'll return minus one for both distance
	 * and charge. This approach visits each grid cell at most once during BFS and
	 * avoids any additional sorting.
	 */
	
	/* https://prachub.com/coding-questions/nearest-fire-station-distance-and-capped-charge-for-every-residence-in-a-grid-with-lakes
	 * 
	 * Step-by-step algorithm [Multi-source BFS]
	1. Initialize the distance matrix
	   
	   Create a dist matrix of the same size as the grid and initialize every cell to -1.
	   
	   This matrix serves two purposes: storing shortest distances and tracking visited cells.
	2. Identify all fire stations
	   
	   Scan the grid. Whenever grid[r][c] == 0:
	   - Set dist[r][c] = 0.
	   - Add (r, c) to the queue.
	   All fire stations must be added before starting BFS.
	3. Perform multi-source BFS
	   
	   Remove a cell from the queue and explore its four neighbors.
	   
	   Skip a neighbor if it is outside the grid, a lake, or already visited.
	   
	   Otherwise, update its distance:
	   
	   dist[nr][nc] = dist[r][c] + 1
	   
	   Then add the neighbor to the queue.
	4. Build the result
	   
	   Scan the original grid in row-major order. 
	   Only process cells containing -1 (residences).
	   
	   If the distance is -1, the charge is also -1. 
	   Otherwise, calculate the charge using the capped index.
	5. Return the result
	   
	   Because we scanned rows and columns in ascending order, the result is already sorted as required. 
	 * */
	
	/* Important implementation decisions: 
	 
		1. Why do we need only the distance matrix and not a visited matrix?
	
			A distance of -1 means the cell has not been visited.
			
			Once we assign a non-negative distance, the cell is considered visited.
			dist[nr][nc] != -1
			
			This eliminates the need for a separate boolean[][] visited array.
	
	
		2. Why mark a cell visited before adding it to the queue?
			dist[nr][nc] = dist[r][c] + 1;
			q.offer(new int[]{nr, nc});
			
			A residence might be reachable from multiple neighboring cells. 
			If we wait until dequeueing to mark it visited, multiple neighbors 
			could add the same residence to the queue.
			
			Marking it visited while enqueueing guarantees that each cell enters 
			the queue at most once.
	
		3. Why not construct the result during BFS?
			
			BFS visits cells in distance order, not necessarily row-major order.
			
			Constructing the result during BFS would require sorting afterward, 
			potentially increasing the time complexity to O(N log N).
			
			A final grid traversal takes only O(N) and satisfies the required 
			ordering automatically. 
	 * */
	
	// Time and Space complexity: O(rows * columns).
	public static List<List<Integer>> fireStationCharges(int[][] grid, int[] charges) {
		int m = grid.length;
        int n = grid[0].length;

        int[][] dist = new int[m][n];
        
        Queue<int[]> q = new ArrayDeque<int[]>();
        
        List<List<Integer>> res = new ArrayList<>();
        
        // STEP 1: Initialize distances and identify all fire stations.
        for(int r = 0; r < m; r++) {
        	// -1 represents an unvisited or unreachable cell.
        	Arrays.fill(dist[r], -1);
        	
        	for (int c = 0; c < n; c++) {
        		// Add every fire station as a BFS starting point.
        		if(grid[r][c] == 0) {
        			dist[r][c] = 0;
        			q.offer(new int[] {r, c});
        		}
        	}
        }
        
        // Four possible directions: up, down, left, right.
        int[][] dirs = {
            {-1, 0}, {1, 0},
            {0, -1}, {0, 1}
        };

        // STEP 2: Perform multi-source BFS.
        while(!q.isEmpty()) {
        	int[] curr = q.poll();
        	
        	int r = curr[0];
            int c = curr[1];
            
            for (int[] dir : dirs) {
            	int nr = r + dir[0];
            	int nc = c + dir[1];
            	
            	// Skip cells outside the grid.
                if (nr < 0 || nr >= m ||
                    nc < 0 || nc >= n) {
                    continue;
                }
                
                // Skip lakes and already visited cells.
                // A visited cell already has its shortest distance.
                if (grid[nr][nc] == -2 || dist[nr][nc] != -1) {
                    continue;
                }
                
                // Every movement adds exactly one to the distance.
                dist[nr][nc] = dist[r][c] + 1;
                
                // Marking the distance before enqueueing prevents
                // the same cell from being added multiple times.
                q.offer(new int[] {nr, nc});
                
            } // for closed
            
        }// while closed
        
        
        // STEP 3: Build the result in row-major order.
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
            	
            	// Only residences should appear in the result.
            	if (grid[r][c] != -1) {
                    continue;
                }
            	
            	int d = dist[r][c];
            	
            	// By default, an unreachable residence costs -1.
            	int cost = -1;
            	
            	if(d != -1) {
            		
            		// Cap the index at the last charge entry.
            		cost = charges[Math.min(d-1, charges.length - 1)];
            	}
            	
            	res.add(Arrays.asList(r, c, d, cost));
            }
        }
        
        return res;
	}
	
	
}
