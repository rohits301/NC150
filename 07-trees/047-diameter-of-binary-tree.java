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
 * Diameter of Binary Tree: return the number of edges on the longest path between any two nodes.
 * The path may or may not pass through the root.
 * Example: root = [1,2,3,4,5] -> 3   (path 4 - 2 - 1 - 3)
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 */
// refer STRIVER
class Solution {
    /*
     * OPTIMAL - one DFS that returns heights and records the best path
     * Intuition: the longest path that turns at a node goes down its left side and down its right side,
     *   so its length is `left subtree height + right subtree height`.
     * Approach:
     *   1. Here the height of a subtree is the number of nodes on its longest downward path
     *      (0 for null).
     *   2. `lh` is the height of the left subtree and `rh` of the right subtree. lh is also the number
     *      of edges from the current node down to its deepest node on the left, same for rh.
     *      So the longest path through the node has `lh + rh` edges.
     *   3. Track the maximum over all nodes in `maxd[0]`. It is a one-element array so that every
     *      recursive call can update the same value.
     *   4. Return `1 + max(lh, rh)`: the taller side plus the current node. A path through the parent
     *      can use only one of the two sides.
     * Dry run: root = [1,2,null,4,5,6,null,null,7]
     *           1
     *          /
     *         2
     *        / \
     *       4   5
     *      /     \
     *     6       7
     *   node | lh | rh | lh+rh | maxd | returns
     *     6  |  0 |  0 |   0   |   0  |    1
     *     4  |  1 |  0 |   1   |   1  |    2
     *     7  |  0 |  0 |   0   |   1  |    1
     *     5  |  0 |  1 |   1   |   1  |    2
     *     2  |  2 |  2 |   4   |   4  |    3
     *     1  |  3 |  0 |   3   |   4  |    4
     *   answer = 4: the path 6 - 4 - 2 - 5 - 7, which does not pass through the root
     * TC: O(n), every node is visited once
     * SC: O(h), recursion stack; O(n) in the worst case
     */
    public int diameterOfBinaryTree(TreeNode root) {
        int[] maxd = new int[1]; // max diameter
        dfs(root, maxd);
        return maxd[0];
    }

    private int dfs(TreeNode root, int[] maxd) {
        if (root == null) {
            return 0;
        }

        int lh = dfs(root.left, maxd);
        int rh = dfs(root.right, maxd);
        maxd[0] = Math.max(maxd[0], lh + rh);

        return 1 + Math.max(lh, rh);
    }
}
