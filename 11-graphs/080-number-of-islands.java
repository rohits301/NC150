/*
 * Number of Islands: count the islands in a grid of '1' (land) and '0' (water). Land cells that
 * touch up, down, left or right belong to the same island. Diagonal cells do not.
 * Example: grid = [["1","1","0"],["0","1","0"],["1","0","1"]] -> 3
 * m = number of rows, n = number of columns.
 * `visited` / `vis` marks the land cells that already belong to a counted island.
 * `directions` holds the four neighbour offsets.
 */
class Solution {
    // refer NEETCODE
    // can use both DFS, BFS
    /*
     * OPTIMAL - DFS from every new land cell
     * Intuition: one DFS from a land cell reaches its whole island, so the number of times we
     *   start a DFS is the number of islands.
     * Approach:
     *   1. We invoke DFS from every '1' and check how far it goes by traversing to the cells
     *      which have value '1'.
     *   2. Since we can visit the same cell twice, to avoid that, we maintain a `visited[][]`
     *      boolean array.
     *   3. The number of times we invoke DFS is the number of islands.
     *   4. Each island is identified when we invoke a DFS.
     *   5. More saving is achieved by invoking the DFS only through cells which are not
     *      visited yet.
     * Dry run: grid =  row 0:  1 1 0
     *                  row 1:  0 1 0
     *                  row 2:  1 0 1
     *   Neighbours are tried in the order up, left, down, right. V = visited.
     *   (0,0) is '1', not visited -> dfs
     *     (0,0): up, left outside; down (1,0) water; right (0,1) -> go
     *       (0,1): up outside; left (0,0) visited; down (1,1) -> go
     *         (1,1): up (0,1) visited; left, down, right are water -> return
     *       (0,1): right (0,2) water -> return
     *     count = 1          visited:  V V .
     *                                  . V .
     *                                  . . .
     *   (0,1) and (1,1) are already visited -> no new dfs
     *   (2,0) is '1' -> dfs, no land next to it -> count = 2
     *   (2,2) is '1' -> dfs, no land next to it -> count = 3
     *                        visited:  V V .
     *                                  . V .
     *                                  V . V
     *   answer = 3
     * TC: O(m*n), each cell starts at most one dfs that does work, and it checks 4 neighbours
     * SC: O(m*n), `visited`, plus a recursion stack as deep as m*n when the grid is all land
     */
    public static final int[][] directions = { { -1, 0 }, { 0, -1 }, { 1, 0 }, { 0, 1 } };

    public int numIslands(char[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int count = 0;
        boolean[][] visited = new boolean[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == '1' && !visited[i][j]) {
                    dfs(i, j, grid, visited);
                    count++;
                }
            }
        }
        return count;
    }

    private void dfs(int i, int j, char[][] grid, boolean[][] visited) {
        if (i < 0 || j < 0 || i >= grid.length || j >= grid[0].length || grid[i][j] == '0' || visited[i][j] == true) {
            return;
        }

        visited[i][j] = true;
        for (int[] dir : directions) {
            int x = i + dir[0];
            int y = j + dir[1];
            dfs(x, y, grid, visited);
        }
    }
}

class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - BFS from every new land cell
     * Intuition: the same counting as DFS, but each island is explored with a queue.
     * Approach:
     *   1. Similar can be achieved using BFS.
     *   2. Here, we use a queue.
     *   3. The marking of visited is done when we add the `i,j` to the queue, so a cell is
     *      never added twice.
     * Dry run: grid =  row 0:  1 1 0
     *                  row 1:  0 1 0
     *                  row 2:  1 0 1
     *   Neighbours are tried in the order down, up, right, left. q = queue contents.
     *   (0,0) is new land -> bfs, q = [(0,0)]
     *     poll (0,0): right (0,1) is land -> q = [(0,1)]
     *     poll (0,1): down (1,1) is land  -> q = [(1,1)]
     *     poll (1,1): nothing new         -> q = []          islands = 1
     *   (2,0) is new land -> q = [(2,0)], nothing next to it   islands = 2
     *   (2,2) is new land -> q = [(2,2)], nothing next to it   islands = 3
     *   answer = 3
     * TC: O(m*n), each cell enters the queue at most once and checks 4 neighbours
     * SC: O(m*n), `vis` is m*n and the queue is never larger than that
     */
    private static final int[][] directions = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

    public int numIslands(char[][] grid) {
        int m = grid.length;
        int n = grid[0].length;

        boolean[][] vis = new boolean[m][n];
        int islands = 0;

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == '1' && vis[i][j] == false) {
                    bfs(i, j, vis, grid);
                    islands += 1;
                }
            }
        }
        return islands;
    }

    private void bfs(int i, int j, boolean[][] vis, char[][] grid) {
        Queue<int[]> q = new LinkedList<>();
        q.add(new int[] { i, j });
        vis[i][j] = true;

        while (!q.isEmpty()) {
            int[] node = q.poll();
            int r = node[0];
            int c = node[1];

            for (int[] direction : directions) {
                int nr = r + direction[0];
                int nc = c + direction[1];
                if (nr >= 0 && nr < grid.length && 
                    nc >= 0 && nc < grid[0].length && 
                    grid[nr][nc] == '1' && 
                    vis[nr][nc] == false) {

                    q.add(new int[] { nr, nc });
                    vis[nr][nc] = true;
                }
            }
        }
    }
}
