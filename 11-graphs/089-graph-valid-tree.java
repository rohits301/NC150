/*
 * Graph Valid Tree: do the n nodes (0..n-1) and the undirected edges form a tree, that is,
 * connected and without a cycle?
 * Example: n = 5, edges = [[0,1],[0,2],[0,3],[1,4]] -> true
 * E = edges.length. `adj` is the adjacency list, `vis` marks the visited nodes.
 */
class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - check the edge count, then DFS
     * Intuition: a tree on n nodes has exactly n - 1 edges. With that many edges, it is a tree
     *   if the DFS finds no cycle and reaches every node.
     * Approach:
     *   1. If the number of edges is not n - 1, return false.
     *   2. Build the adjacency list.
     *   3. DFS from node 0, passing the parent, so that the edge we came by is not taken as a
     *      cycle. Reaching a visited node any other way is a cycle.
     *   4. Check that every node was visited.
     * Dry run: n = 5, edges = [[0,1],[0,2],[0,3],[1,4]]
     *        0
     *      / | \
     *     1  2  3
     *     |
     *     4
     *   4 edges = n - 1
     *   dfs(0, -1): dfs(1, 0): skip parent 0; dfs(4, 1): skip parent 1 -> no cycle
     *               dfs(2, 0) -> no cycle
     *               dfs(3, 0) -> no cycle
     *   vis = [T,T,T,T,T] -> true
     *
     *   n - 1 edges with a cycle: n = 5, edges = [[0,1],[1,2],[2,0],[3,4]]
     *     dfs(0, -1) -> dfs(1, 0) -> dfs(2, 1) -> dfs(0, 2): 0 is already visited
     *     -> cycle, false
     *
     *   Cycle away from node 0: n = 4, edges = [[1,2],[2,3],[3,1]]
     *     dfs(0, -1): node 0 has no edge -> no cycle found
     *     vis = [T,F,F,F] -> not all visited, false
     * TC: O(V + E), which is O(n) here because we only go on when E = n - 1
     * SC: O(V + E) = O(n), adjacency list, `vis` and the recursion stack
     */
    public boolean validTree(int n, int[][] edges) {
        // A valid tree must have exactly n-1 edges (otherwise, it's either disconnected or has cycles)
        if (edges.length != n - 1) {
            return false;
        }

        // Step 1: Construct adjacency list for the graph
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }

        for (int[] edge : edges) {
            adj.get(edge[0]).add(edge[1]);
            adj.get(edge[1]).add(edge[0]);
        }

        // Step 2: Use DFS to check for cycles
        boolean[] vis = new boolean[n];
        boolean hasCycle = dfs(0, -1, vis, adj);
        
        if (hasCycle) {
            return false; // A valid tree should not contain cycles
        }

        // Step 3: Ensure all nodes are connected (no disconnected components)
        return allNodesVisited(vis);
    }

    /**
     * Detects if a cycle exists in an undirected graph using DFS.
     * returns True if a cycle is detected, otherwise False
     */
    private boolean dfs(int node, int parent, boolean[] vis, List<List<Integer>> adj) {
        if (vis[node]) {
            return true; // A cycle is detected if we revisit an already visited node
        }

        vis[node] = true; // Mark node as visited
        for (int nbr : adj.get(node)) {
            if (nbr == parent) {
                continue; // Skip the parent node to avoid a false cycle detection
            }

            boolean cycleFound = dfs(nbr, node, vis, adj);
            if (cycleFound) {
                return true; // If a cycle is found in any branch, return true
            }
        }
        return false; // No cycles detected in this DFS path
    }

    /**
     * Checks if all nodes were visited during DFS, ensuring the graph is fully connected.
     * returns True if all nodes were visited, otherwise False
     */
    private boolean allNodesVisited(boolean[] vis) {
        for (boolean v : vis) {
            if (!v) return false; // If any node remains unvisited, graph is disconnected
        }
        return true;
    }
}
