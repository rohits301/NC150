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
 * Maximum Depth of Binary Tree: return the number of nodes on the longest path from the root down
 * to the farthest leaf. An empty tree has a depth of 0.
 * Example: root = [3,9,20,null,null,15,7] -> 3
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 * NOTE: for trees, number of nodes = number of edges + 1.
 */
// refer NEETCODE for all 3 approaches and STRIVER for tc and sc
class Solution {
    /*
     * OPTIMAL - recursive DFS (most preferred)
     * Intuition: standing at a node, its depth is 1 + max(depth of left subtree, depth of right subtree).
     * Approach:
     *   1. The base case is an empty subtree (null node), which has a depth of 0.
     *   2. Find the depth of both subtrees recursively.
     *   3. Return the larger one + 1 for the current node.
     * Dry run: root = [3,9,20,null,null,15,7]
     *         3
     *        / \
     *       9   20
     *          /  \
     *         15   7
     *   node 9:  left 0, right 0 -> 1
     *   node 15: left 0, right 0 -> 1
     *   node 7:  left 0, right 0 -> 1
     *   node 20: left 1, right 1 -> 2
     *   node 3:  left 1, right 2 -> 3   (answer)
     * TC: O(n), every node is visited once
     * SC: O(h), auxiliary space of the recursion; worst case is a skewed tree, h = n
     */
    public int maxDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }
        int left = maxDepth(root.left);
        int right = maxDepth(root.right);

        return Math.max(left, right) + 1;
    }
}

class Solution {
    /*
     * OPTIMAL - iterative BFS, count the levels
     * Intuition: the maximum depth is the number of levels in the tree.
     * Approach:
     *   1. Put the root in a queue.
     *   2. `size` = number of nodes in the queue = all the nodes of one level.
     *   3. Remove those `size` nodes, add their children, then do level += 1.
     * Dry run: root = [3,9,20,null,null,15,7]
     *         3
     *        / \
     *       9   20
     *          /  \
     *         15   7
     *   start:  queue = [3],      level = 0
     *   size 1: remove 3, add 9 and 20      -> queue = [9,20], level = 1
     *   size 2: remove 9 (no children),
     *           remove 20, add 15 and 7     -> queue = [15,7], level = 2
     *   size 2: remove 15 and 7             -> queue = [],     level = 3
     *   queue is empty -> return 3
     * TC: O(n), every node is added and removed once
     * SC: O(n), the queue holds up to one level; the worst case is a complete binary tree, whose
     *     last level has about n/2 nodes
     */
    public int maxDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }

        Queue<TreeNode> queue = new LinkedList<>();
        int level = 0;
        queue.add(root);

        while (!queue.isEmpty()) {
            int size = queue.size();
            while (size-- > 0) {
                TreeNode node = queue.poll();

                if (node.left != null) {
                    queue.add(node.left);
                }
                if (node.right != null) {
                    queue.add(node.right);
                }
            }
            level += 1;
        }
        return level;
    }
}

class Solution {
    /*
     * OPTIMAL - iterative DFS with an explicit stack
     * Intuition: keep each node's depth next to it, and remember the largest depth seen.
     * Approach:
     *   1. Push (root, 1) on a stack. A `Pair` is (node, depth of that node).
     *   2. Pop a pair, update `res` with its depth, and push its children with depth + 1.
     *   3. When the stack is empty, `res` is the answer.
     * Dry run: root = [3,9,20,null,null,15,7]   (top of the stack is on the right)
     *         3
     *        / \
     *       9   20
     *          /  \
     *         15   7
     *   start:                         stack = [(3,1)],              res = 1
     *   pop (3,1),  push 9 and 20   -> stack = [(9,2),(20,2)],       res = 1
     *   pop (20,2), push 15 and 7   -> stack = [(9,2),(15,3),(7,3)], res = 2
     *   pop (7,3)                   -> stack = [(9,2),(15,3)],       res = 3
     *   pop (15,3)                  -> stack = [(9,2)],              res = 3
     *   pop (9,2)                   -> stack = [],                   res = 3
     *   return 3
     * TC: O(n), every node is pushed and popped once
     * SC: O(h), the stack holds the current node's children and at most one waiting sibling per
     *     level above it; O(n) in the worst case
     */
    public int maxDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }
        Stack<Pair> st = new Stack<>();
        int res = 1;
        st.push(new Pair(root, 1));

        while (!st.isEmpty()) {
            Pair rp = st.pop();
            TreeNode node = rp.node;
            int depth = rp.depth;

            res = Math.max(res, depth);

            if (node.left != null) {
                st.push(new Pair(node.left, depth + 1));
            }
            if (node.right != null) {
                st.push(new Pair(node.right, depth + 1));
            }
        }
        return res;
    }

    public class Pair {
        TreeNode node;
        int depth;

        Pair() {
        }

        Pair(TreeNode node, int depth) {
            this.node = node;
            this.depth = depth;
        }
    }
}
