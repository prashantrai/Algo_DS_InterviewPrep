package LinkedIn.AI;

public class RollerCoasterSchedulingSimulation_AI {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}


/*
 
==================================================
PART 1: SIMULATE BOARDING AND CALCULATE TOTAL RIDES
==================================================

1. Clarify requirements with the interviewer
- Can a group occupy multiple rows within the same ride?
- Must groups follow strict FIFO order without skipping?
- Can a group be split across multiple rides?
- How should we handle a group larger than the roller coaster's capacity?

SCRIPT: 
"I'll use a single-pass greedy approach. Since groups must follow FIFO order and cannot 
be split, I only need to track the occupied seats in the current ride.

Whenever the next group cannot fit, I'll count the current ride, reset the occupied seats, 
and board the group on the next ride. At the end, I'll count the final ride if it contains 
passengers."

Complexity
- Time: O(n) — Each group is processed once.
- Space: O(1) — Only counters are maintained.


PROMPT:
Implement `int simulate(int rows, int seatsPerRow, int[] groups)` in Java.

Use strict FIFO boarding. Groups can span rows but cannot split across rides. If the next 
group doesn't fit, start a new ride. Count the final non-empty ride.

Validate inputs, reject oversized groups, and return 0 for empty input. Use long for capacity 
calculations.

Target O(n) time and O(1) space. Keep code simple, extensible, and commented. Include main() 
with normal, exact-capacity, empty, and invalid input tests.
 

Expected Algorithm: 
1. Validate inputs and calculate total capacity.
2. Initialize runs = 0 and occupied = 0.
3. Iterate through each group:
   a. Validate group size.
   b. If occupied + group > capacity:
      - Increment runs.
      - Reset occupied = 0.
   c. Add group size to occupied.
4. If occupied > 0, increment runs.
5. Return runs.



==================================================
PART 2: CALCULATE TOTAL ELAPSED TIME
==================================================

Clarify requirements
- Does breakTime apply before the first ride or after the last ride?
- Can rideTime or breakTime be zero?


SCRIPT: 
"The existing boarding logic already calculates the number of rides. I'll reuse it and 
calculate total elapsed time using the ride count, without modifying the boarding algorithm. 
I'll introduce a SimulationResult class that can be extended to include additional metrics 
in subsequent parts."


Complexity
- Time: O(n) — Unchanged from Part 1.
- Space: O(1) — Only additional scalar fields.
- Target completion time: 3–4 minutes.


PROMPT: 
Extend the existing implementation to accept `rideTime` and `breakTime`. Return a 
`SimulationResult` containing `runs` and `totalTime`.

Calculate total time as ride duration multiplied by runs, plus breaks between consecutive 
rides. Return zero time for an empty queue.

Validate rideTime > 0 and breakTime >= 0. Use long for time calculations.

Reuse existing boarding logic and preserve previous behavior. Update main() tests to cover 
single ride, multiple rides, empty queue, and zero break time.



==================================================
PART 3: CALCULATE SEAT UTILIZATION AND STATISTICS
==================================================

Clarify requirements
- Should utilization include the final partially occupied ride?
- Should utilization be returned as a percentage or decimal?
- Do we need overall utilization, per-ride utilization, or both?


SCRIPT: 
"I'll extend the existing boarding loop to capture the number of passengers whenever a ride 
is completed. Using these counts, I'll calculate per-ride and overall utilization. This avoids 
running the simulation again and keeps boarding and metrics calculation separate."


8. Complexity
- Time: O(n) — Single pass through the groups.
- Auxiliary space: O(1), excluding output.
- Output space: O(r), where r is the number of rides, required for per-ride statistics.


PROMPT:
Extend the existing implementation to include totalPassengers, totalAvailableSeats, 
totalEmptySeats, utilization, passengersPerRide, and utilizationPerRide in SimulationResult.

Collect per-ride occupancy within the existing boarding loop, including the final ride. 
Calculate overall and per-ride utilization as percentages using double division.

Use long for aggregate counts. Return zero metrics and empty lists for an empty queue.

Preserve existing boarding, timing, and validation logic. Update main() tests for full, 
partial, multiple, and empty rides.




==================================================
PART 4: SEATING CONSTRAINTS AND BOARDING OPTIMIZATION
==================================================
  
Part 4A — Same-Row Seating
1. Clarify requirements
- Must all members of a group sit in the same row?
- Can multiple groups share a row?
- Should we assign a group to the first available row?
- Should groups larger than seatsPerRow be rejected?


SCRIPT:
"Previously, we tracked total occupied seats because groups could span multiple rows. 
With same-row seating, I'll maintain an array of remaining seats per row. For each group, 
I'll find the first row that can accommodate it. If no row fits, I'll dispatch the current 
ride and reset row capacities."


Complexity
- Time: O(n × rows) — Scan rows for each group.
- Auxiliary space: O(rows).
- Output space: O(runs).


PROMPT:
Extend the existing simulator to support FIFO and SAME_ROW_FIFO boarding policies using an enum.

For SAME_ROW_FIFO, groups cannot span rows. Assign each group to the first row with sufficient 
remaining seats. If no row fits, dispatch the ride and retry the group on a new ride. 
Reject groups larger than seatsPerRow.

Preserve existing timing, statistics, validation, and FIFO behavior. Reuse common 
ride-completion logic. Add tests for row fragmentation, exact fit, and oversized groups.



Part 4B — Allow Queue Skipping
1. Clarify requirements
- Can smaller groups bypass groups that cannot fit?
- Should skipped groups retain their original relative order?
- Do we need optimal utilization or a greedy best-effort solution?

SCRIPT: 
"Instead of dispatching immediately when the next group cannot fit, I'll examine subsequent 
groups. I'll board any group that fits and retain skipped groups in their original order for 
the next ride. This improves utilization but does not guarantee the globally minimum number 
of rides."


Complexity
- Time: O(n²) worst case — Remaining groups may be scanned repeatedly.
- Auxiliary space: O(n) — Waiting and skipped groups.
- Output space: O(runs).



PROMPT:
Extend BoardingPolicy with FLEXIBLE. Groups may span rows but cannot split across rides.

For each ride, scan waiting groups in order and board every group that fits. Keep skipped 
groups in their original relative order for subsequent rides.

Use a greedy approach, preserve existing policies, and reuse timing and statistics logic. 
Add tests comparing FIFO and FLEXIBLE, including [5,4,3,4] with capacity 8.



Part 4C — Fairness and Starvation Prevention - ONLY IF ASKED

SCRIPT:
"Flexible boarding improves utilization but can cause unfair waiting times under 
continuous arrivals. I'll track skip counts for each individual group. Once a group 
reaches its maximum skip count, it becomes a boarding barrier that subsequent groups 
cannot bypass."


Complexity
- Time: O(n²) worst case.
- Auxiliary space: O(n).



PROMPT: 
Extend FLEXIBLE boarding to support maxSkips per group. Track individual groups and their 
skip counts.

Increment a group's count when a later group bypasses it. Once maxSkips is reached, do not 
allow further bypassing; dispatch the current ride if that group cannot fit.

Preserve existing policies and metrics. Test maxSkips=0, repeated group sizes, and starvation 
prevention.





  
  
 * */




