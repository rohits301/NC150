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
 * Subtree of Another Tree: is there a node in `root` whose whole subtree is the same as `subRoot`?
 * Example: root = [3,4,5,1,2], subRoot = [4,1,2] -> true
 * s = number of nodes in root, t = number of nodes in subRoot, h1 = height of root.
 */
// refer STRIVER
class Solution {
    /*
     * BRUTE - try isSameTree at every node of root
     * Intuition: for `t` to be a subtree of `s`, it should have the same structure and the same values
     *   as a subtree in `s`. Hence `t` and that subtree of `s` should be the same tree.
     * Approach:
     *   1. Call subRoot `t` and root `s`.
     *   2. Recursively check whether any subtree of `s`, left or right, is the same tree as `t`.
     *   3. Edge cases:
     *      a) both `s` and `t` null: null is a subtree of null -> true.
     *      b) `t` null, `s` non-null: `t` matches a child of a leaf of `s`, which is also null -> true.
     *      c) `s` null, `t` non-null: there is no way to find `t` in `s` -> false.
     *      So, if `t` is null, return true regardless of `s`. If `s` is null and `t` is non-null,
     *      return false.
     * Dry run: root = [3,4,5,1,2], subRoot = [4,1,2]
     *      root:     3        subRoot:   4
     *               / \                 / \
     *              4   5               1   2
     *             / \
     *            1   2
     *   node 3: isSameTree -> 3 != 4, false. Try the left child.
     *   node 4: isSameTree -> 4 = 4, 1 = 1 (children null = null), 2 = 2 (children null = null), true
     *   `||` stops here, node 5 is never visited, answer = true
     *
     * Dry run: root = [3,4,5,1,2,null,null,null,null,0], subRoot = [4,1,2]
     *               3
     *              / \
     *             4   5
     *            / \
     *           1   2
     *              /
     *             0
     *   node 3: 3 != 4
     *   node 4: 4 = 4, 1 = 1, 2 = 2, but 2 has a left child 0 and subRoot's 2 has null -> false
     *   nodes 1, 2, 0 and 5: the value differs from 4 -> false; every null child -> false
     *   answer = false
     * TC: O(s * t), in the worst case we call isSameTree (which is O(t)) for every node in root
     * SC: O(h1), the recursion of isSubtree and isSameTree together never goes below the bottom of
     *     root; h1 = s for a skewed tree
     */
    public boolean isSubtree(TreeNode root, TreeNode subRoot) {
        if(subRoot == null){
            return true;
        }

        if(root == null){
            return false;
        }

        if(isSameTree(root, subRoot)){
            return true;
        }

        return (isSubtree(root.left, subRoot) || 
                isSubtree(root.right, subRoot));
    }

    private boolean isSameTree(TreeNode p, TreeNode q){
        if(p == null || q == null){
            return (p == null && q == null);
        }

        return ((p.val == q.val) && 
                isSameTree(p.left, q.left) && 
                isSameTree(p.right, q.right));
    }
}
