package LinkedIn.AI;

import java.util.Map;
import java.util.TreeMap;

public class DesignCalendarAtScale {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}
	
	private final TreeMap<Long, Long> busy = new TreeMap<>();

    public void addBusyInterval(long start, long end) {
        // Closest interval starting at or before the new start.
        Map.Entry<Long, Long> left = busy.floorEntry(start);
        if (left != null && left.getValue() >= start) {
            start = left.getKey();
            end = Math.max(end, left.getValue());
            busy.remove(start);
        }

        // Absorb right neighbors until we reach a gap.
        Map.Entry<Long, Long> next = busy.ceilingEntry(start);
        while (next != null && next.getKey() <= end) {
            end = Math.max(end, next.getValue());
            busy.remove(next.getKey());
            next = busy.ceilingEntry(start);
        }

        busy.put(start, end);
    }
    
    public long findNextAvailableSlot(long earliestStart, long duration) {
        long candidate = earliestStart;

        // A booking that started earlier may still cover the requested time.
        Map.Entry<Long, Long> previous = busy.floorEntry(earliestStart);
        if (previous != null && previous.getValue() > candidate) {
            candidate = previous.getValue();
        }

        // floorEntry already handled any booking starting exactly at earliestStart.
        for (Map.Entry<Long, Long> next :
                busy.tailMap(earliestStart, false).entrySet()) {
            long nextStart = next.getKey();

            // Equality is an exact fit. The first check prevents long overflow.
            if (candidate <= Long.MAX_VALUE - duration
                    && candidate + duration <= nextStart) {
                return candidate;
            }

            candidate = next.getValue();
        }

        // After the final booking, the room stays free indefinitely.
        return candidate;
    }

}

