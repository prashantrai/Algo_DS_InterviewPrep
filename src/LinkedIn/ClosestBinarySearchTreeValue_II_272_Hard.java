package LinkedIn;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class ClosestBinarySearchTreeValue_II_272_Hard {

	public static void main(String[] args) {

        //         4
        //        / \
        //       2   5
        //      / \
        //     1   3

        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2);
        root.right = new TreeNode(5);
        root.left.left = new TreeNode(1);
        root.left.right = new TreeNode(3);

        // Test 1: Normal case.
        System.out.println(closestKValues(
                root, 3.714286, 2));
        // Expected: [4, 3]

        // Test 2: Target exactly matches a node.
        System.out.println(closestKValues(
                root, 3.0, 3));
        // Expected: [3, 2, 4]

        // Test 3: Target smaller than all nodes.
        System.out.println(closestKValues(
                root, -1.0, 3));
        // Expected: [1, 2, 3]

        // Test 4: Target larger than all nodes.
        System.out.println(closestKValues(
                root, 10.0, 3));
        // Expected: [5, 4, 3]

        // Test 5: Single-node BST.
        TreeNode single = new TreeNode(7);

        System.out.println(closestKValues(
                single, 5.5, 1));
        // Expected: [7]

        // Test 6: k equals total number of nodes.
        System.out.println(closestKValues(
                root, 3.2, 5));
        // Expected: [3, 4, 2, 5, 1]

        // Test 7: Right-skewed BST.
        TreeNode skewed = new TreeNode(1);
        skewed.right = new TreeNode(2);
        skewed.right.right = new TreeNode(3);
        skewed.right.right.right = new TreeNode(4);

        System.out.println(closestKValues(
                skewed, 2.6, 3));
        // Expected: [3, 2, 4]
    }
	
	
	
	/*Step-by-Step Algorithm
		1. Initialize a predecessor stack by following the BST search path 
			and pushing nodes whose values are less than or equal to the target.
		2. Initialize a successor stack by following the BST search path 
			and pushing nodes whose values are greater than the target.
		3. Repeat until we have selected k values:
		   - If the predecessor stack is empty, retrieve the next successor.
		   - If the successor stack is empty, retrieve the next predecessor.
		   - Otherwise, compare their distances from the target and retrieve 
		   	 the closer candidate.
		4. Whenever a predecessor is consumed, explore its left subtree by 
			following the rightmost path to prepare the next predecessor.
		5. Whenever a successor is consumed, explore its right subtree by 
			following the leftmost path to prepare the next successor.
		6. Return the result. 
		
		
		Let:
		- n = total number of nodes.
		- h = height of the BST.
		- k = number of closest values requested.
		Time complexity: O(h + k)
		Space complexity: O(h)
	 * */
	// 2 Stack approach
	public static List<Integer> closestKValues(
            TreeNode root, double target, int k) {
	
		List<Integer> result = new ArrayList<>();
		
		// Maintain two stacks to retrieve the closest
        // available values on either side of the target.
		Deque<TreeNode> pred = new ArrayDeque<>();
        Deque<TreeNode> succ = new ArrayDeque<>();
        
        initPred(root, target, pred);
        initSucc(root, target, succ);

        // Select exactly k closest values.
        while (k > 0) {

            // If one side is exhausted, select from
            // the other side.
            if (pred.isEmpty()) {
                result.add(getNextSucc(succ));

            } else if (succ.isEmpty()) {
                result.add(getNextPred(pred));

            } else {

                // Compare the closest available candidate
                // from each side of the target.
                double pd = target - pred.peek().val;
                double sd = succ.peek().val - target;

                // Select whichever candidate is closer.
                if (pd <= sd) {
                    result.add(getNextPred(pred));
                } else {
                    result.add(getNextSucc(succ));
                }
            }

            k--;
        }

        return result;
	
	}
	
	private static void initPred(TreeNode node, double target, Deque<TreeNode> stack) {

		// Find the search path containing candidates
		// less than or equal to the target.
		while (node != null) {

			if (node.val <= target) {

				// This is a valid predecessor.
				// Move right to find a closer one.
				stack.push(node);
				node = node.right;

			} else {

				// Current node is too large.
				// Search for smaller values on the left.
				node = node.left;
			}
		}
	}
	
	private static void initSucc(TreeNode node, double target, Deque<TreeNode> stack) {

		// Find the search path containing candidates
		// strictly greater than the target.
		while (node != null) {

			if (node.val > target) {

				// This is a valid successor.
				// Move left to find a closer one.
				stack.push(node);
				node = node.left;

			} else {

				// Current node is too small or equal.
				// Search for larger values on the right.
				node = node.right;
			}
		}
	}
	
	private static int getNextPred(Deque<TreeNode> stack) {

        // Remove the largest available value
        // less than or equal to the target.
        TreeNode node = stack.pop();
        int val = node.val;

        // The next smaller value may be in the
        // current node's left subtree.
        node = node.left;

        // Follow the rightmost path to prepare
        // the next largest predecessor.
        while (node != null) {
            stack.push(node);
            node = node.right;
        }

        return val;
    }
	
	private static int getNextSucc(Deque<TreeNode> stack) {

        // Remove the smallest available value
        // greater than the target.
        TreeNode node = stack.pop();
        int val = node.val;

        // The next larger value may be in the
        // current node's right subtree.
        node = node.right;

        // Follow the leftmost path to prepare
        // the next smallest successor.
        while (node != null) {
            stack.push(node);
            node = node.left;
        }

        return val;
    }
	
	
	/* Approach: binary search
    Inorder traversal of the BST → gives a sorted list of node values
    (since BST inorder = sorted).

    Binary search on this sorted list to find the starting index of the 
    k closest elements. Even though we're doing binary search, the overall 
    time complexity is O(N) due to the inorder traversal. But the binary 
    search helps reduce the search space efficiently.

    Time: O(N)
    Space: O(n), Both arr and the recursion call stack use O(n) space.
    */
    public static List<Integer> closestKValues_BinarySearch(TreeNode root, double target, int k) {
        List<Integer> list = new ArrayList<>();
        inorder(root, list); //dfs
        
        int left = 0;
        int right = list.size() - k;

        while (left < right) {
            int mid = left + (right - left)/2;

            if(Math.abs(target - list.get(mid+k)) < Math.abs(target - list.get(mid))) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        return list.subList(left, left+k);
    }

    // inorder traversal will add value in list in sorted order
    private static void inorder(TreeNode node, List<Integer> list) {
        if (node == null) return;
        
        inorder(node.left, list);
        list.add(node.val);
        inorder(node.right, list);
    }
    

    /* Approach: Build The Window With Deque 
    Time: O(N)
    Space: O(n+k), We use O(n) space for the recursion call stack 
    and O(k) space for queue.
    */

    public List<Integer> closestKValues_Dqueue(TreeNode root, double target, int k) {
        Deque<Integer> dq = new ArrayDeque<>();
        dfs(root, dq, target, k);
        return new ArrayList<>(dq);
    }

    private void dfs(TreeNode node, Deque<Integer> dq,  double target, int k) {

        if(node == null) return;
        dfs(node.left, dq, target, k);
        dq.add(node.val);
        if(dq.size() > k) {
            if (Math.abs(dq.peekFirst() - target) <= Math.abs(dq.peekLast() - target)) {
                dq.removeLast();
            } else {
                dq.removeFirst();
            }
        }

        dfs(node.right, dq, target, k);

    }
    
    // optimized to break early: we are doing inorder that returns 
    // traverse in sorted order, so, once we reach a value that is 
    // greater than the closest successor we can stom and return.
    public List<Integer> closestKValues_optimized(
            TreeNode root, double target, int k) {

        Deque<Integer> dq = new ArrayDeque<>();

        dfs2(root, dq, target, k);

        return new ArrayList<>(dq);
    }

    private boolean dfs2(TreeNode node, Deque<Integer> dq,
                        double target, int k) {

        if (node == null) return true;

        // Inorder traversal processes values in sorted order.
        // If the left subtree signals termination, stop.
        if (!dfs2(node.left, dq, target, k)) {
            return false;
        }

        // Collect the first k values.
        if (dq.size() < k) {
            dq.addLast(node.val);

        } else {

            // Compare the current value against the smallest
            // value in our existing window.
            double first = Math.abs(dq.peekFirst() - target);
            double curr = Math.abs(node.val - target);

            // If the current value is closer, slide the window
            // by removing the smallest value and adding current.
            if (curr < first) {
                dq.removeFirst();
                dq.addLast(node.val);

            } else {

                // Current and all subsequent values cannot
                // improve our result, so stop the traversal.
                return false;
            }
        }

        // Continue processing larger values.
        return dfs2(node.right, dq, target, k);
    }
    
    
    /* Approach: Inorder + Sliding
    1. Inorder Traversal: We first perform an inorder traversal of the BST 
    to get all node values in sorted order. This takes O(N) time 
    and O(N) space.

    2. Sliding Window: Using two pointers (left and right), we adjust the 
    window size to include only the k closest values to the target. The 
    comparison is based on the absolute difference from the target.

    3. Result Extraction: The sublist from left to right gives the k 
    closest values.

    Time and Sapce: O(N)
    */
    public List<Integer> closestKValues_TwoPointers(TreeNode root, double target, int k) {
        List<Integer> sortedValues = new ArrayList<>();
        // Step 1: Get sorted list via inorder traversal
        inorderTraversal(root, sortedValues);

        int left = 0, right = sortedValues.size()-1;
        // Step 2: Use sliding window to find k closest elements
        while (right - left + 1 > k) {
            if (Math.abs(sortedValues.get(left) - target) 
                > Math.abs(sortedValues.get(right) - target)) {
                left++;
            } else {
                right--;
            }
        }
        // Step 3: Return the sublist from left to right
        return sortedValues.subList(left, right+1);

    }

    private void inorderTraversal(TreeNode node, List<Integer> sortedValues) {
        if(node == null) return;
        inorderTraversal(node.left, sortedValues);
        sortedValues.add(node.val);
        inorderTraversal(node.right, sortedValues);

    }
    
    /* Approach: Using maxHeap/PriorityQueue
    
    Time: O(n log k), A heap operation's cost is a function of the size
     of the heap. We are limiting the size of our heap to k, so 
     heap operations will cost O(logk).
     We visit each node once. At each node, we perform up to two heap
     operations. Therefore, we perform a maximum of 2n heap operations,
     giving us a time complexity of O(n⋅logk).

     Space: O(k+n), We need O(n) space for the recursion call stack, 
     and O(k) space for the heap.
    */
    public List<Integer> closestKValues_PQ(TreeNode root, double target, int k) {
        
        /*
        The heap is initialized with a custom comparator that orders 
        elements based on their absolute difference from the target. 
        The comparator returns -1 if a has a larger difference than b, 
        which means a will have higher priority (max-heap).
        */
        Queue<Integer> maxHeap = new PriorityQueue<>((a, b)->Math.abs(a - target) > Math.abs(b - target) ? -1 : 1);

        dfs(root, maxHeap, k);

        return new ArrayList<>(maxHeap);
    }

    private void dfs(TreeNode node, Queue<Integer> maxHeap, int k) {
        if(node == null) return;

        maxHeap.add(node.val);
        if(maxHeap.size() > k) maxHeap.remove();

        dfs(node.left, maxHeap, k);
        dfs(node.right, maxHeap, k);
    }
    
    
    
    // TreeNode
    static class TreeNode {
    	 int val;
    	 TreeNode left;
    	 TreeNode right;
    	 TreeNode() {}
    	 TreeNode(int val) { this.val = val; }
    	 TreeNode(int val, TreeNode left, TreeNode right) {
    	 	this.val = val;
    	 	this.left = left;
    	 	this.right = right;
    	 }
	}

}
