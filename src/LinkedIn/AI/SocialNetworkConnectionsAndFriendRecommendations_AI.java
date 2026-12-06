package LinkedIn.AI;

public class SocialNetworkConnectionsAndFriendRecommendations_AI {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}


/**

Social Network Connections / Friend Recommendations

====================================================================
PART 1: FIND THE SHORTEST CONNECTION PATH
====================================================================

SCRIPT: 
Since this is an unweighted graph, I will use BFS because it explores users level by level, 
guaranteeing the shortest path in terms of the number of connections.

I will maintain a parent map that serves two purposes: tracking visited users and 
reconstructing the shortest path. Once the target is reached, I will traverse the 
parent map backward and reverse the resulting path.


Complexity
- Time: O(V + E) — Each vertex and its connections are processed at most once during traversal.
- Space: O(V) — Queue, parent map and reconstructed path.


PROMPT: 
Implement `List<String> shortestPath(String source, String target)` in Java using the 
existing undirected, unweighted adjacency list. Use BFS with a parent map as visited 
tracking, marking on enqueue. Stop when target is reached and reconstruct the path using 
a reusable helper. Return any shortest path, empty list for missing/unreachable users, 
and `[source]` for identical existing users. Handle cycles. Keep code simple, modular, 
and lambda-free. Include time/space complexity and tests for normal, cyclic, disconnected, 
missing, and same-user cases.



====================================================================
PART 2: FIND THE SHORTEST CONNECTION DISTANCE
====================================================================

SCRIPT:
Since Part 1 already returns the shortest path, I can reuse that implementation. 
The number of connections is simply the number of vertices in the path minus one. 
This avoids duplicating BFS logic and keeps the implementation maintainable.

Complexity
- Time: O(V + E) — BFS traversal and path reconstruction.
- Space: O(V) — Queue, parent map and reconstructed path.


PROMPT: 
Implement `int shortestDistance(String source, String target)` by reusing 
Part 1's `shortestPath()`. Return the number of edges (path size - 1), 0 for 
identical existing users, and -1 for missing or unreachable users. 
Avoid duplicate BFS logic. Include complexity and relevant test cases.


Potential Follow-ups: 

1. Can we optimize this without constructing the entire path?

Yes. We can use level-order BFS and return the current level when the target is reached, 
avoiding parent tracking and path reconstruction.


2. Wouldn't that duplicate BFS logic?

Yes, if implemented independently. If performance becomes a requirement, I would refactor 
the common BFS logic into a reusable helper that supports both distance calculation and 
optional parent tracking.


3. Why reuse shortestPath() instead of optimizing immediately?

The existing implementation meets the requirements. Reusing it minimizes code duplication 
and development time. I would optimize when performance requirements justify it.


====================================================================
PART 3: FRIEND RECOMMENDATIONS
====================================================================


SCRIPT:
I will traverse the direct friends of the given user and then their friends, 
limiting traversal to two hops.

I will use a HashSet to efficiently exclude the user and existing direct friends, 
and a HashMap to count how many mutual connections each eligible candidate has.

Finally, I will sort candidates by mutual connection count in descending order, 
breaking ties alphabetically.

We don't need BFS here because we are only interested in friends of friends.

Complexity
Let:
- d = number of direct friends.
- S = sum of the degrees of all direct friends.
- M = number of eligible recommendation candidates.

Time: O(d + S + M log M)
- Build exclusion set: O(d)
- Traverse friends of friends: O(S)
- Sort candidates: O(M log M)

Space: O(d + M) — Exclusion set, counting map and result list.


PROMPT:
Implement `List<String> recommendFriends(String user)` using the existing graph. 
Traverse friends of friends, count mutual connections using a HashMap, and use a 
HashSet for exclusions. Exclude self and direct friends. Return unique candidates 
ranked by mutual count descending, breaking ties alphabetically by user ID. 

Return empty for missing users or no candidates. Keep code simple; use lambdas only 
for sorting. Include complexity and edge-case tests.


# Potential Follow-ups

Why don't we use BFS?

We only need to explore exactly two hops. Nested iteration is simpler and sufficient.

What if a user has millions of connections?
The two-hop traversal could become expensive. For repeated queries, I would consider 
pre-computed recommendations, caching and incremental updates when friendships change.

	Why not bidirectional BFS?
	Bidirectional BFS would optimize shortest-path queries between two known users. 
	However, friend recommendations require discovering unknown candidates and aggregating 
	their mutual connection counts. Therefore, I would retain the two-hop traversal and 
	optimize it through parallel processing or incremental precomputation for high-degree users.
	


====================================================================
PART 4A: FIND MUTUAL CONNECTIONS
====================================================================

SCRIPT: 
Finding mutual friends is essentially a set intersection problem.

I will identify the smaller and larger adjacency lists, convert the larger list into a 
HashSet for constant-time lookups, and iterate over the smaller list to find common connections.

Finally, I will sort the results alphabetically.


Complexity
Let m and n be the number of direct friends of the two users, and k be the number of 
mutual friends.
- Time: O(m + n + k log k) — Building the HashSet, finding common friends and sorting.
- Space: O(max(m, n) + k) — HashSet and result list.



PROMPT: 
Implement `List<String> mutualFriends(String user1, String user2)` using the existing graph. 
Find unique common direct friends using HashSet intersection, iterating over the smaller 
adjacency list. Return results alphabetically sorted, or empty for missing users or no mutual 
friends. Keep code simple and lambda-free. Include complexity and edge-case tests.



Potential Follow-ups: 
Can we optimize the space complexity?

Yes. With the current list-based representation, we can instead convert the smaller list 
into a HashSet and iterate over the larger list.

This reduces auxiliary space to O(min(m, n) + k) while maintaining the same time complexity.

Can we use bidirectional BFS?

No. We are finding common direct connections, not a shortest path. Set intersection is sufficient.




====================================================================
PART 4B: FIND NTH-DEGREE CONNECTIONS
====================================================================

SCRIPT:
Since each degree represents the shortest distance from the source, I will use level-order BFS.

Each BFS level represents one degree of connection. I will maintain a visited set to prevent 
cycles and ensure that users are discovered only at their minimum distance.

Once I reach the requested level, the queue contains exactly the users at that degree. 
I will return them in alphabetical order without exploring further.


Complexity
Let V be the number of users, E be the number of connections, and k be the number 
of returned users.

- Time: O(V + E + k log k) — BFS traversal and sorting.
- Space: O(V) — Queue, visited set and result list.

These are worst-case complexities. In practice, traversal is limited to the requested degree.
  

PROMPT:
Implement `List<String> getConnections(String user, int degree)` using level-order BFS 
on the existing graph. Return unique users whose shortest distance is exactly `degree`, 
sorted alphabetically. Mark visited on enqueue and stop at the requested level. 

Return empty for missing users, negative degrees, or unreachable levels; return `[user]` 
for degree 0 if the user exists. Keep code simple, lambda-free, and include complexity 
and edge-case tests.


# Potential Follow-ups: 
 
1. Can we reuse Part 1's BFS implementation?

Yes, by extracting a common BFS helper that optionally supports parent tracking, target-based 
termination and depth-based termination. However, I would avoid unnecessary refactoring unless 
required.


2. Can we use bidirectional BFS?

No. We have one known source and multiple unknown destinations. Level-order BFS is the 
appropriate approach.
  
  
 * */