/**

SCRIPT: What to say before coding: 
	“Since each request targets one room, I’d use a Map<RoomId, RoomCalendar>. Each room 
	owns its own calendar, and that calendar stores busy intervals ordered by start time. 
	If the service grows beyond one machine, I’d partition by room ID so all updates for 
	a room go to the same owner. That lets us serialize updates for one room while different 
	rooms can be updated independently. For the coding portion, I’ll implement one RoomCalendar.”


There are two separate lookups. The outer map finds the room by ID in expected O(1) time in 
memory. The inner TreeMap finds neighboring intervals by start time in O(log n), where n is 
the number of stored busy intervals for that room.


PART 1 — addBusyInterval(start, end)
SCRIPT: 
“I’ll store each busy interval as start → end in a TreeMap. When a new interval arrives, 
only the closest interval on its left can overlap it. I’ll merge that one if needed, then 
walk right and absorb every interval that starts before or at the merged end. I’ll also 
combine touching intervals: [10,12) and [12,15) cover exactly [10,15), so combining them 
preserves availability.”

Complexity: 
“If the room has n stored intervals and the insertion absorbs k of them, this 
implementation takes O((k + 1) log(n + 1)) time because each tree lookup and 
removal is logarithmic. It uses O(1) extra working space and O(n) space for the calendar.”

PROMPT: 
Implement RoomCalendar.addBusyInterval(long start, long end) only.
Use TreeMap<Long, Long> for one room. Inputs are valid [start,end), in any
order. Merge overlapping or touching ranges using floorEntry, then absorb
right neighbors. Test out-of-order, bridge, contained, and touching cases.


Why only one left neighbor? 
The stored intervals are already disjoint and ordered. Any interval before the closest 
left neighbor ends before that neighbor starts, so it cannot reach the new interval. On
the right, a single insertion can span several bookings, which is why that side needs a loop.


# Potential Follow-up Questions:

1. Why check only one interval on the left, but potentially many on the right?

“The stored intervals are sorted and disjoint. floorEntry(start) gives me the only 
interval starting at or before start that could still cover it. On the right, one 
new interval can span several bookings, so I keep merging until I reach a gap.”  

2. Is insertion really O(log n)? What happens if one interval absorbs every booking?

“For this implementation, merging k intervals costs O((k+1) log n) because each removal 
and lookup is a tree operation. One insertion can therefore cost O(n log n). Across m additions 
starting empty, each call creates one map entry and each entry can be removed only once, 
so the total is O(m log m).”

3. How would you cancel one booking after its interval has been merged?

“The merged map alone loses the information I need. If A is [10,14) and B is [12,16), 
cancelling A should leave [12,16). I’d retain bookings by ID and recompute the affected 
busy range from the remaining bookings, or maintain coverage counts if cancellations are frequent.”


======

PART 2 — findNextAvailableSlot(earliestStart, duration)
Return the earliest start time at or after earliestStart when the room is free for the 
entire duration. Reuse the busy map from Part 1. The lookup leaves the calendar unchanged.


SCRIPT: 
“I’ll start at the requested time. First I’ll check whether a booking that started earlier 
still covers that time. If it does, I’ll move to its end. Then I’ll walk through later 
bookings in order. If the gap before the next booking fits the meeting, I can return 
immediately. Otherwise, I’ll move to that booking’s end and keep looking. An exact fit 
is valid because the intervals are half-open.”


Complexity: 
“With n stored intervals, finding the starting position takes O(log n). If I 
examine k later bookings, the ordered iterator takes O(k) additional time, so 
lookup is O(log n + k) with O(1) extra space. A request that skips every gap can take O(n).”


PROMPT: 
Extend RoomCalendar with long findNextAvailableSlot(long earliestStart, long duration).
Use busy.floorEntry to skip a covering booking, then iterate later entries with tailMap.
Return the first start where the full duration fits; allow exact fits and avoid overflow.
Keep lookup read-only. Test exact fit, short gap, empty calendar, and lookup after a merge.


# Potential Follow-up Questions:

1. How do you know the slot you return is the earliest possible one?

“My candidate is always the earliest start I haven’t ruled out. If the meeting can’t 
finish before the next booking, starting later in that same gap can’t help. I can safely 
skip to the booking’s end. The first gap that fits therefore gives the earliest answer.”

2. Can lookup take linear time? How would you improve it if reads dominate?

“Yes. If every gap is too short, I scan every later booking. If that shows up in latency 
measurements, I’d index gaps by start time and augment the tree with the largest gap in each 
subtree. That lets me skip whole subtrees whose gaps are too short. I’d also check the gap 
containing the requested time, because only its remaining portion is usable.”

3. Two clients find the same slot and both try to book it. What guarantees correctness?

“Lookup gives availability at the time of the read. To guarantee a reservation, I’d 
expose tryBook(roomId, start, end) and perform the conflict check and insert atomically 
for that room. For bookNextAvailable, I’d put the search and insert in the same transaction 
or critical section.”


 * */


/*
 Meeting Room Calendar — Add Busy Intervals and Find the Next Available Slot

Design a calendar service that tracks when meeting rooms are occupied.
First, explain how you would organize calendars across many rooms. Then
implement the following operations for a single room.

1. addBusyInterval(start, end)

   Record that the room is busy during [start, end). Intervals can arrive
   in any order. An insertion may overlap one or more existing intervals.
   Maintain the combined busy time for the room.

2. findNextAvailableSlot(earliestStart, duration)

   Return the earliest time t >= earliestStart such that the room is free
   for the entire interval [t, t + duration). If a gap is too short,
   continue searching. If there are no later bookings, the room stays free.

Assume start < end and duration > 0. A meeting may end exactly when the
next booking starts. Insertions and lookups may be interleaved.

Example:
  addBusyInterval(10, 12)
  addBusyInterval(15, 18)

  findNextAvailableSlot(11, 3) -> 12   // [12, 15) fits exactly
  findNextAvailableSlot(11, 4) -> 18   // the gap [12, 15) is too short

  addBusyInterval(11, 16)              // busy time becomes [10, 18)
  findNextAvailableSlot(11, 3) -> 18

Explain your data structure and the cost of each operation.
 */