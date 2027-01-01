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
 * Invert Binary Tree: mirror the tree, so that every left child becomes a right child and vice versa.
 * Example: root = [4,2,7,1,3,6,9] -> [4,7,2,9,6,3,1]
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 */
class Solution {
    /*
     * OPTIMAL - recursive DFS, swap the two children of every node
     * Intuition: mirroring a tree means mirroring both subtrees and then exchanging them.
     * Approach:
     *   1. An empty tree is returned as it is.
     *   2. Invert the left subtree and the right subtree.
     *   3. Swap the left and right nodes for the current node, here, `root`.
     * Dry run: root = [4,2,7,1,3,6,9]
     *           4
     *         /   \
     *        2     7
     *       / \   / \
     *      1   3 6   9
     *   invert(4) calls invert(2), which calls invert(1) and invert(3)
     *     node 1: both children null, swapping changes nothing
     *     node 3: both children null, swapping changes nothing
     *     node 2: left = 1, right = 3  ->  2.left = 3, 2.right = 1
     *   then invert(4) calls invert(7), which calls invert(6) and invert(9) (leaves)
     *     node 7: left = 6, right = 9  ->  7.left = 9, 7.right = 6
     *     node 4: left = 2, right = 7  ->  4.left = 7, 4.right = 2
     *   result:
     *           4
     *         /   \
     *        7     2
     *       / \   / \
     *      9   6 3   1
     * TC: O(n), every node is visited once and the swap is O(1)
     * SC: O(h), recursion stack; O(n) in the worst case (skewed tree)
     */
    public TreeNode invertTree(TreeNode root) {
        if(root == null){
            return root;
        }

        TreeNode left = invertTree(root.left);
        TreeNode right = invertTree(root.right);
        root.left = right;
        root.right = left;

        return root;
    }
}
