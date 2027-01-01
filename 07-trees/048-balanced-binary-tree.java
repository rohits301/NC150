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
 * Balanced Binary Tree: is it true for every node that the heights of its left and right subtrees
 * differ by at most 1?
 * Example: root = [3,9,20,null,null,15,7] -> true
 * n = number of nodes, h = height of the tree. Height = number of nodes on the longest downward
 * path (0 for null). `lh`, `rh` = heights of the left and right subtrees.
 */
class Solution {
    // refer STRIVER, ChatGPT
    /*
     * BRUTE - compute both heights again at every node
     * Intuition: check the balance condition at each node exactly as it is defined.
     * Approach:
     *   1. For each node, calculate its left and right height.
     *   2. If the difference of left and right height is <= 1, the current node is balanced.
     *   3. Then check all nodes in the left and right subtrees recursively.
     *      `&&` stops at the first false.
     * Dry run: root = [1,2,3,4,null,5,null,6]
     *           1
     *          / \
     *         2   3
     *        /   /
     *       4   5
     *      /
     *     6
     *   node 1: lh = height(2) = 3, rh = height(3) = 2, difference 1 -> ok, check its children
     *   node 2: lh = height(4) = 2, rh = height(null) = 0, difference 2 -> false
     *           (the heights of 4 and 6 are computed a second time here)
     *   node 3 is never checked, answer = false
     * TC: O(n log n) when the tree is balanced: a node is counted again once for each of its
     *     ancestors, and there are O(log n) of them.
     *     Worst case O(n * sqrt(n)): we only go below a node that passed the check, so a long chain of
     *     checked nodes needs a subtree about as tall on the other side of each one. That limits such a
     *     chain to about sqrt(2n) nodes. (O(n^2) is often quoted; it is a safe but loose upper bound.)
     * SC: O(h), recursion stack; O(n) in the worst case
     */
    public boolean isBalanced(TreeNode root) {
        if(root == null){
            return true;
        }

        int lh = height(root.left);
        int rh = height(root.right);

        return ((Math.abs(lh - rh) <= 1) &&
                (isBalanced(root.left)) &&
                (isBalanced(root.right)));
    }

    private int height(TreeNode root){
        if(root == null){
            return 0;
        }

        int lh = height(root.left); 
        int rh = height(root.right); 

        return 1 + Math.max(lh, rh);
    }
}

class Solution {
    // refer STRIVER
    /*
     * OPTIMAL - check the balance while computing the height
     * Intuition: instead of calculating height repeatedly for all nodes, calculate it only once, by
     *   modifying the DFS that calculates the height.
     * Approach:
     *   1. `dfsHeight` returns the height of the subtree, or -1 if it is unbalanced anywhere.
     *   2. If any subtree is unbalanced, return -1 immediately (early termination).
     *   3. If `dfsHeight(root) == -1`, the tree is unbalanced.
     * Dry run: root = [1,2,3,4,null,5,null,6]
     *           1
     *          / \
     *         2   3
     *        /   /
     *       4   5
     *      /
     *     6
     *   node 6: left 0, right 0                -> returns 1
     *   node 4: left 1, right 0, difference 1  -> returns 2
     *   node 2: left 2, right 0, difference 2  -> returns -1
     *   node 1: leftHeight = -1                -> returns -1, node 3 is never visited
     *   -1 != -1 is false, answer = false
     * TC: O(n), every node is visited at most once
     * SC: O(h), recursion stack; O(n) in the worst case
     */
    public boolean isBalanced(TreeNode root) {
        return (dfsHeight(root) != -1);
    }

    private int dfsHeight(TreeNode root){
        if(root == null){
            return 0;
        }

        int leftHeight = dfsHeight(root.left); 
        if(leftHeight == -1){
            return -1;
        }

        int rightHeight = dfsHeight(root.right); 
        if(rightHeight == -1){
            return -1;
        }

        // unbalanced
        if(Math.abs(leftHeight - rightHeight) > 1){
            return -1;
        }

        return 1 + Math.max(leftHeight, rightHeight);
    }
}
