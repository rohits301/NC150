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
 * Same Tree: do the trees p and q have the same shape and the same values?
 * Example: p = [1,2,3], q = [1,2,3] -> true
 */
// refer STRIVER video
class Solution {
    /*
     * OPTIMAL - walk both trees together
     * Intuition: two trees are the same if their roots match and both pairs of subtrees are the same.
     * Approach:
     *   1. Two trees are same if they have same shape and same values.
     *   2. Same shape implies same `left` and `right` subtree. If we go `left` on `p`, then we go
     *      `left` on `q` as well.
     *   3. If any of the nodes is null, then to be valid both should be null, else it is invalid.
     * Dry run: p = [1,2,3], q = [1,2,3]
     *      p:  1        q:  1
     *         / \          / \
     *        2   3        2   3
     *   (1,1): values equal -> compare the left pair
     *     (2,2): values equal -> (null,null) true, (null,null) true
     *   -> compare the right pair
     *     (3,3): values equal -> (null,null) true, (null,null) true
     *   answer = true
     *
     * Dry run: p = [1,2], q = [1,null,2]
     *      p:  1        q:  1
     *         /              \
     *        2                2
     *   (1,1): values equal -> compare the left pair
     *     (2,null): only one is null -> false
     *   `&&` stops here, answer = false
     * TC: O(min(n, m)), n and m = number of nodes in p and q, we stop at the first mismatch
     * SC: O(min(h1, h2)), recursion stack; h1 and h2 = heights of p and q
     */
    public boolean isSameTree(TreeNode p, TreeNode q) {
        if(p == null || q == null){
            return (p == null && q == null);
        }

        return p.val == q.val &&
               isSameTree(p.left, q.left) &&
               isSameTree(p.right, q.right);
    }
}