/*
 
====================================================================
LINKEDIN - AI-ASSISTED CODING INTERVIEW
Social Network Connections / Friend Recommendations
Role: Staff Software Engineer - Systems & Infrastructure
====================================================================

PROBLEM STATEMENT
-----------------

You are building a social networking platform similar to LinkedIn.

The platform maintains a network of users and their connections.
A connection between two users is bidirectional. If user A is
connected to user B, then user B is also connected to user A.

The social network is represented using an adjacency list.

Map<String, List<String>> graph;

Example:

A -> [B, C]
B -> [A, C, D]
C -> [A, B, D, E]
D -> [B, C, F]
E -> [C, F]
F -> [D, E]
G -> []

G is a disconnected user.

Implement a SocialNetwork class that supports the following
functionalities incrementally. Each subsequent part extends the
existing implementation.


====================================================================
PART 1: FIND THE SHORTEST CONNECTION PATH
====================================================================

Given two users, source and target, find the shortest connection
path between them in the social network.

Return a list of users representing the shortest path, including
the source, intermediate users, and target.

Method Signature:

public List<String> shortestPath(String source, String target)

Requirements:
- Return the shortest possible path.
- If multiple shortest paths exist, return any valid shortest path.
- If no path exists, return an empty list.
- If either user does not exist, return an empty list.
- If source and target are the same existing user, return a list
  containing that user.
- The graph may contain cycles.

Examples:

Input: source = "A", target = "F"
Output: ["A", "B", "D", "F"]

Input: source = "A", target = "D"
Output: ["A", "B", "D"]

Input: source = "A", target = "B"
Output: ["A", "B"]

Input: source = "A", target = "A"
Output: ["A"]

Input: source = "A", target = "G"
Output: []

Input: source = "A", target = "Z"
Output: []


====================================================================
PART 2: FIND THE SHORTEST CONNECTION DISTANCE
====================================================================

Extend the existing implementation to calculate the minimum number
of connections required to reach one user from another.

Unlike Part 1, return only the number of edges in the shortest path.

Method Signature:

public int shortestDistance(String source, String target)

Requirements:
- Return the minimum number of edges between source and target.
- Return 0 if source and target are the same existing user.
- Return -1 if no path exists.
- Return -1 if either user does not exist.
- Reuse the existing implementation wherever possible.

Examples:

Input: source = "A", target = "B"
Output: 1

Input: source = "A", target = "D"
Output: 2

Input: source = "A", target = "F"
Output: 3

Input: source = "A", target = "A"
Output: 0

Input: source = "A", target = "G"
Output: -1

Input: source = "A", target = "Z"
Output: -1


====================================================================
PART 3: FRIEND RECOMMENDATIONS
====================================================================

Implement a friend recommendation feature similar to LinkedIn's
"People You May Know".

Given a user, recommend other users who share mutual connections
with the given user but are not already directly connected.

The recommendation score for a candidate is the number of mutual
friends shared with the given user.

Method Signature:

public List<String> recommendFriends(String user)

Requirements:
- Recommend only users with at least one mutual connection.
- Do not recommend the user themselves.
- Do not recommend existing direct connections.
- Do not return duplicate recommendations.
- Rank recommendations by descending mutual connection count.
- If two candidates have the same score, sort them alphabetically
  by user ID.
- Return an empty list if no recommendations exist or the user
  does not exist.

Example 1:

Input: user = "A"

Direct connections of A: [B, C]

Candidate D:
  Mutual connections: [B, C]
  Score: 2

Candidate E:
  Mutual connections: [C]
  Score: 1

Candidate F:
  Mutual connections: []
  Score: 0

Output: ["D", "E"]

Explanation:
D is ranked higher than E because D shares two mutual connections
with A, whereas E shares only one.

F is not recommended because it does not share any mutual
connections with A.

Example 2:

Input: user = "F"

Direct connections of F: [D, E]

Candidate C:
  Mutual connections: [D, E]
  Score: 2

Candidate B:
  Mutual connections: [D]
  Score: 1

Output: ["C", "B"]

Example 3:

Input: user = "G"
Output: []

Example 4:

Input: user = "Z"
Output: []


====================================================================
PART 4A: FIND MUTUAL CONNECTIONS
====================================================================

Extend the SocialNetwork class to find all mutual connections
between two given users.

Method Signature:

public List<String> mutualFriends(String user1, String user2)

Requirements:
- Return users who are directly connected to both given users.
- Return unique results.
- Sort the results alphabetically.
- Return an empty list if no mutual connections exist.
- Return an empty list if either user does not exist.
- Optimize the implementation for users with a large number
  of connections.

Examples:

Input: user1 = "A", user2 = "D"
Output: ["B", "C"]

Input: user1 = "A", user2 = "E"
Output: ["C"]

Input: user1 = "B", user2 = "C"
Output: ["A", "D"]

Input: user1 = "A", user2 = "F"
Output: []

Input: user1 = "A", user2 = "G"
Output: []


====================================================================
PART 4B: FIND NTH-DEGREE CONNECTIONS
====================================================================

Extend the implementation to find all users who are exactly
N degrees of connection away from a given user.

A user's degree of connection is defined as the minimum number
of edges required to reach that user from the source.

For example:

- First-degree connections are direct friends.
- Second-degree connections are friends of friends, excluding
  the source and existing direct friends.
- Third-degree connections are users whose shortest distance
  from the source is exactly three.

Method Signature:

public List<String> getConnections(String user, int degree)

Requirements:
- Return all users whose shortest distance from the source
  is exactly degree.
- Do not return duplicate users.
- A user must not appear at multiple degrees of connection.
- Sort results alphabetically.
- Return an empty list if no such connections exist.
- Return an empty list for a nonexistent user or negative degree.
- For degree 0, return the source user if it exists.

Examples:

Input: user = "A", degree = 0
Output: ["A"]

Input: user = "A", degree = 1
Output: ["B", "C"]

Input: user = "A", degree = 2
Output: ["D", "E"]

Input: user = "A", degree = 3
Output: ["F"]

Input: user = "A", degree = 4
Output: []

Input: user = "G", degree = 1
Output: []


====================================================================
PART 5A: TOP K FRIEND RECOMMENDATIONS
====================================================================

The social network has grown significantly. Some users have
hundreds of thousands of connections, resulting in a large
number of potential recommendation candidates.

Modify the friend recommendation functionality to return only
the top K recommended users.

Method Signature:

public List<String> recommendFriends(String user, int k)

Requirements:
- Return at most K recommendations.
- Rank candidates by descending mutual connection count.
- Break ties alphabetically by user ID.
- Exclude existing friends and the source user.
- If fewer than K eligible candidates exist, return all candidates.
- Return an empty list if K is zero or negative.
- Avoid sorting all candidates when K is significantly smaller
  than the total number of candidates.

Examples:

Input: user = "A", k = 1
Output: ["D"]

Input: user = "A", k = 2
Output: ["D", "E"]

Input: user = "A", k = 5
Output: ["D", "E"]

Input: user = "A", k = 0
Output: []

Input: user = "G", k = 3
Output: []


====================================================================
PART 5B: OPTIMIZE SHORTEST CONNECTION PATH
====================================================================

The social network now contains millions of users.

The existing shortest path implementation may explore a large
number of unnecessary users before reaching the destination.

Optimize the shortest path functionality to reduce the number
of users explored during graph traversal.

Method Signature:

public List<String> shortestPathOptimized(
    String source, String target)

Requirements:
- Return a valid shortest connection path.
- Reduce unnecessary graph traversal.
- Handle cycles and disconnected users.
- Support users with disproportionately large numbers of
  connections.
- Maintain the correctness and behavior of Part 1.

Examples:

Input: source = "A", target = "F"
Output: ["A", "B", "D", "F"]

Input: source = "A", target = "E"
Output: ["A", "C", "E"]

Input: source = "A", target = "G"
Output: []

Follow-up Questions:

1. Can you search from both source and target simultaneously?
2. Which search frontier should you expand first?
3. How do you reconstruct the shortest path when the two
   searches meet?
4. What is the time and space complexity of the optimized
   implementation?
5. Does this approach improve the worst-case complexity?
6. How would you handle users with millions of connections?
7. How would you optimize repeated shortest path queries?


====================================================================
PART 5C: SUPPORT DYNAMIC FRIENDSHIP UPDATES
====================================================================

The social network is constantly changing. Users can establish
new connections or remove existing connections.

Extend the SocialNetwork class to support dynamic updates
without rebuilding the entire graph.

Method Signatures:

public void addUser(String user)

public void addFriendship(String user1, String user2)

public void removeFriendship(String user1, String user2)

Requirements:
- Adding a friendship must update both users' connections.
- Removing a friendship must remove the connection from both users.
- Duplicate friendships must not be created.
- Self-connections are not allowed.
- Removing a nonexistent friendship should not cause an error.
- For nonexistent users, addFriendship should create the users.
- All previously implemented methods must continue to work
  correctly after updates.

Example 1:

addFriendship("A", "D")

shortestDistance("A", "D")
Output: 1

recommendFriends("A")
Output: ["E", "F"]


Example 2 (continuing from Example 1):

removeFriendship("A", "D")

shortestDistance("A", "D")
Output: 2

recommendFriends("A")
Output: ["D", "E"]


Example 3:

addFriendship("A", "G")

shortestDistance("A", "G")
Output: 1


Follow-up Questions:

1. Which data structure would you use to support efficient
   connection additions and removals?
2. How would you make the implementation thread-safe?
3. How would you ensure that bidirectional connections remain
   consistent during concurrent updates?
4. What happens if a friendship is removed while a shortest
   path query is being executed?
5. How would you cache frequently requested recommendations?
6. How would you invalidate cached recommendations when a
   friendship changes?


====================================================================
EXPECTED CLASS STRUCTURE
====================================================================

public class SocialNetwork {

    public SocialNetwork(Map<String, List<String>> graph) {
        // Initialize the social network.
    }

    // Part 1
    public List<String> shortestPath(String source, String target) {
        // TODO
    }

    // Part 2
    public int shortestDistance(String source, String target) {
        // TODO
    }

    // Part 3
    public List<String> recommendFriends(String user) {
        // TODO
    }

    // Part 4A
    public List<String> mutualFriends(String user1, String user2) {
        // TODO
    }

    // Part 4B
    public List<String> getConnections(String user, int degree) {
        // TODO
    }

    // Part 5A
    public List<String> recommendFriends(String user, int k) {
        // TODO
    }

    // Part 5B
    public List<String> shortestPathOptimized(
            String source, String target) {
        // TODO
    }

    // Part 5C
    public void addUser(String user) {
        // TODO
    }

    public void addFriendship(String user1, String user2) {
        // TODO
    }

    public void removeFriendship(String user1, String user2) {
        // TODO
    }

    public static void main(String[] args) {
        // Write test cases for all parts.
    }
}


====================================================================
IMPORTANT TEST SCENARIOS
====================================================================

1. Normal shortest path.
2. Multiple valid shortest paths.
3. Source and target are directly connected.
4. Source and target are the same user.
5. Disconnected users.
6. Nonexistent users.
7. Empty graph.
8. Graph containing cycles.
9. Graph containing isolated users.
10. Friend recommendations with different scores.
11. Friend recommendations with equal scores.
12. User with no eligible recommendations.
13. K greater than the number of eligible candidates.
14. K equal to zero or negative.
15. Nth-degree connections with overlapping paths.
16. Duplicate friendship additions.
17. Removing a nonexistent friendship.
18. Shortest path and recommendations after graph updates.
19. Users with disproportionately large numbers of connections.
20. Large graph with repeated queries.


====================================================================
RELATED LEETCODE PROBLEMS
====================================================================

1311. Get Watched Videos by Your Friends
127.  Word Ladder
126.  Word Ladder II
133.  Clone Graph
692.  Top K Frequent Words
347.  Top K Frequent Elements
355.  Design Twitter
1345. Jump Game IV
1971. Find if Path Exists in Graph


====================================================================
INTERVIEW REPORT VERIFICATION
====================================================================

Parts 1, 2 and 3:
Reported in LinkedIn AI-assisted coding interviews.

Parts 4A and 4B:
Reported in a related LinkedIn social graph interview variation.

Parts 5A, 5B and 5C:
Potential follow-up questions reconstructed for Staff-level
interview preparation. Exact requirements are not verified.

Method signatures, edge-case behavior, tie-breaking rules and
examples have been defined for practice.

====================================================================
 
 */