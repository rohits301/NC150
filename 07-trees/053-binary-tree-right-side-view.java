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
 * Binary Tree Right Side View: return the values seen from the right side, top to bottom, which is
 * the rightmost node of every level.
 * Example: root = [1,2,3,null,5,null,4] -> [1,3,4]
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 */
class Solution {
    // refer STRIVER for DFS approach
    /*
     * OPTIMAL - DFS in the order root, right, left (FASTER AT RUNTIME)
     * Intuition: if the right child is always visited first, the first node reached on each level is
     *   the rightmost one.
     * Approach:
     *   1. In the right view, the rightmost value at every level is what we see.
     *      So, in DFS, we traverse `Root Right Left`.
     *   2. But when do we add a node to the list? Whenever we visit a level for the first time,
     *      which is the first time we reach its rightmost node.
     *   3. The check for this is `level == res.size()`. When we visit a level again,
     *      `level < res.size()`, so we add only one node per level.
     *   For LEFT SIDE VIEW, interchange the dfs calls. That's it.
     * Dry run: root = [1,2,3,null,5,null,4,6]
     *         1
     *        / \
     *       2   3
     *        \   \
     *         5   4
     *        /
     *       6
     *   visit | level | res.size() | action  | res
     *     1   |   0   |     0      | add     | [1]
     *     3   |   1   |     1      | add     | [1,3]
     *     4   |   2   |     2      | add     | [1,3,4]
     *     2   |   1   |     3      | skip    | [1,3,4]
     *     5   |   2   |     3      | skip    | [1,3,4]
     *     6   |   3   |     3      | add     | [1,3,4,6]
     * TC: O(n), every node is visited once
     * SC: O(h), recursion stack; O(n) in the worst case (the answer list is also at most h long)
     */
    public List<Integer> rightSideView(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if(root == null){
            return res;
        }

        dfs(root, 0, res);
        return res;
    }

    private void dfs(TreeNode root, int level, List<Integer> res) {
        if (root == null) {
            return;
        }

        if (level == res.size()) {
            res.add(root.val);
        }

        dfs(root.right, level + 1, res);
        dfs(root.left, level + 1, res);
    }
}

class Solution {
    // refer NEETCODE for BFS approach
    /*
     * OPTIMAL - level order traversal, keep the last node of each level
     * Intuition: in level order, the last node processed on every level is the rightmost one.
     * Approach:
     *   1. Proceed with the usual level order traversal, adding all child nodes to the queue
     *      (left first, then right).
     *   2. `rightMost` is overwritten by every node removed, so after a level it holds the last one.
     *   3. Add it to the answer.
     *   For LEFT SIDE VIEW, add the right child to the queue first and then the left child.
     * Dry run: root = [1,2,3,null,5,null,4,6]
     *         1
     *        / \
     *       2   3
     *        \   \
     *         5   4
     *        /
     *       6
     *   queue at start of level | rightMost takes | res
     *   [1]                     | 1               | [1]
     *   [2,3]                   | 2, then 3       | [1,3]
     *   [5,4]                   | 5, then 4       | [1,3,4]
     *   [6]                     | 6               | [1,3,4,6]
     * TC: O(n), every node is added and removed once
     * SC: O(n), the queue holds up to one level, about n/2 nodes for a complete tree.
     *     DFS and BFS are both O(n) in the worst case; DFS uses less on a balanced tree (O(log n)),
     *     BFS uses less on a skewed one (O(1)).
     */
    public List<Integer> rightSideView(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if(root == null){
            return res;
        }

        Queue<TreeNode> que = new LinkedList<>();
        que.offer(root);
        int rightMost = 0;

        while(!que.isEmpty()){
            int size = que.size();

            while(size-- > 0){
                TreeNode node = que.poll();
                rightMost = node.val;

                if(node.left != null){
                    que.offer(node.left);
                }

                if(node.right != null){
                    que.offer(node.right);
                }
            }
            res.add(rightMost);
        }
        return res;
    }
}
