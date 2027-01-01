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
 * Binary Tree Level Order Traversal: return the values level by level, left to right.
 * Example: root = [3,9,20,null,null,15,7] -> [[3],[9,20],[15,7]]
 * n = number of nodes.
 */
// refer NEETCODE and STRIVER
class Solution {
    /*
     * OPTIMAL - BFS with a queue, one level per round
     * Intuition: a queue gives the nodes in the order they were added, which is level by level.
     * Approach:
     *   1. Put the root in the queue. An empty tree gives an empty list.
     *   2. `size` = queue size at the start of a round = number of nodes on this level.
     *   3. Remove `size` nodes, collect their values in `subList`, and add their children.
     *   4. Add `subList` to `ans`.
     * Dry run: root = [3,9,20,null,null,15,7]
     *         3
     *        / \
     *       9   20
     *          /  \
     *         15   7
     *   start:  queue = [3],    ans = []
     *   size 1: remove 3, add 9, 20        -> queue = [9,20], ans = [[3]]
     *   size 2: remove 9 (no children),
     *           remove 20, add 15, 7       -> queue = [15,7], ans = [[3],[9,20]]
     *   size 2: remove 15, 7               -> queue = [],     ans = [[3],[9,20],[15,7]]
     *
     * How large can the queue get? Take a full tree with n = 7:
     *         1
     *       /   \
     *      2     3
     *     / \   / \
     *    4   5 6   7
     *   There are 3 levels (floor(log2 n) + 1 counts the levels, not the nodes on a level).
     *   The last level has (n + 1) / 2 = 4 nodes, so the queue holds about n/2 nodes at most.
     * TC: O(n), every node is added and removed once, and each list add is O(1)
     * SC: O(n), the queue holds up to about n/2 nodes and the answer holds all n values
     */
    public List<List<Integer>> levelOrder(TreeNode root) {
        Queue<TreeNode> queue = new LinkedList<>();
        List<List<Integer>> ans = new LinkedList<>();
        if (root == null) {
            return ans;
        }

        queue.offer(root);
        while (!queue.isEmpty()) {
            int size = queue.size();
            List<Integer> subList = new LinkedList<>();
            while (size-- > 0) {
                TreeNode removeNode = queue.poll();
                subList.add(removeNode.val);

                if (removeNode.left != null) {
                    queue.offer(removeNode.left);
                }
                if (removeNode.right != null) {
                    queue.offer(removeNode.right);
                }
            }
            ans.add(subList);
        }
        return ans;
    }
}
