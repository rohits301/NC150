/**
 * Definition for a binary tree node.
 * public class TreeNode {
 *     int val;
 *     TreeNode left;
 *     TreeNode right;
 *     TreeNode() {}
 *     TreeNode(int val) { this.val = val; }
 *     TreeNode(int val, TreeNode left, TreeNode right) {
 *         this.val = val;
 *         this.left = left;
 *         this.right = right;
 *     }
 * }
 */
class Solution {
    // Brute Force (Naive)
    // T: O(n), S: O(n) - the full inorder traversal stores all n values
    /*
     * 1. Inorder of BST is sorted. 
     * 2. Hence, the kth element in sorted order is our answer.
     * 3. Store the inorder in list and return the (k-1)th element.
     */
    public int kthSmallest(TreeNode root, int k) {
        List<Integer> list = new ArrayList<>();
        helper(root, list);
        return list.get(k - 1);
    }

    private void helper(TreeNode root, List<Integer> list) {
        if (root == null) {
            return;
        }

        helper(root.left, list);
        list.add(root.val);
        helper(root.right, list);
    }
}

class Solution {
    // BETTER 
    // count and ans are taken as static variables
    // as Java only support pass by value
    // making static variables, to make the state available to the class.
    // T: O(n); `return` only ends the current call, not the whole traversal.
    //    Callers still move on to their right subtrees, and count > k never matches again.
    //    e.g. tree [2,1,3], k = 1: return at node 1, then node 2 runs and still visits 3
    // S: O(height)
    int count = 0;
    int ans = 0;

    public int kthSmallest(TreeNode root, int k) {
        helper(root, k);
        return ans;
    }

    private void helper(TreeNode root, int k) {
        if (root == null) {
            return;
        }
        helper(root.left, k);
        count += 1;
        if (count == k) {
            ans = root.val;
            return;
        }
        helper(root.right, k);
    }
}

class Solution {
    // T: O(n); same reason as above, `return` only exits the current call,
    //    so the rest of the tree is still visited after finding the answer
    // S: O(h) recursion stack; h = tree height
    /*
     * Using a small holder class to track state in recursion:
     *
     * private static class Counter {
     *     int count = 0;   // how many nodes we’ve visited so far
     *     int value;       // holds the kth smallest value once found
     * }
     *
     * Why `private static`?
     * 1. private: 
     *    - Encapsulates Counter inside Solution. No other class can see it.
     * 2. static:  
     *    - No implicit reference to the enclosing Solution instance.
     *    - Counter is just a simple data holder, so we avoid extra memory overhead.
     *
     * This gives a clean recursive in-order traversal without hidden static
     * fields or opaque 2-element arrays.
     */
    public int kthSmallest(TreeNode root, int k) {
        Counter ctr = new Counter();
        dfs(root, k, ctr);
        return ctr.value;
    }

    private void dfs(TreeNode node, int k, Counter ctr) {
        if (node == null) return;
        dfs(node.left, k, ctr);
        if (++ctr.count == k) {
            ctr.value = node.val;
            return;
        }
        dfs(node.right, k, ctr);
    }

    // static because it doesn't need a reference to Solution.this
    // private because it's an implementation detail
    private static class Counter {
        int count = 0;
        int value;
    }
}

class Solution {
    // OPTIMAL
    // refer STRIVER and ChatGPT
    /**
     * Uses Morris Inorder Traversal (threaded binary tree) to find the k-th smallest
     * element in a BST with O(1) extra space (beyond variables).
     *
     * Steps:
     * 1. Initialize curr = root, count = 0, res = arbitrary.
     * 2. While curr != null:
     *    a) If curr.left is null:
     *         - “Visit” curr: increment count; if count == k, set res = curr.val.
     *         - Move to right: curr = curr.right.
     *    b) Else:
     *         - Find inorder predecessor (prev) in left subtree:
     *             prev = curr.left;
     *             while (prev.right != null && prev.right != curr)
     *                 prev = prev.right;
     *
     *         - If prev.right is null:
     *             • Create a temporary thread: prev.right = curr
     *             • Move curr to left: curr = curr.left
     *
     *         - Else (thread exists):
     *             • Remove the thread: prev.right = null
     *             • “Visit” curr: increment count; if count == k, res = curr.val
     *             • Move to right: curr = curr.right
     *
     * 3. When the traversal ends, res holds the k-th smallest value.
     *
     * =================================================================
     *  REMEMBER: DO NOT STOP EARLY AT count == k
     *  Returning early leaves threads behind: THE TREE STAYS MODIFIED.
     * =================================================================
     *
     * Time Complexity: O(n) amortized (each edge is traversed at most twice).
     * Space Complexity: O(1) extra nodes (threads reuse null pointers).
     */
    public int kthSmallest(TreeNode root, int k) {
        if (root == null) {
            return 0;  
        }

        TreeNode curr = root;
        int count = 0, res = 0;

        // Traverse the whole tree, so that every thread gets removed
        while (curr != null) {
            if (curr.left == null) {
                // No left subtree: visit this node
                count++;
                if (count == k) {
                    res = curr.val;
                }
                // Move to next right node
                curr = curr.right;
            } else {
                // Find the inorder predecessor in the left subtree
                TreeNode prev = curr.left;
                while (prev.right != null && prev.right != curr) {
                    prev = prev.right;
                }

                if (prev.right == null) {
                    // First time seeing this predecessor: create a thread back
                    prev.right = curr;
                    // Move down into left subtree
                    curr = curr.left;
                } else {
                    // Thread already exists: remove it, then visit curr
                    prev.right = null;
                    count++;
                    if (count == k) {
                        res = curr.val;
                    }
                    // Move to right subtree
                    curr = curr.right;
                }
            }
        }
        return res;
    }
}

// FOLLOW-UP
// AVL tree
