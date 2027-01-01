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
/*
 * Kth Smallest Element in a BST: return the k-th smallest value (k starts at 1).
 * Example: root = [3,1,4,null,2], k = 1 -> 1
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 * All approaches use the fact that the inorder traversal of a BST is sorted.
 */
class Solution {
    /*
     * BRUTE - store the whole inorder traversal
     * Intuition: inorder of a BST is sorted, hence the kth element in that order is the answer.
     * Approach:
     *   1. Store the inorder in a list.
     *   2. Return the element at index k - 1.
     * Dry run: root = [5,3,6,2,4,null,null,1], k = 3
     *           5
     *          / \
     *         3   6
     *        / \
     *       2   4
     *      /
     *     1
     *   list = [1,2,3,4,5,6]
     *   list.get(2) = 3
     * TC: O(n), one full traversal
     * SC: O(n), the list stores all n values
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
    /*
     * BETTER - count the nodes during inorder, with two fields
     * Intuition: the k-th node visited in inorder is the answer, so a counter is enough.
     * Approach:
     *   1. `count` (nodes visited) and `ans` are instance fields, because Java passes arguments by
     *      value; as fields, every recursive call sees the same two variables.
     *      They are not reset, so use a new Solution object for each call.
     *   2. Visit left, then count the node, then visit right.
     * Dry run: root = [5,3,6,2,4,null,null,1], k = 3
     *           5
     *          / \
     *         3   6
     *        / \
     *       2   4
     *      /
     *     1
     *   visit 1: count 1
     *   visit 2: count 2
     *   visit 3: count 3 == k -> ans = 3, return (4 is skipped)
     *   visit 5: count 4, no match, go on to the right
     *   visit 6: count 5, no match
     *   answer = 3
     * TC: O(n); `return` only ends the current call, not the whole traversal.
     *     Callers still move on to their right subtrees, and count > k never matches again.
     *     e.g. tree [2,1,3], k = 1: return at node 1, then node 2 runs and still visits 3
     * SC: O(h), recursion stack
     */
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
    /*
     * BETTER - same counting, with the state in a small holder class
     * Intuition: keep the counter and the answer in one object that is passed down the recursion.
     * Approach:
     *   1. Use a small holder class to track state in the recursion:
     *        private static class Counter {
     *            int count = 0;   // how many nodes we’ve visited so far
     *            int value;       // holds the kth smallest value once found
     *        }
     *   2. Why `private static`?
     *      - private: encapsulates Counter inside Solution. No other class can see it.
     *      - static: no implicit reference to the enclosing Solution instance. Counter is just a
     *        simple data holder, so we avoid extra memory overhead.
     *   This gives a clean recursive inorder traversal without fields on Solution or opaque 2-element
     *   arrays.
     * Dry run: root = [5,3,6,2,4,null,null,1], k = 3
     *           5
     *          / \
     *         3   6
     *        / \
     *       2   4
     *      /
     *     1
     *   node 1: ctr.count 1
     *   node 2: ctr.count 2
     *   node 3: ctr.count 3 == k -> ctr.value = 3, return (4 is skipped)
     *   node 5: ctr.count 4
     *   node 6: ctr.count 5
     *   return ctr.value = 3
     * TC: O(n); same reason as above, `return` only exits the current call, so the rest of the tree is
     *     still visited after finding the answer
     * SC: O(h), recursion stack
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
    // refer STRIVER and ChatGPT
    /*
     * OPTIMAL - Morris inorder traversal (threaded binary tree), no stack
     * Intuition: before going left, link the left subtree's last node back to the current node. That
     *   temporary thread is the way back, so no stack is needed.
     * Approach:
     *   1. Initialize curr = root, count = 0, res = 0.
     *   2. While curr != null:
     *      a) If curr.left is null:
     *           - "Visit" curr: increment count; if count == k, set res = curr.val.
     *           - Move right: curr = curr.right.
     *      b) Else:
     *           - Find the inorder predecessor (prev) in the left subtree:
     *               prev = curr.left;
     *               while (prev.right != null && prev.right != curr)
     *                   prev = prev.right;
     *           - If prev.right is null:
     *               * Create a temporary thread: prev.right = curr
     *               * Move left: curr = curr.left
     *           - Else (the thread exists):
     *               * Remove the thread: prev.right = null
     *               * "Visit" curr: increment count; if count == k, res = curr.val
     *               * Move right: curr = curr.right
     *   3. When the traversal ends, res holds the k-th smallest value.
     *
     * =================================================================
     *  REMEMBER: DO NOT STOP EARLY AT count == k
     *  Returning early leaves threads behind: THE TREE STAYS MODIFIED.
     * =================================================================
     *
     * Dry run: root = [5,3,6,2,4,null,null,1], k = 3
     *           5
     *          / \
     *         3   6
     *        / \
     *       2   4
     *      /
     *     1
     *   curr | prev | what happens                          | count
     *     5  |   4  | thread 4 -> 5, go left to 3           |   0
     *     3  |   2  | thread 2 -> 3, go left to 2           |   0
     *     2  |   1  | thread 1 -> 2, go left to 1           |   0
     *     1  |   -  | no left: visit 1, follow thread to 2  |   1
     *     2  |   1  | remove 1 -> 2, visit 2, go to 3       |   2
     *     3  |   2  | remove 2 -> 3, visit 3, res = 3, to 4 |   3
     *     4  |   -  | no left: visit 4, follow thread to 5  |   4
     *     5  |   4  | remove 4 -> 5, visit 5, go to 6       |   5
     *     6  |   -  | no left: visit 6, curr = null         |   6
     *   return 3, and the tree is back to its original shape
     * TC: O(n), each edge is walked at most 3 times: once by curr and twice while finding the
     *     predecessor
     * SC: O(1), only a few pointers; the threads reuse null right pointers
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
/*
 * If the tree changes often and the k-th smallest is asked often (described only, not coded):
 * Intuition: if every node knows the size of its subtree, we can walk straight to the answer.
 * Approach:
 *   1. Keep an AVL tree (a self-balancing BST), so the height stays O(log n).
 *   2. Store size = 1 + size(left) + size(right) in every node, and update it on insert, delete
 *      and rotation.
 *   3. At a node, let L = size(left). k <= L: go left. k == L + 1: this node is the answer.
 *      Otherwise set k = k - L - 1 and go right.
 * Dry run: the tree [5,3,6,2,4,null,null,1], sizes in brackets
 *            5(6)
 *           /    \
 *        3(4)    6(1)
 *        /  \
 *     2(2)  4(1)
 *     /
 *   1(1)
 *   k = 3: node 5, L = 4, 3 <= 4 -> left
 *          node 3, L = 2, k == 3 -> answer 3
 *   k = 6: node 5, L = 4, 6 > 5  -> k = 6 - 5 = 1, right
 *          node 6, L = 0, k == 1 -> answer 6
 * TC: O(log n) for each search, insert and delete
 * SC: O(n) for the tree with one extra size per node; a search with a loop needs O(1) more
 */
