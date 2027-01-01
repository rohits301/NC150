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
 * Validate Binary Search Tree: every value in a node's left subtree must be smaller than the node,
 * and every value in its right subtree must be larger.
 * Example: root = [2,1,3] -> true
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 */
class Solution {
    /*
     * BETTER - store the inorder traversal and check that it is sorted
     * Intuition: using the property of a BST that its inorder is sorted.
     * Approach:
     *   1. Collect the values in inorder (left, node, right) into `list`.
     *   2. Every value must be strictly larger than the previous one (`prev`).
     * Dry run: root = [5,4,6,null,null,3,7]
     *         5
     *        / \
     *       4   6
     *          / \
     *         3   7
     *   inorder list = [4,5,3,6,7]
     *   prev = 4: 5 <= 4? no,  prev = 5
     *   prev = 5: 3 <= 5? yes, return false
     * TC: O(n), one traversal and one pass over the list
     * SC: O(n), space for all the values in the ArrayList (plus O(h) recursion stack)
     */
    public boolean isValidBST(TreeNode root) {
        List<Integer> list = new ArrayList<>();
        isBSTHelper(root, list);

        int prev = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i) <= prev) {
                return false;
            }
            prev = list.get(i);
        }
        return true;
    }

    private void isBSTHelper(TreeNode root, List<Integer> list) {
        if (root == null) {
            return;
        }

        isBSTHelper(root.left, list);
        list.add(root.val); // inorder
        isBSTHelper(root.right, list);
    }
}

class Solution {
    // refer STRIVER
    /*
     * OPTIMAL - pass down the allowed range
     * Intuition: every node must lie inside a range set by all of its ancestors, not only its parent.
     * Approach:
     *   1. The root may be anything: the range is (Long.MIN_VALUE, Long.MAX_VALUE). long is used
     *      because a node value can itself be Integer.MIN_VALUE or Integer.MAX_VALUE.
     *   2. A node outside (min, max), or equal to a limit, makes the tree invalid.
     *   3. Going left, the node's value becomes the new max. Going right, it becomes the new min.
     * Dry run: root = [5,4,6,null,null,3,7]
     *         5
     *        / \
     *       4   6
     *          / \
     *         3   7
     *   node 5: range (MIN, MAX) -> ok
     *   node 4: range (MIN, 5)   -> ok, both children null -> true
     *   node 6: range (5, MAX)   -> ok
     *   node 3: range (5, 6)     -> 3 <= 5, false
     *           (3 is a valid left child of 6, but it is in the right subtree of 5)
     *   `&&` stops, node 7 is never visited, answer = false
     * TC: O(n), every node is visited at most once
     * SC: O(h), auxiliary space of the recursion; O(n) in the worst case
     */
    public boolean isValidBST(TreeNode root) {
        return isValidBST(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    public boolean isValidBST(TreeNode root, long min, long max){
        if(root == null){
            return true;
        }
        if(root.val >= max || root.val <= min){
            return false;
        }

        return isValidBST(root.left, min, root.val) && 
               isValidBST(root.right, root.val, max);
    }
}
