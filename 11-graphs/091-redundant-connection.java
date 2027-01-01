/*
 * Redundant Connection: a tree with nodes 1..n got one extra edge. Return the edge that can be
 * removed to make it a tree again; if there are several, the one that comes last in the input.
 * Example: edges = [[1,2],[2,3],[3,4],[1,4],[1,5]] -> [1,4]
 *     5 - 1 - 2
 *         |   |
 *         4 - 3
 * V = number of nodes, E = number of edges. Here V = E = n = edges.length.
 */
class Solution {
    // refer NEETCODE for code and explanation
    // refer STRIVER DSU also for explanation
    /*
     * Observations:
     *   1. A tree with n nodes has exactly n - 1 edges.
     *   2. The given graph has n nodes and n edges, so there is exactly one cycle. We have to
     *      find the edge whose removal makes the graph a tree.
     *   3. Several edges (all those on the cycle) would do, so we return the one that occurs
     *      last in the input.
     *   4. So this becomes cycle detection. DFS or Kahn's algorithm can do the job.
     *   5. But this problem hints towards DSU (union-find): an extra edge means two nodes that
     *      are already connected are joined again.
     */
    /*
     * BRUTE - DFS before adding each edge (described, not coded)
     * Intuition: add the edges one by one. The first edge whose two ends are already connected
     *   closes the cycle, and it is the last edge of that cycle in the input.
     * Approach:
     *   1. Keep an adjacency list of the edges added so far.
     *   2. For edge [u,v], DFS from u (with a fresh `visited` array) and look for v.
     *   3. If v is found, return [u,v], else add the edge.
     * Dry run: edges = [[1,2],[2,3],[3,4],[1,4],[1,5]]
     *   [1,2]: from 1 we reach {1}        -> no 2, add
     *   [2,3]: from 2 we reach {2,1}      -> no 3, add
     *   [3,4]: from 3 we reach {3,2,1}    -> no 4, add
     *   [1,4]: from 1 we reach {1,2,3,4}  -> 4 found, return [1,4]
     * TC: O(V^2), up to E DFS runs, each over at most V nodes and V - 1 edges
     * SC: O(V), adjacency list, `visited` and the recursion stack
     */
    /*
     * OPTIMAL - Kahn's style leaf removal (described, not coded)
     * Intuition: a node with only one edge cannot be on the cycle. Removing such nodes again
     *   and again leaves exactly the cycle.
     * Approach:
     *   1. Count the degree of every node and queue the nodes with degree 1.
     *   2. Remove a queued node, reduce its neighbours' degrees, and queue a neighbour that
     *      drops to 1.
     *   3. The nodes never removed form the cycle. Scan the edges from the end and return the
     *      first one with both ends on the cycle.
     * Dry run: edges = [[1,2],[2,3],[3,4],[1,4],[1,5]]
     *   node      1  2  3  4  5
     *   degree    3  2  2  2  1     queue [5]
     *   remove 5: 2  2  2  2  -     queue []    -> cycle nodes {1,2,3,4}
     *   from the end: [1,5] -> 5 is not on the cycle
     *                 [1,4] -> both are on the cycle, return [1,4]
     * TC: O(V + E) = O(V)
     * SC: O(V + E) = O(V), adjacency list, degrees and queue
     */
    /*
     * OPTIMAL - union-find (DSU)
     * Intuition: union the two ends of every edge. If they already have the same root, this
     *   edge is the extra one.
     * Approach:
     *   1. `par[x]` is the parent of x; a root is its own parent.
     *   2. `find` returns the root, with path compression: nodes on the way are made to point
     *      to their grandparent.
     *   3. `union` uses union by rank: the root with the smaller `rank` goes under the other.
     *      Here `rank` starts as the node number and the ranks are added on every union, so it
     *      works like union by size with unequal starting sizes.
     *   4. If both ends have the same root, return that edge.
     * Dry run: edges = [[1,2],[2,3],[3,4],[1,4],[1,5]]
     *   start: par  [0,1,2,3,4,5]    rank [0,1,2,3,4,5]    (index = node, 0 is unused)
     *
     *   edge    roots    action             par              rank
     *   [1,2]   1, 2     1 goes under 2     [0,2,2,3,4,5]    [0,1,3,3,4,5]
     *   [2,3]   2, 3     tie: 2 under 3     [0,2,3,3,4,5]    [0,1,3,6,4,5]
     *   [3,4]   3, 4     4 goes under 3     [0,2,3,3,3,5]    [0,1,3,10,4,5]
     *   [1,4]   3, 3     same root -> return [1,4]
     *   (find(1) walks 1 -> 2 -> 3)
     * TC: O(E log V). rank starts as i here, so the O(alpha) bound (alpha = inverse Ackermann,
     *     at most about 4) is not claimed. Start every rank at 1 to get O(E * alpha(V)).
     * SC: O(V), `par` and `rank`
     */
    public int[] findRedundantConnection(int[][] edges) {

        int n = edges.length;
        int[] par = new int[n + 1];
        int[] rank = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            par[i] = i;
            rank[i] = i;
        }

        for (int[] edge : edges) {
            if (!union(edge[0], edge[1], par, rank)) {
                return new int[] { edge[0], edge[1] };
            }
        }
        return new int[0];
    }

    private int find(int[] par, int x) {
        int p = par[x];

        while (p != par[p]) {
            // path compression
            par[p] = par[par[p]];
            p = par[p];
        }
        return p;
    }

    private boolean union(int a, int b, int[] par, int[] rank) {
        int p1 = find(par, a);
        int p2 = find(par, b);

        if (p1 == p2) {
            return false;
        }
        if (rank[p1] > rank[p2]) {
            par[p2] = p1;
            rank[p1] += rank[p2];
        } else {
            par[p1] = p2;
            rank[p2] += rank[p1];
        }
        return true;
    }
}

// KAHN'S, DFS: described above, code still remaining
