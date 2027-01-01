/*
 * Cheapest Flights Within K Stops: flights[i] = [from, to, price]. Return the cheapest price from
 * src to dst using at most k stops (at most k + 1 flights), or -1 if there is none.
 * Example: n = 4, flights = [[0,1,100],[1,2,100],[2,0,100],[1,3,600],[2,3,200]],
 *          src = 0, dst = 3, k = 1 -> 700   (0 -> 1 -> 3; the 400 route has 2 stops)
 * n = number of cities, E = flights.length.
 * `minCost[i]` = cheapest price found so far to city i.
 */
class Solution {
    private class Pair {
        int node;
        int price;

        Pair(int node, int price) {
            this.node = node;
            this.price = price;
        }
    }

    private class Triplet {
        int stops;
        int node;
        int price;

        Triplet(int stops, int node, int price) {
            this.stops = stops;
            this.node = node;
            this.price = price;
        }
    }
    

    // refer STRIVER 
    /*
     * OPTIMAL - Dijkstra without a PQ: BFS level by level on the number of stops
     * Intuition: stops is the strict condition, so process paths in order of stops, not price.
     * Approach:
     *   1. Use a Queue instead of a PQ, as stops increase linearly, by 1 every time.
     *   2. A PQ ordered by stops would give the same result, but a Queue has less TC.
     *   3. If stops > k, there is no point in checking, as stops is a hard limit.
     *   4. Add to the queue only while the current stops are at most k.
     *   5. The Pair class represents a flight leg (node, price).
     *   6. The Triplet class represents a path state (stops, node, price so far).
     * Dry run: n = 4, flights = [[0,1,100],[1,2,100],[2,0,100],[1,3,600],[2,3,200]],
     *          src = 0, dst = 3, k = 1
     *
     *        0 --100--> 1 --600--> 3
     *        ^          |          ^
     *        |         100         |
     *       100         v         200
     *        +--------- 2 ---------+
     *
     *   adj: 0 -> [(1,100)], 1 -> [(2,100), (3,600)], 2 -> [(0,100), (3,200)]
     *   queue entries are (stops, node, price), `-` = not reached
     *   pop                                      minCost[0..3]    queue after
     *   start                                    [0,-,-,-]        [(0,0,0)]
     *   (0,0,0)    1: 100                        [0,100,-,-]      [(1,1,100)]
     *   (1,1,100)  2: 200, 3: 700                [0,100,200,700]  [(2,2,200), (2,3,700)]
     *   (2,2,200)  stops 2 > k, skip (so the price 400 to city 3 is never used)
     *   (2,3,700)  stops 2 > k, skip
     *   minCost[3] = 700
     * TC: O(n + k*E) when each city enters the queue at most once per level. It can be more:
     *     if a city gets cheaper several times within one level, it is added each time, and these
     *     copies can multiply from level to level (a chain of 14 "two routes" diamonds, 43 cities
     *     and 56 flights, puts 65533 entries in the queue). The entries for one city on one level
     *     all have different prices, so the worst case is O(n + k*E*C), C = the largest path price.
     * SC: O(n + E) for `adj` and `minCost`, plus the queue: O(k*E) entries in the usual case,
     *     O(n*C) at one time in the worst case
     */

    /*
     * BETTER - priority queue ordered by stops (not coded here)
     * Intuition: Dijkstra's heap, but keyed on stops so that fewer stops always come first.
     * Approach: same code as below, with a PriorityQueue that compares `stops`.
     * Dry run: same flights, src = 0, dst = 3, k = 1, entries (stops, node, price)
     *   {(0,0,0)}                -> pop, push (1,1,100)
     *   {(1,1,100)}              -> pop, push (2,2,200), (2,3,700)
     *   {(2,2,200), (2,3,700)}   -> both have stops 2 > k, skipped -> 700
     *   WARNING: do not order it by price while keeping this `minCost` check. With
     *   flights [[0,1,1],[1,4,1],[4,2,1],[0,3,5],[3,2,1],[2,5,1]], src = 0, dst = 5, k = 2, city 2
     *   is first reached for 3 with 3 flights (0-1-4-2), too many to go on. The path 0-3-2 costs 6,
     *   is not below 3 and is dropped, so we would return -1 instead of 7 (0-3-2-5).
     * TC: same number of entries as the Queue version, but each push and pop costs O(log Q),
     *     Q = entries in the heap
     * SC: same as the Queue version
     */

    /*
     * OPTIMAL - Bellman-Ford, k + 1 rounds (not coded here)
     * Dijkstra without PQ -> Bellman Ford: the Queue version above is a form of it.
     * Intuition: after i rounds we know the cheapest price to every city using at most i flights.
     * Approach:
     *   1. minCost[src] = 0, everything else not reached.
     *   2. Repeat k + 1 times: copy `minCost`, relax every flight reading from the old array and
     *      writing to the copy, then replace the old array. The copy stops one round from using
     *      two flights.
     * Dry run: same flights, src = 0, dst = 3, k = 1 (2 rounds)
     *   start     [0, -,   -,   -]
     *   round 1   [0, 100, -,   -]     only flights out of city 0 can be used
     *   round 2   [0, 100, 200, 700]   2 -> 3 is not used: city 2 was not reached in round 1
     *   answer = 700
     * TC: O(k * (n + E)), each round copies n values and checks E flights. No worse case.
     * SC: O(n), two arrays
     */
    public int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        // construct graph
        List<List<Pair>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }

        for (int[] flight : flights) {
            int from = flight[0];
            int to = flight[1];
            int price = flight[2];
            adj.get(from).add(new Pair(to, price));
        }

        // dijkstra - without PQ
        int[] minCost = new int[n];
        Arrays.fill(minCost, Integer.MAX_VALUE);
        minCost[src] = 0;

        Queue<Triplet> q = new LinkedList<>();
        q.offer(new Triplet(0, src, 0));

        while (!q.isEmpty()) {
            Triplet triplet = q.poll();
            int stops = triplet.stops;
            int node = triplet.node;
            int cost = triplet.price;

            if (stops > k) {
                continue;
            }

            for (Pair p : adj.get(node)) {
                int adjNode = p.node;
                int edgeWeight = p.price;

                if (cost + edgeWeight < minCost[adjNode] && stops <= k) {
                    minCost[adjNode] = cost + edgeWeight;
                    q.offer(new Triplet(stops + 1, adjNode, minCost[adjNode]));
                }
            }
        }

        if (minCost[dst] == Integer.MAX_VALUE) {
            return -1; // cannot reach
        }

        return minCost[dst];
    }
}
