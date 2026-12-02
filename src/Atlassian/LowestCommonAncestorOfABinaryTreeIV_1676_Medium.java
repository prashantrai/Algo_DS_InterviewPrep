package Atlassian;

import java.util.HashSet;
import java.util.Set;

public class LowestCommonAncestorOfABinaryTreeIV_1676_Medium {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}
	
	/* Interview Script: 
	    This is an extension of the standard Lowest Common Ancestor problem, except we have multiple target nodes instead of two.
	
	    I'll first store all target nodes in a HashSet for constant-time lookup. Then I'll perform a recursive DFS.
	
	    If the current node is null, I'll return null. If the current node is one of the targets, I'll return that node immediately.
	
	    Otherwise, I'll recursively search the left and right subtrees. If both return non-null nodes, the current node is the lowest common ancestor. If only one returns a node, I'll propagate that result upward.
	
	    Since every target is guaranteed to exist, this approach correctly identifies the LCA without needing to count individual targets.
	
	    The worst-case time complexity is O(N + K), and auxiliary space is O(K + H).
	*/
	/* Time & Space Complexity
	    Where N = total tree nodes, K = target nodes, and H = tree height.
	
	    Time Complexity: O(N + K) → O(N)
	    - O(K) — Build the HashSet of target nodes.
	    - O(N) — DFS visits each node at most once, with average O(1) HashSet lookup.
	    - Since K ≤ N, simplifies to O(N).
	    Space Complexity: O(K + H)
	    - O(K) — HashSet stores target nodes.
	    - O(H) — Recursive DFS call stack.
	    - Balanced tree: O(K + log N).
	    - Skewed tree: O(K + N) → O(N).
	    
	    Overall: O(N) time and O(N) auxiliary space in the worst case.
	 */
	
	public TreeNode lowestCommonAncestor(TreeNode root, TreeNode[] nodes) {
	    // if(root == null || nodes == null || nodes.length == 0) {
	    //     return null;
	    // }
	
	    // Store all target nodes for O(1) lookup.
	    Set<TreeNode> targets = new HashSet<>();
	    for(TreeNode node : nodes) {
	        targets.add(node);
	    }
	    return dfs(root, targets);
	}
	
	private TreeNode dfs(TreeNode root, Set<TreeNode> targets) {
	    if(root == null) return null;
	
	    // Current node itself is a target.
	    if(targets.contains(root)) return root;
	
	    // Search both subtrees.
	    TreeNode left = dfs(root.left, targets);
	    TreeNode right = dfs(root.right, targets);
	
	    // Targets found in both subtrees.
	    if(left != null && right != null) return root;
	    
	    // Return whichever subtree found a target.
	    return left != null ? left : right;
	}

	
	private static class TreeNode {
		int val;
		TreeNode left;
		TreeNode right;

		TreeNode(int x) {
			val = x;
		}
	}
	
}
