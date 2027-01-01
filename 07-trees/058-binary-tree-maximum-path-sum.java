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
 * Binary Tree Maximum Path Sum: return the largest sum of values on any path. A path uses each node
 * at most once, has at least one node, and does not need to pass through the root.
 * Example: root = [-10,9,20,null,null,15,7] -> 42   (path 15 - 20 - 7)
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 */
// refer NEETCODE and STRIVER and Gemini
class Solution {
    /*
     * OPTIMAL - one post-order DFS
     * Intuition: at each node we calculate two values from its children: the best path that turns at
     *   this node, and the best path that the parent can still extend.
     * Approach:
     *   1. Max path sum THROUGH the current node:
     *      - This path might "turn" at the current node, using both the left and right children.
     *      - `node.val + max(0, left_child_sum) + max(0, right_child_sum)`.
     *      - It updates a global maximum (`res[0]`), because this path cannot be extended upwards.
     *   2. Max path sum EXTENDABLE upwards from the current node:
     *      - The current node plus the better single path going down into EITHER the left OR the
     *        right child.
     *      - `node.val + max(0, max(left_child_sum, right_child_sum))`.
     *      - `dfs` RETURNS this to the parent, as it is a path the parent can connect to and extend
     *        (like returning the height in the diameter problem).
     *   Handling negative path sums (`max(0, child_sum)`):
     *      - Done by resetting a negative `leftSum`/`rightSum` to 0. It means we do not include a
     *        branch whose best path is negative; its contribution is 0.
     *   Role of `dfs`:
     *      - Performs the post-order traversal.
     *      - `res` is a one-element array, to simulate pass-by-reference for the global maximum.
     *        It starts at Integer.MIN_VALUE, so a tree of only negative values works too.
     *      - A null node contributes 0.
     * Dry run: root = [-10,9,20,null,null,15,7,null,null,-4]
     *         -10
     *         /  \
     *        9    20
     *            /  \
     *           15   7
     *               /
     *             -4
     *   node | leftSum      | rightSum | through = val+l+r | res[0] | returns val+max(l,r)
     *     9  | 0            | 0        |   9               |    9   |   9
     *    15  | 0            | 0        |  15               |   15   |  15
     *    -4  | 0            | 0        |  -4               |   15   |  -4
     *     7  | -4, reset: 0 | 0        |   7               |   15   |   7
     *    20  | 15           | 7        |  42               |   42   |  35
     *   -10  | 9            | 35       |  34               |   42   |  25
     *   answer = 42
     * TC: O(n), every node is visited once
     * SC: O(h), recursion stack; O(n) in the worst case
     */
    public int maxPathSum(TreeNode root) {
        // Use an array to pass the max value by reference through recursion
        int[] res = { Integer.MIN_VALUE };
        dfs(root, res);
        return res[0];
    }
    
    private int dfs(TreeNode root, int[] res) {
        if (root == null) {
            return 0;
        }

        int leftSum = dfs(root.left, res);
        int rightSum = dfs(root.right, res);

        if (leftSum < 0) {
            leftSum = 0;
        }
        if (rightSum < 0) {
            rightSum = 0;
        }

        res[0] = Math.max(res[0], root.val + leftSum + rightSum);
        
        return root.val + Math.max(leftSum, rightSum);
    }
}
