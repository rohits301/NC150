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
 * Construct Binary Tree from Preorder and Inorder Traversal. All values are unique.
 * Example: preorder = [3,9,20,15,7], inorder = [9,3,15,20,7] -> [3,9,20,null,null,15,7]
 * n = number of nodes, h = height of the built tree.
 */
// refer STRIVER
class Solution {
    /*
     * OPTIMAL - recursion on index ranges, with a map for the inorder positions (Brute/Better/Optimal)
     * Intuition: preorder says which value is the root, and inorder says which values are on its left
     *   and which are on its right.
     * Approach:
     *   1. Observations:
     *      Preorder -> `Root Left Right`,  Inorder -> `Left Root Right`
     *   2. The first element in preorder[] is always the `root`.
     *   3. Searching this `root` in inorder[] tells the split between the left and right subtree.
     *   4. In inorder[], all elements to the left of rootIndex are the left subtree and all to the
     *      right are the right subtree.
     *   5. Count the elements to the left of the root in inorder[], call it `numsLeft`.
     *      Then, in preorder[], left subtree = `preStart + 1` to `preStart + numsLeft`.
     *   6. Similarly, right subtree = `preStart + numsLeft + 1` to `preEnd`.
     *   7. In inorder[], left subtree = `inStart` to `inRoot - 1`, right = `inRoot + 1` to `inEnd`.
     *   8. To search inorder[] in O(1) on average, use a `map (inorder[i] -> i)`.
     *   9. Split both arrays recursively (DFS) using 4 indices: `preStart, preEnd, inStart, inEnd`.
     *  10. Construct `root` and call for the left and right subtrees.
     *  11. Base case: if a start index crosses its end index, the subtree is empty, return null.
     *   NOTE: for the `root.left` call we start at `preStart + 1`, because `preStart` is the `root`.
     * Dry run: preorder = [3,9,20,15,7], inorder = [9,3,15,20,7]
     *   map = {9:0, 3:1, 15:2, 20:3, 7:4}
     *   pre range | in range | root | inRoot | numsLeft | left (pre, in) | right (pre, in)
     *     0..4    |   0..4   |   3  |    1   |    1     | 1..1, 0..0     | 2..4, 2..4
     *     1..1    |   0..0   |   9  |    0   |    0     | empty          | empty
     *     2..4    |   2..4   |  20  |    3   |    1     | 3..3, 2..2     | 4..4, 4..4
     *     3..3    |   2..2   |  15  |    2   |    0     | empty          | empty
     *     4..4    |   4..4   |   7  |    4   |    0     | empty          | empty
     *   tree:
     *         3
     *        / \
     *       9   20
     *          /  \
     *         15   7
     * TC: O(n) on average, n map insertions, then one O(1) lookup per node
     * SC: O(n), O(n) for the map + O(h) recursion stack
     */
    public TreeNode buildTree(int[] preorder, int[] inorder) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < inorder.length; i++) {
            map.put(inorder[i], i);
        }

        return buildTree(preorder, 0, preorder.length - 1,
                         inorder, 0, inorder.length - 1, map);
    }

    private TreeNode buildTree(int[] preorder, int preStart, int preEnd, 
                               int[] inorder, int inStart, int inEnd, Map<Integer, Integer> map) {

        if (preStart > preEnd || inStart > inEnd) {
            return null;
        }
        TreeNode root = new TreeNode(preorder[preStart]);

        int inRoot = map.get(preorder[preStart]); // rootIndexInInorder
        int numsLeft = inRoot - inStart; // no. of elements in left subtree

        root.left = buildTree(preorder, preStart + 1, preStart + numsLeft,
                              inorder, inStart, inRoot - 1, map);
        root.right = buildTree(preorder, preStart + numsLeft + 1, preEnd,
                               inorder, inRoot + 1, inEnd, map);

        return root;
    }
}
