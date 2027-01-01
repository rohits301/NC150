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
 * Serialize and Deserialize Binary Tree: turn a tree into a string and build the same tree back.
 * Example: root = [1,2,3,null,null,4,5]
 * n = number of nodes, h = height of the tree (log n if balanced, n if skewed).
 * Both approaches write values separated by "#", and "N" for a null child.
 */
public class Codec {
    // refer NEETCODE
    /*
     * OPTIMAL - preorder traversal (intuitive)
     * Intuition: preorder with the null children written out describes exactly one tree.
     * Approach:
     *   1. Serialization and deserialization must use the same traversal. Preorder or level order
     *      with null markers work; inorder does not, because different trees give the same string.
     *   2. Similar to Encode and Decode Strings.
     *   3. Serialization: traverse in preorder and append "N#" to the StringBuilder for a null node
     *      and "<root.val>#" for other nodes.
     *   4. E.g. 1#2#N#N#3#4#N#N#5#N#N#
     *   5. Deserialization: split the string on "#", our delimiter.
     *   6. This gives a String[] containing values and "N" for null nodes.
     *   7. Java passes an int by value, so passing `i + 1` as a parameter would not move the index
     *      for the caller.
     *   8. Hence, the index is passed in an array (`idx`) to preserve its state.
     *   9. Walk the array and build the tree: for every value, create a node, then build its left and
     *      right subtrees.
     *  10. Return the root.
     *  11. Edge cases: an empty tree serializes to "", and "" deserializes to null.
     * Dry run: root = [1,2,3,null,null,4,5]
     *        1
     *       / \
     *      2   3
     *         / \
     *        4   5
     *   serialize:
     *     node 1 "1#", node 2 "2#", its children "N#N#", node 3 "3#",
     *     node 4 "4#N#N#", node 5 "5#N#N#"
     *     data = "1#2#N#N#3#4#N#N#5#N#N#"
     *   deserialize: values = [1,2,N,N,3,4,N,N,5,N,N]   (split drops the empty piece at the end)
     *     idx:             0  1  2  3  4  5  6  7  8  9  10
     *     idx 0: node 1, build its left
     *       idx 1: node 2;  idx 2: N -> 2.left;  idx 3: N -> 2.right
     *     then 1.right
     *       idx 4: node 3
     *         idx 5: node 4;  idx 6, 7: N, N
     *         idx 8: node 5;  idx 9, 10: N, N
     * TC: O(n) for each direction; there are 2n + 1 tokens and each one is short
     * SC: O(n), the string/StringBuilder and values[] are O(n), plus O(h) recursion stack
     */
    // Encodes a tree to a single string.
    public String serialize(TreeNode root) {
        if (root == null) {
            return "";
        }
        StringBuilder res = new StringBuilder();
        buildString(root, res);
        return res.toString();
    }

    private void buildString(TreeNode root, StringBuilder res) {
        if (root == null) {
            res.append("N").append("#");
            return;
        }
        res.append(root.val).append("#");
        buildString(root.left, res);
        buildString(root.right, res);
    }

    // Decodes your encoded data to tree.
    public TreeNode deserialize(String data) {
        if (data.equals("")) {
            return null;
        }
        String[] values = data.split("#");
        TreeNode root = buildTree(values, new int[1]);
        return root;
    }

    private TreeNode buildTree(String[] values, int[] idx) {
        if (values[idx[0]].equals("N")) {
            idx[0]++;
            return null;
        }
        TreeNode node = new TreeNode(Integer.parseInt(values[idx[0]]));
        idx[0]++;
        node.left = buildTree(values, idx);
        node.right = buildTree(values, idx);
        return node;
    }
}


// Your Codec object will be instantiated and called as such:
// Codec ser = new Codec();
// Codec deser = new Codec();
// TreeNode ans = deser.deserialize(ser.serialize(root));

public class Codec {
    // refer STRIVER
    /*
     * OPTIMAL - level order traversal
     * Intuition: write the tree level by level, then rebuild it in the same order with a queue.
     * Approach:
     *   1. Serialize with BFS. A removed null writes "N#" and adds nothing. A node writes its value
     *      and offers both children, even if they are null (LinkedList accepts null elements,
     *      ArrayDeque does not).
     *   2. Delete the extra "#" at the end.
     *   3. Deserialize: the first value is the root. Then remove one parent at a time from the queue
     *      and give it the next two values as its left and right child. Every new node joins the queue.
     * Dry run: root = [1,2,3,null,null,4,5]
     *        1
     *       / \
     *      2   3
     *         / \
     *        4   5
     *   serialize:
     *     queue at start of level | written
     *     [1]                     | 1
     *     [2,3]                   | 2 3
     *     [N,N,4,5]               | N N 4 5
     *     [N,N,N,N]               | N N N N
     *     data = "1#2#3#N#N#4#5#N#N#N#N"
     *   deserialize: values = [1,2,3,N,N,4,5,N,N,N,N], root = 1, queue = [1]
     *     i      | parent | left | right | queue after
     *     1, 2   |   1    |  2   |   3   | [2,3]
     *     3, 4   |   2    | null | null  | [3]
     *     5, 6   |   3    |  4   |   5   | [4,5]
     *     7, 8   |   4    | null | null  | [5]
     *     9, 10  |   5    | null | null  | []
     * TC: O(n) for each direction, every node and null child is handled once
     * SC: O(n), the queue, values[] and the string
     */
    // Encodes a tree to a single string.
    public String serialize(TreeNode root) {
        if (root == null) {
            return "";
        }
        StringBuilder res = new StringBuilder();
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            int size = queue.size();
            while (size-- > 0) {
                TreeNode removeNode = queue.poll();
                if (removeNode == null) {
                    res.append("N#");
                    continue;
                }
                res.append(removeNode.val).append("#");
                queue.offer(removeNode.left);
                queue.offer(removeNode.right);
            }
        }
        // delete extra # at the end
        res.deleteCharAt(res.length() - 1);
        return res.toString();
    }

    // Decodes your encoded data to tree.
    public TreeNode deserialize(String data) {
        if (data.equals("")) {
            return null;
        }
        String[] values = data.split("#");

        Queue<TreeNode> queue = new LinkedList<>();
        TreeNode root = new TreeNode(Integer.parseInt(values[0]));
        queue.offer(root);

        for (int i = 1; i < values.length; i++) {
            TreeNode removeNode = queue.poll();
            if (!values[i].equals("N")) {
                TreeNode left = new TreeNode(Integer.parseInt(values[i]));
                removeNode.left = left;
                queue.offer(left);
            }
            if (!values[++i].equals("N")) {
                TreeNode right = new TreeNode(Integer.parseInt(values[i]));
                removeNode.right = right;
                queue.offer(right);
            }
        }
        return root;
    }
}
