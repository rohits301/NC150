/*
 * Max Area of Island: grid holds 1 (land) and 0 (water). Return the number of cells in the
 * largest island (cells joined up, down, left or right), or 0 if there is no land.
 * Example: grid = [[1,1,0,0],[0,1,0,1],[0,0,0,1]] -> 3
 * m = number of rows, n = number of columns.
 * `visited` marks the land cells already counted; `directions` holds the four neighbour offsets.
 */
class Solution {
    // refer NEETCODE
    // can do both DFS, BFS
    /*
     * OPTIMAL - DFS that returns the area (FASTER)
     * Intuition: we want the dfs to return us the area of one island; the answer is the max of
     *   all areas.
     * Approach:
     *   1. Start a dfs from every land cell that is not visited.
     *   2. A dfs call returns 0 for outside, water or visited cells.
     *   3. Otherwise it returns 1 (this cell) plus what its four neighbours return.
     * Dry run: grid =  row 0:  1 1 0 0
     *                  row 1:  0 1 0 1
     *                  row 2:  0 0 0 1
     *   Neighbours are tried in the order up, left, right, down.
     *   (0,0) is new land:
     *     dfs(0,0)  res = 1
     *       dfs(0,1)  res = 1        (right of (0,0))
     *         dfs(1,1)  res = 1      (below (0,1)), no new neighbour -> returns 1
     *       dfs(0,1) returns 1 + 1 = 2
     *     dfs(0,0) returns 1 + 2 = 3          maxArea = 3
     *   (1,3) is new land:
     *     dfs(1,3)  res = 1
     *       dfs(2,3) returns 1                (below (1,3))
     *     dfs(1,3) returns 2                  maxArea = max(3, 2) = 3
     *   answer = 3
     * TC: O(m*n), each cell is counted once and checks 4 neighbours
     * SC: O(m*n), `visited`, plus a recursion stack as deep as m*n when the grid is all land
     */
  public static final int[][] directions = { { -1, 0 }, { 0, -1 }, { 0, 1 }, { 1, 0 } };

    public int maxAreaOfIsland(int[][] grid) {
        int maxArea = 0;
        int m = grid.length;
        int n = grid[0].length;
        boolean[][] visited = new boolean[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == 1 && visited[i][j] == false) {
                    maxArea = Math.max(maxArea, dfs(i, j, m, n, grid, visited));
                }
            }
        }
        return maxArea;
    }

    private int dfs(int i, int j, int m, int n, int[][] grid, boolean[][] visited) {
        if (i < 0 || j < 0 || i >= m || j >= n || grid[i][j] == 0 || visited[i][j] == true) {
            return 0;
        }

        visited[i][j] = true; // Mark as visited PERMANENTLY for this overall island search

        int res = 1; // count of 1's in the island
        for (int[] d : directions) {
            int x = i + d[0];
            int y = j + d[1];
            res += dfs(x, y, m, n, grid, visited);
        }
        return res;
    }
}

class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - BFS that counts the cells
     * Intuition: similar to DFS, for each island we invoke a BFS.
     * Approach:
     *   1. `visited` is marked right after we add a cell to the queue.
     *   2. Also, we increase `res` by 1 at the same time, indicating we found a one.
     * Dry run: grid =  row 0:  1 1 0 0
     *                  row 1:  0 1 0 1
     *                  row 2:  0 0 0 1
     *   Neighbours are tried in the order up, left, down, right.
     *   (0,0) is new land:  q = [(0,0)], res = 1
     *     poll (0,0): right (0,1) -> q = [(0,1)], res = 2
     *     poll (0,1): down (1,1)  -> q = [(1,1)], res = 3
     *     poll (1,1): nothing new -> q = []             maxArea = 3
     *   (1,3) is new land:  q = [(1,3)], res = 1
     *     poll (1,3): down (2,3)  -> q = [(2,3)], res = 2
     *     poll (2,3): nothing new -> q = []             maxArea = max(3, 2) = 3
     *   answer = 3
     * TC: O(m*n), each cell enters the queue at most once and checks 4 neighbours
     * SC: O(m*n), `visited` is m*n and the queue is never larger than that
     */
    public static final int[][] directions = { { -1, 0 }, { 0, -1 }, { 1, 0 }, { 0, 1 } };

    public int maxAreaOfIsland(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        boolean[][] visited = new boolean[m][n];
        int maxArea = 0;

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == 1 && visited[i][j] == false) {
                    maxArea = Math.max(maxArea, bfs(i, j, m, n, grid, visited));
                }
            }
        }
        return maxArea;
    }

    private int bfs(int i, int j, int m, int n, int[][] grid, boolean[][] visited) {
        Queue<int[]> q = new LinkedList<>();
        
        q.offer(new int[] { i, j });
        visited[i][j] = true;
        int res = 1;

        while(!q.isEmpty()){
            int[] rp = q.poll();
            int r = rp[0];
            int c = rp[1];
            for(int[] direction: directions){
                int nr = r + direction[0];
                int nc = c + direction[1];
                if(nr >= 0 && nr < grid.length && 
                   nc >= 0 && nc < grid[0].length && 
                   grid[nr][nc] == 1 && 
                   visited[nr][nc] == false){
                    
                    q.offer(new int[]{nr, nc});
                    visited[nr][nc] = true;
                    res += 1;
                }
            }
        }
        return res;
    }
}
