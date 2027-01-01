/*
// Definition for a Node.
class Node {
    public int val;
    public List<Node> neighbors;
    public Node() {
        val = 0;
        neighbors = new ArrayList<Node>();
    }
    public Node(int _val) {
        val = _val;
        neighbors = new ArrayList<Node>();
    }
    public Node(int _val, ArrayList<Node> _neighbors) {
        val = _val;
        neighbors = _neighbors;
    }
}
*/

/*
 * Clone Graph: given one node of a connected undirected graph, return a deep copy of the graph.
 * Example: adjacency list [[2,4],[1,3],[2,4],[1,3]] (nodes 1..4) -> a new graph, same shape
 *   1 --- 2
 *   |     |
 *   4 --- 3
 * V = number of nodes, E = number of edges.
 * `oldToNew` maps an original node to its copy. It also tells us which nodes are already seen,
 * so cycles do not loop for ever. Below, 1' is the copy of node 1.
 */
class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - DFS with a map from old node to new node
     * Intuition: every node must be copied exactly once, and the map gives back that copy
     *   whenever the node is reached again.
     * Approach:
     *   1. Maintain a map of oldToNew nodes.
     *   2. If the node already has a clone, return it.
     *   3. Else create a new node and put the mapping as old -> new.
     *   4. Run dfs for the neighbors of node.
     *   The mapping is added before visiting the neighbors, otherwise a cycle never ends.
     * Dry run: graph 1-2, 2-3, 3-4, 4-1
     *   dfs(1): make 1', map {1}
     *     nbr 2 -> dfs(2): make 2', map {1,2}
     *       nbr 1 -> in map, 2'.neighbors = [1']
     *       nbr 3 -> dfs(3): make 3', map {1,2,3}
     *         nbr 2 -> in map, 3'.neighbors = [2']
     *         nbr 4 -> dfs(4): make 4', map {1,2,3,4}
     *           nbr 1 -> in map, 4'.neighbors = [1']
     *           nbr 3 -> in map, 4'.neighbors = [1',3']
     *         3'.neighbors = [2',4']
     *       2'.neighbors = [1',3']
     *     1'.neighbors = [2']
     *     nbr 4 -> in map, 1'.neighbors = [2',4']
     *   return 1'
     * TC: O(V + E), each node is copied once and each edge is looked at from both ends
     * SC: O(V) extra for the map and the recursion stack, O(V + E) for the copied graph
     */
    /*
     * OPTIMAL - BFS (described, not coded)
     * Intuition: the same map, but the nodes are processed from a queue, so there is no
     *   recursion.
     * Approach:
     *   1. If node is null, return null. Copy the start node and add the original to a queue.
     *   2. Poll a node. For each neighbor not in the map, create its copy and queue it.
     *   3. Add the neighbor's copy to the polled node's copy.
     * Dry run: graph 1-2, 2-3, 3-4, 4-1
     *   start:  map {1}, queue [1]
     *   poll 1: 2 and 4 are new   -> map {1,2,4},   queue [2,4], 1'.neighbors = [2',4']
     *   poll 2: 1 seen, 3 is new  -> map {1,2,4,3}, queue [4,3], 2'.neighbors = [1',3']
     *   poll 4: 1 and 3 seen      -> queue [3],     4'.neighbors = [1',3']
     *   poll 3: 2 and 4 seen      -> queue [],      3'.neighbors = [2',4']
     *   return 1'
     * TC: O(V + E), each node is queued once and each edge is looked at from both ends
     * SC: O(V) extra for the map and the queue, O(V + E) for the copied graph
     */
    public Node cloneGraph(Node node) {
        Map<Node, Node> oldToNew = new HashMap<>();
        return dfs(node, oldToNew);
    }

    private Node dfs(Node node, Map<Node, Node> oldToNew) {

        if (node == null) {
            return null;
        }

        if (oldToNew.containsKey(node)) {
            return oldToNew.get(node);
        }

        Node newNode = new Node(node.val);
        oldToNew.put(node, newNode);

        // for each neighbor of node, we call dfs
        // if its copy is already there, it is reused
        // else, a new copy is created
        for (Node nbr : node.neighbors) {
            newNode.neighbors.add(dfs(nbr, oldToNew));
        }
        return newNode;
    }
}
