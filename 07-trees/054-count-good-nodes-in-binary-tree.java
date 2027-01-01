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
 * Count Good Nodes: a node is good if no node on the path from the root to it has a larger value.
 * Return the number of good nodes.
 * Example: root = [3,1,4,3,null,1,5] -> 4
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - DFS that carries the largest value of the path
     * Intuition: to decide whether a node is good we only need the largest value above it.
     * Approach:
     *   1. The root node is always a good node.
     *   2. `maxSoFar` keeps the largest value on the path.
     *   3. If the current `node.val >= maxSoFar`, it is a good node.
     *   4. good nodes in a subtree = (1 if its root is good, else 0) + leftGoodNodes + rightGoodNodes.
     *   NOTE: `res = 1` marks the current node as good. `res += 1` would give the same result,
     *   because res is 0 at that point.
     * Dry run: root = [3,1,4,3,null,1,5]
     *         3
     *        / \
     *       1   4
     *      /   / \
     *     3   1   5
     *   node | maxSoFar on arrival | good?      | subtree total
     *     3  |          3          | 3 >= 3 yes | 1 + 1 + 2 = 4
     *     1  |          3          | 1 >= 3 no  | 0 + 1     = 1
     *     3  |          3          | 3 >= 3 yes | 1
     *     4  |          3          | 4 >= 3 yes | 1 + 0 + 1 = 2
     *     1  |          4          | 1 >= 4 no  | 0
     *     5  |          4          | 5 >= 4 yes | 1
     *   answer = 4
     * TC: O(n), every node is visited once
     * SC: O(h), recursion stack; O(n) in the worst case
     */
    public int goodNodes(TreeNode root) {
        return dfs(root, root.val);
    }

    private int dfs(TreeNode root, int maxSoFar){
        if(root == null){
            return 0;
        }

        int res = 0;
        if(root.val >= maxSoFar){
            res = 1;
        }
        maxSoFar = Math.max(maxSoFar, root.val);
        res += dfs(root.left, maxSoFar);
        res += dfs(root.right, maxSoFar);

        return res;
    }
}
