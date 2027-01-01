/**
 * Definition for a binary tree node.
 * public class TreeNode {
 *     int val;
 *     TreeNode left;
 *     TreeNode right;
 *     TreeNode(int x) { val = x; }
 * }
 */

/*
 * Lowest Common Ancestor of a BST: return the lowest node that has both p and q in its subtree
 * (a node counts as its own ancestor).
 * Example: root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 8 -> 6
 * n = number of nodes, h = height of the tree: log n if the BST is balanced, n if it is skewed.
 */
 class Solution {
    // refer STRIVER's LCA of binary tree video
    /*
     * BRUTE - the generic binary tree method, which ignores the BST order
     * Intuition: search both subtrees for p and q; the node where they come from different sides is
     *   the answer.
     * Approach:
     *   1. Base case:
     *      - If root is null, return null.
     *      - If root == p or root == q, return root.
     *        (We found one of the targets and propagate it up.)
     *   2. Recurse on both subtrees:
     *      left  = LCA(root.left,  p, q);
     *      right = LCA(root.right, p, q);
     *   3. Analyze the results:
     *      a) If left  is null, both targets (if any) lie in the right subtree → return right.
     *      b) If right is null, both targets lie in the left subtree → return left.
     *      c) If both left and right are non-null, the targets are split between the subtrees
     *         → root is the LCA.
     * Dry run: root = [6,2,8,0,4,7,9,null,null,3,5], p = 3, q = 5
     *             6
     *           /   \
     *          2     8
     *         / \   / \
     *        0   4 7   9
     *           / \
     *          3   5
     *   node 0: both children return null          -> null
     *   node 3: it is p                            -> 3
     *   node 5: it is q                            -> 5
     *   node 4: left = 3, right = 5, both non-null -> 4
     *   node 2: left = null, right = 4             -> 4
     *   node 8: nodes 7 and 9 give null            -> null
     *   node 6: left = 4, right = null             -> 4
     *   With p = 2, q = 4: node 2 is p, so it returns at once and 4 is never visited. Answer 2.
     * TC: O(n), every node may be visited
     * SC: O(h), recursion auxiliary space
     */
    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        // base case
        if (root == null || root == p || root == q) {
            return root;
        }

        TreeNode left = lowestCommonAncestor(root.left, p, q);
        TreeNode right = lowestCommonAncestor(root.right, p, q);

        if (left == null) {
            return right;
        } else if (right == null) {
            return left;
        } else {
            // both are non-null
            return root;
        }
    }
}

class Solution {
    // refer STRIVER
    /*
     * BETTER - recursive, use the BST order to follow one side only
     * Intuition: if both values are smaller than the current node, the answer is on the left; if both
     *   are larger, it is on the right; otherwise the current node is where they split.
     * Approach:
     *   1. curr = root.val.
     *   2. curr smaller than p and q -> recurse right. curr larger than both -> recurse left.
     *   3. Else return root.
     * Dry run: root = [6,2,8,0,4,7,9,null,null,3,5], p = 3, q = 5
     *             6
     *           /   \
     *          2     8
     *         / \   / \
     *        0   4 7   9
     *           / \
     *          3   5
     *   node 6: 6 > 3 and 6 > 5            -> go left
     *   node 2: 2 < 3 and 2 < 5            -> go right
     *   node 4: 3 < 4 < 5, they split here -> return 4
     *   With p = 2, q = 4: node 6 -> left; node 2 is neither smaller nor larger than both -> return 2.
     * TC: O(h), one node per level
     * SC: O(h), recursion auxiliary space
     */
    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        if(root == null){
            return root;
        }

        int curr = root.val;
        if(curr < p.val && curr < q.val){
            return lowestCommonAncestor(root.right, p, q);
        }
        if(curr > p.val && curr > q.val){
            return lowestCommonAncestor(root.left, p, q);
        }
        return root;
    }
}

class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - the same walk with a loop
     * Intuition: the recursion only ever follows one child, so a pointer `curr` can replace it.
     * Approach:
     *   1. Start with curr = root.
     *   2. Move right if curr is smaller than both, left if it is larger than both.
     *   3. Else curr is the answer.
     * Dry run: root = [6,2,8,0,4,7,9,null,null,3,5], p = 3, q = 5
     *             6
     *           /   \
     *          2     8
     *         / \   / \
     *        0   4 7   9
     *           / \
     *          3   5
     *   curr = 6: larger than 3 and 5  -> curr = 2
     *   curr = 2: smaller than 3 and 5 -> curr = 4
     *   curr = 4: 3 < 4 < 5            -> return 4
     * TC: O(h), one node per level
     * SC: O(1)
     */
    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null) {
            return root;
        }

        TreeNode curr = root;
        while (curr != null) {
            if (curr.val < p.val && curr.val < q.val) {
                curr = curr.right;
            } else if (curr.val > p.val && curr.val > q.val) {
                curr = curr.left;
            } else {
                return curr;
            }
        }
        return curr; // case when curr is null
    }
}
