package LinkedIn.AI;

public class DesignALoggingLibraryWithSeverityFilteringRateLimitingAndAggregation {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}

/*
PHASE 1: Severity-Based Filtering

SCRIPT: 
I would represent severity levels using an enum because they have a predefined ordering.

I would define a LogEntry class to encapsulate the timestamp, severity, function name, 
line number, and message.

The Logger class would maintain the configured minimum severity. Whenever a log entry 
arrives, I would compare its severity against the minimum severity and discard it if 
it falls below the threshold.

I would also separate the logging logic from the output mechanism using a LogSink 
interface. This makes the logger extensible and allows us to test its behavior 
without depending on console output.

This design keeps the implementation simple while allowing additional filtering 
and processing requirements to be introduced later.

Assuming bounded message lengths:
- Time Complexity: O(1) per log entry.
- Space Complexity: O(1) persistent state.

Complexity — Interview Script
Severity filtering takes O(1) time. Formatting an accepted message takes O(L) time 
and temporary space, where L is the formatted message length. 
The logger maintains O(1) persistent state.


PROMPT: 
Implement a Java logging library with:

- LogLevel enum ordered DEBUG, INFO, WARN, ERROR.
- Immutable LogEntry containing timestamp, level, functionName, lineNumber, and message.
- Logger with configurable minimum severity; print entries at or above the threshold.
- Injectable LogSink interface with ConsoleLogSink as the default implementation.
- Format output with all LogEntry fields.
- Include main() demonstrating all four levels with WARN as the threshold.

Keep it simple and extensible. Use standard Java without lambdas or external dependencies. 
Implement only Phase 1.


Potential Follow-up Questions: 

# Why use an enum instead of a String for severity?
An enum provides type safety, prevents invalid severity values, and provides a 
predefined ordering for comparison.

# Why introduce LogSink instead of directly calling System.out.println()?
It decouples filtering logic from the output mechanism. We can replace the console 
sink with a file sink, remote sink, or an in-memory sink without modifying the logger.

# Which design principles are being followed?
- Single Responsibility Principle: LogEntry stores data, Logger handles filtering, 
  and LogSink handles output.
- Dependency Inversion Principle: Logger depends on the LogSink abstraction instead 
  of a concrete output implementation.
- Open/Closed Principle: New output destinations can be introduced without modifying 
  existing logging logic.

# Why make LogEntry immutable?
It prevents log information from being accidentally modified after creation and makes 
the entry safer to share between components.


=======

PHASE 2: Unit Testing and Testability

1. Clarifying Questions
- Is JUnit available in the interview environment, or should I use a standalone test harness?
- Should we validate exact output formatting, message count, and ordering?

2. Interview Script
Since we already decoupled the output mechanism using LogSink, I'll implement an 
InMemoryLogSink to capture log messages in a list instead of printing them to the console.

I'll write unit tests covering all severity thresholds, boundary conditions, output 
formatting, and ordering. This requires no changes to the existing Logger implementation.

Complexity — Interview Script
The core logger's complexity remains unchanged. The in-memory sink takes O(1) amortized 
time to append each formatted message and O(N × L) space to capture N messages of average 
length L. Retrieving a defensive copy of the list takes O(N) time and additional space.
  
PROMPT: 
Extend Phase 1 with an InMemoryLogSink that captures messages in a List<String>.

Write JUnit 5 tests covering all four severity thresholds, equal severity, all 
filtered, empty input, repeated messages, exact formatting, count, and output ordering.

Keep tests independent and deterministic. Preserve the existing Logger API and 
implementation. Use standard Java without lambdas. Run all tests.


Potential Follow-up Questions:

# Are we using mocking here?
No. InMemoryLogSink is a lightweight fake implementation that captures actual output 
for verification. No external mocking framework is necessary.

# Do we need to modify the existing Logger?
No. Constructor-based dependency injection introduced in Phase 1 already supports 
alternative output destinations.


Transition to Phase 3 — Interview Script
The existing logging functionality is now covered by independent, deterministic unit tests. 
We've validated severity filtering, output formatting, message count, and ordering. 
We can now introduce rate limiting while using these tests to detect regressions.


======

PHASE 3: Rate Limiting and Duplicate Log Suppression

1. Clarifying Questions
- Are duplicates identified by severity, function name, line number, and message, 
  excluding the timestamp?
- Is the time window measured from the last printed occurrence rather than the 
  last received occurrence?
- Should an entry arriving exactly at the expiration timestamp be printed?
- Can we assume monotonically non-decreasing timestamps and single-threaded execution?
- Should rate limiting be configurable and disabled by default to preserve existing behavior?

2. Interview Script
I'll introduce an immutable LogKey containing severity, function name, line number, 
and message to uniquely identify duplicate log entries.

I'll maintain a HashMap mapping each LogKey to its last printed timestamp.

After severity filtering, I'll check whether the incoming entry falls within the 
configured time window. If it does, I'll suppress it; otherwise, I'll print it and 
update its timestamp.

This provides independent rate limiting for each log identity with O(1) average lookup time. 
I'll preserve the existing constructors and introduce an overloaded constructor to enable 
rate limiting.

# Interview Script:
Using a HashMap, rate limiting takes O(1) average time per entry, assuming bounded-length keys. 
The space complexity is O(U), where U is the number of unique log identities. Formatting accepted 
messages additionally takes O(L) time and temporary space.

Data Structures
	- LogKey: Uniquely identifies a log entry, excluding its timestamp.
	
		final class LogKey {
		    final LogLevel level;
		    final String functionName;
		    final int lineNumber;
		    final String message;
		
		    // Constructor
		    // equals()
		    // hashCode()
		}

	- HashMap: Map<LogKey, Long> lastPrinted = new HashMap<>();

	
	
	
PROMPT: 
Extend the existing Logger with configurable per-log rate limiting.

- Create immutable LogKey using level, functionName, lineNumber, and message, with 
  equals() and hashCode().
- Use HashMap<LogKey, Long> to track last printed timestamps.
- Apply severity filtering first.
- Suppress duplicates when timestamp - lastPrinted < windowSeconds. Print at or after expiration.
- Update timestamps only when printing.
- Preserve existing constructors with rate limiting disabled by default.

Add JUnit tests for duplicates, window boundaries, independent keys, filtered entries, 
and non-extending windows.

Keep changes minimal. Preserve existing tests, avoid lambdas, and run all tests.


Potential Follow-up Questions:

# Why exclude timestamp from LogKey?
If the timestamp were included, identical messages arriving at different times would produce 
different keys, preventing duplicate detection.

# Why make LogKey immutable?
Modifying a key after inserting it into a HashMap could change its hash code, making the 
existing entry difficult or impossible to retrieve correctly.

# Why not use a sliding window or a queue?
We only need to determine the elapsed time since the last printed occurrence. Maintaining 
every incoming timestamp would introduce unnecessary memory and processing overhead.

# Can the HashMap grow indefinitely?
Yes. The current implementation retains every unique log identity. For production use, 
I would introduce expiration-based cleanup or bounded state. I would avoid adding that 
complexity until required, particularly because Phase 4 may need expired state to generate 
aggregation summaries.

# Is the implementation thread-safe?
No. The current implementation assumes single-threaded execution. For concurrent access, 
I would introduce atomic per-key operations and ensure that the lookup, suppression decision, 
output ordering, and state update are coordinated.

Simply replacing HashMap with ConcurrentHashMap would not make the entire operation atomic.


# Transition to Phase 4 — Interview Script
Rate limiting is now implemented using independent time windows for each log identity. 
All existing functionality is preserved, and the new tests cover duplicate suppression, 
expiration boundaries, and independent keys.

To support aggregation in the next phase, I can replace the HashMap's timestamp value with 
a LogState object containing the first printed timestamp and a suppression counter.


======

PHASE 4: Aggregation of Suppressed Logs

Clarifying Questions
- Should the aggregation counter include only suppressed entries, excluding the first 
  printed entry?
- Should the summary be generated when the next identical entry arrives after expiration, 
  or automatically when the window expires?
- Should the aggregation summary preserve the first printed entry's timestamp?
- Should we skip the aggregation summary if no entries were suppressed?
- Should aggregation be independently configurable to preserve existing Phase 3 behavior?

Interview Script: 
I'll extend the existing rate limiter by replacing the HashMap's timestamp value with a 
LogState object containing the first printed timestamp and a suppression counter.

Whenever a duplicate arrives within an active window, I'll increment the counter instead 
of silently discarding it.

When the next matching entry arrives after expiration, I'll print the previous window's 
aggregation summary using its original timestamp, print the incoming entry, and reset the state.

I'll preserve the existing functionality and constructors by making aggregation configurable.


Updated Data Structure: Map<LogKey, LogState> states = new HashMap<>();

New class:
	final class LogState {
	    long firstTimestamp;  // Timestamp of the first printed entry in the current window. 
	    long suppressedCount; // Number of identical entries suppressed during the current window.
	    public LogState(long firstTimestamp) {
	        this.firstTimestamp = firstTimestamp;
	        this.suppressedCount = 0;
	    }
	}


# Interview Script:
The aggregation functionality does not change the overall complexity. We maintain constant 
additional state per unique log identity.

Processing takes O(1) average time per entry, assuming bounded-length keys, with O(L) 
formatting cost for emitted messages. Space complexity remains O(U).


PROMPT: 
Extend the existing Logger with suppression aggregation.

- Replace Map<LogKey, Long> with Map<LogKey, LogState>, storing firstTimestamp and suppressedCount.
- Increment the counter for duplicates within an active window without extending it.
- On the next matching entry at or after expiration, emit a summary using the original 
  timestamp and [similar_lines: count], only if count > 0.
- Print the incoming entry and reset the state.
- Add an aggregationEnabled constructor parameter; preserve existing constructors and behavior.

Add JUnit tests for aggregation, counter reset, original timestamp, independent keys, and 
zero suppressed messages.

Keep changes minimal, preserve existing tests, avoid lambdas, and run all tests.


# Potential Follow-up Questions
Q1. Why introduce LogState instead of maintaining two separate HashMaps?
	Maintaining the timestamp and suppression counter in a single object keeps 
	related state together, avoids additional HashMap lookups, and simplifies 
	state management and future atomic updates.
	
Q2. How would you prevent the HashMap from growing indefinitely?
	Introduce expiration-based eviction.

	However, unlike Phase 3, we cannot simply remove expired entries because they may 
	contain unreported suppression counts.
	
	Before evicting an expired state, we must emit its pending aggregation summary, if any.
	
Q3. How would you make the implementation thread-safe?
	For a simple implementation, I could synchronize the entire log() method, but 
	that would serialize all log processing.
	
	For higher concurrency, I would use a ConcurrentHashMap with per-key atomic 
	processing or striped locking.
	
	The following operations must be coordinated atomically for each log identity:
	- Check window expiration.
	- Increment the counter or generate the summary.
	- Print or enqueue the incoming message.
	- Reset the state.
	Simply replacing HashMap with ConcurrentHashMap or using an AtomicLong counter 
	would not make the complete operation thread-safe.

Q4. How would you ensure the summary is generated only once?
	I would make window rollover an atomic operation for each key.
	
	Only one thread should be allowed to observe and finalize the expired window. 
	Subsequent threads should see the newly initialized window instead of the expired state.
	
	Output ordering must also be coordinated so the summary is emitted before the first
	message of the new window.

Q5. How would you handle graceful shutdown?
	Provide a flush() or close() method that emits all pending aggregation summaries 
	and clears their suppression counters.
	
	For an asynchronous implementation, stop accepting new entries, drain pending 
	log messages, flush summaries, and close the output sink.

Q6. What if the output destination is slow?
	Introduce asynchronous logging using a bounded queue and background worker threads.
	
	The application thread performs filtering and aggregation, then enqueues the 
	resulting output.
	
	A bounded queue and configurable backpressure or dropping policies would 
	prevent unlimited memory growth.  
  
  
* */




