/*
 * Network Delay Time: times[i] = [u, v, w] is a directed edge u -> v that takes w time. A signal
 * starts at node k. Return the time until all n nodes (1..n) have it, or -1 if some node never does.
 * Example: times = [[2,1,1],[2,3,1],[3,4,1]], n = 4, k = 2 -> 2
 * V = number of nodes (n), E = number of edges (times.length), at most V*(V-1).
 * `adj` = adjacency list (node -> its outgoing edges).
 * `minTimes[i]` = shortest time found so far from k to node i (INF = not reached).
 * `pq` = min-heap of (time, node), smallest time first.
 * The answer is the largest value in minTimes[1..n].
 */
class Solution {
    // refer NEETCODE explanation, Gemini for code
    /*
     * OPTIMAL - Dijkstra with a map as the adjacency list
     * Intuition: Dijkstra's algorithm finds the shortest path from a source to all nodes in a
     *   graph with no negative weights. The signal reaches a node along its shortest path.
     * Approach:
     *   1. Build `adj` from `times`.
     *   2. Push (0, k). Pop the entry with the smallest time.
     *   3. For each neighbour, if going through `node` is shorter, update it and push it.
     *   4. Any node still at INF -> -1. Else return the largest time.
     * Dry run: times = [[1,2,4],[1,3,1],[3,2,2],[2,4,1]], n = 4, k = 1
     *
     *        (1) --4--> (2) --1--> (4)
     *         |          ^
     *         1          2
     *         v          |
     *        (3) --------+
     *
     *   adj: 1 -> [(2,4), (3,1)], 3 -> [(2,2)], 2 -> [(4,1)]      entries below are (node, weight)
     *   start              minTimes[1..4] = [0, INF, INF, INF]   pq = {(0,1)}
     *   pop (0,1): 2, 3    minTimes       = [0, 4, 1, INF]       pq = {(1,3), (4,2)}
     *   pop (1,3): 1+2 < 4 minTimes       = [0, 3, 1, INF]       pq = {(3,2), (4,2)}
     *   pop (3,2): 3+1     minTimes       = [0, 3, 1, 4]         pq = {(4,2), (4,4)}
     *   pop (4,2): old entry for node 2, 3+1 is not < 4, nothing changes
     *   pop (4,4): no outgoing edges
     *   all reached, largest = 4
     * TC: as written, O(V + E log V + V*E) in the worst case. With a stale-entry check (skip if the popped
     *     time > minTimes[node]) it is O(V + E log V). Without it, as here, an old entry makes us
     *     check that node's edges again (nothing changes), at most once per incoming edge.
     *     There are at most E + 1 heap pushes and pops, each O(log E) = O(log V).
     * SC: O(V + E), `adj` and `pq` hold up to E entries, `minTimes` holds V + 1
     */
    public static final int INF = Integer.MAX_VALUE;

    public int networkDelayTime(int[][] times, int n, int k) {
        Map<Integer, List<int[]>> adj = new HashMap<>();
        for (int[] time : times) {
            int source = time[0];
            int destination = time[1];
            int weight = time[2]; //weight/time
            adj.computeIfAbsent(source, key -> new ArrayList<>()).add(new int[] { destination, weight });
        }

        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]); // sort on smaller time
        pq.offer(new int[] { 0, k });

        int[] minTimes = new int[n + 1];
        Arrays.fill(minTimes, INF);
        minTimes[k] = 0; // given source

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int currentNodeTime = current[0];
            int node = current[1];

            if (adj.containsKey(node)) {
                for (int[] nbr : adj.get(node)) {
                    int nbrNode = nbr[0];
                    int nbrTime = nbr[1];

                    // if shorter path to `nbrNode` exists through `node`, then update the path and add to `pq`
                    if (minTimes[node] + nbrTime < minTimes[nbrNode]) {
                        minTimes[nbrNode] = minTimes[node] + nbrTime;
                        pq.offer(new int[] { minTimes[nbrNode], nbrNode });
                    }
                }
            }
        }
        int maxDelay = -1;
        for (int i = 1; i <= n; i++) {
            if (minTimes[i] == INF) {
                return -1;
            }
            maxDelay = Math.max(maxDelay, minTimes[i]);
        }
        return maxDelay;
    }
}

class Solution {
    /*
     * OPTIMAL - Dijkstra with a list of lists and a Pair class (Striver-like code)
     * Intuition: same single source shortest path as above. Nodes are 1..n, so an ArrayList
     *   indexed by node can replace the map.
     * Approach:
     *   1. Construct the graph: adj.get(u) holds Pair(wt, v). Index 0 is not used.
     *   2. Run Dijkstra from source node k. `distance` is the time stored in the popped entry.
     *   3. Take the largest time over nodes 1..n, or -1 if one is still INF.
     * Dry run: times = [[1,2,4],[1,3,1],[3,2,2],[2,4,1]], n = 4, k = 1
     *   adj: 0 -> [], 1 -> [(4,2), (1,3)], 2 -> [(1,4)], 3 -> [(2,2)], 4 -> []   entries (wt, node)
     *   start                minTimes[1..4] = [0, INF, INF, INF]   pq = {(0,1)}
     *   pop (0,1): 0+4, 0+1  minTimes       = [0, 4, 1, INF]       pq = {(1,3), (4,2)}
     *   pop (1,3): 1+2 < 4   minTimes       = [0, 3, 1, INF]       pq = {(3,2), (4,2)}
     *   pop (3,2): 3+1       minTimes       = [0, 3, 1, 4]         pq = {(4,2), (4,4)}
     *   pop (4,2): old entry for node 2, 4+1 is not < 4, nothing changes
     *   pop (4,4): no outgoing edges
     *   all reached, max = 4
     * TC: as written, O(V + E log V + V*E) in the worst case, for the same reason as above: there is no
     *     stale-entry check. With it, O(V + E log V).
     * SC: O(V + E), the adjacency list, `minTimes` and `pq`
     */
    public static final int INF = Integer.MAX_VALUE;

    public int networkDelayTime(int[][] times, int n, int k) {
        // 1. construct graph
        // Initialisation
        List<List<Pair>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<Pair>());
        }
        // construction
        for (int[] time : times) {
            int u = time[0];
            int v = time[1];
            int wt = time[2];
            adj.get(u).add(new Pair(wt, v));
        }

        // 2. Run dijikstra from source node `k`
        int[] minTimes = new int[n + 1];
        Arrays.fill(minTimes, INF);
        minTimes[k] = 0; // source

        PriorityQueue<Pair> pq = new PriorityQueue<>((a, b) -> a.distance - b.distance);
        pq.offer(new Pair(0, k));

        while (!pq.isEmpty()) {
            Pair rp = pq.poll();
            int distance = rp.distance;
            int srcNode = rp.node;

            for (Pair nbr : adj.get(srcNode)) {
                int edgeWt = nbr.distance;
                int adjNode = nbr.node;

                if (distance + edgeWt < minTimes[adjNode]) {
                    minTimes[adjNode] = distance + edgeWt;
                    pq.offer(new Pair(minTimes[adjNode], adjNode));
                }
            }
        }

        int max = -1;
        // REMEMBER -> START FROM 1 TO N
        for (int i = 1; i <= n; i++) {
            int val = minTimes[i];
            if (val == INF) {
                return -1;
            }
            max = Math.max(max, val);
        }
        return max;
    }

    private class Pair {
        int distance;
        int node;

        Pair(int distance, int node) {
            this.distance = distance;
            this.node = node;
        }
    }
}
