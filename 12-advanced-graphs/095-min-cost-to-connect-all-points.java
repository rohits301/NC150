/*
 * Min Cost to Connect All Points: connecting two points costs their Manhattan distance
 * |x1 - x2| + |y1 - y2|. Return the minimum total cost to connect all points.
 * Example: points = [[0,0],[2,2],[3,10],[5,2],[7,0]] -> 20
 * n = points.length. The points are nodes and every pair is an edge, so there are n(n-1)/2 edges.
 * We need the cheapest set of edges that connects all nodes: a Minimum Spanning Tree (MST),
 * built with Prim's or Kruskal's algorithm.
 */
class Solution {
    // refer NEETCODE for code and explanation
    // Gemini for code
    /*
     * OPTIMAL - Prim's algorithm with a min-heap
     * Intuition: grow one tree, always adding the cheapest edge that reaches a new point.
     *   Here, I used Prim's.
     * Approach:
     *   1. Construct the graph: `adj` holds every pair in both directions.
     *   2. `minCost[v]` = cheapest edge found so far from the tree to v. `pq` = (cost, point).
     *   3. Start from point 0 with cost 0.
     *   4. Pop the cheapest entry. If the point is already `visited`, skip it. Else add its cost.
     *   5. For each unvisited neighbour with a cheaper edge, update `minCost` and push it.
     *   6. Stop when all n points are in the MST.
     * Dry run: points = [[0,0],[2,2],[3,10],[5,2],[7,0]]   (points numbered 0..4)
     *   distances:      1    2    3    4
     *               0   4   13    7    7
     *               1        9    3    7
     *               2            10   14
     *               3                  4
     *   `-` = INF, pq entries are (cost, point)
     *   pop          totalCost  minCost[0..4]     pq after
     *   start        0          [0,-,-,-,-]       {(0,0)}
     *   (0,0) add 0  0          [0,4,13,7,7]      {(4,1),(7,3),(7,4),(13,2)}
     *   (4,1) add 1  4          [0,4,9,3,7]       {(3,3),(7,3),(7,4),(9,2),(13,2)}
     *   (3,3) add 3  7          [0,4,9,3,4]       {(4,4),(7,3),(7,4),(9,2),(13,2)}
     *   (4,4) add 4  11         [0,4,9,3,4]       {(7,3),(7,4),(9,2),(13,2)}
     *   (7,3), (7,4): already visited, skipped
     *   (9,2) add 2  20         all 5 points are in, stop -> 20
     * TC: O(n^2 log n). Building the edges is O(n^2). Each edge is pushed at most once, so there
     *     are up to O(n^2) heap operations of O(log(n^2)) = O(log n) each.
     * SC: O(n^2), `adj` holds every edge and `pq` can hold O(n^2) entries
     */

    /*
     * OPTIMAL - Kruskal's algorithm (not coded here)
     * Intuition: take edges from cheapest to costliest, and keep one only if it joins two groups
     *   that are not connected yet.
     * Approach:
     *   1. List all n(n-1)/2 edges and sort them by cost.
     *   2. Use union-find: if the two ends have different roots, union them and add the cost.
     *   3. Stop after n - 1 edges.
     * Dry run: points = [[0,0],[2,2],[3,10],[5,2],[7,0]]
     *   edge  cost   action          groups                 total
     *   1-3   3      keep            {1,3} {0} {2} {4}      3
     *   0-1   4      keep            {0,1,3} {2} {4}        7
     *   3-4   4      keep            {0,1,3,4} {2}          11
     *   0-3   7      skip, same set
     *   0-4   7      skip, same set
     *   1-4   7      skip, same set
     *   1-2   9      keep            {0,1,2,3,4}            20   (4 edges, stop)
     * TC: O(n^2 log n), sorting O(n^2) edges; each union-find operation is close to O(1)
     * SC: O(n^2), the edge list
     */
    public int minCostConnectPoints(int[][] points) {
        int n = points.length;
        Map<Integer, List<int[]>> adj = new HashMap<>();
        for (int i = 0; i < n; i++) {
            adj.put(i, new ArrayList<>());
        }

        // construct the graph
        for (int i = 0; i < points.length; i++) {
            int x1 = points[i][0];
            int y1 = points[i][1];
            for (int j = i + 1; j < points.length; j++) {
                int x2 = points[j][0];
                int y2 = points[j][1];
                int dist = Math.abs(x1 - x2) + Math.abs(y1 - y2);
                adj.get(i).add(new int[] { j, dist });
                adj.get(j).add(new int[] { i, dist });
            }
        }

        // Prim's
        int[] minCost = new int[n];
        Arrays.fill(minCost, Integer.MAX_VALUE);

        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]); //min heap
        //start from 0
        minCost[0] = 0;
        pq.offer(new int[] { 0, 0 });

        boolean[] visited = new boolean[n];

        int totalCost = 0;
        int pointsInMST = 0;

        while (!pq.isEmpty() && pointsInMST < n) {
            int[] current = pq.poll();
            int cost = current[0];
            int u = current[1]; // vertex

            if (visited[u]) {
                continue;
            }

            visited[u] = true;
            totalCost += cost;
            pointsInMST++;

            if (pointsInMST == n) {
                break;
            }

            if (adj.containsKey(u)) {
                for (int[] edge : adj.get(u)) {
                    int v = edge[0];
                    int weightUV = edge[1];

                    if (!visited[v] && weightUV < minCost[v]) {
                        minCost[v] = weightUV;
                        pq.offer(new int[] { minCost[v], v });
                    }
                }
            }
        }
        return totalCost;
    }
}