/**
 
# Design a Logging Library with Severity Filtering, Rate Limiting, and Aggregation

Company: LinkedIn
Interview Round: AI-Assisted Coding
Difficulty: Medium
Related LeetCode: 359. Logger Rate Limiter
Number of Phases: 4

## Problem Statement

Design and implement a logging library that application developers can use to log messages of different severity levels.

The logging library should support configurable severity filtering, rate limiting to suppress repetitive log messages, and aggregation to report the number of suppressed messages.

The problem is divided into four progressive phases. Each phase extends the functionality implemented in the previous phase. Existing functionality and test cases must continue to work as new requirements are introduced.

Use Java for the implementation.

==================================================

## PHASE 1: Severity-Based Filtering

==================================================

Implement a logging library that supports the following severity levels, ordered from lowest to highest:

    DEBUG < INFO < WARN < ERROR

Each log entry contains the following fields:

    timestamp    : long
    severity     : LogLevel
    functionName : String
    lineNumber   : int
    message      : String

The logger should be initialized with a configurable minimum severity level.

### Requirements

1. Accept incoming log entries.
2. Print log entries whose severity is greater than or equal to the configured minimum severity.
3. Ignore log entries below the configured minimum severity.
4. Include the timestamp, severity, function name, line number, and message in the output.

### Suggested API

    enum LogLevel {
        DEBUG, INFO, WARN, ERROR
    }

    class LogEntry {
        long timestamp;
        LogLevel level;
        String functionName;
        int lineNumber;
        String message;
    }

    class Logger {

        public Logger(LogLevel minLevel) {
        }

        public void log(LogEntry entry) {
        }
    }

### Example 1

Configuration:

    Minimum severity = WARN

Input:

    1 DEBUG processRequest 10 Starting request
    2 INFO  processRequest 20 Request received
    3 WARN  processRequest 30 Slow response
    4 ERROR processRequest 40 Request failed

Expected Output:

    3 WARN  processRequest 30 Slow response
    4 ERROR processRequest 40 Request failed

Explanation:

The DEBUG and INFO messages are ignored because their severity is below WARN.

### Example 2

Configuration:

    Minimum severity = ERROR

Input:

    1 DEBUG connect 10 Connecting
    2 INFO  connect 20 Connected
    3 WARN  connect 30 Slow connection
    4 ERROR connect 40 Connection failed

Expected Output:

    4 ERROR connect 40 Connection failed

==================================================

## PHASE 2: Unit Testing and Testability

==================================================

Write unit tests to validate the functionality implemented in Phase 1.

The logging library should be designed so that its output can be verified programmatically without manually inspecting console output.

Consider introducing an injectable output destination so that production code can write to the console while unit tests can capture generated messages in memory.

### Suggested Interface

    interface LogSink {
        void write(String message);
    }

    class Logger {

        public Logger(LogLevel minLevel, LogSink sink) {
        }

        public void log(LogEntry entry) {
        }
    }

### Required Test Cases

1. Minimum severity DEBUG: all severity levels are printed.
2. Minimum severity INFO: DEBUG messages are ignored.
3. Minimum severity WARN: only WARN and ERROR messages are printed.
4. Minimum severity ERROR: only ERROR messages are printed.
5. Incoming severity equals minimum severity: message is printed.
6. Incoming severity is below minimum severity: message is ignored.
7. Multiple eligible log entries: all eligible entries are printed.
8. Log formatting: all required fields are preserved.
9. Empty input: no output is generated.
10. Verify the exact number and order of printed messages.

The existing severity-based filtering functionality must continue to work.

==================================================

## PHASE 3: Rate Limiting and Duplicate Log Suppression

==================================================

Certain sections of application code, such as loops, retry mechanisms, or frequently executed functions, may generate excessive repetitive log messages.

Extend the logging library to suppress duplicate log entries within a configurable time window of X seconds.

Two log entries are considered duplicates when all of the following fields match:

    severity
    functionName
    lineNumber
    message

The timestamp is NOT part of the duplicate identity.

### Requirements

1. Print the first eligible occurrence of a log entry.
2. Suppress subsequent identical entries within X seconds of the first printed occurrence.
3. Once the time window expires, allow the next identical entry to be printed.
4. Maintain independent time windows for different log identities.
5. Suppressed entries must not extend the existing time window.
6. An entry arriving exactly at the expiration timestamp starts a new window.
7. Continue applying severity filtering before duplicate suppression.
8. Entries rejected by severity filtering must not affect rate-limiting state.

### Suggested API

    class Logger {

        public Logger(
                LogLevel minLevel,
                int windowSeconds,
                LogSink sink) {
        }

        public void log(LogEntry entry) {
        }
    }

### Example 1: Duplicate Suppression

Configuration:

    Minimum severity = INFO
    Time window = 10 seconds

Input:

    0  ERROR connect 42 Connection failed
    2  ERROR connect 42 Connection failed
    4  ERROR connect 42 Connection failed
    7  ERROR connect 42 Connection failed
    10 ERROR connect 42 Connection failed
    12 ERROR connect 42 Connection failed
    20 ERROR connect 42 Connection failed

Expected Output:

    0  ERROR connect 42 Connection failed
    10 ERROR connect 42 Connection failed
    20 ERROR connect 42 Connection failed

Explanation:

    Timestamp 0  : Print and start window [0, 10)
    Timestamp 2  : Suppress
    Timestamp 4  : Suppress
    Timestamp 7  : Suppress
    Timestamp 10 : Print and start window [10, 20)
    Timestamp 12 : Suppress
    Timestamp 20 : Print and start window [20, 30)

### Example 2: Different Log Identities

Configuration:

    Minimum severity = INFO
    Time window = 10 seconds

Input:

    0 ERROR connect 42 Connection failed
    1 ERROR connect 42 Connection failed
    2 WARN  connect 42 Connection failed
    3 ERROR connect 43 Connection failed
    4 ERROR retry   42 Connection failed
    5 ERROR connect 42 Connection timeout

Expected Output:

    0 ERROR connect 42 Connection failed
    2 WARN  connect 42 Connection failed
    3 ERROR connect 43 Connection failed
    4 ERROR retry   42 Connection failed
    5 ERROR connect 42 Connection timeout

Explanation:

Only the entry at timestamp 1 is suppressed.

The remaining entries differ in severity, function name, line number, or message and therefore have independent rate-limiting windows.

### Example 3: Independent Time Windows

Configuration:

    Minimum severity = INFO
    Time window = 10 seconds

Input:

    0  ERROR connect 42 Connection failed
    3  ERROR query   50 Query failed
    5  ERROR connect 42 Connection failed
    10 ERROR connect 42 Connection failed
    11 ERROR query   50 Query failed
    13 ERROR query   50 Query failed

Expected Output:

    0  ERROR connect 42 Connection failed
    3  ERROR query   50 Query failed
    10 ERROR connect 42 Connection failed
    13 ERROR query   50 Query failed

Explanation:

The two log identities maintain independent time windows.

    Connection failed: [0, 10), [10, 20)
    Query failed:      [3, 13), [13, 23)

==================================================

## PHASE 4: Aggregation of Suppressed Logs

==================================================

Silently discarding duplicate log messages can hide the actual frequency of application failures.

For example, a database connection failure might occur thousands of times, but the current implementation prints only the first occurrence within each time window.

Extend the logging library to aggregate suppressed duplicate messages and report how many identical log entries were suppressed during each time window.

When the next matching log entry arrives after the current window expires, print an aggregation summary for the previous window before printing the new log entry.

### Requirements

1. Maintain a suppression counter for each unique log identity.
2. Increment the counter whenever a duplicate entry is suppressed.
3. When the next matching entry arrives after the window expires, generate an aggregation summary for the previous window.
4. The aggregation summary must preserve the timestamp of the first printed occurrence in the previous window.
5. Include the number of suppressed entries using a field called similar_lines.
6. The similar_lines counter must count only suppressed occurrences, excluding the first printed occurrence.
7. Do not print an aggregation summary if no entries were suppressed.
8. After printing the aggregation summary, print the incoming entry normally.
9. Start a new time window and reset the suppression counter to zero.
10. Continue applying severity filtering and duplicate suppression.

### Example 1: Aggregating Suppressed Messages

Configuration:

    Minimum severity = INFO
    Time window = 10 seconds

Input:

    0  ERROR connect 42 Connection failed
    2  ERROR connect 42 Connection failed
    4  ERROR connect 42 Connection failed
    7  ERROR connect 42 Connection failed
    10 ERROR connect 42 Connection failed
    12 ERROR connect 42 Connection failed
    15 ERROR connect 42 Connection failed
    20 ERROR connect 42 Connection failed

Expected Output:

    0  ERROR connect 42 Connection failed
    0  ERROR connect 42 Connection failed [similar_lines: 3]
    10 ERROR connect 42 Connection failed
    10 ERROR connect 42 Connection failed [similar_lines: 2]
    20 ERROR connect 42 Connection failed

Explanation:

    Timestamp 0:
        Print the message.
        Start window [0, 10).
        Suppressed count = 0.

    Timestamp 2:
        Suppress the message.
        Suppressed count = 1.

    Timestamp 4:
        Suppress the message.
        Suppressed count = 2.

    Timestamp 7:
        Suppress the message.
        Suppressed count = 3.

    Timestamp 10:
        Previous window has expired.
        Print aggregation summary with timestamp 0
        and similar_lines = 3.
        Print the incoming message with timestamp 10.
        Start window [10, 20).
        Reset suppressed count = 0.

    Timestamp 12:
        Suppress the message.
        Suppressed count = 1.

    Timestamp 15:
        Suppress the message.
        Suppressed count = 2.

    Timestamp 20:
        Previous window has expired.
        Print aggregation summary with timestamp 10
        and similar_lines = 2.
        Print the incoming message with timestamp 20.
        Start window [20, 30).
        Reset suppressed count = 0.

### Example 2: No Suppressed Messages

Configuration:

    Time window = 10 seconds

Input:

    0  ERROR connect 42 Connection failed
    15 ERROR connect 42 Connection failed

Expected Output:

    0  ERROR connect 42 Connection failed
    15 ERROR connect 42 Connection failed

Explanation:

No duplicate entries were suppressed during the first window. Therefore, no aggregation summary is generated.

### Example 3: Multiple Independent Aggregations

Configuration:

    Minimum severity = INFO
    Time window = 10 seconds

Input:

    0  ERROR connect 42 Connection failed
    1  ERROR query   50 Query failed
    2  ERROR connect 42 Connection failed
    3  ERROR query   50 Query failed
    4  ERROR connect 42 Connection failed
    5  ERROR query   50 Query failed
    10 ERROR connect 42 Connection failed
    11 ERROR query   50 Query failed

Expected Output:

    0  ERROR connect 42 Connection failed
    1  ERROR query   50 Query failed
    0  ERROR connect 42 Connection failed [similar_lines: 2]
    10 ERROR connect 42 Connection failed
    1  ERROR query   50 Query failed [similar_lines: 2]
    11 ERROR query   50 Query failed

Explanation:

Each unique log identity maintains its own first occurrence timestamp, time window, and suppression counter.

==================================================

## ASSUMPTIONS AND CONSTRAINTS

==================================================

Clarify the following assumptions with the interviewer before implementation:

1. Timestamps are represented in seconds.
2. Incoming timestamps are monotonically non-decreasing.
3. The configured time window must be greater than zero.
4. A log entry is identified by the combination of severity, function name, line number, and message.
5. String matching is case-sensitive.
6. Suppressed entries do not extend the time window.
7. The time window is measured from the last printed occurrence, not the last received occurrence.
8. Severity filtering happens before rate limiting and aggregation.
9. Filtered entries do not contribute to suppression counters.
10. Aggregation summaries are generated when the next matching entry arrives after expiration.
11. Aggregation summaries preserve the first printed entry's timestamp.
12. No background scheduler is required for the initial implementation.
13. The initial implementation may assume single-threaded access unless concurrency is explicitly required.
14. Existing public APIs and test cases should continue to work as new phases are implemented.

### Expected Performance

    Time Complexity:
        O(1) average per incoming log entry,
        assuming bounded-length log identity fields.

    Space Complexity:
        O(U), where U is the number of unique
        log identities maintained by the logger.

==================================================

## IMPORTANT EDGE CASES AND TEST SCENARIOS

==================================================

1. Empty input.
2. A single log entry.
3. All entries below the configured minimum severity.
4. All entries above or equal to the minimum severity.
5. Multiple identical entries at the same timestamp.
6. Duplicate entry arriving one second before expiration.
7. Duplicate entry arriving exactly at expiration.
8. Duplicate entry arriving after expiration.
9. Multiple independent log identities.
10. Same message with different severity levels.
11. Same message with different function names.
12. Same message with different line numbers.
13. Same function and line number with different messages.
14. A window with no suppressed messages.
15. Multiple consecutive windows containing suppressed messages.
16. A large time gap between two identical entries.
17. Filtered messages must not modify rate-limiting state.
18. Aggregation summaries must preserve the original timestamp.
19. Suppression counters must reset after window expiration.
20. Suppressed messages must not extend the time window.
21. Different log identities expiring at the same timestamp.
22. A suppressed log identity that never receives another matching entry.

==================================================

## POTENTIAL STAFF ENGINEER FOLLOW-UP QUESTIONS

==================================================

### Follow-up 1: Thread Safety

Multiple application threads may call the logger concurrently.

How would you make the logging library thread-safe?

How would you ensure that two concurrent identical messages do not both get printed or corrupt the suppression counter?

How would you ensure that an aggregation summary is generated exactly once when a window expires?

### Follow-up 2: Memory Management

Suppose the application generates millions of unique log identities.

The internal rate-limiting state could grow indefinitely.

How would you prevent memory leaks and keep memory consumption bounded?

How would you handle pending aggregation summaries when removing expired state?

### Follow-up 3: Automatic Window Expiration

Currently, an aggregation summary is generated only when another identical entry arrives after the window expires.

What happens if that identical entry never arrives again?

Extend the implementation to automatically generate aggregation summaries when their respective time windows expire.

How would you implement this efficiently without continuously scanning every entry?

### Follow-up 4: Out-of-Order Timestamps

Suppose incoming log entries are not ordered by timestamp.

How would the existing implementation behave?

How would you modify the implementation to support out-of-order timestamps?

Would you use event time or processing time for rate limiting?

### Follow-up 5: Asynchronous Logging

Suppose the output destination is slow, such as a remote logging service or a disk-based file.

How would you prevent application threads from blocking?

How would you introduce asynchronous logging, bounded queues, and backpressure?

What happens when the queue becomes full?

### Follow-up 6: Configurable Rate-Limiting Policies

Extend the logging library to support different rate-limiting windows for different severity levels.

For example:

    DEBUG = 60 seconds
    INFO  = 30 seconds
    WARN  = 10 seconds
    ERROR = 5 seconds

Some critical ERROR messages may need to bypass rate limiting entirely.

How would you design this functionality without making the logger difficult to maintain?

### Follow-up 7: Dynamic Configuration

Allow the minimum severity level and rate-limiting window to be updated at runtime.

How would you handle existing rate-limiting windows when the configuration changes?

How would you ensure that configuration updates are thread-safe?

### Follow-up 8: Distributed Logging

Suppose the application runs across hundreds of servers, each generating identical log messages.

How would you extend the logging library or logging infrastructure to perform duplicate suppression and aggregation across multiple servers?

Discuss scalability, consistency, partitioning, fault tolerance, and performance.

### Follow-up 9: Graceful Shutdown

When the application shuts down, some rate-limiting windows may contain suppressed messages that have not yet been reported.

How would you flush all pending aggregation summaries before shutting down?

How would you prevent message loss?

### Follow-up 10: Testing Time-Dependent Behavior

How would you write deterministic unit tests for time-based functionality without using Thread.sleep()?

How would you use an injectable Clock or explicitly supplied timestamps?

How would you test concurrent calls, window expiration, aggregation, and automatic cleanup?

==================================================

## RELATED LEETCODE QUESTIONS

==================================================

1. LC 359 - Logger Rate Limiter
   https://leetcode.com/problems/logger-rate-limiter/

2. LC 362 - Design Hit Counter
   https://leetcode.com/problems/design-hit-counter/

3. LC 933 - Number of Recent Calls
   https://leetcode.com/problems/number-of-recent-calls/

4. LC 146 - LRU Cache
   https://leetcode.com/problems/lru-cache/

5. LC 981 - Time Based Key-Value Store
   https://leetcode.com/problems/time-based-key-value-store/

The closest matching LeetCode problem is LC 359 - Logger Rate Limiter.

==================================================

## INTERVIEW SOURCE

==================================================

Hello Interview - Design a Logging Library with Severity Filtering, Rate Limiting, and Aggregation

https://www.hellointerview.com/community/questions/logging-rate-limiting-aggregation/cmngssoui03dv08ad7frmgtw5

Note: This problem statement is an interview preparation reconstruction based on candidate-reported requirements. The Java APIs, detailed examples, assumptions, edge cases, and Staff Engineer follow-up questions have been added for comprehensive preparation and are not necessarily part of the original LinkedIn interview question.
 
 */