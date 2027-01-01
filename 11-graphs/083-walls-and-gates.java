/*
 * Walls And Gates (LC Premium, submit on NeetCode): -1 is a wall, 0 is a gate and
 * INF = 2147483647 is an empty room. Write into every room its distance to the nearest gate.
 * A room that cannot reach a gate stays INF. The grid is changed in place.
 * Example:  INF  -1   0          2  -1   0
 *           INF INF INF    ->    1   2   1
 *             0  -1 INF          0  -1   2
 * m = number of rows, n = number of columns.
 * `level` is the BFS level, which is the distance from the nearest gate.
 * `visited` marks cells that must not be added to the queue again.
 */
class Solution {
    /*
     * WRONG - multi-source BFS that marks a cell visited only when it is polled
     * BELOW GIVES WRONG RESULT, EXPLAINED IN NOTE
     * NOTE: In standard BFS, a cell should be marked as visited when it is added to the queue,
     *   not when it is polled. Because this code marks it late:
     *   - a cell already waiting in the queue can be added again, and is then overwritten
     *     with a larger level,
     *   - even a gate can be processed again and get a distance > 0 from itself,
     *   - the queue can grow exponentially.
     * Intuition: same as the correct version below.
     * Approach:
     *   1. Put all gates in the queue, without marking them.
     *   2. Process level by level; on polling a cell, mark it and write `level` into it.
     *   3. Add every neighbour that is not a wall and not yet marked.
     * Dry run 1 (two gates side by side): grid = [[0, 0]], correct answer [[0, 0]]
     *   start:   q = [(0,0), (0,1)]
     *   level 0: poll (0,0): mark, write 0; (0,1) is not marked yet -> add it again
     *            poll (0,1): mark, write 0                              q = [(0,1)]
     *   level 1: poll (0,1): write 1, so a gate now holds 1
     *   result [[0, 1]] -> wrong
     * Dry run 2: grid = [[0, INF, INF, 0]], correct answer [[0, 1, 1, 0]]
     *   start:   q = [(0,0), (0,3)]
     *   level 0: writes 0 into both gates             q = [(0,1), (0,2)]
     *   level 1: poll (0,1): write 1; (0,2) is not marked yet -> add it again
     *            poll (0,2): write 1                  q = [(0,2)]
     *   level 2: poll (0,2): write 2
     *   result [[0, 1, 2, 0]] -> wrong
     * TC: exponential in m + n in the worst case, a cell can be queued many times
     * SC: exponential in m + n in the worst case, for the same reason
     */
    public static final int[][] directions = {{-1,0},{0,-1},{0,1},{1,0}};
    public void islandsAndTreasure(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        boolean[][] visited = new boolean[m][n];

        Queue<int[]> q = new LinkedList<>();

        for(int i=0; i<m; i++){
            for(int j=0; j<n; j++){
                if(grid[i][j] == 0){
                    q.offer(new int[]{i, j});
                }
            }
        }

        // BFS
        int level = 0; // level of BFS = distance
        while(!q.isEmpty()){
            int size = q.size();
            while(size-- > 0){
                int[] pair = q.poll();
                int r = pair[0];
                int c = pair[1];

                visited[r][c] = true;
                grid[r][c] = level;
                for(int[] d: directions){
                    int nr = r + d[0];
                    int nc = c + d[1];
                    if(nr >= 0 && nr < m &&
                       nc >= 0 && nc < n &&
                       grid[nr][nc] != -1 && 
                       !visited[nr][nc]){

                        q.offer(new int[]{nr, nc});
                    }
                }
            }
            level += 1;
        }
    }
}

class Solution {
    /*
     * OPTIMAL - multi-source BFS from all the gates
     * Intuition: start the BFS with all the cells of the same value (the gates) at once. The
     *   first time the search reaches a room, it has come from the nearest gate.
     * Approach:
     *   1. Put every gate in the queue and mark it visited.
     *   2. Distance from gates = level in the queue. Poll one whole level at a time and write
     *      `level` into those cells.
     *   3. Add each neighbour that is inside the grid, not a wall and not visited.
     *   FIXED: a cell is marked as visited when it is added to the queue, not when it is
     *   polled (see the wrong version above).
     * Dry run: grid =  row 0:  INF  -1    0
     *                  row 1:  INF INF  INF
     *                  row 2:    0  -1  INF
     *   start:   q = [(0,2), (2,0)]
     *   level 0: write 0 into the gates
     *            (0,2) adds (1,2); (2,0) adds (1,0)       q = [(1,2), (1,0)]
     *   level 1: write 1 into (1,2) and (1,0)
     *            (1,2) adds (1,1) and (2,2); (1,0) adds (0,0)
     *                                                     q = [(1,1), (2,2), (0,0)]
     *   level 2: write 2 into (1,1), (2,2), (0,0); nothing new to add, q = []
     *   grid =  row 0:   2  -1   0
     *           row 1:   1   2   1
     *           row 2:   0  -1   2
     * TC: O(m*n), each cell is queued at most once and checks 4 neighbours
     * SC: O(m*n), `visited` and the queue
     */
    public static final int[][] directions = {{-1,0},{0,-1},{0,1},{1,0}};
    public void islandsAndTreasure(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        boolean[][] visited = new boolean[m][n];

        Queue<int[]> q = new LinkedList<>();

        for(int i=0; i<m; i++){
            for(int j=0; j<n; j++){
                if(grid[i][j] == 0){
                    q.offer(new int[]{i, j});
                    visited[i][j] = true;
                }
            }
        }

        // BFS
        int level = 0; // level of BFS = distance of cell from gate
        while(!q.isEmpty()){
            int size = q.size();
            while(size-- > 0){
                int[] pair = q.poll();
                int r = pair[0];
                int c = pair[1];

                grid[r][c] = level;
                for(int[] d: directions){
                    int nr = r + d[0];
                    int nc = c + d[1];
                    if(nr >= 0 && nr < m &&
                       nc >= 0 && nc < n &&
                       grid[nr][nc] != -1 && 
                       !visited[nr][nc]){

                        visited[nr][nc] = true;
                        q.offer(new int[]{nr, nc});  
                    }
                }
            }
            level += 1;
        }
    }
}
