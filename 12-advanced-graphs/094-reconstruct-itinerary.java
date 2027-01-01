/*
 * Reconstruct Itinerary: tickets[i] = [from, to]. Starting at "JFK", use every ticket exactly once.
 * If several itineraries work, return the lexicographically smallest one. One always exists.
 * Example: tickets = [["MUC","LHR"],["JFK","MUC"],["SFO","SJC"],["LHR","SFO"]]
 *          -> [JFK, MUC, LHR, SFO, SJC]
 * Airports are nodes and tickets are directed edges, so we want a path that uses every edge once.
 * E = tickets.size().
 */
class Solution {
    // refer Gemini 2.5 Pro for code and explanation
    // NEETCODE - DFS approach - To be done
    /*
     * BRUTE - DFS with backtracking (the NeetCode DFS approach, not coded here)
     * Intuition: try tickets in sorted order. The first complete itinerary is the smallest.
     * Approach:
     *   1. Keep each airport's destinations in a sorted list.
     *   2. Take a destination out of the list, add it to the path and recurse.
     *   3. If we get stuck before using all tickets, put the ticket back and try the next one.
     *   4. Stop when the path has E + 1 airports.
     * Dry run: tickets = [[JFK,KUL],[JFK,NRT],[NRT,JFK]], E = 3
     *   JFK -> [KUL, NRT], NRT -> [JFK]
     *   path [JFK]      try KUL -> [JFK,KUL]: no flight out of KUL, 2 of 4 airports -> undo
     *   path [JFK]      try NRT -> [JFK,NRT]
     *   path [JFK,NRT]  try JFK -> [JFK,NRT,JFK]
     *   path [..,JFK]   try KUL -> [JFK,NRT,JFK,KUL]: 4 airports, done
     * TC: exponential in the worst case, bounded by O(E * E!): up to E! ticket orders, and each
     *     step takes O(E) to remove a destination from a list and put it back
     * SC: O(E), the lists, the path and the recursion
     */

    /*
     * OPTIMAL - DFS that adds airports in post order (Hierholzer's algorithm)
     * Intuition: follow tickets until stuck. The airport where we get stuck must come last, so add
     *   each airport only after all its outgoing flights are used, and build the answer backwards.
     * Approach:
     *   1. `adj`: airport -> PriorityQueue of destinations. A PQ, because we need the
     *      lexicographically smaller string to be processed first. Repeated tickets stay in it.
     *   2. From "JFK", poll a destination (this uses up the ticket) and recurse.
     *   3. Add the airport to the itinerary in post order, which ensures all outgoing flights from
     *      it are processed. So, we use LinkedList addFirst() to achieve this.
     * Dry run: tickets = [[JFK,KUL],[JFK,NRT],[NRT,JFK]]
     *
     *        KUL <------- JFK <------> NRT
     *
     *   adj: JFK -> {KUL, NRT}, NRT -> {JFK}
     *   dfs(JFK)          poll KUL, JFK left {NRT}
     *     dfs(KUL)        no flights -> res = [KUL]
     *   dfs(JFK)          poll NRT, JFK left {}
     *     dfs(NRT)        poll JFK
     *       dfs(JFK)      no flights left -> res = [JFK, KUL]
     *     NRT done                        -> res = [NRT, JFK, KUL]
     *   JFK done                          -> res = [JFK, NRT, JFK, KUL]
     *   KUL is tried first and is a dead end, but post order puts it at the end. No backtracking.
     * TC: O(E log E), each ticket is offered once and polled once, O(log E) each
     * SC: O(E), the queues, the answer and the recursion depth
     */
    public List<String> findItinerary(List<List<String>> tickets) {
        Map<String, PriorityQueue<String>> adj = new HashMap<>();

        // construction of graph
        for(List<String> ticket: tickets){
            String from = ticket.get(0);
            String to = ticket.get(1);
            adj.computeIfAbsent(from, key -> new PriorityQueue<>()).offer(to);
        }

        LinkedList<String> res = new LinkedList<>();
        dfs("JFK", adj, res);
        return res;
    }

    private void dfs(String airport, Map<String, PriorityQueue<String>> adj, LinkedList<String> res){
        PriorityQueue<String> pq = adj.get(airport);

        while(pq != null && !pq.isEmpty()){
            String destination = pq.poll();
            dfs(destination, adj, res);
        }

        res.addFirst(airport);
    }
}