/** ROLLER COASTER SCHEDULING / SIMULATION

Company: LinkedIn
Round: AI-Assisted Coding
Level: Senior / Staff Software Engineer
Difficulty: Medium
Topics: Simulation, Queue, Scheduling, Greedy, Object-Oriented Design


==================================================
PROBLEM STATEMENT
==================================================

An amusement park operates a roller coaster with a fixed number of rows and seats per row.

Passengers arrive in groups and wait in a queue to board the roller coaster. The roller coaster operates repeatedly until all waiting passengers have completed their rides.

Implement a simulation that determines how passengers should board the roller coaster and calculates various operational statistics.

Given:

- rows: Number of rows in the roller coaster.
- seatsPerRow: Number of seats in each row.
- rideTime: Duration of a single ride.
- breakTime: Time required between consecutive rides for unloading and loading passengers.
- groups: An array of integers representing the sizes of waiting groups in their arrival order.

Method signature:

    SimulationResult simulate(
        int rows,
        int seatsPerRow,
        int rideTime,
        int breakTime,
        int[] groups
    );

The maximum capacity of the roller coaster is:

    capacity = rows * seatsPerRow


==================================================
PART 1: SIMULATE BOARDING AND CALCULATE TOTAL RIDES
==================================================

Implement the basic boarding simulation and return the total number of rides required to accommodate all waiting passengers.

Boarding rules:

1. Groups are processed in FIFO order.
2. All members of a group must travel together on the same ride.
3. A group may occupy multiple rows within the same ride.
4. A group cannot be split across different rides.
5. Multiple groups can board the same ride if sufficient seats are available.
6. If the next group cannot fit into the remaining seats, the current ride departs, even if some seats remain empty.
7. Groups cannot bypass other waiting groups.
8. Each passenger must ride exactly once.
9. The simulation ends when all groups have completed their rides.

Example 1:

    Input:
    rows = 2
    seatsPerRow = 4
    groups = [4, 2, 5, 3, 2]

    Capacity = 8

    Ride 1: [4, 2]
    Occupied seats = 6
    Empty seats = 2

    Ride 2: [5, 3]
    Occupied seats = 8
    Empty seats = 0

    Ride 3: [2]
    Occupied seats = 2
    Empty seats = 6

    Output:
    runs = 3

Example 2:

    Input:
    rows = 2
    seatsPerRow = 4
    groups = [2, 2, 2, 2]

    Output:
    runs = 1

Example 3:

    Input:
    rows = 2
    seatsPerRow = 4
    groups = [5, 5, 5]

    Output:
    runs = 3

Expected time complexity: O(n), where n is the number of groups.


==================================================
PART 2: CALCULATE TOTAL ELAPSED TIME
==================================================

Extend the previous implementation to calculate the total elapsed time required to serve all waiting passengers.

Each ride takes rideTime units of time.

Between two consecutive rides, the roller coaster requires breakTime units of time for unloading and loading passengers.

Assume:

- The first ride starts immediately at time 0.
- Break time is required only between consecutive rides.
- No additional break time is required after the final ride.
- If there are no passengers, total elapsed time is 0.

Example:

    Input:
    rows = 2
    seatsPerRow = 4
    rideTime = 10
    breakTime = 2
    groups = [4, 2, 5, 3, 2]

    Timeline:

    Ride 1:  0 - 10
    Break:  10 - 12
    Ride 2: 12 - 22
    Break:  22 - 24
    Ride 3: 24 - 34

    Output:
    runs = 3
    totalTime = 34

Follow-up:

How would you modify the implementation if initial loading time and final unloading time must also be included?


==================================================
PART 3: CALCULATE SEAT UTILIZATION AND STATISTICS
==================================================

Extend the simulation to calculate how efficiently the roller coaster's seating capacity is utilized.

Return the following statistics:

1. Total number of rides.
2. Total elapsed time.
3. Total number of passengers served.
4. Total available seats across all rides.
5. Total number of empty seats across all rides.
6. Overall seat utilization percentage.
7. Number of passengers boarded per ride.
8. Seat utilization percentage for each ride.

Overall seat utilization is defined as:

    utilization =
        (totalPassengers / totalAvailableSeats) * 100

Where:

    totalAvailableSeats = runs * capacity

    totalEmptySeats = totalAvailableSeats - totalPassengers

Example:

    Input:
    rows = 2
    seatsPerRow = 4
    rideTime = 10
    breakTime = 2
    groups = [4, 2, 5, 3, 2]

    Ride 1:
        Passengers = 6
        Empty seats = 2
        Utilization = 75%

    Ride 2:
        Passengers = 8
        Empty seats = 0
        Utilization = 100%

    Ride 3:
        Passengers = 2
        Empty seats = 6
        Utilization = 25%

    Output:
        runs = 3
        totalTime = 34
        totalPassengers = 16
        totalAvailableSeats = 24
        totalEmptySeats = 8
        utilization = 66.67%
        passengersPerRide = [6, 8, 2]
        utilizationPerRide = [75.0, 100.0, 25.0]

Suggested result class:

    class SimulationResult {
        int runs;
        long totalTime;
        long totalPassengers;
        long totalAvailableSeats;
        long totalEmptySeats;
        double utilization;
        List<Integer> passengersPerRide;
        List<Double> utilizationPerRide;
    }

If no rides are required, return zero for all aggregate metrics and empty lists for per-ride statistics.


==================================================
PART 4: SEATING CONSTRAINTS AND BOARDING OPTIMIZATION
==================================================

The amusement park introduces additional seating and scheduling requirements.

Extend the previous implementation to support different boarding policies.


PART 4A: SAME-ROW SEATING

All members of a group must sit together in the same row.

Rules:

1. A group cannot be split across multiple rows.
2. Multiple groups may share a row if sufficient seats are available.
3. Assign each group to the first row with enough available seats.
4. If no individual row can accommodate the next group, the current ride departs.
5. Groups must still be processed in FIFO order.

Example:

    Input:
    rows = 2
    seatsPerRow = 4
    groups = [3, 3, 2]

    Ride 1:
        Row 1: [3 passengers, 1 empty seat]
        Row 2: [3 passengers, 1 empty seat]

    The next group contains 2 passengers.

    Although there are 2 empty seats, they are located in different rows. Therefore, the next group cannot board.

    Ride 2:
        Row 1: [2 passengers, 2 empty seats]
        Row 2: [4 empty seats]

    Output:
        runs = 2
        totalPassengers = 8
        totalEmptySeats = 8
        utilization = 50%

Follow-up:

What should happen if a group contains more passengers than the number of seats in a single row?


PART 4B: ALLOW QUEUE SKIPPING

Instead of strictly following FIFO order, allow smaller groups behind the current group to board if they fit into the remaining available seats.

For this part, assume groups may occupy multiple rows within the same ride.

Rules:

1. Groups cannot be split across rides.
2. If the next group cannot fit, examine subsequent waiting groups.
3. Allow a subsequent group to board if it fits.
4. Skipped groups remain in the waiting queue in their original relative order.
5. Continue boarding until no remaining waiting group can fit.

Example:

    Input:
    rows = 2
    seatsPerRow = 4
    rideTime = 10
    breakTime = 2
    groups = [5, 4, 3, 4]

    Capacity = 8

    Strict FIFO boarding:

        Ride 1: [5]
        Ride 2: [4, 3]
        Ride 3: [4]

        runs = 3
        totalTime = 34
        utilization = 66.67%

    Flexible boarding:

        Ride 1: [5, 3]
        Ride 2: [4, 4]

       
  
 * */



/** Roller Coaster Scheduling / Simulation **
 
This one is particularly important because it appeared in a very recent 
Senior SWE AI round, and unlike LRU it tests whether you can use AI to 
implement a relatively long specification quickly.

You are given things such as:
	number of rows
	seats per row
	ride duration
	load/unload duration

waiting groups: [4, 2, 5, 3, ...]

You need to simulate boarding and produce metrics including:
	number of rides/runs
	total elapsed time
	seat utilization
	possibly waiting/utilization statistics

A more detailed reconstruction describes the task as:
	simulate(
	    rows,
	    seatsPerRow,
	    rideTime,
	    breakTime,
	    groups
	)

and return roughly:
	runs
	totalTime
	utilization

with ambiguous requirements around whether a group must remain together, 
what happens when a group doesn't fit, fairness, etc.

Why this is interesting for the AI round
It isn't algorithmically difficult.

The difficulty is:
	long specification
	+
	lots of requirements
	+
	ambiguous behavior
	+
	multiple calculations
	+
	edge cases

That is almost ideal for LinkedIn's stated AI evaluation.

They want to see whether you can convert a messy requirement into a precise 
implementation prompt and then inspect what AI generated.
  
 * */
