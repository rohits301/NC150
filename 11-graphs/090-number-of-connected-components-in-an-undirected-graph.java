/*
 * Number of Connected Components: count the groups of connected nodes in an undirected graph
 * with nodes 0..n-1.
 * Example: n = 6, edges = [[0,1],[1,2],[3,4]] -> 3
 * V = n, E = edges.length. `adj` is the adjacency list, `vis` marks the visited nodes,
 * `res` counts the components.
 */
class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - DFS from every unvisited node
     * Intuition: one DFS visits a whole component, so the number of separate DFS calls is the
     *   number of connected components.
     * Approach:
     *   1. Build the adjacency list.
     *   2. For every node not visited yet, run a DFS from it and add 1 to `res`.
     * Dry run: n = 6, edges = [[0,1],[1,2],[3,4]]
     *     0 - 1 - 2      3 - 4      5
     *   adj: 0:[1]  1:[0,2]  2:[1]  3:[4]  4:[3]  5:[]
     *   i=0: not visited -> dfs visits 0,1,2   vis = [T,T,T,F,F,F]   res = 1
     *   i=1, 2: visited
     *   i=3: not visited -> dfs visits 3,4     vis = [T,T,T,T,T,F]   res = 2
     *   i=4: visited
     *   i=5: not visited -> dfs visits 5       vis = [T,T,T,T,T,T]   res = 3
     *   answer = 3
     * TC: O(V + E), each node is visited once and each edge is looked at from both ends
     * SC: O(V + E), adjacency list, `vis` and the recursion stack
     */
    public int countComponents(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for(int i=0; i<n; i++){
            adj.add(new ArrayList<>());
        }

        for(int[] edge: edges){
            adj.get(edge[0]).add(edge[1]);
            adj.get(edge[1]).add(edge[0]);
        }

        boolean[] vis = new boolean[n];
        int res = 0;
        for(int i=0; i<n; i++){
            if(!vis[i]){
                dfs(i, vis, adj);
                res++;
            }
        }
        return res;
    }
    
    private void dfs(int i, boolean[] vis, List<List<Integer>> adj){
        vis[i] = true;
        
        for(int nbr: adj.get(i)){
            if(!vis[nbr]){
                dfs(nbr, vis, adj);
            }
        }
    }
}
