package LinkedIn;

public class RollerCoasterSchedulingSimulation_AI {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}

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
